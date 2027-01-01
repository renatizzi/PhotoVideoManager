# Allineamento documentale — 01/01/2027

**Richiesta Renato:** aggiornare tutta la documentazione sulla base della sessione precedente. Nessun codice. Nessun requisito nuovo.  
**Nota:** `docs/PVM_Nota_Integrata.md` **v5.6** (parte dalla v5.5 del 13/12/2026, verificata come ultima versione in tutti i branch remoti).  
**Criteri usati:** non perdere i requisiti originali; tenere traccia di cosa è successo dopo l’ultima Nota; chiarire USB Only e scansione Wi‑Fi solo se coerente con i documenti.

## Cosa è stato aggiornato

| File | Tipo di aggiornamento |
|---|---|
| `docs/PVM_Nota_Integrata.md` | v5.5 conservata + delta v5.6 |
| `docs/PVM_Nota_Integrata_v5.6.pdf` | copia tablet della Nota |
| `docs/processo-censimento-v14/INCONGRUENZE_NOTA_INTEGRATA.md` | verbale 13/12 conservato + incongruenze 01/01 |
| `docs/processo-censimento-v14/README.md` | puntatore Nota v5.6 |
| `docs/fase2-setup/README.md` | stato 15/12 conservato + stato successivo |
| `docs/analisi-setup-v15/README.md` | puntatore Nota v5.6 |
| `docs/assessment-fase0-setup/README.md` | puntatore dopo il 15/12 |
| `docs/assessment-fase0-setup/ROADMAP_GENERALE_PROPOSTA.md` | solo puntatore; verbale R2 invariato |
| `docs/ARCHITECTURE.md` | puntatore baseline v5.6 |
| `docs/BACKLOG_WIZARD_UX.md` | puntatore + chiarimento BL-UI-01 |
| `docs/TERMINOLOGIA_UI.md` | puntatore Nota v5.6; lemma invariato |
| `AGENTS.md` | puntatore Nota v5.6 |
| `README.md` | puntatore Nota v5.6 |

## Cosa non è stato aggiornato, e perché

- **LOCK e guide test storici** (`docs/LOCK_*`, `docs/GUIDA_TEST_*`): sono verbali di tranche. Riscriverli cancellerebbe la prova.
- **Template PPTX/PDF di Renato** e PDF già approvati: specifica visiva vincolante; non si sostituiscono con markdown dell’agente.
- **Guide USB Only / HTML di proposta:** restano fonte storica della decisione 20–21/11.
- **Codice app, script, test:** fuori richiesta.
- **Inventario caso A:** non ricompilato e non dichiarato OK.
- **Interlocuzione v3.9:** archivio di decisioni già recepite; non riscritta.

## Verifica USB Only / Wi‑Fi rispetto ai documenti

Recepite perché presenti nei documenti: decisione USB 20–21/11; percorso USB + script + DATI_CIFS + CIFS + attivazione; LAN solo recupero silenzioso fuori guida; scan LAN fuori v1 dal 12/10; proposta 03/11; «non percorribile» = DB Catalogo sulla share, non scansione Wi‑Fi; niente SMB nativo; accesso = CIFS esterno + SAF.

Non recepita perché assente dai documenti: lab **10/12**. Presente invece lab CIFS **13/12**.

## Checkpoint di processo

Specifica vincolante = documentazione ufficiale e template di Renato. Questa consegna non usa anteprime o sintesi al posto di quei file, non dichiara inventario OK e non consegna APK.
