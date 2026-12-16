# Rapporto Blocco 1 — Setup V1.5b T1–T6

**Data:** 15 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/fase2-setup/BLOCCO1_RAPPORTO_T1_T6.pdf` · `/opt/cursor/artifacts/BLOCCO1_RAPPORTO_T1_T6.pdf`  
**Branch:** `cursor/setup-blocco1-t1-t6-dbff`  
**HEAD:** `6c77f50`  
**Versione candidata:** `0.16.115-preview` / versionCode **156**  
**Base:** `cursor/lock-cifs-acquisisci-107-dbff`  
**T7–T8:** non eseguiti (non autorizzati)

## 1. Riepilogo implementazioni

| Tranche | Implementato |
|---------|--------------|
| **T1** | Slot L0 (`createCensusSlot`), bind L1 (`bindConnectionToSlot`), `resolvePcAsk`, `MissingL0SlotException` su PC senza slot; persistenza `connectionRootKeys` |
| **T2** | Flag `BuildConfig.SETUP_V15B`; P-IN → F1 → F2 → F3 → F4 → F5 → F6; piano in `WizardDraftStore`; copy Registro (`SetupMessageCatalog`); PC-ASK UI |
| **T3** | F7-SEAT Locale → path `W1_CONFIRM` esistente; dopo sede ok → F7-SRC; MSG-LOC; sede ≠ auto-Fonte |
| **T4** | Rami B1/B2/B3 e C1/C2 in F5; NAS C2 → `blocked_external` + MSG-NAS-C2-BLOCKED; Cloud honesty MSG-CLD-01 |
| **T5** | Filtro incomplete in `listSources` (T15); MSG-SEATSRC-BLOCK-01 su `SeatProtectedSourceRemoval` (G1 invariato) |
| **T6** | Exit A (bozza + Completa), Exit B (clear solo bozza), P-SUM; clear ≠ wipe registry/sede/Fonti |

## 2. File / componenti modificati (principali)

- `DeviceRegistry.kt`, `DeviceRegistryStore.kt`, `DeviceProfile.kt`, `PcAskChoice.kt`, `MissingL0SlotException.kt`
- `domain/setup/*` (modelli, codec, validator, catalogo messaggi)
- `WizardDraftStore.kt`, `SetupV15bSteps.kt`, `CatalogSeatWizardViewModel.kt`, `CatalogSeatWizardScreen.kt`, `WizardStepChrome.kt`
- `CatalogFacade.kt`, `PvmApp.kt`, `SourceRegistry.kt`, `CatalogSeatSourceGuard.kt`
- `app/build.gradle.kts` (`SETUP_V15B`, versionCode 156)
- Test: `DeviceRegistryL0Test`, `SetupPlanValidatorTest`, `SetupDraftIsolationTest`, `CatalogSeatSourceGuardTest`
- Docs: `00_APPROVAZIONE_F2_R_L.md`, LOCK stato APPROVATO, `BLOCCO1_AVANZAMENTO.md`

## 3. Commit e versione

| Commit | Contenuto | Versione |
|--------|-----------|----------|
| `4153bc8` | T1 L0/PC-ASK + flag + approvazione F2 | 0.16.113 / 154 |
| `6ea9974` | T2 P-IN…F6 (+ logica T3–T6 nel wizard) | 0.16.114 / 155 |
| `6c77f50` | T3–T6 Acquisisci/G1 copy/T15 + bump | **0.16.115 / 156** |

Rollback: spegnere `SETUP_V15B` o revert branch; T0 G1 (`7f7abee`) resta indipendente.

## 4. Esito test

- `./gradlew :app:testDebugUnitTest` → **275 test, 0 failure, 0 error, 0 skipped**
- Inclusi T1 (`DeviceRegistryL0Test` T08/T02c-d), T2 (`SetupPlanValidatorTest` T02b), T0/T5 G1 (`CatalogSeatSourceGuardTest` T04c/d + MSG), T6 logici (`SetupDraftIsolationTest`)
- Regressione suite unitaria completa: **OK**
- APK: `assembleDebug` **OK**
- CI GitHub sul branch: **verde** (check conclusi senza failure)

### Test V1.4 — copertura

| ID | Esito | Note |
|----|-------|------|
| T08a–e, T02c–d | OK unit | T1 |
| T02b | OK unit | T2 validator |
| T04c/d | OK unit | G1; copy MSG aggiornato T5 |
| T04a/b/e/f | Non E2E device | Richiedono SAF/OS; logica parziale in suite esistente |
| T20–22 | Non E2E device | Locale no auto-source garantito da flusso; collaudo telefono post-gate |
| T15 | OK unit logico + filtro `listSources` | |
| T16a–f | OK unit logico clear≠wipe | Kill-app / UI ripresa: da collaudo |

## 5. Criteri LOCK (L1–L10) — verifica

| # | Verifica |
|---|----------|
| L1 | OK — PC-ASK + no profilo da solo rootKey |
| L2 | OK — sequenza P-IN→F6; no password in bozza |
| L3 | OK — Locale via W1; B3 riusa filiera USB; no auto-Fonte |
| L4 | OK — rami B2/C1/C2; C2 blocked |
| L5 | OK — Fonti dopo sede; T15 filter; G1 + copy Registro |
| L6 | OK — A/B; clear solo draft |
| L7 | N/A — T7 non autorizzato |
| L8 | Parziale — MSG-CLD-01; T8 non eseguito |
| L9 | OK — `SetupMessageCatalog` da Registro approvato |
| L10 | OK unit — suite 275 verde |

## 6. Regressioni / anomalie e soluzioni

- Test legacy `DeviceRegistryTest` aggiornati: PC richiede slot prima di upsert
- `SeatProtectedSourceRemoval`: da message null (ML2-B) a MSG-SEATSRC-BLOCK-01 (Registro approvato / T5)
- Primo PC SAF senza slot: `registerFromSafFolder` crea L0+L1 (ponte finché F1 UI attiva)

## 7. Test non eseguiti

- Collaudo UI manuale su dispositivo/emulatore Compose (ambiente agent: unit + APK)
- Grant OS SAF end-to-end (già dichiarato residuo T0)
- T7 `.settings`, T8 Cloud pieno — **fuori Blocco 1**

## 8. Stabilità complessiva

**Buona per collaudo interno** su flusso flaggato V1.5b + regressione unitaria. Percorso legacy W1–W4 resta raggiungibile se `SETUP_V15B=false`. Rischio residuo: integrazione UI F7 con bozze USB lunghe e probe sede su rete reale.

## 9. APK candidata (non installata sul telefono)

`/opt/cursor/artifacts/MediaManager-0.16.115-preview-blocco1-candidate.apk`  
(~20.5 MB, debug signed)

**Stop:** in attesa valutazione Renato prima di T7–T8 o rilascio APK telefono.
