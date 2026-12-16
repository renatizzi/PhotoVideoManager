package com.renatizzi.photovideomanager.ui.hub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
    onConfirmPrima: (
        selected: Set<SetupInstanceKind>,
        seat: SetupInstanceKind,
        catalogName: String,
        deviceLabel: String,
    ) -> Unit = { _, _, _, _ -> },
) {
    val hasResume = state.canResumeDraft || state.setupPlan.suspensionA
    if (hasResume) {
        Text(
            text = SetupMessageCatalog.MSG_IN_01,
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(onClick = onCompleta, modifier = Modifier.fillMaxWidth()) {
            Text(SetupMessageCatalog.ACTION_COMPLETA)
        }
        TextButton(onClick = onCancel) { Text(SetupMessageCatalog.ACTION_ANNULLA) }
        return
    }

    // Pagina «Setup prima acquisizione» (PPTX / anteprima A2) — casi A/B.
    var selLocal by remember { mutableStateOf(true) }
    var selPc by remember { mutableStateOf(false) }
    var seatLocal by remember { mutableStateOf(true) }
    var catalogName by remember(state.catalogName) {
        mutableStateOf(state.catalogName.ifBlank { "MyMedia" })
    }
    var deviceLabel by remember(state.deviceModel) {
        mutableStateOf(
            state.deviceModel.ifBlank { state.setupPlan.deviceLabel }.ifBlank { "MyDevice" },
        )
    }

    Text(
        text = "Setup prima acquisizione",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    Text(
        text = "Censimento dei dispositivi e setup del Catalogo personale",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
    )
    Text(
        text = SetupMessageCatalog.MSG_IN_02,
        style = MaterialTheme.typography.bodyMedium,
    )

    Text("Dove hai le tue foto e i video", fontWeight = FontWeight.SemiBold)
    Text("Seleziona i dispositivi", style = MaterialTheme.typography.bodySmall)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = selLocal, onCheckedChange = { selLocal = it == true })
        Text("Questo dispositivo")
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = selPc,
            onCheckedChange = { checked ->
                selPc = checked == true
                if (checked != true) seatLocal = true
            },
        )
        Text("PC Windows")
    }

    Text("Dove vuoi tenere il Catalogo Personale?", fontWeight = FontWeight.SemiBold)
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(
            selected = seatLocal,
            onClick = { seatLocal = true },
            enabled = selLocal,
        )
        Text("Questo dispositivo")
    }
    if (selPc) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = !seatLocal,
                onClick = { seatLocal = true }, // casi A/B: sede solo Locale
                enabled = false,
            )
            Text("PC Windows (fuori scope A/B)")
        }
    }

    OutlinedTextField(
        value = catalogName,
        onValueChange = { catalogName = it },
        singleLine = true,
        label = { Text("Come vuoi chiamare il Catalogo?") },
        supportingText = { Text(SetupMessageCatalog.MSG_F4_01) },
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = deviceLabel,
        onValueChange = { deviceLabel = it },
        singleLine = true,
        label = { Text(SetupMessageCatalog.MSG_F4_LABEL_01) },
        modifier = Modifier.fillMaxWidth(),
    )

    state.errorMessage?.let {
        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
            Text(SetupMessageCatalog.ACTION_ANNULLA)
        }
        Button(
            onClick = {
                val selected = buildSet {
                    if (selLocal) add(SetupInstanceKind.LOCAL)
                    if (selPc) add(SetupInstanceKind.PC)
                }
                onConfirmPrima(
                    selected,
                    SetupInstanceKind.LOCAL,
                    catalogName,
                    deviceLabel,
                )
            },
            enabled = selLocal,
            modifier = Modifier.weight(1f),
        ) {
            Text("Conferma")
        }
    }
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
    onPickLocalSource: () -> Unit = {},
    onPickPcSource: () -> Unit = {},
    onOpenCifs: () -> Unit = {},
) {
    Text("F7 — Aggiungi Fonti", fontWeight = FontWeight.SemiBold)
    Text(SetupMessageCatalog.MSG_LOC_02)
    Text(SetupMessageCatalog.MSG_ACQ_NOAUTO_01, style = MaterialTheme.typography.bodySmall)
    state.statusMessage?.takeIf { it.isNotBlank() }?.let {
        Text(it, style = MaterialTheme.typography.bodySmall)
    }
    state.errorMessage?.let {
        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
    val hasLocal = state.setupPlan.instances.any { it.kind == SetupInstanceKind.LOCAL }
    val hasPc = state.setupPlan.instances.any { it.kind == SetupInstanceKind.PC }
    if (hasLocal) {
        Text("Istanza: Questo dispositivo", fontWeight = FontWeight.Medium)
        Button(onClick = onPickLocalSource, modifier = Modifier.fillMaxWidth()) {
            Text("Scegli cartella (Fonte locale)")
        }
    }
    if (hasPc) {
        Text("Istanza: PC Windows", fontWeight = FontWeight.Medium)
        Button(onClick = onPickPcSource, modifier = Modifier.fillMaxWidth()) {
            Text("Scegli cartella")
        }
        OutlinedButton(onClick = onOpenCifs, modifier = Modifier.fillMaxWidth()) {
            Text("Nuovo PC / Apri CIFS")
        }
    }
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
