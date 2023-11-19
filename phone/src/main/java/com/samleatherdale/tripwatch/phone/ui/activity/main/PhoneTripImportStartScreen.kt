package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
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
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Trip Import", style = MaterialTheme.typography.displaySmall)
        Text("Import your saved trips from TripView into TripWatch. You will get to select which trips you want to import.")

        Text("TripView backups are saved to Dropbox. They are located in the following location:")
        Text("Apps/TripViewApp/syd-trips.json", fontFamily = FontFamily.Monospace)

        Text("1. Import from Dropbox website", style = MaterialTheme.typography.headlineSmall)
        Text("This will open a browser where you can select your backup file.")

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onPickFileWeb,
        ) {
            Icon(
                imageVector = MyIconPack.CloudDownload,
                contentDescription = "Import from web",
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text("Import from Dropbox website")
        }

        Text("2. Import from file/Dropbox app", style = MaterialTheme.typography.headlineSmall)
        Text("If you have the Dropbox app installed, or you have already downloaded your backup file, you can import it directly from your device.")

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onPickFileLocal,
        ) {
            Icon(
                imageVector = MyIconPack.ApkInstall,
                contentDescription = "Import from file",
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text("Import from file/Dropbox app")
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
