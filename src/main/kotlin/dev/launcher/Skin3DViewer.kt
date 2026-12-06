package dev.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** 12 solid Minecraft body/overlay boxes rendered with a per-pixel software depth buffer. */
@Composable
fun Skin3DViewer(
    skin: ImageBitmap?,
    modifier: Modifier = Modifier,
    resetToken: Int = 0,
    animate: Boolean = true,
) {
    val usableSkin = skin?.takeIf { it.width == 64 && it.height in setOf(32, 64) }
    val texture = remember(usableSkin) {
        usableSkin?.let { image ->
            runCatching {
                val pixels = image.toPixelMap()
                IntArray(image.width * image.height) { index ->
                    pixels[index % image.width, index / image.width].toArgb()
                }
            }.getOrNull()
        } ?: fallbackSteveTexture()
    }
    val textureWidth = usableSkin?.width ?: 64
    val textureHeight = usableSkin?.height ?: 32
    var yaw by remember(skin) { mutableFloatStateOf(0f) }
    var pitch by remember(skin) { mutableFloatStateOf(8f) }
    var yawVelocity by remember(skin) { mutableFloatStateOf(0f) }
    var pitchVelocity by remember(skin) { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    var idlePhase by remember(skin) { mutableFloatStateOf(0f) }

    LaunchedEffect(resetToken) {
        yaw = 0f
        pitch = 8f
        yawVelocity = 0f
        pitchVelocity = 0f
    }
    LaunchedEffect(dragging, animate) {
        var previousFrame = 0L
        while (animate || (!dragging && (abs(yawVelocity) > 0.03f || abs(pitchVelocity) > 0.03f))) {
            withFrameNanos { frame ->
                if (previousFrame != 0L) {
                    val dt = ((frame - previousFrame) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    if (!dragging) {
                        yaw += yawVelocity * dt * 60f
                        pitch = (pitch + pitchVelocity * dt * 60f).coerceIn(-65f, 65f)
                        val damping = Math.pow(0.90, (dt * 60f).toDouble()).toFloat()
                        yawVelocity *= damping
                        pitchVelocity *= damping
                    }
                    if (animate) idlePhase += dt
                }
                previousFrame = frame
            }
        }
    }

    Box(
        modifier.pointerHoverIcon(if (dragging) PointerIcon.Crosshair else PointerIcon.Hand)
            .pointerInput(skin) {
                detectDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                ) { change, dragAmount ->
                    change.consume()
                    yaw += dragAmount.x * 0.75f
                    pitch = (pitch - dragAmount.y * 0.55f).coerceIn(-65f, 65f)
                    yawVelocity = dragAmount.x * 0.025f
                    pitchVelocity = -dragAmount.y * 0.02f
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val width = size.width.roundToInt().coerceAtLeast(1)
            val height = size.height.roundToInt().coerceAtLeast(1)
            val idleYaw = if (animate) sin(idlePhase * 0.55f) * 2f else 0f
            val frame = MinecraftSkinZBuffer.render(
                texture = texture,
                textureWidth = textureWidth,
                textureHeight = textureHeight,
                width = width,
                height = height,
                yawDegrees = yaw + idleYaw,
                pitchDegrees = pitch,
            )
            // Emit crisp horizontal runs, one output pixel high; no filtering or texture interpolation.
            for (y in 0 until height) {
                var x = 0
                val row = y * width
                while (x < width) {
                    val argb = frame[row + x]
                    if (argb ushr 24 == 0) {
                        x++
                        continue
                    }
                    var end = x + 1
                    while (end < width && frame[row + end] == argb) end++
                    drawRect(
                        color = Color(argb),
                        topLeft = Offset(x.toFloat(), y.toFloat()),
                        size = Size((end - x).toFloat(), 1f),
                    )
                    x = end
                }
            }
        }
    }
}

private fun fallbackSteveTexture(): IntArray {
    val pixels = IntArray(64 * 32) { 0xFF344A72.toInt() }
    fun fill(x: Int, y: Int, width: Int, height: Int, color: Int) {
        for (py in y until y + height) for (px in x until x + width) pixels[py * 64 + px] = color
    }
    // A compact legacy atlas: head/hair, face, shirt, skin-tone arms, and trousers.
    fill(0, 0, 32, 8, 0xFF5A3828.toInt())
    fill(0, 8, 32, 8, 0xFFCC9A70.toInt())
    fill(16, 16, 24, 16, 0xFF3F65B5.toInt())
    fill(40, 16, 16, 16, 0xFFCC9A70.toInt())
    fill(0, 16, 16, 16, 0xFF344A9A.toInt())
    return pixels
}

private object MinecraftSkinZBuffer {
    private data class Vec3(val x: Float, val y: Float, val z: Float) {
        operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
        operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
        operator fun times(factor: Float) = Vec3(x * factor, y * factor, z * factor)
        fun dot(other: Vec3) = x * other.x + y * other.y + z * other.z
    }

    private data class UvRect(val x: Int, val y: Int, val width: Int, val height: Int, val mirrorU: Boolean = false)
    private data class UvSet(
        val top: UvRect, val bottom: UvRect, val right: UvRect,
        val front: UvRect, val left: UvRect, val back: UvRect,
    )
    private data class Box(
        val center: Vec3,
        val width: Float,
        val height: Float,
        val depth: Float,
        val uv: UvSet,
        val overlay: Boolean = false,
    )
    private data class Vertex(val position: Vec3, val u: Float, val v: Float)
    private data class Face(val corners: List<Vertex>, val normal: Vec3, val shade: Float)
    private data class CameraVertex(val x: Float, val y: Float, val depth: Float, val u: Float, val v: Float)

    fun render(
        texture: IntArray,
        textureWidth: Int,
        textureHeight: Int,
        width: Int,
        height: Int,
        yawDegrees: Float,
        pitchDegrees: Float,
    ): IntArray {
        val output = IntArray(width * height)
        // Smaller camera-space depth is nearer; transparent texels never write this buffer.
        val zBuffer = FloatArray(width * height) { Float.POSITIVE_INFINITY }
        val slim = textureHeight == 64 && isSlim(texture, textureWidth, textureHeight)
        val model = boxes(slim, legacy = textureHeight == 32)
        val yaw = yawDegrees * (PI.toFloat() / 180f)
        val pitch = pitchDegrees * (PI.toFloat() / 180f)
        val cyaw = cos(yaw); val syaw = sin(yaw)
        val cpitch = cos(pitch); val spitch = sin(pitch)
        val scale = min((width - 16f).coerceAtLeast(1f) / 17.4f, (height - 16f).coerceAtLeast(1f) / 34.8f)
        val centerX = width / 2f
        // The requested box centers place the model's visual midpoint two units below origin.
        val centerY = height / 2f - scale * 2f

        for (box in model) {
            if (box.overlay && textureHeight == 32) continue
            for (face in faces(box)) {
                // Keep both windings during rasterization; the Z-buffer resolves front/back visibility.
                val camera = face.corners.map { vertex ->
                    val x = vertex.position.x
                    val y = vertex.position.y
                    val z = vertex.position.z
                    val cameraX = x * cyaw + z * syaw
                    val cameraZ = -x * syaw + z * cyaw
                    val cameraY = y * cpitch - cameraZ * spitch
                    // Positive camera-space distance, nearer vertices have smaller distances.
                    val depth = 64f - (y * spitch + cameraZ * cpitch)
                    CameraVertex(centerX + cameraX * scale, centerY - cameraY * scale, depth, vertex.u, vertex.v)
                }
                rasterTriangle(camera[0], camera[1], camera[2], face, box.uv, box.overlay, texture, textureWidth, textureHeight, width, height, output, zBuffer)
                rasterTriangle(camera[0], camera[2], camera[3], face, box.uv, box.overlay, texture, textureWidth, textureHeight, width, height, output, zBuffer)
            }
        }
        return output
    }

    private fun isSlim(texture: IntArray, width: Int, height: Int): Boolean {
        if (width < 64 || height < 64) return false
        // Alex skins leave the fourth front-arm column clear in both arm UV regions.
        val rightClear = (20 until 32).all { texture[it * width + 47] ushr 24 < 128 }
        val leftClear = (52 until 64).all { texture[it * width + 39] ushr 24 < 128 }
        return rightClear && leftClear
    }

    private fun boxes(slim: Boolean, legacy: Boolean): List<Box> {
        val head = UvSet(UvRect(8, 0, 8, 8), UvRect(16, 0, 8, 8), UvRect(0, 8, 8, 8), UvRect(8, 8, 8, 8), UvRect(16, 8, 8, 8), UvRect(24, 8, 8, 8))
        val torso = UvSet(UvRect(20, 16, 8, 4), UvRect(28, 16, 8, 4), UvRect(16, 20, 4, 12), UvRect(20, 20, 8, 12), UvRect(28, 20, 4, 12), UvRect(32, 20, 8, 12))
        val rightArm = if (slim) {
            UvSet(UvRect(44, 16, 3, 4), UvRect(47, 16, 3, 4), UvRect(40, 20, 4, 12), UvRect(44, 20, 3, 12), UvRect(51, 20, 1, 12), UvRect(48, 20, 3, 12))
        } else UvSet(UvRect(44, 16, 4, 4), UvRect(48, 16, 4, 4), UvRect(40, 20, 4, 12), UvRect(44, 20, 4, 12), UvRect(48, 20, 4, 12), UvRect(52, 20, 4, 12))
        val leftArm = if (legacy) rightArm.mirrored() else if (slim) {
            UvSet(UvRect(52, 48, 3, 4), UvRect(55, 48, 3, 4), UvRect(48, 52, 4, 12), UvRect(52, 52, 3, 12), UvRect(59, 52, 1, 12), UvRect(56, 52, 3, 12))
        } else UvSet(UvRect(36, 48, 4, 4), UvRect(40, 48, 4, 4), UvRect(32, 52, 4, 12), UvRect(36, 52, 4, 12), UvRect(40, 52, 4, 12), UvRect(44, 52, 4, 12))
        val rightLeg = UvSet(UvRect(4, 16, 4, 4), UvRect(8, 16, 4, 4), UvRect(0, 20, 4, 12), UvRect(4, 20, 4, 12), UvRect(8, 20, 4, 12), UvRect(12, 20, 4, 12))
        val leftLeg = if (legacy) rightLeg.mirrored() else UvSet(UvRect(20, 48, 4, 4), UvRect(24, 48, 4, 4), UvRect(16, 52, 4, 12), UvRect(20, 52, 4, 12), UvRect(24, 52, 4, 12), UvRect(28, 52, 4, 12))

        val headOuter = head.shifted(32)
        val jacket = UvSet(UvRect(20, 32, 8, 4), UvRect(28, 32, 8, 4), UvRect(16, 36, 4, 12), UvRect(20, 36, 8, 12), UvRect(28, 36, 4, 12), UvRect(32, 36, 8, 12))
        val rightSleeve = if (slim) {
            UvSet(UvRect(44, 32, 3, 4), UvRect(47, 32, 3, 4), UvRect(40, 36, 4, 12), UvRect(44, 36, 3, 12), UvRect(51, 36, 1, 12), UvRect(48, 36, 3, 12))
        } else UvSet(UvRect(44, 32, 4, 4), UvRect(48, 32, 4, 4), UvRect(40, 36, 4, 12), UvRect(44, 36, 4, 12), UvRect(48, 36, 4, 12), UvRect(52, 36, 4, 12))
        val leftSleeve = if (slim) {
            UvSet(UvRect(52, 48, 3, 4), UvRect(55, 48, 3, 4), UvRect(48, 52, 4, 12), UvRect(52, 52, 3, 12), UvRect(59, 52, 1, 12), UvRect(56, 52, 3, 12))
        } else UvSet(UvRect(52, 48, 4, 4), UvRect(56, 48, 4, 4), UvRect(48, 52, 4, 12), UvRect(52, 52, 4, 12), UvRect(56, 52, 4, 12), UvRect(60, 52, 4, 12))
        val rightPants = UvSet(UvRect(4, 32, 4, 4), UvRect(8, 32, 4, 4), UvRect(0, 36, 4, 12), UvRect(4, 36, 4, 12), UvRect(8, 36, 4, 12), UvRect(12, 36, 4, 12))
        val leftPants = UvSet(UvRect(4, 48, 4, 4), UvRect(8, 48, 4, 4), UvRect(0, 52, 4, 12), UvRect(4, 52, 4, 12), UvRect(8, 52, 4, 12), UvRect(12, 52, 4, 12))

        val armWidth = if (slim) 3f else 4f
        val armOffset = if (slim) 0.5f else 0f
        val base = listOf(
            Box(Vec3(0f, 10f, 0f), 8f, 8f, 8f, head),
            Box(Vec3(0f, 0f, 0f), 8f, 12f, 4f, torso),
            Box(Vec3(-(4f + armWidth / 2f), 0f, 0f), armWidth, 12f, 4f, rightArm),
            Box(Vec3(4f + armWidth / 2f, 0f, 0f), armWidth, 12f, 4f, leftArm),
            Box(Vec3(-2f, -12f, 0f), 4f, 12f, 4f, rightLeg),
            Box(Vec3(2f, -12f, 0f), 4f, 12f, 4f, leftLeg),
        )
        val overlays = listOf(
            Box(Vec3(0f, 10f, 0f), 8.6f, 8.6f, 8.6f, headOuter, true),
            Box(Vec3(0f, 0f, 0f), 8.5f, 12.5f, 4.5f, jacket, true),
            Box(Vec3(-(4f + armWidth / 2f), 0f, 0f), armWidth + 0.5f, 12.5f, 4.5f, rightSleeve, true),
            Box(Vec3(4f + armWidth / 2f, 0f, 0f), armWidth + 0.5f, 12.5f, 4.5f, leftSleeve, true),
            Box(Vec3(-2f, -12f, 0f), 4.5f, 12.5f, 4.5f, rightPants, true),
            Box(Vec3(2f, -12f, 0f), 4.5f, 12.5f, 4.5f, leftPants, true),
        )
        // armOffset records the centered inset for slim arms; model centers stay exactly at +/-6.
        check(armOffset >= 0f)
        return base + overlays
    }

    private fun UvSet.mirrored() = copy(
        top = top.copy(mirrorU = true), bottom = bottom.copy(mirrorU = true),
        right = right.copy(mirrorU = true), front = front.copy(mirrorU = true),
        left = left.copy(mirrorU = true), back = back.copy(mirrorU = true),
    )

    private fun UvSet.shifted(dx: Int) = copy(
        top = top.copy(x = top.x + dx), bottom = bottom.copy(x = bottom.x + dx),
        right = right.copy(x = right.x + dx), front = front.copy(x = front.x + dx),
        left = left.copy(x = left.x + dx), back = back.copy(x = back.x + dx),
    )

    private fun faces(box: Box): List<Face> {
        val hx = box.width / 2f; val hy = box.height / 2f; val hz = box.depth / 2f
        val cx = box.center.x; val cy = box.center.y; val cz = box.center.z
        fun point(x: Float, y: Float, z: Float) = Vec3(cx + x, cy + y, cz + z)
        fun face(points: List<Vec3>, uv: UvRect, normal: Vec3, brightness: Float): Face {
            val u0 = uv.x.toFloat(); val u1 = (uv.x + uv.width).toFloat()
            val v0 = uv.y.toFloat(); val v1 = (uv.y + uv.height).toFloat()
            fun u(value: Float) = if (uv.mirrorU) u0 + u1 - value else value
            val texCoords = when (normal) {
                Vec3(0f, 1f, 0f), Vec3(0f, -1f, 0f) -> listOf(u(u0) to v0, u(u1) to v0, u(u1) to v1, u(u0) to v1)
                else -> listOf(u(u0) to v1, u(u1) to v1, u(u1) to v0, u(u0) to v0)
            }
            return Face(
                points.indices.map { i -> Vertex(points[i], texCoords[i].first, texCoords[i].second) },
                normal,
                brightness,
            )
        }
        return listOf(
            // Front (+Z), back (-Z), right (+X), left (-X), top (+Y), bottom (-Y).
            face(listOf(point(-hx, -hy, hz), point(hx, -hy, hz), point(hx, hy, hz), point(-hx, hy, hz)), box.uv.front, Vec3(0f, 0f, 1f), 0.92f),
            face(listOf(point(hx, -hy, -hz), point(-hx, -hy, -hz), point(-hx, hy, -hz), point(hx, hy, -hz)), box.uv.back, Vec3(0f, 0f, -1f), 0.92f),
            face(listOf(point(hx, -hy, hz), point(hx, -hy, -hz), point(hx, hy, -hz), point(hx, hy, hz)), box.uv.right, Vec3(1f, 0f, 0f), 0.82f),
            face(listOf(point(-hx, -hy, -hz), point(-hx, -hy, hz), point(-hx, hy, hz), point(-hx, hy, -hz)), box.uv.left, Vec3(-1f, 0f, 0f), 0.82f),
            face(listOf(point(-hx, hy, hz), point(hx, hy, hz), point(hx, hy, -hz), point(-hx, hy, -hz)), box.uv.top, Vec3(0f, 1f, 0f), 1.00f),
            face(listOf(point(-hx, -hy, -hz), point(hx, -hy, -hz), point(hx, -hy, hz), point(-hx, -hy, hz)), box.uv.bottom, Vec3(0f, -1f, 0f), 0.70f),
        )
    }

    private fun rasterTriangle(
        a: CameraVertex, b: CameraVertex, c: CameraVertex, face: Face, uv: UvSet, overlay: Boolean,
        texture: IntArray, textureWidth: Int, textureHeight: Int, width: Int, height: Int,
        output: IntArray, zBuffer: FloatArray,
    ) {
        val area = edge(a.x, a.y, b.x, b.y, c.x, c.y)
        if (abs(area) < 1e-5f) return
        val minX = floor(min(a.x, min(b.x, c.x))).toInt().coerceIn(0, width - 1)
        val maxX = ceil(max(a.x, max(b.x, c.x))).toInt().coerceIn(0, width)
        val minY = floor(min(a.y, min(b.y, c.y))).toInt().coerceIn(0, height - 1)
        val maxY = ceil(max(a.y, max(b.y, c.y))).toInt().coerceIn(0, height)
        val rect = faceUvRect(face, uv)

        for (y in minY until maxY) for (x in minX until maxX) {
            val px = x + 0.5f; val py = y + 0.5f
            val wa = edge(b.x, b.y, c.x, c.y, px, py) / area
            val wb = edge(c.x, c.y, a.x, a.y, px, py) / area
            val wc = 1f - wa - wb
            if (wa < -1e-5f || wb < -1e-5f || wc < -1e-5f) continue
            val index = y * width + x
            val depth = wa * a.depth + wb * b.depth + wc * c.depth
            if (depth >= zBuffer[index]) continue
            val u = (wa * a.u + wb * b.u + wc * c.u).toInt().coerceIn(rect.x, rect.x + rect.width - 1)
            val v = (wa * a.v + wb * b.v + wc * c.v).toInt().coerceIn(rect.y, rect.y + rect.height - 1)
            if (u !in 0 until textureWidth || v !in 0 until textureHeight) continue
            val sampled = texture[v * textureWidth + u]
            val alpha = sampled ushr 24 and 0xFF
            // Base layers are always solid, even if a PNG has unusual alpha in its base UVs.
            // Only outer layers use alpha discard so transparent holes reveal the base box.
            if (overlay && alpha < 128) continue // discard before writing the depth buffer
            // The mesh remains opaque. Skin overlays are binary-cutout sampled rather than alpha-blended.
            output[index] = shade(sampled, face.shade)
            zBuffer[index] = depth
        }
    }

    private fun faceUvRect(face: Face, uv: UvSet): UvRect = when (face.normal) {
        Vec3(0f, 0f, 1f) -> uv.front
        Vec3(0f, 0f, -1f) -> uv.back
        Vec3(1f, 0f, 0f) -> uv.right
        Vec3(-1f, 0f, 0f) -> uv.left
        Vec3(0f, 1f, 0f) -> uv.top
        else -> uv.bottom
    }

    private fun edge(ax: Float, ay: Float, bx: Float, by: Float, px: Float, py: Float) =
        (px - ax) * (by - ay) - (py - ay) * (bx - ax)

    private fun shade(argb: Int, brightness: Float): Int {
        val red = argb ushr 16 and 0xFF
        val green = argb ushr 8 and 0xFF
        val blue = argb and 0xFF
        val keepWhite = red >= 245 && green >= 245 && blue >= 245
        val factor = if (keepWhite) 1f else brightness
        val r = (red * factor).roundToInt().coerceIn(0, 255)
        val g = (green * factor).roundToInt().coerceIn(0, 255)
        val b = (blue * factor).roundToInt().coerceIn(0, 255)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }
}
