package com.example.ui.blur

import android.graphics.Bitmap

/** A small, unblurred copy of the window, kept so the blur strength can change without recapturing. */
class ZenBackdropSnapshot(val bitmap: Bitmap, val sourceWidth: Int, val sourceHeight: Int)

/**
 * Builds the frosted-glass backdrop for the side panel. Everything here is safe to call off the main thread.
 *
 * The window is captured once while the panel is closed, shrunk to 1/4 size (cheap to blur, and drawn back
 * up with bilinear filtering, which looks smooth because the content is already blurred), then blurred with
 * a sigma that matches the RenderEffect blur used on the live path.
 */
object ZenBackdropBlur {

    /** Two exact 2x halvings average every source pixel properly; a single 4x bilinear step would alias. */
    fun toSnapshot(full: Bitmap): ZenBackdropSnapshot {
        val sw = full.width
        val sh = full.height
        val softwareSource = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
            full.config == Bitmap.Config.HARDWARE
        ) {
            full.copy(Bitmap.Config.ARGB_8888, false) ?: full
        } else {
            full
        }
        var current = softwareSource
        repeat(2) {
            val w = (current.width / 2).coerceAtLeast(16)
            val h = (current.height / 2).coerceAtLeast(16)
            val next = Bitmap.createScaledBitmap(current, w, h, true)
            if (current !== softwareSource && current !== next) current.recycle()
            current = next
        }
        if (softwareSource !== full && current !== softwareSource) {
            softwareSource.recycle()
        }
        // createScaledBitmap may hand back the same instance if sizes already match; ensure we own a copy.
        val owned = if (current === full || current.config != Bitmap.Config.ARGB_8888) {
            current.copy(Bitmap.Config.ARGB_8888, false).also {
                if (current !== full && current !== it) current.recycle()
            }
        } else {
            current
        }
        return ZenBackdropSnapshot(owned, sw, sh)
    }

    /**
     * Checks a 12x12 grid across [bitmap] to confirm it contains at least one non-transparent pixel.
     * Prevents failed offscreen RenderNode/ImageReader captures (all-0x00000000) from replacing a valid backdrop.
     */
    fun hasVisibleContent(bitmap: Bitmap): Boolean {
        if (bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) return false
        val w = bitmap.width
        val h = bitmap.height
        val cols = minOf(12, w)
        val rows = minOf(12, h)
        for (ry in 0 until rows) {
            val y = ((ry + 0.5f) * h / rows).toInt().coerceIn(0, h - 1)
            for (rx in 0 until cols) {
                val x = ((rx + 0.5f) * w / cols).toInt().coerceIn(0, w - 1)
                if ((bitmap.getPixel(x, y) ushr 24) > 0) {
                    return true
                }
            }
        }
        return false
    }

    /** Builds a snapshot only if the captured bitmap has visible (non-transparent) pixels. */
    fun toValidSnapshotOrNull(full: Bitmap): ZenBackdropSnapshot? {
        if (full.isRecycled || full.width <= 0 || full.height <= 0) return null
        val snap = toSnapshot(full)
        return if (hasVisibleContent(snap.bitmap)) {
            snap
        } else {
            snap.bitmap.recycle()
            null
        }
    }

    /** @param sigmaScreenPx blur sigma in real screen pixels (same unit RenderEffect.createBlurEffect takes). */
    fun blur(snapshot: ZenBackdropSnapshot, sigmaScreenPx: Float): Bitmap {
        val src = snapshot.bitmap
        val w = src.width
        val h = src.height
        val scale = w.toFloat() / snapshot.sourceWidth.coerceAtLeast(1)
        val radius = ZenBoxBlur.radiusForSigma(sigmaScreenPx * scale)
            .coerceAtMost((minOf(w, h) / 2 - 1).coerceAtLeast(1))
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        ZenBoxBlur.blurArgb(pixels, w, h, radius)
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }
}
