package dev.hackkeys

import android.graphics.Rect
import android.os.SystemClock
import android.test.InstrumentationTestCase
import android.text.InputType
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.inputmethod.EditorInfo

/** Real IME, real InputConnection and injected touchscreen events; no mocked editor. */
class DeviceKeyboardTest : InstrumentationTestCase() {
    private var activity: DeviceTestActivity? = null
    private var originalPreferences: Map<String, *> = emptyMap<String, Any>()

    override fun setUp() {
        super.setUp()
        val prefs = instrumentation.targetContext.getSharedPreferences("hackkeys_v5", 0)
        originalPreferences = prefs.all
        assertTrue(prefs.edit().putBoolean("learn", false).putBoolean("sound", false)
            .putBoolean("vibrate", false).putString("ui_lang", "tr").putString("top_mode", "on")
            .putBoolean("auto_pair", true).putString("layout", "trq").commit())
        val automation = instrumentation.uiAutomation
        automation.serviceInfo = automation.serviceInfo.apply {
            flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
    }

    override fun tearDown() {
        instrumentation.runOnMainSync { activity?.finish() }
        val prefs = instrumentation.targetContext.getSharedPreferences("hackkeys_v5", 0)
        val editor = prefs.edit()
        for (key in listOf("learn", "sound", "vibrate", "ui_lang", "top_mode", "auto_pair", "layout")) {
            when (val value = originalPreferences[key]) {
                is Boolean -> editor.putBoolean(key, value)
                is String -> editor.putString(key, value)
                null -> editor.remove(key)
            }
        }
        editor.commit()
        super.tearDown()
    }

    private fun open(type: Int = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                      text: String = "", options: Int = EditorInfo.IME_ACTION_NONE) {
        // Reuse the visible editor for a second scenario. Finishing it first would drop
        // the app to the launcher and API 36 then defers the background restart, so the
        // IME never attaches within the harness timeout.
        val existing = activity
        if (existing != null && !existing.isFinishing) {
            instrumentation.runOnMainSync { existing.reset(type, text, options) }
            instrumentation.waitForIdleSync()
        } else {
            // Start through the shell instead of startActivitySync: MIUI/API 33+
            // can defer a background activity start indefinitely, which would
            // block the instrumentation thread before the IME ever attaches.
            DeviceTestActivity.current = null
            val component = "${instrumentation.targetContext.packageName}/dev.hackkeys.DeviceTestActivity"
            shell("am start -n $component")
            val deadline = SystemClock.uptimeMillis() + 15000
            var launched: DeviceTestActivity? = null
            while (launched == null && SystemClock.uptimeMillis() < deadline) {
                SystemClock.sleep(100)
                launched = DeviceTestActivity.current
            }
            activity = launched ?: throw AssertionError("DeviceTestActivity did not start")
            instrumentation.runOnMainSync { activity!!.reset(type, text, options) }
            instrumentation.waitForIdleSync()
        }
        val numeric = type and InputType.TYPE_MASK_CLASS in listOf(InputType.TYPE_CLASS_NUMBER,
            InputType.TYPE_CLASS_PHONE, InputType.TYPE_CLASS_DATETIME)
        val description = if (numeric) "1" else "boşluk"
        // MIUI ignores an implicit showSoftInput request from a freshly attached
        // window, exactly as it ignores a person who does not touch the field.
        // Tap the editor first, then wait for the keyboard to be published.
        var found = false
        for (attempt in 0 until 3) {
            if (attempt > 0) SystemClock.sleep(500)
            tapEditor()
            val deadline = SystemClock.uptimeMillis() + 3000
            while (SystemClock.uptimeMillis() < deadline) {
                if (imeKeyOrNull(description) != null) { found = true; break }
                SystemClock.sleep(100)
            }
            if (found) break
        }
        if (!found) findKey(description)
        // An accessibility window may be published before the IME inset animation
        // reaches its final screen coordinates. Never inject the first tap there.
        SystemClock.sleep(700)
        instrumentation.waitForIdleSync()
        findKey(description)
    }

    private fun tapEditor() {
        var center = android.graphics.Point()
        instrumentation.runOnMainSync { center = activity!!.editorCenter() }
        val time = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(time, SystemClock.uptimeMillis(), action,
                center.x.toFloat(), center.y.toFloat(), 0).apply {
                source = InputDevice.SOURCE_TOUCHSCREEN
            }
            try { instrumentation.uiAutomation.injectInputEvent(event, true) }
            finally { event.recycle() }
        }
        SystemClock.sleep(200)
    }

    private fun imeKeyOrNull(description: String): AccessibilityNodeInfo? {
        if (android.os.Build.VERSION.SDK_INT >= 33) runCatching { instrumentation.uiAutomation.clearCache() }
        for (window in instrumentation.uiAutomation.windows) {
            if (window.type != AccessibilityWindowInfo.TYPE_INPUT_METHOD) continue
            val root = window.root ?: continue
            if (root.packageName?.toString() != instrumentation.targetContext.packageName) continue
            find(root, description)?.let { return it }
        }
        return null
    }

    /** Injected touches must target the keyboard we are testing, not a fresh IME. */
    private fun settledBounds(description: String): Rect {
        val bounds = Rect().also { findKey(description).getBoundsInScreen(it) }
        val deadline = SystemClock.uptimeMillis() + 2000
        var stable = 0
        while (stable < 3 && SystemClock.uptimeMillis() < deadline) {
            SystemClock.sleep(50)
            val next = Rect()
            findKey(description).getBoundsInScreen(next)
            stable = if (next == bounds) stable + 1 else 0
            bounds.set(next)
        }
        assertEquals("Key bounds must settle before touch injection: $description", 3, stable)
        return bounds
    }

    private fun collectDescriptions(node: AccessibilityNodeInfo, out: MutableList<String>) {
        node.contentDescription?.toString()?.takeIf { it.isNotEmpty() }?.let { out.add(it) }
        for (index in 0 until node.childCount) {
            node.getChild(index)?.let { collectDescriptions(it, out) }
        }
    }

    private fun find(root: AccessibilityNodeInfo, description: String): AccessibilityNodeInfo? {
        if (root.contentDescription?.toString() == description) return root
        for (index in 0 until root.childCount) {
            val child = root.getChild(index) ?: continue
            find(child, description)?.let { return it }
        }
        return null
    }

    private fun findKey(description: String, timeoutMs: Long = 5000): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        do {
            if (android.os.Build.VERSION.SDK_INT >= 33) runCatching { instrumentation.uiAutomation.clearCache() }
            for (window in instrumentation.uiAutomation.windows) {
                if (window.type != AccessibilityWindowInfo.TYPE_INPUT_METHOD) continue
                val root = window.root ?: continue
                // A window from the IME being replaced can linger during the swap;
                // its keys would look identical but touches would go nowhere.
                if (root.packageName?.toString() != instrumentation.targetContext.packageName) continue
                find(root, description)?.let { return it }
            }
            SystemClock.sleep(80)
        } while (SystemClock.uptimeMillis() < deadline)
        val seen = instrumentation.uiAutomation.windows.joinToString("; ") { w ->
            val descriptors = ArrayList<String>()
            w.root?.let { collectDescriptions(it, descriptors) }
            "type=${w.type} pkg=${w.root?.packageName} title=${w.title} " +
                "nodes=${descriptors.size} [${descriptors.joinToString("|")}]"
        }
        // Keep the visual state next to the failure: a stale accessibility tree and a
        // wrong layer look identical in node dumps, but not in a screenshot.
        shell("screencap -p /sdcard/hackkeys-fail.png")
        fail("IME key not found: $description (windows: $seen)")
        throw AssertionError(description)
    }

    private fun tap(description: String) {
        val bounds = settledBounds(description)
        val time = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(time, SystemClock.uptimeMillis(), action,
                bounds.exactCenterX(), bounds.exactCenterY(), 0).apply { source = InputDevice.SOURCE_TOUCHSCREEN }
            assertTrue(instrumentation.uiAutomation.injectInputEvent(event, true))
            event.recycle()
        }
        SystemClock.sleep(100)
    }

    private fun hasKey(description: String): Boolean =
        runCatching { findKey(description, 400) }.isSuccess

    /**
     * The IME keeps the tool page in memory for the lifetime of the service, so a
     * previous test can leave any page showing. Paging six times lands on KEYS
     * from wherever we start instead of assuming SHELL.
     */
    private fun tapToolNext(times: Int) {
        repeat(times) {
            val label = TOOL_PAGE_LABELS.first { hasKey(it) }
            tap(label)
        }
    }

    private val TOOL_PAGE_LABELS = listOf("SHELL", "CODE", "EDIT", "NAV", "MOD", "CTRL", "KEYS")

    private fun text(): String {
        var result = ""
        instrumentation.runOnMainSync { result = activity!!.editor.text.toString() }
        return result
    }

    private fun shell(command: String): String {
        val descriptor = instrumentation.uiAutomation.executeShellCommand(command)
        return try {
            java.io.FileInputStream(descriptor.fileDescriptor).bufferedReader().use { it.readText() }
        } finally {
            descriptor.close()
        }
    }

    private fun overlappingTap(firstLiftedFirst: Boolean) {
        val a = settledBounds("a")
        val b = settledBounds("b")
        val down = SystemClock.uptimeMillis()
        fun send(action: Int, ids: List<Int>) {
            val properties = ids.map { id -> MotionEvent.PointerProperties().apply {
                this.id = id
                toolType = MotionEvent.TOOL_TYPE_FINGER
            } }.toTypedArray()
            val coordinates = ids.map { id -> MotionEvent.PointerCoords().apply {
                val bounds = if (id == 0) a else b
                x = bounds.exactCenterX(); y = bounds.exactCenterY()
                pressure = 1f; size = 1f
            } }.toTypedArray()
            val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action,
                ids.size, properties, coordinates, 0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0)
            try { assertTrue(instrumentation.uiAutomation.injectInputEvent(event, true)) }
            finally { event.recycle() }
        }
        send(MotionEvent.ACTION_DOWN, listOf(0))
        SystemClock.sleep(25)
        send(MotionEvent.ACTION_POINTER_DOWN or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), listOf(0, 1))
        SystemClock.sleep(25)
        val liftIndex = if (firstLiftedFirst) 0 else 1
        send(MotionEvent.ACTION_POINTER_UP or (liftIndex shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), listOf(0, 1))
        SystemClock.sleep(25)
        send(MotionEvent.ACTION_UP, listOf(if (firstLiftedFirst) 1 else 0))
        instrumentation.waitForIdleSync()
    }

    fun testOverlappingTouchesPreserveDownOrder() {
        for (firstLiftedFirst in listOf(true, false)) {
            open()
            overlappingTap(firstLiftedFirst)
            assertEquals("ab", text())
        }
    }

    fun test01RealTouchTypingAndBackspace() {
        open()
        for (key in listOf("m", "e", "r", "h", "a", "b", "a")) tap(key)
        assertEquals("merhaba", text())
        tap("geri silme")
        assertEquals("merhab", text())
    }

    fun testRejectedComposingWriteDoesNotAdvanceLocalWord() {
        open()
        tap("a")
        instrumentation.runOnMainSync { activity!!.rejectEditorWrites = true }
        tap("b")
        assertEquals("a", text())
        instrumentation.runOnMainSync { activity!!.rejectEditorWrites = false }
        tap("c")
        assertEquals("ac", text())
    }

    fun testRejectedWordCommitCanBeRetriedWithoutLosingWord() {
        open()
        tap("a"); tap("b")
        instrumentation.runOnMainSync { activity!!.rejectEditorWrites = true }
        tap("boşluk")
        assertEquals("ab", text())
        instrumentation.runOnMainSync { activity!!.rejectEditorWrites = false }
        tap("boşluk")
        assertEquals("ab ", text())
    }

    fun test02CompositionDoesNotErasePreviousSpace() {
        open(text = "hello ")
        tap("a")
        tap("geri silme")
        assertEquals("hello ", text())
    }

    fun test03PasswordStaysVerbatim() {
        open(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        for (key in listOf("g", "m", "boşluk")) tap(key)
        assertEquals("gm ", text())
    }

    fun test04NumericPinUsesNumericKeys() {
        open(InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD)
        for (key in listOf("1", "2", "3", "4")) tap(key)
        assertEquals("1234", text())
    }

    fun test05UnicodeBackspaceRemovesWholeCodePoint() {
        open(text = "A😀")
        tap("geri silme")
        assertEquals("A", text())
    }

    fun test06CursorMoveEndsComposition() {
        open()
        tap("a"); tap("b")
        instrumentation.runOnMainSync { activity!!.editor.setSelection(0) }
        SystemClock.sleep(200)
        tap("c")
        assertEquals("cab", text())
    }

    fun test07AccessibilityClickAndFocus() {
        open()
        val node = findKey("a")
        assertTrue(node.performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS))
        assertTrue(findKey("a").isAccessibilityFocused)
        assertTrue(findKey("a").performAction(AccessibilityNodeInfo.ACTION_CLICK))
        SystemClock.sleep(150)
        assertEquals("a", text())
    }

    fun testAccessibilityAlternativeCharacterAction() {
        open()
        val node = findKey("a")
        val alternative = node.actionList.firstOrNull { it.id >= 0x01000000 }
        assertNotNull("Alternative characters must be exposed as named actions", alternative)
        val expected = alternative!!.label.toString()
        assertTrue(node.performAction(alternative.id))
        SystemClock.sleep(150)
        assertEquals(expected, text())
    }

    fun test08NoPersonalizedLearningEditorStillTypes() {
        open(options = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)
        tap("a"); tap("b"); tap("boşluk")
        assertEquals("ab ", text())
    }

    fun test09AutoPairAndDeleteEmptyPair() {
        open()
        tap("katman ?123")
        tap("(")
        assertEquals("()", text())
        tap("geri silme")
        assertEquals("", text())
    }

    fun testAutoPairDoesNotReplaceComposingWord() {
        open()
        tap("a"); tap("b"); tap("c")
        tap("katman ?123"); tap("(")
        assertEquals("abc()", text())
    }

    fun testPhoneCanEnterServiceCodes() {
        open(InputType.TYPE_CLASS_PHONE)
        for (key in listOf("*", "1", "2", "3", "#")) tap(key)
        assertEquals("*123#", text())
    }

    fun testApostropheDoesNotSplitEnglishContraction() {
        open()
        for (key in listOf("d", "o", "n")) tap(key)
        tap("katman ?123")
        tap("'")
        tap("katman FN")
        tap("katman ABC")
        tap("t")
        tap("boşluk")
        assertEquals("don't ", text())
    }

    fun test10SymbolsAndFunctionLayers() {
        open()
        tap("katman ?123")
        tap("1")
        assertEquals("1", text())
        tap("katman FN")
        findKey("F1")
    }

    fun test11SelectionDelete() {
        open(text = "keep remove")
        instrumentation.runOnMainSync { activity!!.editor.setSelection(5, 11) }
        SystemClock.sleep(150)
        tap("geri silme")
        assertEquals("keep ", text())
    }

    fun test12JoinedEmojiDeletion() {
        for (emoji in listOf("👩‍💻", "👍🏽", "🇹🇷", "1️⃣")) {
            open(text = "keep $emoji")
            tap("geri silme")
            assertEquals("keep ", text())
        }
    }

    fun test13CtrlBackspaceAfterSpaceDeletesPreviousWord() {
        open(text = "keep remove ")
        tap("kontrol")
        tap("geri silme")
        assertEquals("keep ", text())
    }

    fun test14PinnedMacroPlaysFromKeyboard() {
        val context = instrumentation.targetContext
        val macros = dev.hackkeys.core.Macros(context)
        val prefs = dev.hackkeys.core.Prefs(context)
        val savedMacros = macros.items
        val savedPins = prefs.pinnedMacros()
        try {
            assertTrue(macros.save("zz", "hi"))
            prefs.togglePinnedMacro("zz")
            open()
            tapToolNext(6)
            tap("Makro zz")
            assertEquals("hi", text())
        } finally {
            macros.replaceAll(savedMacros)
            for (name in prefs.pinnedMacros()) if (name !in savedPins) prefs.togglePinnedMacro(name)
            for (name in savedPins) if (!prefs.isPinnedMacro(name)) prefs.togglePinnedMacro(name)
        }
    }

    fun test15RightControlReportsTheRightSide() {
        open()
        tap("katman ?123")
        tap("katman FN")
        tap("sağ kontrol")
        // F1 is a plain key event, so the editor records the real meta state without
        // any layer switch in between. Left and right Ctrl are indistinguishable in a
        // text field otherwise.
        tap("F1")
        var meta = 0
        var log = ""
        var typed = ""
        instrumentation.runOnMainSync {
            meta = activity!!.lastImeMetaState
            log = activity!!.imeKeyLog.toString()
            typed = activity!!.editor.text.toString()
        }
        assertTrue("right Ctrl bit missing: meta=$meta text=[$typed] events=[$log]",
            meta and android.view.KeyEvent.META_CTRL_RIGHT_ON != 0)
        assertEquals(0, meta and android.view.KeyEvent.META_CTRL_LEFT_ON)
    }
}
