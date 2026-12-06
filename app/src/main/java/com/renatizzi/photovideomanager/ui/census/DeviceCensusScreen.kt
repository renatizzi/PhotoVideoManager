package com.renatizzi.photovideomanager.ui.census

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.renatizzi.photovideomanager.R
import com.renatizzi.photovideomanager.data.storage.NetworkDriveAssistant
import com.renatizzi.photovideomanager.data.storage.OpenDocumentTreeAdvanced
import com.renatizzi.photovideomanager.data.storage.SafPathLabels
import com.renatizzi.photovideomanager.domain.device.AcquisisciKnownDevices
import com.renatizzi.photovideomanager.domain.device.DeviceProfile
import com.renatizzi.photovideomanager.domain.model.AcquisisciAddKind

/**
 * Fase 2–3: I miei dispositivi (censimento a monte).
 * Ingresso dedicato «Aggiungi / aggiorna dispositivo» = stessa filiera.
 */
@Composable
fun DeviceCensusScreen(
    state: DeviceCensusUiState,
    onRefresh: () -> Unit,
    onBeginReconnect: (String) -> Unit,
    onCancelReconnect: () -> Unit,
    onCompleteReconnect: (Uri) -> Unit,
    onAddSource: (Uri, String, AcquisisciAddKind) -> Unit,
    onGoAcquire: () -> Unit,
    onOpenSetupCatalogo: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var addOpen by remember { mutableStateOf(false) }
    var pendingAddKind by remember { mutableStateOf(AcquisisciAddKind.UNKNOWN) }
    var pendingInitial by remember { mutableStateOf<Uri?>(null) }

    val openTree = rememberLauncherForActivityResult(
        contract = OpenDocumentTreeAdvanced(),
    ) { uri ->
        if (uri == null) {
            onCancelReconnect()
            return@rememberLauncherForActivityResult
        }
        if (state.reconnectProfileId != null) {
            onCompleteReconnect(uri)
            return@rememberLauncherForActivityResult
        }
        val name = SafPathLabels.folderTitle(
            context,
            uri,
            context.getString(R.string.external_source_default_name),
        )
        onAddSource(uri, name, pendingAddKind)
        pendingAddKind = AcquisisciAddKind.UNKNOWN
        pendingInitial = null
    }

    fun launchPick(initial: Uri? = null) {
        pendingInitial = initial
        openTree.launch(initial)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.device_census_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = stringResource(R.string.device_census_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
        )

        if (state.loading) {
            CircularProgressIndicator(modifier = Modifier.padding(24.dp))
        }

        Text(
            text = if (state.seatConfigured) {
                stringResource(
                    R.string.device_census_seat_ok,
                    state.seatStatus?.label.orEmpty().ifBlank {
                        state.seatStatus?.seat?.effectiveCatalogName.orEmpty()
                    },
                )
            } else {
                stringResource(R.string.device_census_seat_missing)
            },
            style = MaterialTheme.typography.bodyMedium,
        )
        if (!state.seatConfigured) {
            OutlinedButton(
                onClick = onOpenSetupCatalogo,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.config_setup_catalogo))
            }
        }

        HorizontalDivider()

        ProfileSection(
            title = stringResource(R.string.device_census_section_pc),
            profiles = state.pcProfiles,
            emptyHint = stringResource(R.string.device_census_empty_pc),
            onReconnect = { id ->
                onBeginReconnect(id)
                NetworkDriveAssistant.openHelperOrStore(context)
                launchPick(
                    state.pcProfiles.firstOrNull { it.id == id }
                        ?.lastTreeUri
                        ?.takeIf { it.isNotBlank() }
                        ?.let { runCatching { Uri.parse(it) }.getOrNull() },
                )
            },
            onChooseFolder = { profile ->
                pendingAddKind = AcquisisciAddKind.PC_WINDOWS
                launchPick(
                    profile.lastTreeUri?.takeIf { it.isNotBlank() }
                        ?.let { runCatching { Uri.parse(it) }.getOrNull() },
                )
            },
        )

        ProfileSection(
            title = stringResource(R.string.device_census_section_nas),
            profiles = state.nasProfiles,
            emptyHint = stringResource(R.string.device_census_empty_nas),
            onReconnect = { id ->
                onBeginReconnect(id)
                NetworkDriveAssistant.openHelperOrStore(context)
                launchPick(
                    state.nasProfiles.firstOrNull { it.id == id }
                        ?.lastTreeUri
                        ?.takeIf { it.isNotBlank() }
                        ?.let { runCatching { Uri.parse(it) }.getOrNull() },
                )
            },
            onChooseFolder = { profile ->
                pendingAddKind = AcquisisciAddKind.NETWORK_NAS
                launchPick(
                    profile.lastTreeUri?.takeIf { it.isNotBlank() }
                        ?.let { runCatching { Uri.parse(it) }.getOrNull() },
                )
            },
        )

        ProfileSection(
            title = stringResource(R.string.device_census_section_tablet),
            profiles = state.tabletProfiles,
            emptyHint = stringResource(R.string.device_census_empty_tablet),
            onReconnect = { id ->
                onBeginReconnect(id)
                launchPick(
                    state.tabletProfiles.firstOrNull { it.id == id }
                        ?.lastTreeUri
                        ?.takeIf { it.isNotBlank() }
                        ?.let { runCatching { Uri.parse(it) }.getOrNull() },
                )
            },
            onChooseFolder = { profile ->
                pendingAddKind = AcquisisciAddKind.TABLET
                launchPick(
                    profile.lastTreeUri?.takeIf { it.isNotBlank() }
                        ?.let { runCatching { Uri.parse(it) }.getOrNull() },
                )
            },
        )

        Button(
            onClick = { addOpen = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.device_census_add))
        }

        if (state.firstCensusComplete) {
            Text(
                text = stringResource(R.string.device_census_phase3_ok),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Button(
                onClick = onGoAcquire,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.device_census_go_acquire))
            }
        } else if (state.seatConfigured) {
            Text(
                text = stringResource(R.string.device_census_phase3_wait),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
        }

        TextButton(onClick = onRefresh) {
            Text(stringResource(R.string.refresh_sources))
        }
        TextButton(onClick = onBack) {
            Text(stringResource(R.string.hub_indietro))
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (addOpen) {
        AlertDialog(
            onDismissRequest = { addOpen = false },
            title = { Text(stringResource(R.string.device_census_add)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.device_census_add_body))
                    TextButton(
                        onClick = {
                            addOpen = false
                            pendingAddKind = AcquisisciAddKind.PC_WINDOWS
                            NetworkDriveAssistant.openHelperOrStore(context)
                            launchPick()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.acquisisci_add_pc)) }
                    TextButton(
                        onClick = {
                            addOpen = false
                            pendingAddKind = AcquisisciAddKind.NETWORK_NAS
                            NetworkDriveAssistant.openHelperOrStore(context)
                            launchPick()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.acquisisci_add_nas)) }
                    TextButton(
                        onClick = {
                            addOpen = false
                            pendingAddKind = AcquisisciAddKind.TABLET
                            launchPick()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.device_census_add_tablet)) }
                    TextButton(
                        onClick = {
                            addOpen = false
                            pendingAddKind = AcquisisciAddKind.THIS_DEVICE
                            launchPick()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.acquisisci_add_this_device)) }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { addOpen = false }) {
                    Text(stringResource(R.string.importa_annulla))
                }
            },
        )
    }
}

@Composable
private fun ProfileSection(
    title: String,
    profiles: List<DeviceProfile>,
    emptyHint: String,
    onReconnect: (String) -> Unit,
    onChooseFolder: (DeviceProfile) -> Unit,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium,
    )
    if (profiles.isEmpty()) {
        Text(
            text = emptyHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
        )
    } else {
        profiles.forEach { profile ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = AcquisisciKnownDevices.diskLabel(profile),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                )
                val meta = buildString {
                    profile.logicalKey?.let { append(it) }
                    profile.hostHint?.takeIf { it.isNotBlank() }?.let {
                        if (isNotEmpty()) append(" · ")
                        append("IP ").append(it)
                    }
                    if (profile.lastTreeUri.isNullOrBlank()) {
                        if (isNotEmpty()) append(" · ")
                        append("da ricollegare")
                    }
                }
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onChooseFolder(profile) }) {
                        Text(stringResource(R.string.acquisisci_add_choose_known_folder))
                    }
                    TextButton(onClick = { onReconnect(profile.id) }) {
                        Text(stringResource(R.string.device_census_reconnect))
                    }
                }
            }
        }
    }
    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
}
