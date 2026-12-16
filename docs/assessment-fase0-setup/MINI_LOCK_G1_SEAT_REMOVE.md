# MINI-LOCK G1 — Protezione sede su `removeSource`

**Stato:** **T0/P0 FORMALMENTE COMPLETATO** (Renato 15/12/2026) — branch `cursor/t0-g1-seat-remove-dbff` / commit codice `7f7abee` (`0.16.112-preview` / 153)  
**ML2:** scelta **B** (fallback UI generico; MSG-SEATSRC-BLOCK-01 non anticipato)  
**Chiusura:** `T0_P0_CHIUSURA_FORMALE.md` · esito `T0_G1_ESITO_IMPLEMENTAZIONE.md` · prova grant `T0_G1_PROVA_GRANT_SAF.md`  
**Data:** 15 dicembre 2026 (Europe/Rome)  
**Decisione abilitante:** R4 · ML1 · ML2-B  
**PDF (lettura tablet):** `docs/assessment-fase0-setup/MINI_LOCK_G1_SEAT_REMOVE.pdf` · `/opt/cursor/artifacts/MINI_LOCK_G1_SEAT_REMOVE.pdf`  
**Requisiti:** Nota Integrata v5.5 · V1.4 D-SEATSRC / **D-SEATSRC2** · V1.5b · assessment G1  
**Tranche:** **T0** ≡ roadmap **P0** (sicurezza sede)

---

## 1. Perimetro (IN / OUT)

### IN scope (solo questo)

1. Blocco **funzionale** di `SourceRegistry.removeSource` quando la `StorageLocation` candidata coincide con la **sede Catalogo attiva** (`CatalogSeat.treeUri`).
2. Nessun `releasePersistableUriPermission` né `deleteStorageLocation` in quel caso.
3. Propagazione dell’errore alle UI già esistenti che chiamano `CatalogFacade.removeSource` (`CensusViewModel`, `ArchiveSourcesViewModel`) senza redesign.
4. Test automatici unitari del blocco (T04c) e del percorso consentito (T04d) per quanto riproducibile in JVM.
5. Documentazione esiti e criteri di accettazione T0/P0.

### OUT of scope (esplicitamente)

- Registro messaggi completo / Fase 2 / LOCK generale Setup V1.5b.
- Modello L0 / PC-ASK / F1–F7 UI (T1+).
- Dedup registrazione sede=Fonte, etichette Acquisisci, filtri incomplete (T5).
- Cambio sede assistito completo (T04e end-to-end UI) — solo nota di non-regressione se già possibile oggi.
- Modifica testi in `REGISTRO_UFFICIALE_MESSAGGI.md` o `strings.xml` **senza** approvazione del messaggio.
- Refactor `matchesCatalogSeatTree` (uso etichette Acquisisci) oltre a quanto strettamente necessario per **non** riusarlo come guard.
- DeviceRegistry, WizardDraftStore, Room schema, script Windows, CIFS nativo.

---

## 2. Situazione codice (evidenza)

File: `app/src/main/java/.../application/SourceRegistry.kt` — `removeSource`:

- Blocca solo `PERSONAL_LOCATION_ID`.
- Per `SAF_TREE`: rilascia sempre il grant persistente, poi elimina location/archive e purge orfani.
- **Nessun** confronto con `CatalogSeat.treeUri`.

Call chain: UI → `CatalogFacade.removeSource` → `SourceRegistry.removeSource`.

Esiste `matchesCatalogSeatTree(...)` nello stesso file, usato per **etichette / matching PC** in Acquisisci. **Non è idoneo** come guard D-SEATSRC2 perché:

| Problema | Effetto se riusato come guard |
|----------|-------------------------------|
| Richiede `hasPcSeatContext()` | Sede **locale / NAS / Cloud** non protetta |
| Heuristiche share / displayName / hub `MediaManager` | Falsi positivi (blocca fonti non sede) |
| Confronta anche discendenti / share | Più ampio del requisito «URI/canonical key = sede» |

Requisito V1.4 §4: confrontare URI / canonical key con **`CatalogSeat.treeUri`**; protezione **funzionale**, non solo UI.

---

## 3. Analisi impatti

| Componente | Impatto | Rischio |
|------------|---------|---------|
| `SourceRegistry.removeSource` | Guard + early return / throw tipizzato | Principale |
| `CatalogFacade` | Trasparente se eccezione/result propagato | Basso |
| `CensusViewModel` / `ArchiveSourcesViewModel` | Già `onFailure` → `error.message` | Basso (testo UI) |
| `CatalogSeatStore` / hub | Nessuna scrittura | Nessuno se guard corretta |
| Grant SAF sede | Deve restare intatto sul blocco | Critico se bug |
| DeviceRegistry / bozza | Nessuno | — |
| Acquisisci list/census | Nessuna modifica T0 | Regressione da verificare |
| Test esistenti `SourceRegistryPcSeatMatchTest` | Non devono rompersi (etichette) | Medio se si tocca matching |

**Effetti collaterali da evitare:** usare euristiche etichetta; rilasciare grant «perché coincidente per nome share»; cancellare bozza/profili.

---

## 4. Soluzione proposta (post-approvazione mini-LOCK)

### 4.1 Regola

Prima di qualsiasi release/delete in `removeSource(locationId)`:

1. Caricare `StorageLocation`.
2. Se `adapterKind == SAF_TREE` **e** la sede attiva ha `treeUri` non vuoto:
   - se `sameSeatTree(location.opaqueLocator, seat.treeUri)` → **bloccare**.
3. `sameSeatTree` = uguaglianza stringa normalizzata **oppure** `SafTreeIdentity.sameTree` (canonical), **senza** euristiche displayName/share/hub.
4. Sede `LOCAL_DEVICE` / `NETWORK_NAS` / `CLOUD_DRIVE` / `PC_NOTEBOOK`: stessa regola se `treeUri` presente.
5. Sede senza `treeUri` (non configurata / solo kind): nessun blocco G1 su quell’URI (nessuna sede tree da proteggere).
6. `PERSONAL_LOCATION_ID`: resta non rimovibile (già oggi).

### 4.2 Forma errore (applicazione)

- Preferibile: eccezione tipizzata o result sealed (es. `SeatProtectedRemoval`) con **codice** stabile `MSG-SEATSRC-BLOCK-01`.
- Layer applicazione **non** deve dipendere dal copy UI.

### 4.3 UI / messaggio

| ID | Condizione | Schermata | Tipo | Azioni attese | Effetto |
|----|------------|-----------|------|---------------|---------|
| **MSG-SEATSRC-BLOCK-01** | `removeSource` su location = URI sede | Acquisisci / Configura fonti (call site esistenti) | Errore / blocco | Chiudi senza rimozione | Grant e seat intatti |

- Testo proposto già in `docs/processo-censimento-v14/REGISTRO_UFFICIALE_MESSAGGI.md` (§F) — stato **DA APPROVARE**.
- **Questo mini-LOCK non inventa copy** e **non** modifica il Registro.
- Per T0, a scelta di Renato in approvazione:
  - **A)** approvare contestualmente solo MSG-SEATSRC-BLOCK-01 (testo Registro preliminare) per uso in T0; oppure  
  - **B)** in T0 mostrare solo identificativo/codice tecnico / messaggio generico già gestito da `onFailure`, e copy definitivo dopo Fase 2 Registro.

### 4.4 Cosa non fare in T0

- Non rimuovere la Fonte=sede «di nascosto» cambiando solo etichetta.
- Non implementare wizard cambio sede.
- Non ampliare il matching a «stesso dispositivo» senza uguaglianza tree.

---

## 5. Tabella LOCK (accettazione misurabile)

| # | Osservazione / requisito | Risultato atteso | Fuori scope |
|---|--------------------------|------------------|-------------|
| G1-1 | `removeSource` su URI = sede attiva | Blocco; nessuna release grant; location ancora presente; seat invariata | Dialoghi redesign |
| G1-2 | `removeSource` su URI ≠ sede | Come oggi: rimozione + release grant di *quella* URI | — |
| G1-3 | Sede locale con treeUri coincidente | Stesso blocco di G1-1 | Auto-Fonte |
| G1-4 | Tentativo UI Acquisisci / ArchiveSources | Utente vede errore; nessuna «Sorgente rimossa» di successo | Copy non approvato |
| G1-5 | Clear bozza wizard | Invariato; non tocca seat/sources | — |

---

## 6. Test obbligatori e regressione

### Accettazione T0 (obbligatori per chiudere la tranche)

| ID | Caso | Atteso | Tipo | In T0 |
|----|------|--------|------|-------|
| **T04c** | `removeSource` URI = sede | Bloccata; seat + grant sede intatti | I (unit + dove possibile) | **Obbligatorio** |
| **T04d** | `removeSource` URI ≠ sede | Consentita; sede intatta | I+R | **Obbligatorio** |

### Collegati ma **non** criterio done di T0 (restano su T5 / sede completa)

| ID | Note | Tranche done |
|----|------|--------------|
| T04a, T04b, T04f | Path distinti / stesso tree / probe | **T5** (e sede attiva) |
| T04e | Cambia sede poi rimuovi ex path | **T5** (richiede flusso cambio sede stabile) |

### Regressione minima T0

- Unit esistenti: `SourceRegistryPcSeatMatchTest`, `PcCatalogSeatGateTest`, `AcquisisciKnownDevicesTest` (nessuna rottura etichette).
- Manuale lab agente (no telefono personale come primo collaudo): sede PC o locale con tree; tenta remove Fonte coincidente → blocco; remove altra Fonte → ok; `probeWritable` / reachability sede ancora ok.
- Non dichiarare superato un test non eseguito.

### Criteri «completato» T0

Distinzione obbligatoria:

| Stato | Significato per T0 |
|-------|-------------------|
| Documentato | Questo mini-LOCK |
| Implementato | Guard in codice (solo dopo OK Renato) |
| Testato | T04c/T04d eseguiti con esito registrato |
| Formalmente completato | Renato conferma chiusura T0/P0 |

---

## 7. Rollback

1. Revert del commit/PR della sola guard T0 (branch dedicato consigliato: `cursor/…-g1-seat-remove-dbff`).
2. Nessuna migration DB prevista → rollback = ripristino binario/comportamento precedente.
3. Se introdotto feature flag `setup.g1.seatRemoveGuard` (opzionale): spegnimento senza revert; **non obbligatorio** se il diff resta &lt; ~30 righe concentrate in `removeSource`.
4. Non «riparare» rilasciando di nuovo il grant in modo aggressivo post-revert: lo stato grant Android resta quello lasciato dall’ultimo successo remove.

---

## 8. Relazione con Registro, LOCK generale, P0–T0

```
R4 + approvazione QUESTO mini-LOCK  →  autorizza SOLO implementazione T0/P0
R3 + Registro approvato + LOCK Setup  →  autorizza T1…T8 / P1+
Approvazione roadmap (R2)             →  riferimento operativo; NON è LOCK codice
```

- **G1** = criticità; **T0** = tranche codice; **P0** = priorità roadmap: **stesso perimetro**.
- Mini-LOCK **non** sostituisce il LOCK generale Setup V1.5b.
- Completamento T04a–f pieno resta accettazione di **T5**, con T04c/d già verdi da T0.

---

## 9. Decisioni richieste a Renato (solo per sbloccare T0)

| # | Domanda | Default consigliato |
|---|---------|---------------------|
| **ML1** | Approvi questo mini-LOCK G1 come scritto? | **APPROVATO CON PRECISAZIONE** (15/12) |
| **ML2** | Copy UI T0: A o B? | **B** — fallback `Impossibile rimuovere la sorgente` |

Chiusura formale T0/P0: **registrata** (`T0_P0_CHIUSURA_FORMALE.md`). Limitazione grant OS device/emulator: registrata, non bloccante.

---

## 10. Conformità vincoli

| Vincolo | Rispetto in questo doc |
|---------|------------------------|
| No codice finché non approvi mini-LOCK | Sì |
| No modifica Registro / Nota / roadmap ufficiale Nota §7 | Sì |
| D-SEATSRC2 funzionale | Sì (soluzione proposta) |
| No password / no SMB nativo / no auto-merge PC | N/A (fuori perimetro) |

---

*Fine mini-LOCK G1. Attende ML1 (e ML2).*
