package com.renatizzi.photovideomanager.ui.hub

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.renatizzi.photovideomanager.domain.setup.SetupCasoACopy
import com.renatizzi.photovideomanager.domain.setup.SetupInstanceKind
import com.renatizzi.photovideomanager.ui.common.SetupGuidePrintRow

private val DEVICE_CHOICES = listOf(
    SetupInstanceKind.LOCAL to SetupCasoACopy.DEVICE_LOCAL,
    SetupInstanceKind.PC to SetupCasoACopy.DEVICE_PC,
    SetupInstanceKind.NAS to SetupCasoACopy.DEVICE_NAS,
    SetupInstanceKind.CLOUD to SetupCasoACopy.DEVICE_CLOUD,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupCasoAPinStep(
    state: CatalogSeatWizardUiState,
    onCancel: () -> Unit,
    onConfirm: (
        selected: Set<SetupInstanceKind>,
        seat: SetupInstanceKind?,
        catalogName: String,
        deviceLabel: String,
    ) -> Unit,
) {
    val initialSelected = state.setupPlan.instances.map { it.kind }.toSet()
        .ifEmpty { setOf(SetupInstanceKind.LOCAL) }
    var selected by remember(state.setupPlan.instances) { mutableStateOf(initialSelected) }
    var seat by remember(state.setupPlan.seatInstanceId, selected) {
        mutableStateOf(
            state.setupPlan.seatInstance()?.kind
                ?: selected.singleOrNull()
                ?: SetupInstanceKind.LOCAL.takeIf { it in selected },
        )
    }
    var catalogName by remember(state.catalogName, state.setupPlan.catalogName) {
        mutableStateOf(
            state.setupPlan.catalogName.ifBlank { state.catalogName }.ifBlank { "MyMedia" },
        )
    }
    var deviceLabel by remember(state.deviceModel, state.setupPlan.deviceLabel) {
        mutableStateOf(
            state.setupPlan.deviceLabel.ifBlank { state.deviceModel },
        )
    }
    var devicesOpen by remember { mutableStateOf(false) }
    var seatOpen by remember { mutableStateOf(false) }

    SetupGuidePrintRow()
    Text(
        text = SetupCasoACopy.A_TITLE,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    Text(
        text = SetupCasoACopy.A_SUBTITLE,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
    )
    Text(SetupCasoACopy.A_DESCRIPTION, style = MaterialTheme.typography.bodyMedium)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(SetupCasoACopy.A_DEVICES_FRAME, fontWeight = FontWeight.SemiBold)
        Text(SetupCasoACopy.A_DEVICES_SUB, style = MaterialTheme.typography.bodySmall)
        ExposedDropdownMenuBox(
            expanded = devicesOpen,
            onExpandedChange = { devicesOpen = it },
        ) {
            OutlinedTextField(
                value = selected.joinToString(" · ") { kind ->
                    DEVICE_CHOICES.first { it.first == kind }.second
                }.ifBlank { "" },
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = devicesOpen) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
            )
            ExposedDropdownMenu(
                expanded = devicesOpen,
                onDismissRequest = { devicesOpen = false },
            ) {
                DEVICE_CHOICES.forEach { (kind, label) ->
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = kind in selected,
                                    onCheckedChange = null,
                                )
                                Text(label)
                            }
                        },
                        onClick = {
                            selected = if (kind in selected) selected - kind else selected + kind
                            if (seat != null && seat !in selected) {
                                seat = selected.singleOrNull()
                            }
                        },
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(SetupCasoACopy.A_SEAT_FRAME, fontWeight = FontWeight.SemiBold)
        Text(SetupCasoACopy.A_SEAT_SUB, style = MaterialTheme.typography.bodySmall)
        val seatChoices = DEVICE_CHOICES.filter { it.first in selected }
        ExposedDropdownMenuBox(
            expanded = seatOpen,
            onExpandedChange = { if (seatChoices.isNotEmpty()) seatOpen = it },
        ) {
            OutlinedTextField(
                value = seatChoices.firstOrNull { it.first == seat }?.second.orEmpty(),
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = seatOpen) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
            )
            ExposedDropdownMenu(
                expanded = seatOpen,
                onDismissRequest = { seatOpen = false },
            ) {
                seatChoices.forEach { (kind, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            seat = kind
                            seatOpen = false
                        },
                    )
                }
            }
        }
    }

    Text(SetupCasoACopy.A_CATALOG_NAME_SUB, fontWeight = FontWeight.SemiBold)
    OutlinedTextField(
        value = catalogName,
        onValueChange = { catalogName = it },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Text(SetupCasoACopy.A_DEVICE_NAME_SUB, fontWeight = FontWeight.SemiBold)
    OutlinedTextField(
        value = deviceLabel,
        onValueChange = { deviceLabel = it },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )

    state.errorMessage?.let {
        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
            Text(SetupCasoACopy.A_CANCEL)
        }
        Button(
            onClick = { onConfirm(selected, seat, catalogName, deviceLabel) },
            modifier = Modifier.weight(1f),
        ) {
            Text(SetupCasoACopy.A_CONFIRM)
        }
    }
}

@Composable
fun SetupCasoASedeStep(
    state: CatalogSeatWizardUiState,
    onActivate: () -> Unit,
    onBack: () -> Unit,
) {
    SetupGuidePrintRow()
    Text(
        text = SetupCasoACopy.B_TITLE,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    state.errorMessage?.let {
        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
    Button(
        onClick = onActivate,
        enabled = !state.busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(SetupCasoACopy.B_ACTIVATE)
    }
    OutlinedButton(
        onClick = onBack,
        enabled = !state.busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(SetupCasoACopy.B_BACK)
    }
}

@Composable
fun SetupCasoAFontiStep(
    state: CatalogSeatWizardUiState,
    onPickFolder: () -> Unit,
    onSaveFonte: () -> Unit,
) {
    val device = state.setupPlan.deviceLabel.ifBlank { state.deviceModel }
    SetupGuidePrintRow()
    Text(
        text = SetupCasoACopy.C_TITLE,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    Text(SetupCasoACopy.instanceLine(device), fontWeight = FontWeight.Medium)
    if (state.pendingF7SourceLabel.isNotBlank()) {
        Text(state.pendingF7SourceLabel, style = MaterialTheme.typography.bodyMedium)
    }
    state.statusMessage?.takeIf { it.isNotBlank() }?.let {
        Text(it, style = MaterialTheme.typography.bodySmall)
    }
    state.errorMessage?.let {
        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
    if (state.errorMessage == SetupCasoACopy.C_SAME_FOLDER) {
        Text(SetupCasoACopy.C_PICK_ANOTHER, style = MaterialTheme.typography.bodySmall)
    }
    OutlinedButton(
        onClick = onPickFolder,
        enabled = !state.busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(SetupCasoACopy.C_PICK)
    }
    Button(
        onClick = onSaveFonte,
        enabled = !state.busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(SetupCasoACopy.C_SAVE)
    }
}

@Composable
fun SetupCasoASummaryStep(
    state: CatalogSeatWizardUiState,
    online: Boolean,
    sourceFolder: String,
    onContinue: () -> Unit,
    onModify: () -> Unit,
    onCancel: () -> Unit,
    onConfirmCancel: () -> Unit,
    onDismissCancel: () -> Unit,
) {
    val catalog = state.setupPlan.catalogName.ifBlank { state.catalogName }
    val device = state.setupPlan.deviceLabel.ifBlank { state.deviceModel }
    SetupGuidePrintRow()
    Text(
        text = SetupCasoACopy.D_TITLE,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    Text(SetupCasoACopy.D_CREATED, style = MaterialTheme.typography.bodyMedium)
    Text(SetupCasoACopy.catalogRow(catalog))
    Text(SetupCasoACopy.seatRow(device, online))
    Text(SetupCasoACopy.devicesRow(device, online))
    if (sourceFolder.isNotBlank()) {
        Text(SetupCasoACopy.sourcesRow(sourceFolder, device, online))
    }
    Text(SetupCasoACopy.D_DONE, style = MaterialTheme.typography.bodyMedium)
    Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
        Text(SetupCasoACopy.D_CONTINUE)
    }
    OutlinedButton(onClick = onModify, modifier = Modifier.fillMaxWidth()) {
        Text(SetupCasoACopy.D_MODIFY)
    }
    OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
        Text(SetupCasoACopy.D_CANCEL)
    }
    if (state.showCasoACancelDialog) {
        AlertDialog(
            onDismissRequest = onDismissCancel,
            title = { Text(SetupCasoACopy.D_CANCEL_TITLE) },
            text = { Text(SetupCasoACopy.D_CANCEL_BODY) },
            confirmButton = {
                TextButton(onClick = onConfirmCancel) { Text(SetupCasoACopy.D_YES) }
            },
            dismissButton = {
                TextButton(onClick = onDismissCancel) { Text(SetupCasoACopy.D_NO) }
            },
        )
    }
}

fun isCasoAWizardStep(state: CatalogSeatWizardUiState): Boolean {
    if (!state.setupV15b) return false
    return when (state.step) {
        WizardStep.P_IN,
        WizardStep.W1_CONFIRM,
        WizardStep.F7_SOURCES,
        WizardStep.P_SUM,
        -> state.selectedKind == com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind.LOCAL_DEVICE ||
            state.step == WizardStep.P_IN
        else -> false
    }
}
