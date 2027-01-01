# Incongruenze e lacune — aggiornato 01/01/2027 (dopo Nota v5.6)

**Nota Integrata:** `docs/PVM_Nota_Integrata.md` **v5.6** (il testo v5.5 resta nel file; delta in testa e §7.1decies / §7.1undecies)  
**Decisioni lemma:** `DECISIONI_REVISIONE_13_12_2026.md`  
**Pacchetto V1.4 al 13/12:** non approvato integralmente (workflow/template/messaggi ancora aperti in quel verbale)

Le sezioni 1–5 sotto restano il verbale del 13/12/2026. Non sono state cancellate.

---

## 1. Terminologia — AGGIORNAMENTO ESEGUITO

| Lemma | Stato |
|---|---|
| **Catalogo personale** | Mantenuto — Catalogo logico dell’utente |
| **Archivio** | **Adottato** (Nota v5.5) in sostituzione di «Archivio personale» |
| ~~Archivio personale~~ | **Eliminato** dalla Nota e dai documenti V1.4/derivati aggiornati |
| ~~Archivio personale interno~~ | **Eliminato completamente** |
| ~~Archivio dell’app~~ | Non adottato |

Distinzione obbligatoria: **Catalogo personale** ≠ **Archivio**.  
Nessuna modifica funzionale o architetturale per sola terminologia.

---

## 2. Asset template / workflow — responsabilità Renato + ChatGPT

| Asset | Stato | Ruolo Cursor |
|---|---|---|
| PPTX Albero_template3 (slide 12–16) | In aggiornamento da Renato+ChatGPT | Non ricostruire; non sostituire |
| DOCX/workflow aggiornato | Riesame Renato+ChatGPT | Attesa; poi deposito GitHub senza alterare il contenuto |

I template nel documento funzionale V1.4 restano **base preparatoria**.

---

## 3. Workflow PDF storico in `docs/reference/`

`Workflow_Catalogo_Cartella_Condivisa_d6dc.pdf` resta storico. Non sostituisce il workflow che Renato fornirà.

---

## 4. Registro messaggi

Preliminare / **non approvato**. Completamento solo dopo workflow + template.  
MSG-LOC-03 allineato lessicalmente a **Archivio** (testo ancora da approvare).

---

## 5. Prossimi passi (competenza Renato + ChatGPT, poi riallineamento)

1. Workflow aggiornato.  
2. Template grafici/funzionali.  
3. Registro messaggi completo.  
4. Riallineamento e verifica pacchetto → approvazione → eventuale sviluppo.

---

## 6. Incongruenze ancora aperte al 01/01/2027

Questo elenco **non** è un inventario OK. Segnala contrasti tra Nota, LOCK, guide, template e stato documentato.

| ID | Contrasto | Dove si vede |
|---|---|---|
| I-01 | Nota §7.1 / §7.2 / BL-17 descrivono ancora lo stato **28/11/2026** (`0.16.101`). Il codice documentato sul branch di lavoro è `0.16.120-preview` / 161. In v5.6 il testo 28/11 è conservato; il dopo è in §7.1decies. | `docs/PVM_Nota_Integrata.md` |
| I-02 | Roadmap R2 (15/12) diceva di non riscrivere Nota §7 finché non c’era un commit documentale autorizzato (N7). La richiesta del 01/01/2027 autorizza l’aggiornamento documentale; §7 storico non è stato cancellato. | `docs/assessment-fase0-setup/ROADMAP_GENERALE_PROPOSTA.md` |
| I-03 | `docs/fase2-setup/README.md` al 15/12 diceva «codice non autorizzato». Dopo, T1–T6 e il caso A risultano autorizzati/implementati. L’indice è stato riallineato il 01/01; i file storici restano. | README Fase 2 vs `00_APPROVAZIONE_F2_R_L.md` |
| I-04 | `LOCK_SETUP_CASO_A_CICLO.md` risulta ancora «bozza — in attesa OK». Il 30/12 risultano PDF template approvato e sviluppo caso A. | LOCK 23/12 vs inventario/PDF 30/12 |
| I-05 | Inventario caso A dichiara post-codice «Nessun KO». Questa revisione documentale **non** rifà il confronto riga per riga con le schermate e **non** conferma quell’esito. | `docs/INVENTARIO_SETUP_CASO_A.md` |
| I-06 | Prompt di continuità 23/12 descrive APK 160 KO e codice su altro branch. Superato dai fatti 24–30/12, ma il file resta handoff storico. | `docs/PROMPT_CONTINUITA_CANCELLO_INVENTARIO.md` |
| I-07 | Requisito Nota: W1–W4 obbligatori in v1. Lavoro recente documentato: solo caso A (Catalogo e Fonte su questo dispositivo). W3/W4 e caso B restano aperti. | Nota §7.1octies vs guide 0.16.120 |
| I-08 | USB Only è il percorso Setup PC. Il caso A non passa da USB/CIFS. I due fili convivono; non vanno fusi in un solo flusso. | §7.1undecies vs guida caso A |
| I-09 | Nella risposta di sessione compariva «lab 10/12». Nei documenti non c’è un lab 10/12 sulla scansione Wi‑Fi. C’è il lab CIFS del 13/12. | §7.1undecies |
| I-10 | `ARCHITECTURE.md` e `BACKLOG_WIZARD_UX.md` citavano baseline/build precedenti. Aggiornati i puntatori il 01/01; il corpo storico del backlog resta. | quei file |
| I-11 | Guide USB, LOCK BT, guide test 0.16.xx sono verbali di tranche chiuse. Non sono stati riscritti: riscriverli cancellerebbe la prova storica. | `docs/LOCK_*` · `docs/GUIDA_TEST_*` |
| I-12 | Template PPTX/PDF di Renato non modificati: la specifica visiva resta quella, non un markdown dell’agente. | `docs/reference/` · PDF caso A |
| I-13 | Store di progetto contiene ancora `PVM_Nota_Integrata_v5.1.docx` come ultima Nota lì depositata. La fonte operativa in repo è v5.6. | store `docs/` |
| I-14 | Registro messaggi V1.4 del 13/12 era «preliminare / non approvato»; Fase 2 ha un Registro V1.5b poi approvato il 15/12. I due registri non sono lo stesso documento. | `processo-censimento-v14` vs `fase2-setup` |

Punti poco chiari da esporre a Renato, senza chiuderli da soli:

1. Dopo questo allineamento documentale, il passo successivo resta da decidere («vedremo poi come proseguire»).
2. Confermare se i LOCK/guide storici devono restare intatti (scelta fatta qui) o se serve un indice unico «vigente vs storico».
3. Confermare che W1–W4 restano requisito v1 anche se la tranche aperta è solo il caso A.
4. La prova telefono del caso A e il confronto inventario/schermate non sono oggetto di questa consegna.
