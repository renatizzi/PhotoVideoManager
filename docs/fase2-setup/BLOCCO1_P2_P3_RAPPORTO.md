# Blocco 1 — Rapporto punto 2 (implementato) + punto 3 (proposta)

**Data:** 16 dicembre 2026 (Europe/Rome)  
**Branch:** `cursor/setup-blocco1-t1-t6-dbff`  
**Versione candidata:** `0.16.117-preview` / **158**  
**T7–T8:** non avviati · **APK telefono:** non installata  
**Punti 1 e 5:** non riaperti

PDF: `docs/fase2-setup/BLOCCO1_P2_P3_RAPPORTO.pdf` · `/opt/cursor/artifacts/BLOCCO1_P2_P3_RAPPORTO.pdf`

---

## 1. Esito

| # | Punto | Esito |
|---|-------|-------|
| 2 | Identità PC L0/L1 | **Implementato** — nessuna creazione automatica L0 da SAF; L1 solo con slot scelto; CANCEL senza profilo/Fonte |
| 3 | CIFS prima di SAF | **Proposta definitiva** (circolarità risolta in progetto) — **nessun codice**; attende OK |
| 1 / 4 / 5 | — | Invariati (L10 unit già OK; collaudo device residuo; Registro APPROVATO) |

---

## 2. Modifiche punto 2 — file

- `DeviceRegistry.kt` — `registerFromSafFolder`: PC senza `l0SlotId` → `MissingL0SlotException` (no auto L0)
- `DeviceRegistryStore.kt` — delega alla stessa policy
- `SourceRegistry.kt` — propaga `MissingL0SlotException` **prima** di creare Fonte; accetta `l0SlotId`
- `CatalogFacade.kt` — passa `l0SlotId`
- `CensusViewModel.kt` — PC-ASK post-SAF; CANCEL azzera pending senza Fonte
- `StaticPageMocks.kt` (Acquisisci) + `PvmApp.kt` — dialogo PC-ASK (MSG-PC-SLOT-01, azioni Registro)
- `DeviceRegistryL0Test.kt` — test di accettazione
- `app/build.gradle.kts` — 0.16.117 / 158

**Non modificati:** Registro testi/ID; Nota Integrata; roadmap; codice CIFS-gate (punto 3).

---

## 3. Commit e versione

- Commit: (vedi git log sul branch)  
- Versione: **0.16.117-preview** / **158**  
- PR: #66

---

## 4. Test

### Unit
`./gradlew :app:testDebugUnitTest` → **verde** (suite completa, 0 fail).

### Accettazione punto 2
- `registerFromSafFolder_firstPcWithoutSlot_throws_noProfile`
- `registerFromSafFolder_afterDistinctPc_bind_oneProfile`
- `registerFromSafFolder_cancelPath_pcAskCreatesNothing`
- `registerFromSafFolder_sameRootKey_updatesWithoutNewL0`
- T08e / T02c esistenti invariati

### Regressione pertinente
Device registry + Acquisisci known devices + RegisterSourceMessage — 0 fail.

### UI / SAF E2E
Non eseguiti (device assente) — residuo dichiarato al punto 4.

---

## 5. Residui

1. Collaudo UI/SAF su dispositivo (punto 4).  
2. Punto 3: codice bloccato fino a OK sulla proposta sotto / in `BLOCCO1_PUNTO3_CIFS_SAF_PROPOSTA.md`.

---

## 6. Proposta definitiva punto 3 (attende OK)

**Circolarità:** al primo collegamento non c’è URI → non si può pretendere un probe pre-SAF.

**Tre stati**

1. **Prima connessione** (nessun URI): verifica automatica **impossibile**. SAF **consentito** come atto di primo collegamento. Subito dopo il grant: `SafTreeStorageAdapter.availability()`; solo se AVAILABLE si materializza L2.
2. **Già configurata** (URI persistito): prima di aprire SAF → probe; se ≠ AVAILABLE → SAF bloccato + MSG Registro + CTA provider.
3. **Non raggiungibile / grant revocato:** stesso blocco del caso 2.

Niente checkbox. Helper CIFS resta preparazione UX, non esito verificabile.  
Dettaglio: `docs/fase2-setup/BLOCCO1_PUNTO3_CIFS_SAF_PROPOSTA.md`.

---

## 7. Stop

Attendo OK sulla proposta **punto 3** (e istruzioni collaudo device). Nessuna installazione APK, nessun T7–T8.
