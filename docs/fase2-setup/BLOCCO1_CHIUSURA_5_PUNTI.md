# Chiusura cinque punti Blocco 1 (post-valutazione)

**Data:** 16 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/fase2-setup/BLOCCO1_CHIUSURA_5_PUNTI.pdf` · `/opt/cursor/artifacts/BLOCCO1_CHIUSURA_5_PUNTI.pdf`  
**Branch:** `cursor/setup-blocco1-t1-t6-dbff`  
**Versione candidata:** `0.16.116-preview` / **157**  
**T7–T8:** non avviati · **APK telefono:** non installata

---

## 1. Esito dei cinque punti

| # | Punto | Esito | Note |
|---|-------|-------|------|
| 1 | L10 regressione | **Parziale** | Suite unitaria per area OK (vedi §4). Lab interattivo device **non eseguibile** (nessun `adb device` / emulatore in ambiente). |
| 2 | Identità L0/L1 | **In attesa OK** | Nessuna modifica codice. Proposta minima in §6. |
| 3 | CIFS prima di SAF | **In attesa OK** | Nessuna modifica codice. Proposta / limiti tecnici in §6. |
| 4 | Collaudo UI + SAF E2E | **Non eseguibile qui** | Nessun device/emulatore collegato. Residuo dichiarato. |
| 5 | Registro messaggi | **Fatto** | Catalogo T1–T6 allineato ai testi Registro; wiring punti critici; stato documentale **APPROVATO**. |

---

## 2. Modifiche e file (punto 5 + build)

- `SetupMessageCatalog.kt` — tutti gli ID T1–T6 con testo letterale Registro  
- `MissingL0SlotException.kt` → `MSG_PC_SLOT_01`  
- `SetupV15bSteps.kt` — MSG-PC-B2-01/02, MSG-NAS-C2-01; no testo inventato ACQ-FILTER  
- `CatalogSeatWizardViewModel.kt` — MSG-LOC-01/04, MSG-NAS-C2-01, validazione MSG-NAS-D1-01  
- `CensusViewModel.kt` — MSG-SRC-01/02/03/FAIL  
- `RegisterSourceMessageTest.kt` — allineato a MSG-SRC-*  
- `REGISTRO_MESSAGGI_SETUP_V15b_DA_APPROVARE.md` — stato **APPROVATO** (contenuti invariati)  
- `app/build.gradle.kts` — 0.16.116 / 157  

**Non modificati (in attesa OK):** `DeviceRegistryStore.registerFromSafFolder`, gate SAF/CIFS.

---

## 3. Commit e versione

- Commit chiusura: `5c34853` (+ eventuale fix conteggi L10)  
- Versione: **0.16.116-preview** / **157**  
- Branch: `cursor/setup-blocco1-t1-t6-dbff` · PR #66  
- APK candidata: `/opt/cursor/artifacts/MediaManager-0.16.116-preview-blocco1-candidate.apk`

---

## 4. Risultati test

### Unit (completo)
`./gradlew :app:testDebugUnitTest` → **275+ / 0 fail** (post-modifiche catalogo).

### Regressione L10 per area (unit in ambiente di sviluppo)

| Area LOCK | Classi / test | Fail |
|-----------|---------------|------|
| Acquisisci | 12 classi / 34 test | 0 |
| Importa | 1 classe / 2 test | 0 |
| Pulisci | 4 classi / 9 test | 0 |
| Cestino | 2 classi / 2 test | 0 |
| H1 (Catalogo/sede/guard) | 16 classi / 86 test | 0 |
| B3 (USB/CIFS setup) | 17 classi / 116 test | 0 |

Dettaglio classi: `/opt/cursor/artifacts/blocco1_l10_area_breakdown.log`

### UI Compose manuale
**Non eseguito** — `adb devices` vuoto; nessun emulatore disponibile nell’ambiente agente.

### SAF E2E
**Non eseguito** — stesso impedimento (richiede device + grant OS + CIFS provider).

---

## 5. Residui e motivazioni

1. **L10 lab device** (Acquisisci/Importa/Pulisci/Cestino/H1/B3 su telefono/emulatore): non eseguibile senza hardware; unit OK.  
2. **Punti 2 e 3:** codice non toccato; attendono approvazione delle proposte §6.  
3. **Punto 4:** collaudo UI/SAF da fare sul candidato 157 quando c’è device.  
4. **MSG-SEATSRC-01 / MSG-CK-REVAL-*** / alcuni MSG-PC-B1 in path probe legacy: presenti in catalogo; wiring completo dei rami probe F7 legacy resta legato al collaudo UI e alle proposte 2–3.

---

## 6. Proposte definitive (punti 2 e 3) — nessuna modifica finché non OK

### Punto 2 — Identità PC L0/L1 (minima)

**Obiettivo:** eliminare la creazione automatica L0+L1 in `registerFromSafFolder` quando `listPcSlots()` è vuoto.

**Come si impone lo slot L0 già censito**  
- In `DeviceRegistryStore.registerFromSafFolder`: per `PC_WINDOWS` senza `l0SlotId` e senza `rootKey` già noto → solo `throw MissingL0SlotException()` (anche se non esistono slot).  
- Nessun `createCensusSlot` implicito da SAF.

**PC non ancora censito selezionato da SAF**  
- `SourceRegistry.registerSafFolder` cattura `MissingL0SlotException`.  
- UI Acquisisci/Setup mostra **MSG-PC-SLOT-01** / PC-ASK (`EXISTING_SLOT` | `DISTINCT_PC` | `CANCEL`).  
- Solo dopo `resolvePcAsk` / scelta slot: `bindConnectionToSlot` o `registerFromSafFolder(..., l0SlotId=…)`.  
- Se nessun slot e utente sceglie «PC distinto»: prima `createCensusSlot` (F1/PC-ASK), poi bind.  
- Se `CANCEL`: nessuna Fonte/profilo creato; grant SAF già preso può restare (comportamento attuale OS), ma nessuna materializzazione L0.

**Garanzia PC-ASK senza duplicazioni**  
- Unico ingresso creazione L0 PC: `createCensusSlot` / `resolvePcAsk(DISTINCT_PC)` (F1 o dialogo post-SAF).  
- `upsertByRootKey` PC senza slot continua a lanciare.  
- Stesso `rootKey` → aggiorna profilo esistente (nessun secondo L0).

**File:** `DeviceRegistryStore.kt`, `SourceRegistry.kt`, UI Acquisisci/Setup che già usa `PcAskChoice`.  
**Test:** T08e (già), più: `registerFromSafFolder` primo PC senza slot → eccezione; dopo DISTINCT_PC + bind → 1 profilo.

---

### Punto 3 — Verifica CIFS prima di SAF

**Limite tecnico (dichiarato)**  
MediaManager **non** ha client SMB nativo. CIFS Documents Provider **non** espone API pubblica per leggere «connessione verificata» dalla sua lista. Quindi **non è possibile** un controllo automatico dello stato interno del provider su una connessione mai concessa via SAF.

**Controllo realmente verificabile (quando esiste già un grant)**  
- **Cosa:** `DocumentFile.fromTreeUri` / `SafTreeStorageAdapter.availability()` (+ opz. probeWritable) su un `treeUri` già persistito per quel `rootKey` / L2.  
- **Chi:** `SafTreeStorageAdapter` (o helper dedicato chiamato da ViewModel F7 B2/C1).  
- **Blocco SAF:** se availability ≠ AVAILABLE → non lanciare `OpenDocumentTree`; mostrare **MSG-PC-B1-01** / **MSG-NAS-CHECK-01** / **MSG-PC-B2-02** e CTA «Apri CIFS Documents Provider».

**Prima connessione (nessun URI ancora)**  
- Verifica automatica **impossibile** senza API provider.  
- Alternativa reale minima (non simulata):  
  1. Obbligo aprire CIFS Documents Provider (`NetworkDriveAssistant`).  
  2. SAF resta **disabilitato** finché non esiste almeno un tree URI CIFS già accessibile in lettura per lo slot (ottenuto da una connessione già usata) **oppure** finché non si completa il ramo che porta a un grant verificabile (B3 dopo import DATI_CIFS fornisce host ma non sostituisce il probe DocumentFile).  
  3. Al primo SAF riuscito, salvare L2 e da lì in poi usare solo il probe DocumentFile.

**Non proposto:** far spuntare un checkbox «ho verificato» come unica garanzia (già dichiarato insufficiente).

**File previsti (dopo OK):** `CatalogSeatWizardViewModel` (gate prima di picker su B2/C1), riuso `SafTreeStorageAdapter.availability`, messaggi Registro già in catalogo.

**Test accettazione (dopo OK):** con URI CIFS revocato → SAF bloccato + MSG; con URI leggibile → SAF consentito; senza URI → SAF non apre finché non c’è grant verificabile.

---

## 7. Stop

Attendo OK su proposte **2** e **3**, e istruzioni per collaudo device (punto 4 / residuo L10). Nessuna installazione APK telefono e nessun T7–T8.
