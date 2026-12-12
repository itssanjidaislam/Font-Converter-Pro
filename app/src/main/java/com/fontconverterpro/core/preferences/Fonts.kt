package com.fontconverterpro.core.preferences

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

/** Fonts the user imported, stored privately in the app. */
object Fonts {
    private fun dir(context: Context) = File(context.filesDir, "fonts").apply { mkdirs() }

    fun list(context: Context): List<File> = dir(context).listFiles()?.sortedBy { it.name } ?: emptyList()

    fun typeface(context: Context, name: String): Typeface {
        val file = File(dir(context), name)
        return if (name.isNotEmpty() && file.exists()) {
            runCatching { Typeface.createFromFile(file) }.getOrDefault(Typeface.DEFAULT)
        } else Typeface.DEFAULT
    }

    fun import(context: Context, uri: Uri): String {
        val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "font.ttf"
        require(name.endsWith(".ttf", true) || name.endsWith(".otf", true)) { "শুধু TTF বা OTF ফাইল দিন" }
        val target = File(dir(context), File(name).name)
        val temp = File(context.cacheDir, "incoming-font")
        context.contentResolver.openInputStream(uri)!!.use { input -> temp.outputStream().use { input.copyTo(it) } }
        // Throws when the file is not a usable font.
        require(runCatching { Typeface.createFromFile(temp) }
            .getOrNull().let { it != null && it != Typeface.DEFAULT }) { "ফন্ট ফাইলটি পড়া যায়নি" }
        temp.copyTo(target, overwrite = true)
        temp.delete()
        return target.name
    }

    fun delete(context: Context, name: String) {
        File(dir(context), name).delete()
    }
}
