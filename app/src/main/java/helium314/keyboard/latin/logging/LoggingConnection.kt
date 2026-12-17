package helium314.keyboard.latin.logging

import android.util.Log
import android.view.KeyEvent
import android.view.inputmethod.CompletionInfo
import android.view.inputmethod.CorrectionInfo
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
) : InputConnectionWrapper(target, true) {

    override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean {
        if (!text.isNullOrEmpty()) log("[T]${text}")
        return super.commitText(text, newCursorPosition)
    }

    override fun setComposingText(text: CharSequence?, newCursorPosition: Int): Boolean {
        if (!text.isNullOrEmpty()) log("[C]${text}")
        return super.setComposingText(text, newCursorPosition)
    }

    override fun replaceText(text: CharSequence?): Boolean {
        if (!text.isNullOrEmpty()) log("[R]${text}")
        return super.replaceText(text)
    }

    override fun commitCorrection(correctionInfo: CorrectionInfo?): Boolean {
        log("[CORR]${correctionInfo?.newText}")
        return super.commitCorrection(correctionInfo)
    }

    override fun commitCompletion(text: CompletionInfo?): Boolean {
        log("[COMP]${text?.text}")
        return super.commitCompletion(text)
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
