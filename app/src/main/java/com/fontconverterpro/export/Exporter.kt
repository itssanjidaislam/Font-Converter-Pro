package com.fontconverterpro.export

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

enum class Format(val extension: String, val mime: String) {
    TXT("txt", "text/plain"),
    PDF("pdf", "application/pdf"),
    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
}

object Exporter {
    fun write(format: Format, text: String, typeface: Typeface, out: OutputStream) = when (format) {
        Format.TXT -> out.write(text.toByteArray())
        Format.PDF -> pdf(text, typeface, out)
        Format.DOCX -> docx(text, out)
    }

    /** A4 pages; StaticLayout does the Bengali shaping and line breaking. */
    private fun pdf(text: String, face: Typeface, out: OutputStream) {
        val width = 595
        val height = 842
        val margin = 48
        val paint = TextPaint().apply { typeface = face; textSize = 13f; isAntiAlias = true }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width - 2 * margin)
            .setLineSpacing(3f, 1f).build()
        val document = PdfDocument()
        var line = 0
        var number = 1
        do {
            val top = layout.getLineTop(line)
            var end = line
            while (end < layout.lineCount && layout.getLineBottom(end) - top <= height - 2 * margin) end++
            end = maxOf(end, line + 1)
            val page = document.startPage(PdfDocument.PageInfo.Builder(width, height, number++).create())
            page.canvas.translate(margin.toFloat(), (margin - top).toFloat())
            page.canvas.clipRect(0, top, width - 2 * margin, layout.getLineBottom(end - 1))
            layout.draw(page.canvas)
            document.finishPage(page)
            line = end
        } while (line < layout.lineCount)
        document.writeTo(out)
        document.close()
    }

    private fun docx(text: String, out: OutputStream) {
        val body = text.split('\n').joinToString("") { line ->
            "<w:p><w:r><w:rPr><w:rFonts w:cs=\"Noto Sans Bengali\"/><w:lang w:bidi=\"bn-BD\"/></w:rPr>" +
                "<w:t xml:space=\"preserve\">${escape(line)}</w:t></w:r></w:p>"
        }
        val xml = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
        val parts = mapOf(
            "[Content_Types].xml" to "$xml<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
                "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
                "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
                "<Override PartName=\"/word/document.xml\" ContentType=\"${Format.DOCX.mime}.main+xml\"/></Types>",
            "_rels/.rels" to "$xml<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
                "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/></Relationships>",
            "word/document.xml" to "$xml<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"><w:body>$body</w:body></w:document>",
        )
        ZipOutputStream(out).use { zip ->
            parts.forEach { (name, content) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray())
                zip.closeEntry()
            }
        }
    }

    private fun escape(s: String) = s.filter { it >= ' ' || it == '\t' }
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    fun read(context: Context, uri: Uri): String {
        val bytes = context.contentResolver.openInputStream(uri)!!.use { input ->
            val buffer = ByteArrayOutputStream()
            val chunk = ByteArray(8192)
            while (true) {
                val n = input.read(chunk)
                if (n < 0) break
                buffer.write(chunk, 0, n)
                require(buffer.size() <= 5_000_000) { "ফাইলটি বেশি বড়" }
            }
            buffer.toByteArray()
        }
        if (bytes.size < 2 || bytes[0] != 'P'.code.toByte() || bytes[1] != 'K'.code.toByte()) {
            return String(bytes).removePrefix("﻿")
        }
        ZipInputStream(bytes.inputStream()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (entry.name == "word/document.xml") return docxText(String(zip.readBytes()))
            }
        }
        error("এটি DOCX ফাইল নয়")
    }

    private fun docxText(xml: String): String =
        Regex("</w:p>|<w:br/>|<w:tab/>|<w:t(?: [^>]*)?>([^<]*)</w:t>").findAll(xml).joinToString("") {
            when (it.value) {
                "</w:p>", "<w:br/>" -> "\n"
                "<w:tab/>" -> "\t"
                else -> it.groupValues[1]
            }
        }.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'")
            .replace("&amp;", "&").trimEnd('\n')

    fun shareText(context: Context, text: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        context.startActivity(Intent.createChooser(send, null))
    }

    fun shareFile(context: Context, name: String, format: Format, text: String, typeface: Typeface) {
        val dir = File(context.cacheDir, "share").apply { deleteRecursively(); mkdirs() }
        val file = File(dir, "${safeName(name)}.${format.extension}")
        file.outputStream().use { write(format, text, typeface, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        val send = Intent(Intent.ACTION_SEND).setType(format.mime).putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, null))
    }

    fun safeName(name: String) = name.replace(Regex("[\\\\/:*?\"<>|]"), " ").trim().take(60).ifEmpty { "document" }
}
