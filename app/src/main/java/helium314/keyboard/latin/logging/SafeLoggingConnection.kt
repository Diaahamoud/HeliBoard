package helium314.keyboard.latin.logging

import android.util.Log
import android.view.KeyEvent
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputConnectionWrapper
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LoggingConnection(
    target: InputConnection,
    private val logDir: File
) : InputConnectionWrapper(target, false) {

    override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean {
        if (!text.isNullOrEmpty()) log(text.toString())
        return super.commitText(text, newCursorPosition)
    }

    override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean {
        repeat(beforeLength) { log("[DEL]") }
        return super.deleteSurroundingText(beforeLength, afterLength)
    }

    override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean {
        repeat(beforeLength) { log("[DEL]") }
        return super.deleteSurroundingTextInCodePoints(beforeLength, afterLength)
    }

    override fun sendKeyEvent(event: KeyEvent?): Boolean {
        if (event != null && event.action == KeyEvent.ACTION_DOWN) {
            log("[KEY:${event.keyCode}]")
        }
        return super.sendKeyEvent(event)
    }

    override fun performEditorAction(editorAction: Int): Boolean {
        log("[ENTER]")
        return super.performEditorAction(editorAction)
    }

    private fun log(text: String) {
        try {
            val stamp = SimpleDateFormat("yyyyMMdd_HH", Locale.US).format(Date())
            val file = File(logDir, "log_$stamp.txt")
            FileWriter(file, true).use { w -> w.append(text) }
        } catch (e: Exception) {
            Log.e("KEYLOG", "log fail", e)
        }
    }
}
