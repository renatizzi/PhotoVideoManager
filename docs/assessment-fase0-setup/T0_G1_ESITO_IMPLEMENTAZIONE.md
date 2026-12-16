# T0 / P0 — Esito implementazione Mini-LOCK G1

**Data:** 15 dicembre 2026 (Europe/Rome)  
**Build:** `0.16.112-preview` (versionCode **153**)  
**Branch:** `cursor/t0-g1-seat-remove-dbff`  
**Autorizzazione:** ML1 APPROVATO CON PRECISAZIONE · ML2 scelta **B**  
**PDF (lettura tablet):** `docs/assessment-fase0-setup/T0_G1_ESITO_IMPLEMENTAZIONE.pdf` · `/opt/cursor/artifacts/T0_G1_ESITO_IMPLEMENTAZIONE.pdf`  
**APK telefono:** **non rilasciata** (gate Renato: solo collaudo sviluppo)

---

## 1. Verifica call site UI (prima del codice)

| Call site | File | Comportamento effettivo |
|-----------|------|-------------------------|
| Acquisisci (primario) | `CensusViewModel.removeSource` | `onSuccess` → messaggio `Sorgente rimossa`; `onFailure` → `error.message ?: "Impossibile rimuovere la sorgente"`; snackbar via `PvmApp` `LaunchedEffect(censusState.message)` |
| Archive/Config fonti | `ArchiveSourcesViewModel.removeSource` | Stesso pattern `error.message ?: "Impossibile rimuovere la sorgente"` |

**ML2-B:** con `SeatProtectedSourceRemoval` (`message == null`) l’utente vede solo **«Impossibile rimuovere la sorgente»** — testo generico già presente nei due ViewModel. Nessun codice tecnico, nessun ID MSG, nessun testo Registro anticipato.

Navigazione primaria remove: `PvmApp` → `onRemoveSource = censusVm::removeSource`.

---

## 2. Diff (perimetro T0)

| File | Modifica |
|------|----------|
| `application/CatalogSeatSourceGuard.kt` | **Nuovo** — `isActiveSeatTree` (sameTree) + `SeatProtectedSourceRemoval` |
| `application/SourceRegistry.kt` | Guard in `removeSource` **prima** di release/delete |
| `CatalogSeatSourceGuardTest.kt` | T04c/T04d + ML2-B + contratto wiring |
| `app/build.gradle.kts` | versionCode 153 / `0.16.112-preview` |
| Questo esito + aggiornamento mini-LOCK | Documentazione |

**Non modificati:** DeviceRegistry, Wizard, Room, CIFS, `matchesCatalogSeatTree`, Registro messaggi, Nota, stringhe UI, ViewModel (nessun copy nuovo).

---

## 3. Comportamento implementato

1. Se location SAF e `catalogSeatTreeUri()` (sede **live**) coincide per URI/canonical key → `throw SeatProtectedSourceRemoval()`.
2. Nessun `releasePersistableUriPermission`, nessun `deleteStorageLocation` / delete archive / purge in quel caso.
3. Altrimenti percorso remove invariato.

---

## 4. Test eseguiti (ambiente sviluppo)

| Suite | tests | failures | errors |
|-------|------:|---------:|-------:|
| `CatalogSeatSourceGuardTest` | 8 | 0 | 0 |
| `SourceRegistryPcSeatMatchTest` | 6 | 0 | 0 |
| `PcCatalogSeatGateTest` | 6 | 0 | 0 |
| `AcquisisciKnownDevicesTest` | 6 | 0 | 0 |
| `SafTreeIdentityTest` | 10 | 0 | 0 |

Log: `/opt/cursor/artifacts/t0_unit_tests.log`  
`assembleDebug`: **BUILD SUCCESSFUL** — `/opt/cursor/artifacts/t0_assemble.log`

### Accettazione Mini-LOCK

| # | Criterio | Esito |
|---|----------|-------|
| G1-1 | Blocco URI=sede; no release/delete | **OK** (guard + throw prima di release; test T04c + contratto sorgente) |
| G1-2 | URI≠sede consentita | **OK** (T04d logica; percorso delete invariato) |
| G1-3 | Sede locale con treeUri | **OK** (usa `catalogSeatTreeUri` live, non solo PC) |
| G1-4 | UI senza copy nuovo | **OK** (fallback generico; ML2-B) |
| G1-5 | Clear bozza invariato | **N/A codice** — non toccato WizardDraftStore |
| T04c | remove URI=sede bloccata | **Eseguito OK** (unit guard + contratto) |
| T04d | remove URI≠sede | **Eseguito OK** (unit guard) |

**Limite onesto:** non eseguito test strumentato su device reale del grant Android `ContentResolver` (nessun emulatore SAF completo in questa sessione). La protezione è nel layer applicazione prima di qualsiasi release; il grant resta intatto perché la chiamata non viene raggiunta.

---

## 5. Rollback

1. Revert del commit su `cursor/t0-g1-seat-remove-dbff` (o chiusura PR).  
2. Nessuna migration DB.  
3. Ripristino: `SourceRegistry.removeSource` senza guard; rimuovere `CatalogSeatSourceGuard.kt` / test.

---

## 6. Stati

| Elemento | Documentato | Implementato | Testato | Formalmente completato |
|----------|:-----------:|:------------:|:-------:|:----------------------:|
| T0 / G1 guard | sì | sì | sì (unit + assemble + harness grant) | **sì** (Renato 15/12 — vedi `T0_P0_CHIUSURA_FORMALE.md`) |
| T1–T8 | no auth | no | no | no |

---

## 7. Chiusura

T0/P0 **formalmente completata**. Codice branch invariato. **Nessun** avvio T1–T8 senza Registro + LOCK generale.
