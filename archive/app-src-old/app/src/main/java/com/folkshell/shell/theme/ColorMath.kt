package com.folkshell.shell.theme

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 极简的 Lab / LCh 色彩计算工具。
 *
 * 只做三件事：sRGB <-> CIE Lab(D65) <-> LCh，以及在超出 sRGB 色域时按明度不变、
 * 逐步降低彩度的方式回到色域内。M3 的 HCT 在这套 UI 里可以用 LCh 很好地近似，
 * 且完全自包含、无第三方依赖。
 */
internal object ColorMath {

    private const val WHITE_X = 0.95047
    private const val WHITE_Y = 1.0
    private const val WHITE_Z = 1.08883

    private const val EPS = 216.0 / 24389.0
    private const val KAPPA = 24389.0 / 27.0

    fun red(argb: Int): Int = (argb shr 16) and 0xFF
    fun green(argb: Int): Int = (argb shr 8) and 0xFF
    fun blue(argb: Int): Int = argb and 0xFF

    fun toArgb(r: Double, g: Double, b: Double): Int {
        val ri = (r * 255.0).toInt().coerceIn(0, 255)
        val gi = (g * 255.0).toInt().coerceIn(0, 255)
        val bi = (b * 255.0).toInt().coerceIn(0, 255)
        return (0xFF shl 24) or (ri shl 16) or (gi shl 8) or bi
    }

    private fun linearize(c: Double): Double =
        if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

    private fun delinearize(c: Double): Double =
        if (c <= 0.0031308) 12.92 * c else 1.055 * c.pow(1.0 / 2.4) - 0.055

    private fun f(t: Double): Double =
        if (t > EPS) Math.cbrt(t) else (KAPPA * t + 16.0) / 116.0

    private fun fInv(t: Double): Double {
        val t3 = t * t * t
        return if (t3 > EPS) t3 else (116.0 * t - 16.0) / KAPPA
    }

    /** 返回 L(0..100), a, b */
    fun labFromArgb(argb: Int): DoubleArray {
        val r = linearize(red(argb) / 255.0)
        val g = linearize(green(argb) / 255.0)
        val b = linearize(blue(argb) / 255.0)

        val x = 0.4124564 * r + 0.3575761 * g + 0.1804375 * b
        val y = 0.2126729 * r + 0.7151522 * g + 0.0721750 * b
        val z = 0.0193339 * r + 0.1191920 * g + 0.9503041 * b

        val fx = f(x / WHITE_X)
        val fy = f(y / WHITE_Y)
        val fz = f(z / WHITE_Z)

        return doubleArrayOf(116.0 * fy - 16.0, 500.0 * (fx - fy), 200.0 * (fy - fz))
    }

    /** 返回 L, C, H(角度) */
    fun lchFromArgb(argb: Int): DoubleArray {
        val lab = labFromArgb(argb)
        val c = sqrt(lab[1] * lab[1] + lab[2] * lab[2])
        var h = Math.toDegrees(atan2(lab[2], lab[1]))
        if (h < 0) h += 360.0
        return doubleArrayOf(lab[0], c, h)
    }

    /**
     * Lab -> ARGB，超出 sRGB 色域返回 null。
     */
    private fun argbOrNull(l: Double, a: Double, b: Double): Int? {
        val fy = (l + 16.0) / 116.0
        val fx = fy + a / 500.0
        val fz = fy - b / 200.0

        val x = WHITE_X * fInv(fx)
        val y = WHITE_Y * fInv(fy)
        val z = WHITE_Z * fInv(fz)

        var r = 3.2404542 * x - 1.5371385 * y - 0.4985314 * z
        var g = -0.9692660 * x + 1.8760108 * y + 0.0415560 * z
        var bb = 0.0556434 * x - 0.2040259 * y + 1.0572252 * z

        if (r < -0.0005 || r > 1.0005 || g < -0.0005 || g > 1.0005 || bb < -0.0005 || bb > 1.0005) {
            return null
        }
        r = r.coerceIn(0.0, 1.0)
        g = g.coerceIn(0.0, 1.0)
        bb = bb.coerceIn(0.0, 1.0)
        return toArgb(delinearize(r), delinearize(g), delinearize(bb))
    }

    /** LCh -> ARGB，必要时降低彩度以落在 sRGB 色域内 */
    fun argbFromLch(l: Double, chroma: Double, hue: Double): Int {
        val lc = l.coerceIn(0.0, 100.0)
        val hueRad = Math.toRadians(hue)
        val a = cos(hueRad) * chroma
        val b = sin(hueRad) * chroma

        argbOrNull(lc, a, b)?.let { return it }

        var lo = 0.0
        var hi = chroma
        var best = argbOrNull(lc, 0.0, 0.0) ?: 0xFF000000.toInt()
        repeat(24) {
            val mid = (lo + hi) / 2.0
            val candidate = argbOrNull(lc, cos(hueRad) * mid, sin(hueRad) * mid)
            if (candidate != null) {
                best = candidate
                lo = mid
            } else {
                hi = mid
            }
        }
        return best
    }

    fun tone(l: Double, chroma: Double, hue: Double): Int = argbFromLch(l, chroma, hue)

    /** 计算两个颜色的对比度，用于自动挑选 on-color */
    fun luminance(argb: Int): Double {
        fun ch(v: Int): Double {
            val c = v / 255.0
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * ch(red(argb)) + 0.7152 * ch(green(argb)) + 0.0722 * ch(blue(argb))
    }

    fun contrast(a: Int, b: Int): Double {
        val la = luminance(a)
        val lb = luminance(b)
        val hi = if (la > lb) la else lb
        val lo = if (la > lb) lb else la
        return (hi + 0.05) / (lo + 0.05)
    }

    fun withAlpha(argb: Int, alpha: Float): Int {
        val a = (alpha.coerceIn(0f, 1f) * 255f).toInt()
        return (a shl 24) or (argb and 0x00FFFFFF)
    }

    fun mirrorHue(h: Double): Double = if (h >= 180.0) h - 180.0 else h + 180.0

    fun hueDistance(a: Double, b: Double): Double {
        val d = abs(a - b) % 360.0
        return if (d > 180.0) 360.0 - d else d
    }
}
