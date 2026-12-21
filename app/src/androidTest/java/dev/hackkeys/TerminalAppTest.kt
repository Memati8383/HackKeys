package dev.hackkeys

import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.Rect
import android.os.SystemClock
import android.test.InstrumentationTestCase
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import java.io.FileInputStream

/**
 * End-to-end check in a real terminal application (Termux), not our own editor:
 * the IME sends raw key events there, so the shell itself proves what arrived.
 * The probe uses `log -t <tag> <word>` because logcat is readable from the test
 * without storage or root permissions. Ctrl+C is proven by cancelling `sleep`
 * before the next command is typed: if the interrupt is lost, the shell never
 * runs the following command.
 */
class TerminalAppTest : InstrumentationTestCase() {
    private val terminalPackage = "com.termux"
    private val markerDir = "/sdcard/Android/data/com.termux/files"
    private var originalPreferences: Map<String, *> = emptyMap<String, Any>()

    override fun setUp() {
        super.setUp()
        val prefs = instrumentation.targetContext.getSharedPreferences("hackkeys_v5", 0)
        originalPreferences = prefs.all
        assertTrue(prefs.edit()
            .putBoolean("learn", false).putBoolean("sound", false).putBoolean("vibrate", false)
            .putBoolean("raw_terminal", true).putBoolean("suggest", false)
            .putString("ui_lang", "tr").putString("top_mode", "on")
            .putString("layout", "trq").putString("full_layout", "on")
            .commit())
        val automation = instrumentation.uiAutomation
        automation.serviceInfo = automation.serviceInfo.apply {
            flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
        val installed = runCatching {
            instrumentation.targetContext.packageManager.getPackageInfo(terminalPackage, 0)
        }.isSuccess
        assertTrue("$terminalPackage must be installed for the real-terminal test", installed)
    }

    override fun tearDown() {
        val prefs = instrumentation.targetContext.getSharedPreferences("hackkeys_v5", 0)
        val editor = prefs.edit()
        for (key in listOf("learn", "sound", "vibrate", "raw_terminal", "suggest",
            "ui_lang", "top_mode", "layout", "full_layout")) {
            when (val value = originalPreferences[key]) {
                is Boolean -> editor.putBoolean(key, value)
                is String -> editor.putString(key, value)
                null -> editor.remove(key)
            }
        }
        editor.commit()
        super.tearDown()
    }

    fun testRealTermuxReceivesRawKeysCtrlAndArrows() {
        shell("rm -f $markerDir/hk-a $markerDir/hk-after $markerDir/hk-xyz")
        openTerminal()
        findKey("boşluk")
        ensureShellPage()

        // Work inside the app's own external directory: Termux may write there
        // without storage permission and adb/shell can read the result.
        typeText("cd $markerDir")
        tap("Yeni satır")
        SystemClock.sleep(300)
        tap("Yeni satır")
        SystemClock.sleep(500)

        // 1. Plain typing reaches the shell: `touch hk-a`.
        typeText("touch hk-a")
        submitAndWait("hk-a")
        assertTrue("Shell did not run the typed touch command", exists("hk-a"))

        // 2. Ctrl+C must interrupt a running process. Enter is pressed twice so a
        //    single dropped tap cannot leave the sleep line unexecuted; if the
        //    interrupt failed, the following command waits 30 s and never appears.
        typeText("sleep 30")
        tap("Yeni satır")
        SystemClock.sleep(300)
        tap("Yeni satır")
        SystemClock.sleep(900)
        tap("kontrol")
        tap("c")
        SystemClock.sleep(400)
        typeText("touch hk-after")
        submitAndWait("hk-after")
        assertTrue("Ctrl+C did not interrupt sleep: hk-after missing", exists("hk-after"))

        // 3. Arrow keys move the shell cursor: touch hk-xz, go left, insert y.
        typeText("touch hk-xz")
        tap("sol ok")
        tap("y")
        submitAndWait("hk-xyz")
        assertTrue("Left arrow did not move the shell cursor", exists("hk-xyz"))
    }

    /** The tool row keeps its last page across editors; the typing map needs SHELL. */
    private fun ensureShellPage() {
        val labels = listOf("SHELL", "CODE", "EDIT", "NAV", "MOD", "CTRL", "KEYS")
        if (hasKey("SHELL")) return
        repeat(labels.size - 1) {
            val current = labels.firstOrNull { hasKey(it) } ?: return
            tap(current)
            if (current == "KEYS") return
        }
    }

    private fun hasKey(description: String): Boolean =
        runCatching {
            if (android.os.Build.VERSION.SDK_INT >= 33) runCatching { instrumentation.uiAutomation.clearCache() }
            instrumentation.uiAutomation.windows.any { window ->
                window.type == AccessibilityWindowInfo.TYPE_INPUT_METHOD &&
                    window.root?.packageName?.toString() == instrumentation.targetContext.packageName &&
                    find(window.root, description) != null
            }
        }.getOrDefault(false)

    private fun submitAndWait(name: String) {
        tap("Yeni satır")
        if (!awaitFile(name)) {
            // A single injected tap is occasionally lost while the IME settles.
            tap("Yeni satır")
            if (!awaitFile(name)) fail("$name was never created after two Enter presses")
        }
    }

    private fun awaitFile(name: String): Boolean {
        val deadline = SystemClock.uptimeMillis() + 8000
        while (SystemClock.uptimeMillis() < deadline) {
            if (exists(name)) return true
            SystemClock.sleep(250)
        }
        return false
    }

    private fun exists(name: String): Boolean =
        shell("ls $markerDir/$name 2>/dev/null").contains(name)

    private fun openTerminal() {
        shell("am start -W -n $terminalPackage/.app.TermuxActivity")
        SystemClock.sleep(1500)
        val deadline = SystemClock.uptimeMillis() + 6000
        while (SystemClock.uptimeMillis() < deadline) {
            val bounds = terminalBounds()
            if (bounds != null) {
                tapAt(bounds.exactCenterX(), bounds.exactCenterY())
                SystemClock.sleep(800)
                if (imeWindowVisible()) return
            }
            SystemClock.sleep(200)
        }
        fail("Termux did not show the HackKeys keyboard")
    }

    private fun terminalBounds(): Rect? {
        if (android.os.Build.VERSION.SDK_INT >= 33) runCatching { instrumentation.uiAutomation.clearCache() }
        for (window in instrumentation.uiAutomation.windows) {
            if (window.type != AccessibilityWindowInfo.TYPE_APPLICATION) continue
            val root = window.root ?: continue
            if (root.packageName?.toString() != terminalPackage) continue
            findById(root, "$terminalPackage:id/terminal_view")?.let { node ->
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                if (!bounds.isEmpty) return bounds
            }
        }
        return null
    }

    private fun findById(root: AccessibilityNodeInfo, id: String): AccessibilityNodeInfo? {
        if (root.viewIdResourceName == id) return root
        for (index in 0 until root.childCount) {
            val child = root.getChild(index) ?: continue
            findById(child, id)?.let { return it }
        }
        return null
    }

    private fun imeWindowVisible(): Boolean {
        for (window in instrumentation.uiAutomation.windows) {
            if (window.type != AccessibilityWindowInfo.TYPE_INPUT_METHOD) continue
            val root = window.root ?: continue
            if (root.packageName?.toString() == instrumentation.targetContext.packageName) return true
        }
        return false
    }

    private fun find(root: AccessibilityNodeInfo, description: String): AccessibilityNodeInfo? {
        if (root.contentDescription?.toString() == description) return root
        for (index in 0 until root.childCount) {
            val child = root.getChild(index) ?: continue
            find(child, description)?.let { return it }
        }
        return null
    }

    private fun findKey(description: String): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 6000
        do {
            if (android.os.Build.VERSION.SDK_INT >= 33) runCatching { instrumentation.uiAutomation.clearCache() }
            for (window in instrumentation.uiAutomation.windows) {
                if (window.type != AccessibilityWindowInfo.TYPE_INPUT_METHOD) continue
                val root = window.root ?: continue
                if (root.packageName?.toString() != instrumentation.targetContext.packageName) continue
                find(root, description)?.let { return it }
            }
            SystemClock.sleep(80)
        } while (SystemClock.uptimeMillis() < deadline)
        fail("IME key not found in Termux: $description")
        throw AssertionError(description)
    }

    private fun tap(description: String) {
        val bounds = Rect().also { findKey(description).getBoundsInScreen(it) }
        tapAt(bounds.exactCenterX(), bounds.exactCenterY())
        SystemClock.sleep(90)
    }

    private fun tapAt(x: Float, y: Float) {
        val time = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(time, SystemClock.uptimeMillis(), action, x, y, 0)
                .apply { source = InputDevice.SOURCE_TOUCHSCREEN }
            try { assertTrue(instrumentation.uiAutomation.injectInputEvent(event, true)) }
            finally { event.recycle() }
        }
    }

    /** Types the given ASCII text with the on-screen keys only. */
    private fun typeText(text: String) {
        for (c in text) {
            when {
                c == ' ' -> tap("boşluk")
                c == '-' -> tap("-")
                c == '/' -> tap("/")
                c.isUpperCase() -> { tap("shift"); tap(c.toString()) }
                else -> tap(c.toString())
            }
        }
    }

    private fun shell(command: String): String {
        val descriptor = instrumentation.uiAutomation.executeShellCommand(command)
        return try {
            FileInputStream(descriptor.fileDescriptor).bufferedReader().use { it.readText() }
        } finally {
            descriptor.close()
        }
    }
}
