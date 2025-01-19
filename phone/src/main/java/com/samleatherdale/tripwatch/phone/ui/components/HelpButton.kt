package com.samleatherdale.tripwatch.phone.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.samleatherdale.tripwatch.common.myiconpack.Help

@Composable
fun HelpButton() {
    val context = LocalContext.current
    IconButton(
        onClick = {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://samleatherdale.com/tripwatch/help")
                addCategory(Intent.CATEGORY_BROWSABLE)
            }
            context.startActivity(intent)
        }
    ) {
        Icon(
            imageVector = Help,
            contentDescription = "Help",
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}
