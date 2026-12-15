# Assessment architetturale Fase 0 — Setup iniziale e app

**Data:** 15 dicembre 2026 (Europe/Rome)  
**Build codice di riferimento (tree corrente):** `0.16.111-preview` (versionCode **152**)  
**Branch assessment:** `cursor/analisi-setup-v15-dbff` (+ base docs V1.4 / Nota v5.5)  
**PDF tablet:** `/opt/cursor/artifacts/ASSESSMENT_FASE0_COMPLETO.pdf`  
**Autorizzazione:** assessment + progetto tecnico + **proposta** roadmap — **nessuna modifica codice/layout/persistenza/roadmap ufficiale**  
**Freeze V1.5b:** registrato in `00_FREEZE_V1_5b.md`

Gerarchia: Nota **v5.5** > V1.4 > template F1–F7 > V1.5b (congelato) > questo assessment (non inventa requisiti).

---

## Deliverable 1 — Rapporto assessment architetturale

### 1.1 Architettura generale (Fatto)

| Layer | Package | Ruolo effettivo |
|-------|---------|-----------------|
| UI | `ui.*` | Compose; shell Home/Organizza/Componi/Utility; wizard `ui/hub/*`; Acquisisci `ui/census/*` |
| Application | `application.*` | `CatalogFacade`, `SourceRegistry`, `CatalogHubService`, Census/Acquisition/Dedup/Trash/Search services |
| Domain | `domain.*` | Modelli Catalogo, hub (`CatalogSeat`), device (`DeviceProfile`/`DeviceKind`), porte |
| Data / Adapters | `data.*` | Room CatalogStore; SAF adapters; `DeviceRegistry*`; `WizardDraftStore`; `CatalogSeatStore`; script Windows |
| DI | `di.AppContainer` | Wiring manuale |
| Porte | `domain/port` | `CatalogStore`, `StorageAdapter`, `PermissionGate`, `AuthPort` (`LocalTrustAuthPort`), `SyncPort` disabled |

**Valutazione:** separazione Domain/Application/Adapter **sostanzialmente rispettata**. Il dominio non parla SMB. Credenziali SMB non in bozza (`WizardDraftStore` commento esplicito «Nessuna password»). CIFS = app esterna + SAF.

### 1.2 Moduli funzionali — stato effettivo

| Area Nota | Codice | Maturità | Conformità doc |
|-----------|--------|----------|----------------|
| M02 Architettura | Layer stabili | Alta | OK |
| M03 Catalogo | Room + hub JSON | Media–alta | OK slice v1; FAMILY incompleto |
| M04 Storage | SAF/MediaStore; CIFS esterno | Media | OK vincolo no-SMB-nativo; NAS/Cloud incompleti |
| M05–M06 Acquisisci/Importa | Census + Acquisition | Media–alta | OK flusso unitario; gap Setup F1–F7 |
| M07 Dedup | Exact only | Media | OK (simili BL-11 chiuso) |
| M09 Ricerca | Base | Bassa–media | Parziale |
| M16 Cestino | Catalogo/app | Media | Non M16 pieno Archivio Condiviso |
| M18 Shell UI | Layout congelato v5.3 | Alta struttura | OK |
| BL-17 / H1 sede | Wizard W1–W4; USB-Only≈B3 | Media | **Gap vs V1.5b F1–F7** |
| Device Registry | F0–F3 migrati 0.16.106–111 | Media | **Gap L0/PC-ASK vs upsertByRootKey** |
| M08, M10–M15, M13–M14, M12, M19–M20 | Assenti/stub | — | Corretto non aperti |

### 1.3 Setup / Wizard — comportamento reale

- Macchina a stati: `WizardStep` in `CatalogSeatWizardViewModel` (S0, INTRO, W1, DEVICE_KNOWN, PC_*, W2_CIFS*, W2_PICK, W3, W4, DONE + molti `@Deprecated` legacy).
- Percorso dominante PC: **USB-Only** (script CONFIGURA → `DATI_CIFS.json` → Copia campi CIFS → SAF) ≈ ramo **B3**.
- B1 (device noto / URI esistente): parziale via `DEVICE_KNOWN` / `SetupKnownDeviceSteps`.
- B2 (share pronta senza script): non formalizzato come ramo V1.4.
- W3/W4: guide; completezza inferiore a W2.
- **Assente:** UI F1 censimento istanze, F2 sede tra istanze, F3/F6 checkpoint V1.4, F7-SRC post-sede come fase unica, sospensione A / chiusura B complete.

### 1.4 Identità L0/L1/L2

| Livello V1.4 | Codice attuale | Gap |
|--------------|----------------|-----|
| L0 profilo PC | `DeviceProfile.id` | Creato anche da `upsertByRootKey` senza PC-ASK |
| L1 connessione | `rootKey` CIFS su profilo | rootKey **identifica** il profilo → conflazione L0/L1 |
| L2 cartella | `lastTreeUri` / StorageLocation SAF | OK come locator; non modellato come figlio L1 |

`DeviceRegistry.upsertByRootKey` (`data/device/DeviceRegistry.kt`): nuovo `rootKey` → **nuovo profilo**. Seconda cartella stesso rootKey aggiorna lo stesso profilo (OK verso T08a parziale). **Manca** dialogo P-F1-PC-ASK e blocco creazione profilo senza slot (T08e).

### 1.5 Sede, Fonti, grant SAF

- Sede: `CatalogSeatStore` + `CatalogHubService.configureSeat` / `probeWritable` / reachability.
- Dual-write sede → Device Registry (`CatalogSeatStore`, LOCK F1/F3).
- Fonti: `SourceRegistry.registerSafFolder` + `takePersistableUriPermission`.
- Coincidenza sede/fonte: usata per **etichette/matching** (`matchesCatalogSeatTree`); **`removeSource` non blocca** se URI = sede — rilascia grant e cancella location (**discrepanza V1.4 D-SEATSRC2 / V1.5b**). Criticità **G1**.

### 1.6 Bozze e clear

- `WizardDraftStore.clear()` svuota solo prefs bozza (`pvm_wizard_draft`) — **non** tocca DeviceRegistry/Seat/Sources. Allineato a V1.4 sul punto «clear ≠ wipe identità», ma **mancano** stati sospensione A / chiusura B come prodotto completo (T16*).

### 1.7 CIFS

- Nessun client SMB in-app (conformità Nota).
- Pipeline: Intent verso CIFS DP; bundle `SetupCifsBundle`; lab `.settings` (D7: **fuori** freeze, evidenza tecnica acquisita).
- IP PC volatile (DHCP): rischio Host CIFS stale — operativo, non gap architetturale.

### 1.8 Multi-agent (valore)

Usati **4 explore** in parallelo (dominio/persistenza, UI/wizard, SAF/CIFS, test/roadmap) sotto coordinamento unico. Valore: copertura ampia senza modifiche concorrenti. Sintesi e decisioni restano centralizzate in questo documento.

---

## Deliverable 2 — Matrice di conformità (estratto)

| Requisito | Doc | Codice | Esito |
|-----------|-----|--------|-------|
| Local-first; no sync auto; no backend obbligatorio | Nota | SyncPort disabled; hub su azione | **OK** |
| No SMB nativo; CIFS esterno + SAF | Nota/V1.4 | Confermato | **OK** |
| No password in bozza | V1.4/V1.5b/D4 | WizardDraftStore | **OK** |
| Catalogo ≠ Archivio; Archivio ≠ Fonte | Nota v5.5 | Modello PERSONAL; Archivio Condiviso separato | **OK** lessicale codice da verificare in stringhe |
| F1–F7 primo avvio | V1.5b | Wizard W1–W4 | **KO** struttura |
| L0 + PC-ASK; no merge auto | V1.4/D3 | upsertByRootKey | **KO** |
| Sede non auto-Fonte | V1.4 | Separati ma UX non F7-SRC | **Parziale** |
| Sede=Fonte: blocco remove | V1.4 | removeSource senza guard | **KO** |
| B1/B2/B3 C1/C2 espliciti | V1.5b/D5 | Solo B3 forte; B1 parziale | **Parziale** |
| Sospensione A / chiusura B | V1.4 | Draft resume limitato | **Parziale** |
| Acquisisci solo Fonti usabili | V1.4 | Elenco StorageLocation ACTIVE | **Parziale** (no filtro «incomplete F1») |
| `.settings` in freeze | D7 | Lab fuori app | **N/A** (corretto escluso) |
| Test T02/T08/T15/T16/T20 | V1.4 | Non suite nominata | **Non eseguiti** come ID |

---

## Deliverable 3 — Registro gap / criticità

| ID | Gravità | Gap | Impatto | Intervento (post-LOCK) |
|----|---------|-----|---------|------------------------|
| **G1** | **Alta** | `removeSource` può rilasciare grant sede | Corruzione accesso Catalogo | Guard sede=URI prima di release/delete |
| **G2** | **Alta** | Nessun F1–F7 / PC-ASK | Non chiude Setup V1.5b | Tranche L0 poi UI (D3) |
| **G3** | **Alta** | rootKey → nuovo profilo | Duplicati PC / T08 fail | Bind obbligatorio a slot L0 |
| **G4** | **Media** | B2/C1/C2 incompleti vs B3 | Percorsi utente incompleti | Completare dopo L0+F1–F6 |
| **G5** | **Media** | A/B sospensione/chiusura incomplete | Ripresa inconsistente | Modello bozza + T16 |
| **G6** | **Media** | W3/W4 honesty incompleta | Falsa completezza | Completare o dichiarare non disponibile |
| **G7** | **Bassa** | Host IP DHCP | CIFS stale | Guida + DeviceRegistry refresh (no auto-merge) |
| **G8** | **Info** | Assessment 0.16.101 outdated vs 0.16.111 | Roadmap stale | Proposta roadmap (doc 11) |
| **G9** | **Info** | `.settings` | Integrazione rinviata | Tranche tecnica D7 |

---

## Deliverable 4 — Mappa dipendenze / componenti

```
P-IN / F1–F6 (nuovo)
  → DeviceRegistry (+ censusSlot) ← G2/G3
  → WizardDraftStore (checkpoint) ← G5
F7-SEAT
  → CatalogSeatStore → CatalogHubService
  → SAF (OpenDocumentTree) → SourceRegistry (opz.)
  → CIFS esterno (B2/B3/C1)
F7-SRC / Acquisisci
  → SourceRegistry ← G1
  → CensusService → AcquisitionService
Aggiorna Catalogo (H1)
  → CatalogHubService / fascicolo
```

**File ad alto impatto (tranche future):**  
`DeviceRegistry.kt`, `DeviceRegistryStore.kt`, `CatalogSeatStore.kt`, `WizardDraftStore.kt`, `CatalogSeatWizardViewModel.kt`, `CatalogSeatWizardScreen.kt`, `SourceRegistry.kt`, `CatalogFacade.kt`, `SetupKnownDeviceSteps.kt`, `AcquisisciKnownDevices.kt`, `PvmApp.kt`.

**Non toccare senza analisi:** Room schema Catalogo, Dedup/Trash, shell M18, script Windows ASCII (salvo tranche B3).

---

## Deliverable 5 — Sostenibilità soluzioni proposte

| Approccio | Valutazione |
|-----------|-------------|
| Estendere DeviceRegistry con slot L0 + PC-ASK; rootKey = L1 | **Sostenibile** — riusa store; evita secondo registry |
| Nuovo wizard F1–F7 accanto a W1–W4 senza spegnere B3 | **Sostenibile se** B3 diventa ramo F7-SEAT-PC-B3; legacy step deprecati non raggiungibili |
| Feature flag `setup.v15b` | Consigliato per rollback |
| Duplicare persistenza sede in bozza | **Da evitare** |
| Integrare `.settings` ora | **No** (D7) |
| Patch solo UI senza L0 | **No** (D3; debito T08) |

---

## Deliverable 6 — Piano implementazione per tranche (post Fase 2)

| Tranche | Obiettivo | Dipende da | Criterio done |
|---------|-----------|------------|---------------|
| **T0** | Guard G1 removeSource vs sede | LOCK | Unit + manuale sede=fonte |
| **T1** | Modello L0 + PC-ASK + API registry | Freeze+messaggi+LOCK; D3 | T08a–e, T02c–d unit/UI |
| **T2** | P-IN, F1–F6 UI + checkpoint | T1 | T02b; draft clear ≠ wipe |
| **T3** | F7-SEAT: Locale + B1 + B3 (riuso USB) | T2 | Attiva sede; probe |
| **T4** | F7-SEAT B2 + NAS C1/C2 honesty | T3 | Rami espliciti D5 |
| **T5** | F7-SRC + Acquisisci filtri + G1 completo | T3 | T04*, T20–22 |
| **T6** | Sospensione A / chiusura B | T2–T5 | T15, T16a–f |
| **T7** | (Opz.) `.settings` | D7 + T4 | Lab parity |
| **T8** | W3 Cloud minimo o «non disponibile» | T3 | Honesty Nota |

**Priorità:** T0→T1→T2→T3… Ogni tranche: gate REGOLE §9 prima del telefono.

---

## Deliverable 7 — Piano test e regressione

### Obbligatori V1.4 (da implementare/eseguire; oggi **non** suite ID)

T02b–d · T04a–f · T08a–e · T15 · T16a–f · T20–22.

### Esistenti (esempio; da rieseguire per baseline)

`DeviceRegistryTest`, `SourceRegistryPcSeatMatchTest`, `SetupKnownDeviceStepsTest`, `PcCatalogSeatGateTest`, `SetupCifsBundleTest`, `WizardStepChromeTest`, `AcquisisciKnownDevicesTest`, `Census*`, `Usb*`, ~57 test class totali.

### Aggiuntivi proposti

- G1: removeSource su URI sede → blocco, grant intatto.  
- Draft clear non cancella DeviceRegistry/Seat.  
- Due rootKey stesso slot L0 → un profilo.  
- Regressione: Acquisisci open, Importa, Pulisci/Cestino, Aggiorna Catalogo H1, USB-Only B3 E2E in lab agente quanto possibile.

### Rollback

Branch per tranche; flag; revert PR; non migrare DB DeviceRegistry senza backup export JSON profili.

**Regola:** test non eseguito ≠ superato.

---

## Deliverable 8 — Messaggi / controlli da approvare (solo ID)

Nessun testo definitivo. Eventi che richiederanno copy (Registro post-Fase 2):

| ID provvisorio | Condizione | Schermata | Tipo |
|----------------|------------|-----------|------|
| MSG-F1-01 | Continua senza istanze | F1 | Errore |
| MSG-F1-02 | Etichetta mancante multi-istanza | F1 | Errore |
| MSG-F1-PC-ASK-01 | Aggiungi PC con PC già presenti | P-F1-PC-ASK | Domanda |
| MSG-F2-01 | Nessuna sede | F2 | Errore |
| MSG-F4-01 | Dati comuni invalidi | F4 | Errore |
| MSG-SEAT-REMOVE-01 | Tentativo remove Fonte = sede | Acquisisci/Configura | Blocco |
| MSG-NAS-C2-BLOCKED | blocked_external | F7 NAS C2 | Avviso |
| MSG-EXIT-B-CONFIRM | Chiusura definitiva | Riepilogo | Conferma |

Riutilizzare ID già in V1.4/template quando coincidenti. **Non** modificare `REGISTRO_UFFICIALE_MESSAGGI.md` in questa fase.

---

## Deliverable 9 — Multi-agent

| Aspetto | Esito |
|---------|-------|
| Impiego | Sì, selettivo (4 explore paralleli) + sintesi centrale |
| Valore | Copertura dominio/UI/storage/test senza edit concorrenti |
| Limite | Nessuna decisione autonoma; nessun commit dagli explore |

Fasi 1–4: multi-agent solo se tranche indipendenti su file disgiunti; altrimenti agente unico.

---

## Deliverable 10 — Decisioni richieste a Renato (solo indispensabili)

| # | Decisione | Perché blocca | Esito 15/12 |
|---|-----------|---------------|-------------|
| **R1** | Approvare questo assessment Fase 0 e il piano tranche T0–T8? | Apre Fase 1 chiusura formale | **APPROVATO** (piano ≠ auth codice) |
| **R2** | Approvare la **proposta roadmap** come riferimento operativo? | Divieto di sostituzione autonoma Nota | **APPROVATO** (Nota §7 → N7 separato) |
| **R3** | Avvio Fase 2 Registro + LOCK generale? | Gate T1+ | **APPROVATO CON CONDIZIONE** (no codice da R3) |
| **R4** | Mini-LOCK G1 prima del Registro? | Riduce rischio G1 | **APPROVATO CON PERIMETRO** (solo doc; codice dopo ML1) |

Registro decisioni: `DECISIONI_R1_R4_15_12_2026.md`. Prossime: **ML1/ML2**, **F1-OK**, **N7** (`FASE1_PROGETTO_TECNICO.md`).

---

## Conformità incarico

| Vincolo | Rispetto |
|---------|----------|
| No codice / layout / persistenza | **Sì** |
| No sostituzione roadmap ufficiale | **Sì** (solo proposta) |
| Freeze V1.5b recepito | **Sì** (`00_FREEZE_V1_5b.md`) |
| No messaggi inventati | **Sì** |
| Fermarsi e attendere | **Sì** |

---

*Fine assessment Fase 0 (deliverable 1–10). Roadmap = documento separato 11.*
