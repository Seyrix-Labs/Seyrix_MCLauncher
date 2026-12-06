package dev.launcher

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipFile
import kotlin.io.path.exists
import kotlin.io.path.inputStream
import kotlin.io.path.name
import kotlin.io.path.readText
import kotlin.io.path.writeText

object Launcher {
    private val userHome: Path = Path.of(
        System.getenv("USERPROFILE")?.takeIf { it.isNotBlank() } ?: System.getProperty("user.home"),
    )
    private val defaultGameDir: Path = userHome.resolve(".mclauncher")
    private val dirOverrideFile: Path = defaultGameDir.resolve("dir.txt")

    /** Active game directory — hot-swappable via [setGameDir]. */
    var gameDir: Path = run {
        val ov = runCatching { Files.readString(dirOverrideFile).trim() }.getOrNull()
        val p = if (!ov.isNullOrBlank()) Path.of(ov) else defaultGameDir
        runCatching { Files.createDirectories(p) }
        p
    }
        private set

    /** Switch the app directory live: persists dir.txt and migrates core data files. */
    fun setGameDir(dir: Path) {
        runCatching { Files.createDirectories(dir) }
        // migrate settings/instances so nothing is lost
        for (f in listOf("settings.json", "instances.json")) {
            val src = gameDir.resolve(f)
            val dst = dir.resolve(f)
            if (src.exists() && src.toAbsolutePath() != dst.toAbsolutePath() && !dst.exists()) {
                runCatching { Files.copy(src, dst) }
            }
        }
        dirOverrideFile.parent?.let { Files.createDirectories(it) }
        dirOverrideFile.writeText(dir.toAbsolutePath().toString())
        gameDir = dir
    }

    private val osName: String = when {
        System.getProperty("os.name").lowercase().contains("win") -> "windows"
        System.getProperty("os.name").lowercase().contains("mac") -> "osx"
        else -> "linux"
    }

    private val osArch: String = when (System.getProperty("os.arch").lowercase()) {
        "amd64", "x86_64" -> "x86_64"
        "aarch64" -> "aarch64"
        "x86", "i386", "i686" -> "x86"
        else -> System.getProperty("os.arch")
    }

    private val nativesClassifier: String = when (osName) {
        "windows" -> "natives-windows"
        "osx" -> "natives-macos"
        "linux" -> "natives-linux"
        else -> "natives-$osName"
    }

    fun logDir(): Path = gameDir.resolve("logs")

    private fun matchesOs(rule: OsRule): Boolean {
        if (rule.name != null && rule.name != osName) return false
        if (rule.arch != null && rule.arch != osArch) return false
        if (rule.version != null) {
            // version is a regex against os.version; approximate with contains for common cases
            val v = System.getProperty("os.version")
            if (!Regex(rule.version).containsMatchIn(v)) return false
        }
        return true
    }

    // Feature values the launcher reports to the version's rule engine.
    // Anything not listed is treated as false.
    private val actualFeatures = mapOf(
        "is_demo_user" to false,
        "has_quick_plays_support" to false,
        "is_quick_play_singleplayer" to false,
        "is_quick_play_multiplayer" to false,
        "is_quick_play_realms" to false,
    )

    private fun featureValue(v: JsonPrimitive): Boolean? =
        v.booleanOrNull ?: v.contentOrNull?.toBooleanStrictOrNull()

    private fun matchesFeatures(features: Map<String, JsonPrimitive>?): Boolean {
        if (features.isNullOrEmpty()) return true
        return features.all { (k, v) ->
            val required = featureValue(v) ?: return false
            (actualFeatures[k] ?: false) == required
        }
    }

    fun ruleMatches(rule: Rule): Boolean {
        val osOk = rule.os == null || matchesOs(rule.os)
        val featOk = matchesFeatures(rule.features)
        return osOk && featOk
    }

    fun libraryAllowed(lib: Library): Boolean {
        val rules = lib.rules ?: return true
        var allowed = false
        for (r in rules) if (ruleMatches(r)) allowed = r.action == "allow"
        return allowed
    }

    private fun mavenPath(coord: String, classifier: String? = null): Path {
        val parts = coord.split(":")
        val group = parts[0].replace('.', '/')
        val artifact = parts[1]
        val version = parts[2]
        val suffix = if (classifier != null) "-$classifier" else ""
        return Path.of(group, artifact, version, "$artifact-$version$suffix.jar")
    }

    data class ResolvedLibrary(val jar: Path, val nativesJar: Path?)

    /** Resolve a library to its artifact path + optional natives classifier jar. */
    fun resolveLibrary(lib: Library, versionId: String): ResolvedLibrary? {
        if (!libraryAllowed(lib)) return null
        val downloads = lib.downloads
        val artifact = downloads?.artifact
            ?: run {
                val p = mavenPath(lib.name)
                return ResolvedLibrary(gameDir.resolve("libraries").resolve(p), null)
            }
        val jar = gameDir.resolve("libraries").resolve(artifact.path)

        var nativesJar: Path? = null
        val classifiers = downloads.classifiers
        if (classifiers != null) {
            // find classifier matching our natives classifier or os-specific key
            val match = classifiers.entries.firstOrNull { (k, _) ->
                k == nativesClassifier || k.endsWith(nativesClassifier) || k == osName
            } ?: classifiers.entries.firstOrNull { (k, _) ->
                lib.natives?.get(osName)?.let { k.endsWith(it.removePrefix("natives-")) || k == it } == true
            }
            if (match != null) {
                nativesJar = gameDir.resolve("libraries").resolve(match.value.path)
            }
        } else if (lib.natives != null) {
            // legacy format: natives map os->classifier name
            val cls = lib.natives[osName] ?: lib.natives.entries.firstOrNull {
                it.key.contains(osName) || it.key == "windows" && osName == "windows"
            }?.value
            if (cls != null) {
                val p = mavenPath(lib.name, cls)
                nativesJar = gameDir.resolve("libraries").resolve(p)
            }
        }
        return ResolvedLibrary(jar, nativesJar)
    }

    private fun sha1(path: Path): String {
        val md = MessageDigest.getInstance("SHA-1")
        path.inputStream().use { ins ->
            val buf = ByteArray(1 shl 16)
            while (true) {
                val n = ins.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    private fun isUsableCachedFile(path: Path, expectedSize: Long?): Boolean {
        if (!path.exists()) return false
        if (expectedSize == null || expectedSize <= 0) return true
        return runCatching { Files.size(path) == expectedSize }.getOrDefault(false)
    }

    suspend fun download(url: String, dest: Path, expectedSha1: String? = null, expectedSize: Long? = null, log: (String) -> Unit = {}) {
        if (isUsableCachedFile(dest, expectedSize)) return
        Files.createDirectories(dest.parent)
        val tmp = dest.resolveSibling(dest.name + ".part")
        val conn = URI(url).toURL().openConnection()
        conn.connect()
        conn.getInputStream().use { ins ->
            NetLimits.writes.withPermit {
                Files.copy(ins, tmp, StandardCopyOption.REPLACE_EXISTING)
            }
        }
        if (expectedSha1 != null && sha1(tmp) != expectedSha1) {
            Files.deleteIfExists(tmp)
            throw RuntimeException("SHA1 mismatch for $url")
        }
        Files.move(tmp, dest, StandardCopyOption.REPLACE_EXISTING)
    }

    suspend fun prepare(versionId: String, playDir: Path? = null, log: (String) -> Unit): Prepared {
        log("Fetching version $versionId…")
        val vj = Mojang.fetchVersionJson(versionId)
        return prepareResolved(vj, versionId, emptyList(), null, playDir, log)
    }

    /** Prepare a launch for a saved instance (vanilla or fabric). */
    suspend fun prepareInstance(inst: Instance, log: (String) -> Unit): Prepared {
        val dir = Instances.ensureGameDir(inst)
        val vj = Mojang.fetchVersionJson(inst.versionId)
        if (inst.loader != "fabric") {
            return prepareResolved(vj, inst.versionId, emptyList(), null, dir, log, inst)
        }
        log("Setting up Fabric for ${inst.versionId}…")
        val loaderVer = inst.loaderVersion ?: Fabric.latestLoader(inst.versionId)
        val prof = Fabric.profile(inst.versionId, loaderVer)
        log("Fabric loader $loaderVer")
        val label = "fabric-${inst.versionId}-$loaderVer"
        return prepareResolved(vj, label, Fabric.toLibraries(prof), prof.mainClass, dir, log, inst)
    }

    private suspend fun prepareResolved(
        vj: VersionJson,
        versionId: String,
        extraLibraries: List<Library>,
        mainClassOverride: String?,
        playDir: Path?,
        log: (String) -> Unit,
        instance: Instance? = null,
    ): Prepared {
        val client = vj.downloads?.client ?: throw RuntimeException("No client download for ${vj.id}")
        val clientJar = gameDir.resolve("versions").resolve(vj.id).resolve("${vj.id}.jar")
        Files.createDirectories(clientJar.parent)
        log("Downloading client…")
        download(client.url, clientJar, client.sha1, client.size, log)

        // Resolve libraries
        val libs = (vj.libraries + extraLibraries).mapNotNull { lib ->
            try {
                resolveLibrary(lib, versionId)?.let { ResolvedEntry(it, lib.downloads?.artifact, lib.downloads?.classifiers?.values?.firstOrNull { a -> a.path.contains(nativesClassifier) || a.path.contains(osName) }) }
            } catch (e: Exception) {
                log("Skipping library ${lib.name}: ${e.message}")
                null
            }
        }

        val pendingLibraries = libs.filter { entry ->
            !isUsableCachedFile(entry.resolved.jar, entry.artifact?.size) ||
                (entry.resolved.nativesJar?.let { !isUsableCachedFile(it, entry.nativesArtifact?.size) } == true)
        }
        log("Downloading ${pendingLibraries.size} libraries…")
        coroutineScope {
            pendingLibraries.map { entry ->
                async {
                    NetLimits.downloads.withPermit {
                        val artifact = entry.artifact
                        if (artifact != null) {
                            download(artifact.url, gameDir.resolve("libraries").resolve(artifact.path), artifact.sha1, artifact.size, log)
                        } else {
                            // maven-constructed artifact: HEAD-check existence; download via maven central? Mojang libs use piston-data URLs only when artifact meta present.
                            // For libs without downloads block, try mojang libraries endpoint is not public; construct from libraries.minecraft.net is not standard.
                            // Most modern libs have artifact meta. If missing, we still need a URL — use the artifact path under piston-data is not possible.
                            // Fallback: try https://libraries.minecraft.net/<path>
                            val p = entry.resolved.jar
                            if (!p.exists()) {
                                download("https://libraries.minecraft.net/${p.toString().replace('\\', '/')}", p, null, null, log)
                            }
                        }
                        entry.resolved.nativesJar?.let { nj ->
                            val na = entry.nativesArtifact
                            if (na != null) download(na.url, gameDir.resolve("libraries").resolve(na.path), na.sha1, na.size, log)
                            else if (!nj.exists()) download("https://libraries.minecraft.net/${nj.toString().replace('\\', '/')}", nj, null, null, log)
                        }
                    }
                }
            }.awaitAll()
        }

        // Assets
        val assetsDir = gameDir.resolve("assets")
        val indexName = vj.assetIndex?.id ?: vj.assets
        val objectsDir = assetsDir.resolve("objects")
        Files.createDirectories(objectsDir)
        val indexFile = assetsDir.resolve("indexes").resolve("$indexName.json")
        if (vj.assetIndex != null) {
            log("Downloading asset index…")
            if (!indexFile.exists()) {
                Files.createDirectories(indexFile.parent)
                download(vj.assetIndex.url, indexFile, vj.assetIndex.sha1.ifEmpty { null }, vj.assetIndex.size.takeIf { it > 0 }, log)
            }
            val idx: AssetIndex = json.decodeFromString(Files.readString(indexFile))
            val pendingAssets = idx.objects.entries.filter { (_, obj) ->
                !isUsableCachedFile(objectsDir.resolve(obj.hash.substring(0, 2)).resolve(obj.hash), obj.size)
            }
            log("Downloading ${pendingAssets.size} assets…")
            coroutineScope {
                pendingAssets.map { (_, obj) ->
                    async {
                        NetLimits.downloads.withPermit {
                            val dest = objectsDir.resolve(obj.hash.substring(0, 2)).resolve(obj.hash)
                            download(Mojang.resourceUrl(obj.hash), dest, obj.hash, obj.size, log)
                        }
                    }
                }.awaitAll()
            }
        }

        // Extract natives
        val nativesDir = gameDir.resolve("natives").resolve(versionId)
        Files.createDirectories(nativesDir)
        log("Extracting natives…")
        for (entry in libs) {
            val nj = entry.resolved.nativesJar
            if (nj != null && nj.exists()) extractNatives(nj, nativesDir)
        }

        val javaPath = JavaRuntimes.javaFor(vj.javaVersion?.majorVersion ?: 8)
        return Prepared(
            vj, clientJar, libs.map { it.resolved.jar }.filter { it.exists() },
            nativesDir, assetsDir, indexName, versionId, javaPath,
            playDir ?: gameDir,
            mainClassOverride ?: vj.mainClass ?: "net.minecraft.client.main.Main",
            instance,
        )
    }

    private data class ResolvedEntry(
        val resolved: ResolvedLibrary,
        val artifact: Artifact?,
        val nativesArtifact: Artifact?,
    )

    data class Prepared(
        val versionJson: VersionJson,
        val clientJar: Path,
        val libraryJars: List<Path>,
        val nativesDir: Path,
        val assetsDir: Path,
        val assetIndexName: String,
        val versionId: String,
        val javaPath: Path,
        val playDir: Path,
        val mainClass: String,
        val instance: Instance? = null,
    )

    private fun extractNatives(jar: Path, dest: Path) {
        ZipFile(jar.toFile()).use { zip ->
            zip.entries().asSequence().forEach { e ->
                val n = e.name
                if (!e.isDirectory && (n.endsWith(".dll") || n.endsWith(".so") || n.endsWith(".dylib") || n.endsWith(".jnilib"))) {
                    val out = dest.resolve(Path.of(n).name)
                    if (!out.exists()) {
                        zip.getInputStream(e).use { ins -> Files.copy(ins, out) }
                    }
                }
            }
        }
    }

    fun offlineUuid(name: String): String =
        UUID.nameUUIDFromBytes("OfflinePlayer:$name".toByteArray()).toString()

    sealed interface Auth {
        val username: String
        val uuid: String
        val accessToken: String
        val userType: String
    }

    class OfflineAuth(override val username: String) : Auth {
        override val uuid get() = offlineUuid(username)
        override val accessToken get() = "0"
        override val userType get() = "legacy"
    }

    class MsaAuth(val account: McAccount) : Auth {
        override val username get() = account.username
        override val uuid get() = account.uuid
        override val accessToken get() = account.accessToken
        override val userType get() = "msa"
    }

    private fun resolveArgElements(elements: List<JsonElement>, variables: Map<String, String>): List<String> {
        val out = mutableListOf<String>()
        for (el in elements) {
            when (el) {
                is JsonPrimitive -> out.add(substitute(el.content, variables))
                is JsonObject -> {
                    val rules = el["rules"] as? JsonArray
                    val allowed = rules == null || rules.mapNotNull { it as? JsonObject }
                        .map { RuleJson(it) }.let { ruleList ->
                            var a = false
                            for (r in ruleList) if (r.matches()) a = r.action == "allow"
                            a
                        }
                    if (allowed) {
                        when (val v = el["value"]) {
                            is JsonPrimitive -> out.add(substitute(v.content, variables))
                            is JsonArray -> out.addAll(v.mapNotNull { (it as? JsonPrimitive)?.content?.let { s -> substitute(s, variables) } })
                            else -> {}
                        }
                    }
                }
                else -> {}
            }
        }
        return out
    }

    private class RuleJson(private val obj: JsonObject) {
        val action: String = (obj["action"] as? JsonPrimitive)?.content ?: "allow"
        private val osObj = obj["os"] as? JsonObject
        private val featObj = obj["features"] as? JsonObject
        fun matches(): Boolean {
            osObj?.let { os ->
                (os["name"] as? JsonPrimitive)?.content?.let { if (it != osName) return false }
                (os["arch"] as? JsonPrimitive)?.content?.let { if (it != osArch) return false }
            }
            featObj?.let { f ->
                for ((k, v) in f) {
                    val p = v as? JsonPrimitive ?: return false
                    val required = featureValue(p) ?: return false
                    if ((actualFeatures[k] ?: false) != required) return false
                }
            }
            return true
        }
    }

    private fun substitute(s: String, vars: Map<String, String>): String {
        var r = s
        for ((k, v) in vars) r = r.replace("\${$k}", v)
        return r
    }

    fun buildCommand(p: Prepared, auth: Auth): List<String> {
        val settings = SettingsStore.snapshot()
        val classpath = (p.libraryJars + listOf(p.clientJar)).joinToString(if (osName == "windows") ";" else ":") { it.toAbsolutePath().toString() }
        val variables = mapOf(
            "auth_player_name" to auth.username,
            "version_name" to p.versionId,
            "game_directory" to p.playDir.toAbsolutePath().toString(),
            "assets_root" to p.assetsDir.toAbsolutePath().toString(),
            "assets_index_name" to p.assetIndexName,
            "auth_uuid" to auth.uuid,
            "auth_access_token" to auth.accessToken,
            "clientid" to "0",
            "auth_xuid" to "0",
            "user_type" to auth.userType,
            "version_type" to "release",
            "natives_directory" to p.nativesDir.toAbsolutePath().toString(),
            "launcher_name" to "mclauncher",
            "launcher_version" to "0.1.0",
            "classpath" to classpath,
            "classpath_separator" to if (osName == "windows") ";" else ":",
            "library_directory" to gameDir.resolve("libraries").toAbsolutePath().toString(),
            "auth_session" to "token:${auth.accessToken}:${auth.uuid}",
            "game_assets" to p.assetsDir.toAbsolutePath().toString(),
            "resolution_width" to settings.width.toString(),
            "resolution_height" to settings.height.toString(),
            "quickPlayPath" to "",
            "quickPlaySingleplayer" to "",
            "quickPlayMultiplayer" to "",
            "quickPlayRealms" to "",
        )

        val vj = p.versionJson
        val jvmArgs = mutableListOf<String>()
        val gameArgs = mutableListOf<String>()

        if (vj.arguments != null) {
            (vj.arguments["jvm"] as? JsonArray)?.let { jvmArgs += resolveArgElements(it, variables) }
            (vj.arguments["game"] as? JsonArray)?.let { gameArgs += resolveArgElements(it, variables) }
        }
        jvmArgs.removeAll { it.isBlank() }
        gameArgs.removeAll { it.isBlank() }
        jvmArgs += "-Xmx${settings.ramMb}M"
        jvmArgs += listOf(
            "-XX:+UseG1GC",
            "-XX:+ParallelRefProcEnabled",
            "-XX:MaxGCPauseMillis=50",
            "-XX:+UseStringDeduplication",
        )
        jvmArgs += settings.javaArgs.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (vj.minecraftArguments != null) {
            // legacy: single string with space-separated args; may contain ${...}
            gameArgs += substitute(vj.minecraftArguments, variables)
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }
        }

        return listOf(p.javaPath.toAbsolutePath().toString()) + jvmArgs + listOf("-cp", classpath, p.mainClass) + gameArgs
    }

    fun launch(p: Prepared, auth: Auth): Process {
        val st = SettingsStore.snapshot()
        val command = buildCommand(p, auth)
        val pb = if (st.wrapperHook.isNotBlank()) {
            ProcessBuilder(wrapperCommand(st.wrapperHook, command, p))
        } else {
            ProcessBuilder(command)
        }
        Files.createDirectories(p.playDir)
        pb.directory(p.playDir.toFile())
        pb.redirectErrorStream(true)
        st.envVars.split(Regex("[;\n]"))
            .map { it.trim() }
            .filter { it.contains('=') }
            .forEach { kv ->
                val i = kv.indexOf('=')
                pb.environment()[kv.substring(0, i).trim()] = kv.substring(i + 1).trim()
            }
        if (st.fullscreen) applyFullscreen(p.playDir)
        runHook(st.preLaunchHook, p.playDir, p)
        val proc = pb.start()
        if (st.postExitHook.isNotBlank()) {
            Thread {
                runCatching { proc.waitFor() }
                runHook(st.postExitHook, p.playDir, p)
            }.apply { isDaemon = true }.start()
        }
        return proc
    }

    /** Expand $INST_* variables in a hook/wrapper template. */
    private fun expandHookVars(template: String, p: Prepared): String {
        val inst = p.instance
        var r = template
        r = r.replace("\$INST_NAME", inst?.name ?: "quick-play")
        r = r.replace("\$INST_ID", inst?.id ?: "quick-play")
        r = r.replace("\$INST_DIR", inst?.let { Instances.gameDir(it).toAbsolutePath().toString() } ?: p.playDir.toAbsolutePath().toString())
        r = r.replace("\$INST_MC_DIR", p.playDir.toAbsolutePath().toString())
        r = r.replace("\$INST_JAVA", p.javaPath.toAbsolutePath().toString())
        r = r.replace("\$INST_JAVA_ARGS", buildCommand(p, Launcher.OfflineAuth("x")).drop(1).joinToString(" ") { quote(it) })
        return r
    }

    private fun quote(s: String): String =
        if (s.any { it.isWhitespace() || it == '"' }) "\"${s.replace("\"", "\\\"")}\"" else s

    /** Wrapper hook: the template is run as a shell command that receives the
     *  full Minecraft command line appended as arguments. */
    private fun wrapperCommand(template: String, command: List<String>, p: Prepared): List<String> {
        val expanded = expandHookVars(template, p)
        return listOf("cmd", "/c", expanded + " " + command.joinToString(" ") { quote(it) })
    }

    private fun applyFullscreen(dir: Path) {
        runCatching {
            val f = dir.resolve("options.txt")
            val lines = if (f.exists()) f.readText().lines().toMutableList() else mutableListOf()
            val idx = lines.indexOfFirst { it.startsWith("fullscreen:") }
            if (idx >= 0) lines[idx] = "fullscreen:true" else lines += "fullscreen:true"
            f.writeText(lines.joinToString("\n") + "\n")
        }
    }

    private fun runHook(cmd: String, dir: Path, p: Prepared? = null) {
        if (cmd.isBlank()) return
        runCatching {
            val expanded = if (p != null) expandHookVars(cmd, p) else cmd
            val hpb = ProcessBuilder("cmd", "/c", expanded)
            hpb.directory(dir.toFile())
            hpb.redirectErrorStream(true)
            hpb.start().waitFor()
        }
    }
}
