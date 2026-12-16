package dev.hackkeys

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputConnectionWrapper
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

/** Synthetic editor host. Never packaged in release builds. */
class DeviceTestActivity : Activity() {
    companion object {
        /**
         * The instrumentation test runs in the same process. Exposing the visible
         * instance lets it reach the editor without a background activity start,
         * which MIUI/API 33+ may defer indefinitely. Held weakly so the debug host
         * cannot outlive a destroyed activity.
         */
        private var currentRef: java.lang.ref.WeakReference<DeviceTestActivity>? = null

        var current: DeviceTestActivity?
            get() = currentRef?.get()
            set(value) { currentRef = value?.let { java.lang.ref.WeakReference(it) } }
    }

    lateinit var editor: EditText
    var rejectEditorWrites = false

    /** metaState of the last real key event the IME sent through the input connection. */
    @Volatile
    var lastImeMetaState = 0

    /** Compact trail of what the IME actually delivered, for failure messages. */
    val imeKeyLog = StringBuilder()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        current = this
        val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        column.addView(TextView(this).apply { text = "HackKeys · cihaz regresyon testi · yapay veri" })
        editor = object : EditText(this) {
            override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection? {
                val connection = super.onCreateInputConnection(outAttrs) ?: return null
                return object : InputConnectionWrapper(connection, false) {
                    override fun setComposingText(text: CharSequence?, newCursorPosition: Int): Boolean =
                        !rejectEditorWrites && super.setComposingText(text, newCursorPosition)

                    override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean =
                        !rejectEditorWrites && super.commitText(text, newCursorPosition)
                }
            }

            // Records which side's Ctrl/Alt the IME really reported, which no
            // visible side effect can prove for a text field.
            override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
                lastImeMetaState = event.metaState
                imeKeyLog.append(event.action).append('/').append(event.keyCode)
                    .append('/').append(event.metaState).append(' ')
                return super.dispatchKeyEvent(event)
            }
        }.apply {
            inputType = intent.getIntExtra("inputType", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE)
            imeOptions = intent.getIntExtra("imeOptions", EditorInfo.IME_ACTION_NONE)
            hint = "Yalnızca yapay test metni"
            minLines = 3
            setText(intent.getStringExtra("text").orEmpty())
            setSelection(text.length)
        }
        column.addView(editor)
        setContentView(column)
        focusEditor()
    }

    /**
     * Re-arms the visible editor for a second scenario without restarting the task.
     * Finishing and relaunching would drop the app to the launcher, and on API 36 the
     * system then defers the background start long enough for the IME never to attach.
     */
    fun reset(inputType: Int, text: String, imeOptions: Int) {
        editor.inputType = inputType
        editor.imeOptions = imeOptions
        editor.setText(text)
        editor.setSelection(text.length)
        lastImeMetaState = 0
        imeKeyLog.setLength(0)
        focusEditor()
    }

    /** Screen centre of the editor, so a test can tap it like a person would. */
    fun editorCenter(): android.graphics.Point {
        val location = IntArray(2)
        editor.getLocationOnScreen(location)
        return android.graphics.Point(
            location[0] + editor.width / 2,
            location[1] + editor.height / 2,
        )
    }

    private fun focusEditor() {
        editor.requestFocus()
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.restartInput(editor)
        repeat(3) { attempt ->
            editor.postDelayed({ if (!isFinishing) imm.showSoftInput(editor, InputMethodManager.SHOW_IMPLICIT) },
                200L + attempt * 400L)
        }
    }

    override fun onDestroy() {
        if (current === this) current = null
        super.onDestroy()
    }
}
