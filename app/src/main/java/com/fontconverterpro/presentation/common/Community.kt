package com.fontconverterpro.presentation.common

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

private val LINKS = listOf(
    "YouTube: Emam Unique Tech" to "https://www.youtube.com/@EmamUniqueTech",
    "YouTube: Emam Tech Broh" to "https://www.youtube.com/@EmamTechBroh",
    "Facebook পেজ: Emam Unique Tech" to "https://www.facebook.com/EmamUniqueTech",
    "Facebook পেজ: Emam Tech Broh" to "https://www.facebook.com/EmamTechBroh",
    "Facebook গ্রুপ" to "https://www.facebook.com/groups/emamtechcommunity",
    "Telegram গ্রুপ" to "https://t.me/EmamTechCommunityOfficialGroup",
    "Telegram চ্যানেল" to "https://t.me/EmamTechBrohOfficialChannel",
)

/** Links open in the browser or the matching app; this app itself never goes online. */
@Composable
fun CommunityLinks() {
    val context = LocalContext.current
    LINKS.forEach { (label, url) ->
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                    .onFailure { Toast.makeText(context, "লিঙ্কটি খোলা যায়নি", Toast.LENGTH_SHORT).show() }
            },
        ) { Text(label) }
    }
}
