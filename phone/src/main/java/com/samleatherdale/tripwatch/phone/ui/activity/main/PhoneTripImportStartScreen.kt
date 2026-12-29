package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.phone.R
import com.samleatherdale.tripwatch.common.MyIconPack
import com.samleatherdale.tripwatch.common.myiconpack.ApkInstall
import com.samleatherdale.tripwatch.common.myiconpack.CloudDownload
import com.samleatherdale.tripwatch.phone.ui.TrackedScreen
import com.samleatherdale.tripwatch.phone.ui.theme.PhonePreview
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme

private val buttonIconModifier = Modifier.size(24.dp)

@Composable
fun PhoneTripImportStartScreen(
    onPickFileLocal: () -> Unit,
    onPickFileWeb: () -> Unit,
) {
    TrackedScreen(name = "TripImportStartScreen")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(8.dp)
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.import_start_title), style = MaterialTheme.typography.displaySmall)
        Text(stringResource(R.string.import_start_intro))

        Text(stringResource(R.string.import_start_dropbox_intro))
        Text(stringResource(R.string.import_start_backup_path), fontFamily = FontFamily.Monospace)

        Text(stringResource(R.string.import_start_from_dropbox), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.import_start_from_dropbox_body))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onPickFileWeb,
        ) {
            Icon(
                imageVector = MyIconPack.CloudDownload,
                contentDescription = stringResource(R.string.cd_import_from_web),
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(stringResource(R.string.import_start_from_dropbox))
        }

        Text(stringResource(R.string.import_start_from_file), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.import_start_from_file_body))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onPickFileLocal,
        ) {
            Icon(
                imageVector = MyIconPack.ApkInstall,
                contentDescription = stringResource(R.string.cd_import_from_file),
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(stringResource(R.string.import_start_from_file))
        }
    }

}

@PhonePreview
@Composable
private fun PhoneTripImportScreenPreview() {
    TripWatchTheme(darkTheme = true) {
        PhoneTripImportStartScreen(
            onPickFileLocal = {},
            onPickFileWeb = {}
        )
    }
}
