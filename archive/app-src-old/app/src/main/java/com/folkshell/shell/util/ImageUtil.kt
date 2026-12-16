package com.folkshell.shell.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import kotlin.math.max

object ImageUtil {

    private const val BG_FILE = "background.img"

    fun backgroundFile(context: Context): File = File(context.filesDir, BG_FILE)

    /** 把用户选择的图片复制到私有目录，返回新的绝对路径 */
    fun importBackground(context: Context, uri: Uri): String? {
        return runCatching {
            val target = backgroundFile(context)
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            target.absolutePath
        }.getOrNull()
    }

    /**
     * 读取背景图，按模糊强度做「降采样 -> 方框模糊 -> 放大」的廉价模糊。
     * 不依赖 RenderScript / RenderEffect，全版本一致，且几乎不占 CPU。
     */
    fun loadBackground(path: String, blur: Float, maxSize: Int = 1600): Bitmap? {
        val decoded = decodeScaled(path, maxSize) ?: return null
        return applyBlur(decoded, blur)
    }

    /**
     * 一次解码同时产出两份：
     * - first  普通背景（按用户设定的模糊度）
     * - second 强模糊背景，供「卡片比背景更模糊」的材质采样，尺寸更小以省内存
     */
    fun loadBackgroundSet(path: String, blur: Float, maxSize: Int = 1600): Pair<Bitmap?, Bitmap?> {
        val decoded = decodeScaled(path, maxSize) ?: return null to null
        val normal = applyBlur(decoded, blur)
        val strong = applyBlur(decoded, max(blur, 0.94f), outMaxWidth = 720)
        return normal to strong
    }

    private fun decodeScaled(path: String, maxSize: Int): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > maxSize) sample *= 2

        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return runCatching { BitmapFactory.decodeFile(path, opts) }.getOrNull()
    }

    /**
     * 降采样 + 三次方框模糊（近似高斯）。
     *
     * v0.10 及以前把图缩到 48~168px 宽再拉回 1600px，等于把每个像素放大二十倍，
     * 双线性插值之后就是方块状的马赛克。现在改为：
     * 1. 在 480px 的工作图上模糊（放大倍率只有 3 倍左右，插值后是平滑过渡）；
     * 2. 连续做三次方框模糊，近似高斯核，避免单次方框留下的「十字拖影」；
     * 3. 再放大回目标尺寸，交给双线性插值。
     */
    private fun applyBlur(source: Bitmap, blur: Float, outMaxWidth: Int = 0): Bitmap {
        if (blur <= 0.01f) return source

        val ratio = source.height.toFloat() / source.width.toFloat()

        val workW = minOf(source.width, 480).coerceAtLeast(64)
        val workH = max(1, (workW * ratio).toInt())
        val work = if (workW != source.width || workH != source.height) {
            Bitmap.createScaledBitmap(source, workW, workH, true)
        } else {
            source
        }

        // 半径按工作图宽度等比换算，blur=1 时等效到 1080 宽约 40px 的模糊
        val radius = (blur * 18f * (workW / 480f)).toInt().coerceIn(1, 48)

        var acc = work
        repeat(3) {
            val next = boxBlur(acc, radius)
            if (acc !== work) acc.recycle()
            acc = next
        }

        val outW = if (outMaxWidth > 0) minOf(source.width, outMaxWidth) else source.width
        val outH = max(1, (outW * ratio).toInt())
        val out = if (outW == acc.width && outH == acc.height) {
            acc
        } else {
            Bitmap.createScaledBitmap(acc, outW, outH, true)
        }

        if (out !== acc) acc.recycle()
        if (work !== source) work.recycle()
        return out
    }

    private fun boxBlur(src: Bitmap, radius: Int): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        val tmp = IntArray(w * h)
        val out = IntArray(w * h)

        // 横向
        for (y in 0 until h) {
            var rSum = 0; var gSum = 0; var bSum = 0
            var count = 0
            for (x in -radius..radius) {
                val xx = x.coerceIn(0, w - 1)
                val c = pixels[y * w + xx]
                rSum += (c shr 16) and 0xFF; gSum += (c shr 8) and 0xFF; bSum += c and 0xFF
                count++
            }
            for (x in 0 until w) {
                tmp[y * w + x] = (0xFF shl 24) or ((rSum / count) shl 16) or ((gSum / count) shl 8) or (bSum / count)
                val addX = (x + radius + 1).coerceAtMost(w - 1)
                val subX = (x - radius).coerceAtLeast(0)
                val add = pixels[y * w + addX]
                val sub = pixels[y * w + subX]
                rSum += ((add shr 16) and 0xFF) - ((sub shr 16) and 0xFF)
                gSum += ((add shr 8) and 0xFF) - ((sub shr 8) and 0xFF)
                bSum += (add and 0xFF) - (sub and 0xFF)
            }
        }

        // 纵向
        for (x in 0 until w) {
            var rSum = 0; var gSum = 0; var bSum = 0
            var count = 0
            for (y in -radius..radius) {
                val yy = y.coerceIn(0, h - 1)
                val c = tmp[yy * w + x]
                rSum += (c shr 16) and 0xFF; gSum += (c shr 8) and 0xFF; bSum += c and 0xFF
                count++
            }
            for (y in 0 until h) {
                out[y * w + x] = (0xFF shl 24) or ((rSum / count) shl 16) or ((gSum / count) shl 8) or (bSum / count)
                val addY = (y + radius + 1).coerceAtMost(h - 1)
                val subY = (y - radius).coerceAtLeast(0)
                val add = tmp[addY * w + x]
                val sub = tmp[subY * w + x]
                rSum += ((add shr 16) and 0xFF) - ((sub shr 16) and 0xFF)
                gSum += ((add shr 8) and 0xFF) - ((sub shr 8) and 0xFF)
                bSum += (add and 0xFF) - (sub and 0xFF)
            }
        }

        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }
}
