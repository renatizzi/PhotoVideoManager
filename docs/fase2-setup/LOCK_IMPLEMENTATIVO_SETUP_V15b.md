# LOCK implementativo generale — Setup iniziale V1.5b (T1–T8)

**Stato:** **DA APPROVARE** — nessuna implementazione T1–T8 finché Renato non approva esplicitamente questo LOCK **e** il Registro messaggi (o il sottoinsieme di ID necessario alla tranche)  
**Data:** 15 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/fase2-setup/LOCK_IMPLEMENTATIVO_SETUP_V15b.pdf` · `/opt/cursor/artifacts/LOCK_IMPLEMENTATIVO_SETUP_V15b.pdf`  
**Prerequisiti già chiusi:** Freeze V1.5b · Assessment Fase 0 (R1) · Roadmap operativa (R2) · Fase 1 · **T0/P0 G1 formalmente completata**  
**Base branch codice consigliata a implementazione:** integrare T0 (`cursor/t0-g1-seat-remove-dbff` @ `7f7abee`) sulla linea di sviluppo autorizzata  
**Build riferimento tree:** `0.16.112-preview` / 153 (T0) — le tranche successive avranno versionCode propri

---

## 1. Perimetro LOCK

### IN scope (dopo approvazione)

Implementazione Setup iniziale secondo V1.5b F1–F7 + Fonti + legame Acquisisci, per tranche **T1→T8** (T7 opzionale D7), allineate a roadmap operativa **P1** (e pezzi P3 per T8).

### OUT of scope (blocco totale se non in tabella)

- SMB/CIFS nativo in-app  
- Password in `WizardDraftStore` / bozza  
- Acquisizione automatica a fine Setup  
- Archivio come Fonte; sede auto-Fonte  
- Merge automatico PC su IP/hostname/rootKey  
- RAPIDA/GUIDATA come modalità autonome (D5)  
- Generatore `.settings` salvo autorizzazione D7 (T7)  
- Modifica Nota Integrata / roadmap ufficiale Nota §7 senza N7  
- Messaggi UI non presenti nel Registro **approvato**  
- Refactor Room Catalogo, Dedup, Trash, shell M18 oltre al minimo necessario  
- Riapertura decisioni D1–D7 / D-SEATSRC2 / L0

### Già chiuso fuori da questo LOCK

| Voce | Riferimento |
|------|-------------|
| T0 / P0 guard `removeSource` vs sede | Mini-LOCK G1 · `T0_P0_CHIUSURA_FORMALE.md` |

---

## 2. Architettura di soluzione (sintesi)

| Pilastro | Scelta |
|----------|--------|
| Layer | Conservare Domain / Application / Adapter; UI Compose wizard F1–F7 |
| Identità | DeviceRegistry + slot **L0**; rootKey = **L1**; path = **L2**; **PC-ASK** obbligatorio |
| Persistenza bozza | Solo `WizardDraftStore` (+ checkpoint); clear ≠ wipe registry/seat/sources |
| Sede | `CatalogSeatStore` + `CatalogHubService`; probe prima di «attivo» |
| Fonti | `SourceRegistry.registerSafFolder`; G1 già in `removeSource` |
| CIFS | Provider esterno + SAF; B3 riusa USB Only esistente |
| Feature flag | Consigliato `setup.v15b` per rollback UI |
| Messaggi | Solo ID Registro approvati |

---

## 3. Tabella LOCK (accettazione misurabile)

| # | Osservazione / requisito | Risultato atteso (misurabile) | Fuori scope |
|---|--------------------------|-------------------------------|-------------|
| L1 | L0 + PC-ASK | Aggiungi PC con PC già presenti → dialogo; «distinto» = nuovo slot; «già censito» = bind; nessun profilo da solo rootKey | Merge auto |
| L2 | F1–F6 | Sequenza P-IN→F6 con checkpoint; etichette multi-istanza; no password in bozza | RAPIDA/GUIDATA |
| L3 | F7-SEAT Locale/B1/B3 | Sede attiva solo dopo controlli; B3 = USB Only esistente; Locale ≠ auto-Fonte | `.settings` |
| L4 | F7-SEAT B2 + NAS C1/C2 | Rami espliciti; C2 = blocked_external; check CIFS prima di SAF | Client SMB |
| L5 | F7-SRC + Acquisisci | Fonti esplicite; sede=Fonte dedup; incomplete assenti (T15); G1 copy se approvata | Auto-acquisizione |
| L6 | Exit A/B | A = bozza ripresa; B = clear solo incomplete; persistenti intatti | Wipe DeviceRegistry |
| L7 | `.settings` (opz.) | Solo se D7 autorizzata; parity lab | Freeze funzionale |
| L8 | Cloud honesty | MSG-CLD-01 se non disponibile; nessun falso OK | M15 Backup |
| L9 | Messaggi | Solo copy Registro approvato; MSG-EXT-01 su grezzi | Inventare stringhe |
| L10 | Regressione | Acquisisci/Importa/Pulisci/Cestino/H1/B3 lab OK | Scope creep M08+ |

Colonne ammesse: solo queste. Nessuna riga inventata in implementazione.

---

## 4. Piano tranche T1–T8 (allineato P0–P5)

| T | P | Obiettivo | Dipende | File / componenti principali | Test accettazione obbligatori | Rollback |
|---|---|-----------|---------|------------------------------|-------------------------------|----------|
| **T0** | P0 | G1 removeSource | — | *chiusa* `SourceRegistry` + `CatalogSeatSourceGuard` | T04c/d | revert `7f7abee` |
| **T1** | P1 | L0 + PC-ASK + API registry | Registro+LOCK | `DeviceRegistry*.kt`, store profili, API bind L1→L0 | **T08a–e**, **T02c–d** | branch/flag; export JSON profili prima di migration |
| **T2** | P1 | P-IN, F1–F6 UI + checkpoint | T1 | `CatalogSeatWizard*`, `WizardDraftStore`, `PvmApp` entry | **T02b**; clear ≠ wipe | flag `setup.v15b`; ripristino W1–W4 path |
| **T3** | P1 | F7-SEAT Locale + B1 + B3 | T2 | Wizard F7, `CatalogSeatStore`, USB/CIFS esistenti | Probe sede; regressione B3 | flag; sede precedente |
| **T4** | P1 | F7-SEAT B2 + NAS C1/C2 | T3 | Guide CIFS, honesty NAS | Rami D5 | flag |
| **T5** | P1 | F7-SRC + filtri Acquisisci + copy G1 | T3 (+T0) | `SourceRegistry`, Acquisisci UI | **T04a–f**, **T20–22** | flag; G1 guard resta |
| **T6** | P1 | Sospensione A / chiusura B | T2–T5 | draft clear, P-SUM, Home CTA | **T15**, **T16a–f** | bozza export |
| **T7** | P1 opz. | `.settings` | Auth D7 + T4 | integrazione lab | Lab parity | disabilitare import |
| **T8** | P1/P3 | Cloud minimo / honesty | T3 | guide Cloud | Honesty Nota | nascondere ramo |

**Sequenza obbligatoria:** T1→T2→T3 poi T4∥T5 dopo sede; T6 dopo stati; T7 solo con D7; T8 honesty.

---

## 5. Dipendenze e rischi

| Rischio | Impatto | Mitigazione |
|---------|---------|-------------|
| `upsertByRootKey` crea profili | Fallisce T08 / duplicati PC | T1 prima di UI F7 connessioni |
| Wizard W1–W4 parallelo a F1–F7 | Doppio flusso | Spegnere legacy reachability; B3 come ramo F7 |
| Copy non approvata | Violazione Registro | Gate: niente stringhe nuove senza ID OK |
| Clear bozza troppo aggressivo | Perdita identità | Test T16*; clear solo draft |
| DHCP Host CIFS stale | B1 fallisce | MSG-PC-B1-01; no auto-merge |
| Grant OS device non collaudato in T0 | Residuo | Rieseguire T04c su device in collaudo T5 |

---

## 6. Criteri di accettazione Setup (chiusura P1)

Come roadmap operativa §6 + test V1.4 obbligatori eseguiti.  
APK telefono solo dopo gate REGOLE §9 per la tranche in prova.

Stati obbligatori per ogni tranche: **documentato → implementato → testato → formalmente completato** (OK Renato).

---

## 7. Strategia di rollback (generale)

1. Branch per tranche; PR atomiche.  
2. Feature flag `setup.v15b` per UI nuova.  
3. Nessuna migration irreversibile DeviceRegistry senza export JSON.  
4. Revert PR / spegnimento flag ripristina percorso precedente (W1–W4 / B3).  
5. T0 G1: non rimuovere in rollback di tranche UI successive senza analisi (protezione sede resta desiderabile).

---

## 8. Messaggi — gate per tranche

| Tranche | ID minimi da avere **approvati** prima del codice UI |
|---------|------------------------------------------------------|
| T1 | MSG-F1-PC-ASK-01, MSG-PC-SLOT-01 |
| T2 | MSG-IN-*, MSG-F1-01…03, MSG-F2-01, MSG-F4-*, MSG-CK*-FAIL-01, MSG-F5-PWD-01 |
| T3 | MSG-LOC-*, MSG-PC-B1-*, policy MSG-PC-B3-REUSE |
| T4 | MSG-PC-B2-*, MSG-NAS-* |
| T5 | MSG-SEATSRC-*, MSG-SRC-*, MSG-ACQ-FILTER-01 |
| T6 | MSG-EXIT-*, MSG-RESUME-*, MSG-SUM-01, MSG-ACQ-NOAUTO-01, MSG-CK-REVAL-01 |
| T8 | MSG-CLD-* |

Registro completo: `REGISTRO_MESSAGGI_SETUP_V15b_DA_APPROVARE.md`.

---

## 9. Esito test (dopo implementazione — da compilare)

| # | OK / KO | Nota Renato |
|---|---------|-------------|
| L1 | | |
| L2 | | |
| L3 | | |
| L4 | | |
| L5 | | |
| L6 | | |
| L7 | | |
| L8 | | |
| L9 | | |
| L10 | | |

---

## 10. Conformità

| Vincolo | Rispetto in questo LOCK |
|---------|-------------------------|
| No codice finché non approvi | Sì |
| No Nota / roadmap ufficiale | Sì |
| Allineamento P↔T / R2 | Sì |
| T0 invariata | Sì |

---

*Fine LOCK generale. Attende approvazione Renato (Registro + questo LOCK) prima di T1.*
