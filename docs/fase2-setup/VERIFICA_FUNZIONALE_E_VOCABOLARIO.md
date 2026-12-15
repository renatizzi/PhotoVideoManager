# Verifica funzionale messaggi + coerenza vocabolario (Fase 2)

**Stato:** documentale — **DA APPROVARE** insieme al Registro  
**Data:** 15 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/fase2-setup/VERIFICA_FUNZIONALE_E_VOCABOLARIO.pdf` · `/opt/cursor/artifacts/VERIFICA_FUNZIONALE_E_VOCABOLARIO.pdf`  
**Fonti:** V1.5b · template F1–F7 · Registro Fase 2 · TERMINOLOGIA_UI · Nota v5.5  
**Vincolo:** nessun nuovo requisito; nessuna modifica Nota / codice

---

## 1. Matrice workflow → messaggi / controlli

| Passo V1.5b | Controlli necessari | MSG previsti | Copertura |
|-------------|---------------------|--------------|-----------|
| P-IN primo avvio | CTA Inizia | MSG-IN-02 | OK |
| P-IN sospensione A | Completa + hint | MSG-IN-01 | OK |
| Fac-simile / Acquisisci senza Catalogo | Orientamento ≠ F1–F4 | MSG-IN-03 | OK |
| P-RESUME | Guida incomplete | MSG-RESUME-01, MSG-CK-REVAL-01 | OK |
| F1 istanze | ≥1; etichette; Locale≤1 | MSG-F1-01/02/03 | OK |
| P-F1-PC-ASK | già censito vs distinto | MSG-F1-PC-ASK-01 | OK |
| F2 sede | una sede; non auto-Fonte | MSG-F2-01 | OK |
| F3 checkpoint | blocco se save fail | MSG-CK1-FAIL-01 | OK |
| F4 dati | nome Catalogo; nome device; **no password** | MSG-F4-* | OK |
| F5 dettagli | no password in bozza | MSG-F5-PWD-01 | OK |
| F6 checkpoint | blocco se save fail | MSG-CK2-FAIL-01 | OK |
| F7-SEAT Locale | permesso; no auto-Fonte | MSG-LOC-01/02/04 | OK |
| F7-SEAT PC B1 | reachability; writable | MSG-PC-B1-01/02 | OK |
| F7-SEAT PC B2 | check CIFS; no script | MSG-PC-B2-01/02 | OK |
| F7-SEAT PC B3 | USB Only | MSG-PC-B3-REUSE (MESSAGGI_UI) | OK (riuso) |
| Bind L1→L0 | no profilo da rootKey | MSG-PC-SLOT-01 | OK |
| F7-SEAT NAS C1/C2 | check; blocked_external | MSG-NAS-* | OK |
| F7-SEAT Cloud | honesty / probe | MSG-CLD-01/02 | OK |
| F7-SRC | sede=Fonte; dedup | MSG-SEATSRC-01, MSG-SRC-* | OK |
| remove Fonte=sede | blocco funzionale | MSG-SEATSRC-BLOCK-01 (+ T0 guard) | OK |
| P-SUM / exit A/B | soft-close; clear ≠ wipe | MSG-EXIT-*, MSG-SUM-01, MSG-ACQ-NOAUTO-01 | OK |
| Acquisisci | solo Fonti usabili; no incomplete; no auto | MSG-SRC-03, MSG-ACQ-FILTER-01, MSG-ACQ-SETUP-01, MSG-ACQ-EMPTY-01 | OK |
| Fonte permesso revocato / fail register | T22 / errori | MSG-SRC-PERM-01, MSG-SRC-FAIL-01 | OK (§N) |
| FINALIZZA KO | no falso OK | MSG-F7-FINAL-KO-01 | OK (§N) |
| Errori CIFS grezzi | mai grezzo | MSG-EXT-01 | OK |

**Esito verifica funzionale:** ogni passo normativo ha ID messaggio o policy esplicita (incluso §N post-explore). Nessun requisito nuovo introdotto.

---

## 2. Vocabolario — coerenza con Nota v5.5 / TERMINOLOGIA_UI

| Lemma corretto | Vietato / da evitare in UI Setup nuova | Esito nel Registro Fase 2 |
|----------------|----------------------------------------|---------------------------|
| **Catalogo** / **Catalogo personale** | spazio app, archivio personale app | OK |
| **Archivio** | Archivio personale / dell’app | MSG-LOC-03 |
| **Fonte** / cartella Fonte | StorageLocation; «Sorgente» in copy **nuovi** | MSG-SRC-* usa Fonte |
| **sede** | fusione con Fonte automatica | rispettato in controlli |
| **dispositivo** / PC / NAS / Cloud | device tecnico in UI | OK |
| **Importa** / Acquisisci | sync automatico a fine Setup | MSG-ACQ-NOAUTO-01 |

### Divergenze note (non risolte in codice in questa fase)

| Area | Problema | Trattamento Fase 2 |
|------|----------|-------------------|
| `MESSAGGI_UI.md` / runtime legacy | usa ancora «Sorgente …» in snackbar esistenti | **Non** riscrivere senza OK; nuovi flussi Setup usano Fonte (MSG-SRC-*). Allineamento legacy = decisione Renato separata |
| T0 ML2-B | fallback `Impossibile rimuovere la sorgente` | Conservato fino ad approvazione MSG-SEATSRC-BLOCK-01 |
| Codice bootstrap | stringhe interne «Archivio personale locale» | Fuori Registro UI Setup; eventuale lessicale Catalogo/Archivio = N7 / task dedicato |

**Nessuna ambiguità nuova** introdotta dal Registro rispetto a Nota v5.5.  
**Nessuna riapertura** di D2 (Archivio), D4 (password), D-SEATSRC2, L0/PC-ASK.

---

## 3. Controlli senza messaggio dedicato (corretto)

| Controllo | Perché senza MSG dedicato |
|-----------|---------------------------|
| Password assente dai campi F4/F5 | Assenza del campo = controllo; MSG-F5-PWD-01 solo se UI spiega |
| Incomplete assenti da Acquisisci | Filtro elenco (MSG-ACQ-FILTER-01 = policy) |
| Non auto-Fonte alla sede | Comportamento register; MSG-LOC-02 informa |

---

## 4. Multi-agent

Usati explore in parallelo (inventario messaggi + input LOCK) sotto sintesi centrale. Nessuna modifica concorrente a file.

---

*Fine verifica. Pacchetto approvabile solo con OK Renato su Registro (+ LOCK).*
