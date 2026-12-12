package com.fontconverterpro

import android.graphics.Typeface
import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import com.fontconverterpro.export.Exporter
import com.fontconverterpro.export.Format
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val text = "আমি বাংলা <লিখি> & পড়ি।\nদ্বিতীয় লাইন"

    private fun export(format: Format, content: String) = File(context.cacheDir, "t.${format.extension}").also { file ->
        file.outputStream().use { Exporter.write(format, content, Typeface.DEFAULT, it) }
    }

    @Test fun txtAndDocxReadBackUnchanged() {
        listOf(Format.TXT, Format.DOCX).forEach {
            assertEquals(text, Exporter.read(context, Uri.fromFile(export(it, text))))
        }
    }

    @Test fun pdfIsWritten() {
        val pdf = export(Format.PDF, "বাংলা লাইন\n".repeat(200))
        assertTrue(pdf.readBytes().copyOf(4).contentEquals("%PDF".toByteArray()))
    }
}
