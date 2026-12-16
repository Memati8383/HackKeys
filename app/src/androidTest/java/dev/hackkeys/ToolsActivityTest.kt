package dev.hackkeys

import android.content.Intent
import android.test.InstrumentationTestCase
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import dev.hackkeys.core.Tools

/** Explicitly runnable acceptance checks; no clipboard or persistent user data is changed. */
class ToolsActivityTest : InstrumentationTestCase() {
    private var activity: ToolsActivity? = null

    override fun tearDown() {
        instrumentation.runOnMainSync { activity?.finish() }
        super.tearDown()
    }

    private fun all(view: View): List<View> = listOf(view) +
        if (view is ViewGroup) (0 until view.childCount).flatMap { all(view.getChildAt(it)) } else emptyList()

    private fun shell(command: String): String {
        val descriptor = instrumentation.uiAutomation.executeShellCommand(command)
        return try {
            java.io.FileInputStream(descriptor.fileDescriptor).bufferedReader().use { it.readText() }
        } finally {
            descriptor.close()
        }
    }

    fun testCalculatorAndInputRemainOnScreen() {
        // Termux (or any other app) may still be in front after the terminal test.
        // MIUI/API 33 defers a background activity start, so startActivitySync would
        // block for the whole harness timeout; bring our own task forward first.
        // The shell output must be drained: closing the pipe unread left the next
        // activity start waiting forever on this ROM.
        val pkg = instrumentation.targetContext.packageName
        shell("am start -W -n $pkg/dev.hackkeys.MainActivity")
        val intent = Intent(instrumentation.targetContext, ToolsActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        activity = instrumentation.startActivitySync(intent) as ToolsActivity
        instrumentation.waitForIdleSync()
        instrumentation.runOnMainSync {
            val views = all(activity!!.window.decorView)
            val input = views.filterIsInstance<EditText>().single()
            input.setText("(2 + 3) * 4")
            views.filterIsInstance<Spinner>().single().setSelection(Tools.all.indexOfFirst { it.id == "calculate" })
            views.filterIsInstance<TextView>().first { it.text.toString() in listOf("Çalıştır", "Run") }.performClick()
        }
        // Worker completion is awaited by checking real UI state, not a fixed sleep.
        val deadline = android.os.SystemClock.uptimeMillis() + 5000
        var found = false
        while (!found && android.os.SystemClock.uptimeMillis() < deadline) {
            instrumentation.waitForIdleSync()
            instrumentation.runOnMainSync {
                found = all(activity!!.window.decorView).filterIsInstance<TextView>().any { it.text.toString() == "20" }
            }
            if (!found) android.os.SystemClock.sleep(20)
        }
        assertTrue("Expected calculator output", found)
        instrumentation.runOnMainSync {
            assertEquals("(2 + 3) * 4", all(activity!!.window.decorView).filterIsInstance<EditText>().single().text.toString())
        }
    }
}
