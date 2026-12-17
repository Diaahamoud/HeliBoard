package helium314.keyboard.latin.logging

import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputConnectionWrapper
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LoggingConnection(
    target: InputConnection?,
    private val filesDir: File
) : InputConnectionWrapper(target, true) {

    private fun writeLog(entry: String) {
        if (entry.isEmpty()) return
        try {
            val stamp = SimpleDateFormat("yyyyMMdd_HH", Locale.US).format(Date())
            val file = File(filesDir, "log_$stamp.txt")
            FileWriter(file, true).use { w -> w.append(entry) }
        } catch (_: Exception) {
        }
    }

    override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean {
        if (!text.isNullOrEmpty()) {
            writeLog("[T]$text")
        }
        return super.commitText(text, newCursorPosition)
    }
}
