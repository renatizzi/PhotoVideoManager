# Verifica di coerenza — V1.5b

**Data:** 15 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/analisi-setup-v15/VERIFICA_COERENZA_V1_5b.pdf` · `/opt/cursor/artifacts/VERIFICA_COERENZA_V1_5b.pdf`  
**Oggetto:** `V1_5b_WORKFLOW_SETUP.md` vs Nota Integrata v5.5 · Processo V1.4 · Documento funzionale/template F1–F7  
**Decisioni applicate:** `DECISIONI_V1_5_RENATO_15_12_2026.md`  
**Esito complessivo:** **COERENTE — candidata al freeze** (nessuna criticità bloccante residua dopo D1–D7)

Legenda esiti: **OK** allineato · **OK*** allineato grazie a decisione 15/12 · **N/A** fuori scope dichiarato

---

## 1. Matrice puntuale

| # | Requisito / tema | Nota v5.5 | V1.4 | Template F1–F7 | V1.5b | Esito | Note |
|---|------------------|-----------|------|----------------|-------|-------|------|
| 1 | Lemma **Archivio**; no «Archivio personale» | §2 v5.5 | Prefazione | Intestazione doc | §1, §5 Fonti, §6 | **OK*** | Correzione D2 applicata in V1.5b |
| 2 | Catalogo personale ≠ Archivio | Sì | Sì | Sì | §1 | **OK** | |
| 3 | Acquisisci unitario; no menu censimento concorrente | §5 | Uscita → Fonti | P-ACQ | §3 ingressi | **OK*** | D1: Aggiungi Fonte solo post-sede |
| 4 | Primo avvio = F1–F7 | — | Sequenza | P-IN→… | §0–§3, §5 | **OK*** | D1 |
| 5 | Meta 4 fasi non è secondo wizard | — | — | — | §2 | **OK*** | D1 |
| 6 | RAPIDA/GUIDATA non modalità autonome | — | Rami B/C | P-F7-SEAT-PC/NAS | §2 D5 | **OK*** | Rami B1–B3, C1–C2 espliciti |
| 7 | Fac-simile sl.8 ≠ F1–F4 | — | Pagine separate | P-IN, P-F1… | §4 | **OK*** | D6 |
| 8 | No password in bozza | Auth/CIFS | F4/F5 | P-F4, P-F5-NAS | §1, F4/F5, meta RACCOGLI | **OK*** | D4 |
| 9 | No SMB nativo; CIFS esterno; SAF | Sì | D-SMB1 | F7 | §1, F7 | **OK** | |
| 10 | H1 sede + Aggiorna esplicito | §3 | — | — | §1 | **OK** | |
| 11 | F1 istanze; Locale≤1; PC-ASK | — | §1 | P-F1, P-F1-PC-ASK | §5 F1 | **OK** | |
| 12 | L0/L1/L2 | — | Tabella §1 | Bind slot | §5–§6 | **OK** | |
| 13 | F2 una sede; non auto-Fonte | — | Sì | P-F2 | §5 F2 | **OK** | |
| 14 | F3/F6 checkpoint | — | Sì | P-CK1/CK2 | §5 | **OK** | |
| 15 | F7 sede poi Fonti | — | Sì | P-F7-SEAT / SRC | §5 F7 | **OK** | |
| 16 | B1/B2/B3 e C1/C2 completi | — | Sì | P-F7-SEAT-* | Tabella F7 | **OK*** | D5 |
| 17 | Sede=Fonte; blocco remove | — | D-SEATSRC2 | P-F7-SRC | §5 Fonti | **OK** | |
| 18 | Sospensione A / chiusura B | — | §3 | P-EXIT-A/B | §5 Riepilogo | **OK** | |
| 19 | Archivio non è Fonte | v5.5 | Precisazioni | Note | §5–§6 | **OK*** | Lessico corretto |
| 20 | Messaggi UI | — | ID | ID | Solo ID / «dopo freeze» | **OK** | Fase esclusa |
| 21 | `.settings` in freeze | — | — | — | §7 fuori | **N/A** | D7 |
| 22 | Nuovi requisiti inventati in V1.5b | Vietato | Vietato | — | Nessuno aggiunto | **OK** | Controllo redazionale |

---

## 2. Criticità residue

| ID | Gravità | Descrizione | Blocca freeze? |
|----|---------|-------------|----------------|
| — | — | Nessuna criticità documentale bloccante dopo applicazione D1–D7 | **No** |
| R1 | Informativa | Il PPTX grafico V1.5 originale resta storico; la norma è V1.5b testuale. Un eventuale PPTX V1.5b grafico resta a Renato+ChatGPT | No |
| R2 | Informativa | Piano impl. D3 (L0 prima di UI F1–F2) non è nel freeze funzionale; va nel LOCK post-messaggi | No |
| R3 | Informativa | Mapping futuro RAPIDA/GUIDATA ↔ B/C è esplicitamente **post**-freeze etichette | No |

---

## 3. Controllo «non riapertura» Nota / V1.4

Verificato che V1.5b:

- non modifica architettura local-first / Port / no sync automatica;
- non introduce SMB nativo o Keystore credenziali contro modello;
- non cambia regole L0/PC-ASK, sede≠Fonte automatica, A/B;
- non riscrive testi del Registro.

---

## 4. Dichiarazione per il freeze

| Domanda | Risposta |
|---------|----------|
| V1.5b coerente con Nota v5.5? | **Sì** |
| V1.5b coerente con V1.4? | **Sì** |
| V1.5b coerente con template F1–F7? | **Sì** (rimando ai template di pagina; nessun conflitto di sequenza) |
| Si può congelare il workflow (senza messaggi)? | **Sì, dopo conferma esplicita Renato** su questo verbale |
| Si può aprire lo sviluppo codice? | **No** — mancano freeze confermato + Registro messaggi + LOCK |

---

## 5. Prossimo passo (solo dopo tuo OK al freeze)

1. Conferma freeze V1.5b.  
2. Fase Registro messaggi (Renato + ChatGPT).  
3. LOCK implementativo: priorità **L0 + PC-ASK** (D3), poi UI F1–F7, poi Fonti/Acquisisci; `.settings` in tranche tecnica dedicata (D7).

---

*Verifica eseguita senza modifiche al codice applicativo.*
