package com.renatizzi.photovideomanager.ui.hub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.renatizzi.photovideomanager.domain.device.PcAskChoice
import com.renatizzi.photovideomanager.domain.setup.SetupInstanceKind
import com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog
import com.renatizzi.photovideomanager.domain.setup.SetupPlanInstance
import com.renatizzi.photovideomanager.domain.setup.SetupResourceStatus

@Composable
fun SetupPinStep(
    state: CatalogSeatWizardUiState,
    onInizia: () -> Unit,
    onCompleta: () -> Unit,
    onCancel: () -> Unit,
) {
    val hasResume = state.canResumeDraft || state.setupPlan.suspensionA
    Text(
        text = if (hasResume) SetupMessageCatalog.MSG_IN_01 else SetupMessageCatalog.MSG_IN_02,
        style = MaterialTheme.typography.bodyMedium,
    )
    if (hasResume) {
        Button(onClick = onCompleta, modifier = Modifier.fillMaxWidth()) {
            Text(SetupMessageCatalog.ACTION_COMPLETA)
        }
    }
    Button(onClick = onInizia, modifier = Modifier.fillMaxWidth()) {
        Text(SetupMessageCatalog.ACTION_INIZIA)
    }
    TextButton(onClick = onCancel) { Text(SetupMessageCatalog.ACTION_ANNULLA) }
}

@Composable
fun SetupF1Step(
    state: CatalogSeatWizardUiState,
    onAdd: (SetupInstanceKind) -> Unit,
    onLabel: (String, String) -> Unit,
    onRemove: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    onPcAsk: (PcAskChoice, String?) -> Unit,
) {
    Text(text = "F1 — Quali dispositivi userai?", fontWeight = FontWeight.SemiBold)
    state.setupPlan.instances.forEach { inst ->
        InstanceRow(inst, onLabel = { onLabel(inst.id, it) }, onRemove = { onRemove(inst.id) })
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { onAdd(SetupInstanceKind.LOCAL) }) {
            Text("+ Locale")
        }
        OutlinedButton(onClick = { onAdd(SetupInstanceKind.PC) }) {
            Text("+ PC")
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { onAdd(SetupInstanceKind.NAS) }) {
            Text("+ NAS")
        }
        OutlinedButton(onClick = { onAdd(SetupInstanceKind.CLOUD) }) {
            Text("+ Cloud")
        }
    }
    state.errorMessage?.let {
        Text(it, color = MaterialTheme.colorScheme.error)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onBack) { Text("Indietro") }
        Button(onClick = onContinue) { Text("Continua") }
    }
    if (state.showPcAsk) {
        AlertDialog(
            onDismissRequest = { onPcAsk(PcAskChoice.CANCEL, null) },
            title = { Text("PC") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(SetupMessageCatalog.MSG_F1_PC_ASK_01)
                    state.setupPlan.pcInstances().forEach { pc ->
                        TextButton(onClick = { onPcAsk(PcAskChoice.EXISTING_SLOT, pc.id) }) {
                            Text("${SetupMessageCatalog.ACTION_PC_GIA_CENSITO}: ${pc.label}")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onPcAsk(PcAskChoice.DISTINCT_PC, null) }) {
                    Text(SetupMessageCatalog.ACTION_PC_DISTINTO)
                }
            },
            dismissButton = {
                TextButton(onClick = { onPcAsk(PcAskChoice.CANCEL, null) }) {
                    Text(SetupMessageCatalog.ACTION_ANNULLA)
                }
            },
        )
    }
}

@Composable
private fun InstanceRow(
    inst: SetupPlanInstance,
    onLabel: (String) -> Unit,
    onRemove: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text("${inst.kind.name}: ${inst.label.ifBlank { "(senza nome)" }}")
        OutlinedTextField(
            value = inst.label,
            onValueChange = onLabel,
            label = { Text("Etichetta") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        TextButton(onClick = onRemove) { Text("Rimuovi") }
    }
}

@Composable
fun SetupF2Step(
    state: CatalogSeatWizardUiState,
    onSelect: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    Text(text = "F2 — Dove tenere il Catalogo?", fontWeight = FontWeight.SemiBold)
    Text(
        "La sede non diventa automaticamente una Fonte.",
        style = MaterialTheme.typography.bodySmall,
    )
    state.setupPlan.instances.forEach { inst ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = state.setupPlan.seatInstanceId == inst.id,
                onClick = { onSelect(inst.id) },
            )
            Text("${inst.label.ifBlank { inst.kind.name }} (${inst.kind.name})")
        }
    }
    state.errorMessage?.let {
        Text(it, color = MaterialTheme.colorScheme.error)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onBack) { Text("Indietro") }
        Button(onClick = onContinue) { Text("Continua") }
    }
}

@Composable
fun SetupCheckpointStep(
    title: String,
    busy: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onCancel: () -> Unit,
) {
    Text(title, fontWeight = FontWeight.SemiBold)
    if (busy) {
        Text("Salvataggio in corso…")
    }
    error?.let {
        Text(it, color = MaterialTheme.colorScheme.error)
        Button(onClick = onRetry) { Text("Riprova") }
        TextButton(onClick = onCancel) { Text(SetupMessageCatalog.ACTION_ANNULLA) }
    }
}

@Composable
fun SetupF4Step(
    state: CatalogSeatWizardUiState,
    onCatalogName: (String) -> Unit,
    onDeviceLabel: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    Text("F4 — Dati comuni", fontWeight = FontWeight.SemiBold)
    OutlinedTextField(
        value = state.setupPlan.catalogName.ifBlank { state.catalogName },
        onValueChange = onCatalogName,
        label = { Text("Nome Catalogo") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
    )
    OutlinedTextField(
        value = state.setupPlan.deviceLabel.ifBlank { state.deviceModel },
        onValueChange = onDeviceLabel,
        label = { Text(SetupMessageCatalog.MSG_F4_LABEL_01) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
    )
    state.errorMessage?.let {
        Text(it, color = MaterialTheme.colorScheme.error)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onBack) { Text("Indietro") }
        Button(onClick = onContinue) { Text("Continua") }
    }
}

@Composable
fun SetupF5Step(
    state: CatalogSeatWizardUiState,
    onNasHost: (String) -> Unit,
    onNasShare: (String) -> Unit,
    onNasUser: (String) -> Unit,
    onPcFolder: (String) -> Unit,
    onBranch: (String) -> Unit,
    onMarkC2: () -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val seat = state.setupPlan.seatInstance()
    Text("F5 — Dettagli sede", fontWeight = FontWeight.SemiBold)
    when (seat?.kind) {
        SetupInstanceKind.LOCAL -> {
            Text("Sede su questo dispositivo. Nessuna Fonte locale automatica.")
        }
        SetupInstanceKind.PC -> {
            Text("Ramo PC (B1 / B2 / B3):")
            Row {
                OutlinedButton(onClick = { onBranch("B1") }) { Text("B1 già usabile") }
                OutlinedButton(onClick = { onBranch("B2") }) { Text("B2 share pronta") }
                OutlinedButton(onClick = { onBranch("B3") }) { Text("B3 USB") }
            }
            Text("Selezionato: ${state.setupPlan.seatBranch.ifBlank { "(nessuno)" }}")
            if (state.setupPlan.seatBranch == "B2") {
                Text(SetupMessageCatalog.MSG_PC_B2_01, style = MaterialTheme.typography.bodySmall)
                Text(SetupMessageCatalog.MSG_PC_B2_02, style = MaterialTheme.typography.bodySmall)
            }
            OutlinedTextField(
                value = state.setupPlan.pcFolderPath.ifBlank { state.folderPath },
                onValueChange = onPcFolder,
                label = { Text("Cartella Windows (opz.)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Text(SetupMessageCatalog.MSG_F5_PWD_01, style = MaterialTheme.typography.bodySmall)
        }
        SetupInstanceKind.NAS -> {
            OutlinedTextField(
                value = state.setupPlan.nasHost,
                onValueChange = onNasHost,
                label = { Text("Host") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = state.setupPlan.nasShare,
                onValueChange = onNasShare,
                label = { Text("Share") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = state.setupPlan.nasUser,
                onValueChange = onNasUser,
                label = { Text("Utente") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Text(SetupMessageCatalog.MSG_F5_PWD_01, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onBranch("C1") }) { Text("C1 pronto") }
                OutlinedButton(onClick = onMarkC2) { Text("C2 predisposizione esterna") }
            }
            if (seat.status == SetupResourceStatus.BLOCKED_EXTERNAL) {
                Text(
                    SetupMessageCatalog.MSG_NAS_C2_01,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        SetupInstanceKind.CLOUD -> {
            // Honesty: sede Cloud fuori Blocco 1 (T8); testo Registro MSG-CLD-01.
            Text(
                "La sede su Cloud non è ancora disponibile in questa versione. Scegli Questo dispositivo, PC o Disco di rete.",
            )
        }
        null -> Text(SetupMessageCatalog.MSG_F2_01)
    }
    state.errorMessage?.let {
        Text(it, color = MaterialTheme.colorScheme.error)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onBack) { Text("Indietro") }
        Button(
            onClick = onContinue,
            enabled = seat?.kind != SetupInstanceKind.CLOUD &&
                seat?.status != SetupResourceStatus.BLOCKED_EXTERNAL,
        ) {
            Text("Continua")
        }
    }
}

@Composable
fun SetupF7SourcesStep(
    state: CatalogSeatWizardUiState,
    onSkipToSum: () -> Unit,
    onExitA: () -> Unit,
) {
    Text("F7 — Fonti", fontWeight = FontWeight.SemiBold)
    Text(SetupMessageCatalog.MSG_LOC_02)
    Text(SetupMessageCatalog.MSG_ACQ_NOAUTO_01, style = MaterialTheme.typography.bodySmall)
    // MSG-ACQ-FILTER-01 = policy (incomplete assenti); nessun badge testuale obbligatorio.
    Button(onClick = onSkipToSum, modifier = Modifier.fillMaxWidth()) {
        Text("Vai al riepilogo")
    }
    TextButton(onClick = onExitA) {
        Text(SetupMessageCatalog.ACTION_ESCI_A)
    }
}

@Composable
fun SetupSummaryStep(
    state: CatalogSeatWizardUiState,
    onExitA: () -> Unit,
    onExitB: () -> Unit,
    onDone: () -> Unit,
    onGoAcquire: () -> Unit,
) {
    Text("Riepilogo Setup", fontWeight = FontWeight.SemiBold)
    Text(SetupMessageCatalog.MSG_SUM_01)
    state.completedSeat?.let {
        Text("Sede: ${it.displayLabel.ifBlank { it.kind.name }}")
    }
    Text("Istanze pianificate: ${state.setupPlan.instances.size}")
    Button(onClick = onGoAcquire, modifier = Modifier.fillMaxWidth()) {
        Text("Vai ad Acquisisci")
    }
    OutlinedButton(onClick = onExitA, modifier = Modifier.fillMaxWidth()) {
        Text(SetupMessageCatalog.ACTION_ESCI_A)
    }
    OutlinedButton(onClick = onExitB, modifier = Modifier.fillMaxWidth()) {
        Text(SetupMessageCatalog.ACTION_CHIUDI_B)
    }
    TextButton(onClick = onDone) { Text("Chiudi") }
}
