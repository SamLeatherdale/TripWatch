package com.samleatherdale.tripwatch.phone.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.myiconpack.Help
import com.samleatherdale.tripwatch.common.myiconpack.Shop


@Composable
fun HelpButton() {
    val context = LocalContext.current
    OutlinedButton(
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
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text("Help")
    }
}

@Composable
fun PlayStoreButton() {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            val packageName = "com.samleatherdale.tripwatch"
            try {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW, Uri.parse(
                            "market://details?id=$packageName"
                        )
                    )
                )
            } catch (e: Throwable) {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW, Uri.parse(
                            "https://play.google.com/store/apps/details?id=$packageName"
                        )
                    )
                )
            }
        }
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            imageVector = Shop,
            contentDescription = "Play Store",
            tint = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text("Play Store")
    }
}

@Composable
fun FooterSupportLinks() {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        PlayStoreButton()
        HelpButton()
    }
}

@Preview
@Composable
private fun LinkFooterPreview() {
    FooterSupportLinks()
}
