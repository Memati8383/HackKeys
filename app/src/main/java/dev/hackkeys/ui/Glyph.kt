package dev.hackkeys.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.view.View
import dev.hackkeys.R

/**
 * The setup app's single icon family. Every glyph is a hand-drawn vector on the
 * same 24-unit grid with uniform 2dp round strokes, so icons stay crisp and
 * optically consistent from 13dp chips to 24dp headers.
 *
 * The drawables are imported from the SVG sources in `docs/icons/`; tinting is
 * done at runtime so one asset serves every palette and state.
 */
class GlyphView(context: Context, kind: Int, tint: Int) : View(context) {

    companion object {
        const val KEYBOARD = 1
        const val LOOK = 2
        const val SLIDERS = 3
        const val CLIPBOARD = 4
        const val CODE = 5
        const val ARCHIVE = 6
        const val SHIELD = 7
        const val TRASH = 8
        const val INFO = 9
        const val CHECK = 10
        const val PLUS = 11
        const val MINUS = 12
        const val MIC = 13
        const val CHEVRON = 14
        const val CLOSE = 15
        const val ARROW = 16
        const val DOWNLOAD = 17
        const val UPLOAD = 18
        const val LOCK = 19
        const val GLOBE = 20
        const val TERMINAL = 21
        const val FILE = 22
        const val SPARK = 23
        const val LOGO = 24

        private fun drawableFor(kind: Int): Int = when (kind) {
            KEYBOARD -> R.drawable.ic_hk_keyboard
            LOOK -> R.drawable.ic_hk_look
            SLIDERS -> R.drawable.ic_hk_sliders
            CLIPBOARD -> R.drawable.ic_hk_clipboard
            CODE -> R.drawable.ic_hk_code
            ARCHIVE -> R.drawable.ic_hk_archive
            SHIELD -> R.drawable.ic_hk_shield
            TRASH -> R.drawable.ic_hk_trash
            INFO -> R.drawable.ic_hk_info
            CHECK -> R.drawable.ic_hk_check
            PLUS -> R.drawable.ic_hk_plus
            MINUS -> R.drawable.ic_hk_minus
            MIC -> R.drawable.ic_hk_mic
            CHEVRON -> R.drawable.ic_hk_chevron
            CLOSE -> R.drawable.ic_hk_close
            ARROW -> R.drawable.ic_hk_arrow
            DOWNLOAD -> R.drawable.ic_hk_download
            UPLOAD -> R.drawable.ic_hk_upload
            LOCK -> R.drawable.ic_hk_lock
            GLOBE -> R.drawable.ic_hk_globe
            TERMINAL -> R.drawable.ic_hk_terminal
            FILE -> R.drawable.ic_hk_file
            LOGO -> R.drawable.ic_hk_logo
            else -> R.drawable.ic_hk_spark
        }
    }

    private val glyph: Drawable? = context.getDrawable(drawableFor(kind))?.also {
        it.setTint(tint)
    }

    /** Recolors the icon in place, used by the dock when a stop is selected. */
    fun tint(color: Int) {
        glyph?.setTint(color)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val d = glyph ?: return
        d.setBounds(0, 0, width, height)
        d.draw(canvas)
    }
}
