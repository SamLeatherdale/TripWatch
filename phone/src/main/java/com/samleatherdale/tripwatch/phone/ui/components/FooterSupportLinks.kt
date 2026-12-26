package com.samleatherdale.tripwatch.phone.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.samleatherdale.tripwatch.phone.R
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.myiconpack.Download
import com.samleatherdale.tripwatch.common.myiconpack.Help
import com.samleatherdale.tripwatch.common.myiconpack.Shop
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.util.openPhonePlayStore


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
            contentDescription = stringResource(R.string.action_help),
            tint = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(stringResource(R.string.action_help))
    }
}

@Composable
fun PlayStoreButton(
    isUpdateAvailable: Boolean = false,
    isUpdateDownloaded: Boolean = false,
    onUpdateClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val showUpdateAction = isUpdateAvailable || isUpdateDownloaded
    val label = when {
        isUpdateDownloaded -> stringResource(R.string.action_install_update)
        isUpdateAvailable -> stringResource(R.string.action_update)
        else -> stringResource(R.string.action_play_store)
    }
    MaybeOutlinedButton(
        isOutlined = !showUpdateAction,
        onClick = {
            if (showUpdateAction && onUpdateClick != null) {
                onUpdateClick()
            } else {
                openPhonePlayStore(context)
            }
        }
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            imageVector = if (showUpdateAction) Download else Shop,
            contentDescription = label,
        )
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(label)
    }
}

@Composable
fun FooterSupportLinks(
    isPhoneUpdateAvailable: Boolean = false,
    isPhoneUpdateDownloaded: Boolean = false,
    onUpdatePhone: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        PlayStoreButton(
            isUpdateAvailable = isPhoneUpdateAvailable,
            isUpdateDownloaded = isPhoneUpdateDownloaded,
            onUpdateClick = onUpdatePhone,
        )
        HelpButton()
    }
}

@Preview(showBackground = true)
@Composable
fun LinkFooterPreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            FooterSupportLinks()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LinkFooterUpdatePreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            FooterSupportLinks(
                isPhoneUpdateAvailable = true,
                onUpdatePhone = {},
            )
        }
    }
}
