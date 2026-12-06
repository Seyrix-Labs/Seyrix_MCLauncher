package dev.launcher

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.parameters
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

@Serializable
data class McAccount(
    val username: String,
    val uuid: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long, // epoch seconds
)

object MicrosoftAuth {
    // Well-known client ID used by the official Minecraft launcher (also used by Prism etc.)
    private const val CLIENT_ID = "00000000402b5328"
    private const val SCOPE = "XboxLive.signin offline_access"
    private const val TENANT = "consumers"

    private val http = HttpClient(CIO) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }

    private fun tokenUrl() = "https://login.microsoftonline.com/$TENANT/oauth2/v2.0/token"

    suspend fun login(onPrompt: (userCode: String, verificationUri: String) -> Unit): McAccount {
        // 1. device code
        val dc: JsonObject = http.submitForm(
            "https://login.microsoftonline.com/$TENANT/oauth2/v2.0/devicecode",
            parameters {
                append("client_id", CLIENT_ID)
                append("scope", SCOPE)
            }
        ).body()
        val deviceCode = dc["device_code"]!!.jsonPrimitive.content
        val userCode = dc["user_code"]!!.jsonPrimitive.content
        val verifyUri = dc["verification_uri"]!!.jsonPrimitive.content
        val interval = (dc["interval"]?.jsonPrimitive?.content?.toLongOrNull() ?: 5) * 1000
        val expiresIn = dc["expires_in"]?.jsonPrimitive?.content?.toLongOrNull() ?: 900

        onPrompt(userCode, verifyUri)

        // 2. poll
        val deadline = System.currentTimeMillis() + expiresIn * 1000
        var wait = interval
        while (System.currentTimeMillis() < deadline) {
            delay(wait)
            val resp = http.submitForm(
                tokenUrl(),
                parameters {
                    append("grant_type", "urn:ietf:params:oauth:grant-type:device_code")
                    append("client_id", CLIENT_ID)
                    append("device_code", deviceCode)
                }
            )
            if (resp.status.value == 200) {
                val body: JsonObject = resp.body()
                val msa = MsaTokens(
                    accessToken = body["access_token"]!!.jsonPrimitive.content,
                    refreshToken = body["refresh_token"]?.jsonPrimitive?.content ?: "",
                    expiresIn = body["expires_in"]?.jsonPrimitive?.content?.toLongOrNull() ?: 3600,
                )
                return completeChain(msa)
            }
            val errBody: JsonObject = runCatching { resp.body<JsonObject>() }.getOrNull() ?: JsonObject(emptyMap())
            when (errBody["error"]?.jsonPrimitive?.content) {
                "authorization_pending" -> {}
                "slow_down" -> wait += 5000
                "authorization_declined" -> throw RuntimeException("Sign-in was declined")
                "expired_token" -> throw RuntimeException("Sign-in code expired — try again")
                else -> throw RuntimeException("Microsoft sign-in error: ${errBody["error"]?.jsonPrimitive?.content ?: resp.status}")
            }
        }
        throw RuntimeException("Sign-in timed out")
    }

    suspend fun refresh(account: McAccount): McAccount {
        val resp = http.submitForm(
            tokenUrl(),
            parameters {
                append("grant_type", "refresh_token")
                append("client_id", CLIENT_ID)
                append("refresh_token", account.refreshToken)
                append("scope", SCOPE)
            }
        )
        if (resp.status.value != 200) {
            val err: JsonObject = runCatching { resp.body<JsonObject>() }.getOrNull() ?: JsonObject(emptyMap())
            throw RuntimeException("Token refresh failed: ${err["error"]?.jsonPrimitive?.content ?: resp.status}")
        }
        val body: JsonObject = resp.body()
        val msa = MsaTokens(
            accessToken = body["access_token"]!!.jsonPrimitive.content,
            refreshToken = body["refresh_token"]?.jsonPrimitive?.content ?: account.refreshToken,
            expiresIn = body["expires_in"]?.jsonPrimitive?.content?.toLongOrNull() ?: 3600,
        )
        return completeChain(msa)
    }

    private data class MsaTokens(val accessToken: String, val refreshToken: String, val expiresIn: Long)

    /** Runs XBL → XSTS → Minecraft services → profile. */
    private suspend fun completeChain(msa: MsaTokens): McAccount {
        // 3. Xbox Live
        val xbl: JsonObject = http.post("https://user.auth.xboxlive.com/user/authenticate") {
            contentType(ContentType.Application.Json)
            setBody(
                """{"Properties":{"AuthMethod":"RPS","SiteName":"user.auth.xboxlive.com","RpsTicket":"d=${msa.accessToken}"},"RelyingParty":"http://auth.xboxlive.com","TokenType":"JWT"}"""
            )
        }.body()
        val xblToken = xbl["Token"]!!.jsonPrimitive.content

        // 4. XSTS
        val xsts: JsonObject = http.post("https://xsts.auth.xboxlive.com/xsts/authorize") {
            contentType(ContentType.Application.Json)
            setBody(
                """{"Properties":{"SandboxId":"RETAIL","UserTokens":["$xblToken"]},"RelyingParty":"rp://api.minecraftservices.com/","TokenType":"JWT"}"""
            )
        }.body()
        val xerr = xsts["XErr"]?.jsonPrimitive?.content?.toIntOrNull()
        if (xerr != null && xerr != 0) throw RuntimeException("XSTS error $xerr (Xbox Live issue — no Xbox profile or region restriction)")
        val xstsToken = xsts["Token"]!!.jsonPrimitive.content
        val uhs = xsts["DisplayClaims"]!!.jsonObject["xui"]!!.let {
            (it as kotlinx.serialization.json.JsonArray)[0].jsonObject["uhs"]!!.jsonPrimitive.content
        }

        // 5. Minecraft services
        val mc: JsonObject = http.post("https://api.minecraftservices.com/authentication/login_with_xbox") {
            contentType(ContentType.Application.Json)
            setBody("""{"identityToken":"XBL3.0 x=$uhs;$xstsToken"}""")
        }.body()
        val mcToken = mc["access_token"]!!.jsonPrimitive.content
        val mcExpires = mc["expires_in"]?.jsonPrimitive?.content?.toLongOrNull() ?: 86400

        // 6. Profile
        val profile: JsonObject = http.get("https://api.minecraftservices.com/minecraft/profile") {
            header("Authorization", "Bearer $mcToken")
        }.body()
        val name = profile["name"]!!.jsonPrimitive.content
        val id = profile["id"]!!.jsonPrimitive.content

        return McAccount(
            username = name,
            uuid = id,
            accessToken = mcToken,
            refreshToken = msa.refreshToken,
            expiresAt = System.currentTimeMillis() / 1000 + mcExpires - 120,
        )
    }

    // ---------- storage ----------

    private val storeFile: Path = Launcher.gameDir.resolve("accounts.json")

    fun loadAccounts(): MutableList<McAccount> {
        if (!storeFile.exists()) return mutableListOf()
        return runCatching {
            json.decodeFromString<List<McAccount>>(storeFile.readText()).toMutableList()
        }.getOrDefault(mutableListOf())
    }

    fun saveAccounts(accounts: List<McAccount>) {
        Files.createDirectories(storeFile.parent)
        storeFile.writeText(json.encodeToString(accounts))
    }

    fun addOrReplace(accounts: MutableList<McAccount>, account: McAccount): MutableList<McAccount> {
        accounts.removeAll { it.uuid == account.uuid || it.username.equals(account.username, true) }
        accounts.add(0, account)
        saveAccounts(accounts)
        return accounts
    }

    fun remove(accounts: MutableList<McAccount>, account: McAccount) {
        accounts.removeAll { it.uuid == account.uuid }
        saveAccounts(accounts)
    }
}
