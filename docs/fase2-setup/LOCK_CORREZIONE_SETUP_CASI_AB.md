# LOCK — Correzione Setup casi A/B (post conformità APK 159)

**Stato:** approvato
**Approvazione Renato:** 16/12/2026 — OK anteprima (A3 SAF inclusa)  
**Data:** 2026-12-16  
**PDF (lettura tablet):** `docs/fase2-setup/PVM_Anteprima_Flusso_Setup_Casi_AB.pdf` · `/opt/cursor/artifacts/PVM_Anteprima_Flusso_Setup_Casi_AB.pdf`  
**Approvazione di linea:** OK Renato su valutazione conformità + raccomandazioni (PDF pagine; soli casi A/B; altri casi dopo)  
**Codice:** autorizzato — solo casi A/B e righe LOCK #1–#5  

**Anteprima vincolante:** `docs/fase2-setup/PVM_Anteprima_Flusso_Setup_Casi_AB.pdf`  
**Artifact:** `/opt/cursor/artifacts/PVM_Anteprima_Flusso_Setup_Casi_AB.pdf`  
**Base analisi:** `VALUTAZIONE_CONFORMITA_APK159_SETUP_V15.md` · PPTX V1.5 · Nota Integrata · Registro  

**Casi in scope (solo questi):**  
- **A** — Catalogo e Fonte su Questo dispositivo (telefono)  
- **B** — Catalogo su telefono · Fonte su PC Windows  

**Fuori scope (fino a nuova condivisione Renato):** sede PC/NAS/Cloud; Fonte NAS/Cloud; multi-PC; T7/T8; RAPIDA/GUIDATA autonome.

---

## Tabella LOCK

| # | Osservazione / requisito | Risultato atteso (misurabile) | Fuori scope |
|---|--------------------------|-------------------------------|-------------|
| 1 | UI iniziale ≠ PPTX «Setup prima acquisizione» | Pagina unica con titolo PPTX, quattro blocchi (dispositivi / sede / nome Catalogo / nome dispositivo), **Annulla · Conferma**, come da PDF anteprima | Altri layout; D6 «solo fac-simile» non prevale sul PPTX |
| 2 | Ritorno all’inizio mid-flow | Indietro da Attiva sede Locale non apre P-IN/Avvio legacy; ripresa bozza torna al passo pending | Redesign Exit A/B oltre MSG già previsti |
| 3 | Caso A incompleto (Fonte auto assente/stub) | Dopo Attiva sede Locale: **Registra Fonte** SAF locale esplicita; poi Acquisisci mostra quella Fonte; Home con Catalogo definito | Auto-Fonte dalla sede |
| 4 | Caso B: sede Tel + Fonte PC | Stesso Attiva Locale; F7 Fonti su PC: Scegli cartella (+ Nuovo PC/Apri CIFS secondario); Acquisisci elenca Fonte PC | Sede su PC; NAS/Cloud |
| 5 | Gate anti-riciclo | Ogni tranche di codice Setup ha PDF pagine aggiornato **prima** del codice; analisi conformità pre-merge | Implementare senza anteprima |

## Note operative (agente)

1. **Niente codice** finché Renato non conferma il PDF (o corregge testi/ordine).  
2. Dopo OK PDF: implementare solo `#1`–`#4`; commit `fix(LOCK-N): …`; bump versionCode.  
3. Prova telefono solo a gate REGOLE §9 + casi A e B della guida.  
4. Altri dispositivi/sedi: attendere elenco Renato (non anticipare).

## Esito test (dopo prova)

| # | OK / KO | Nota breve di Renato |
|---|---------|----------------------|
| 1 | | |
| 2 | | |
| 3 | | |
| 4 | | |
| 5 | | |

## Addendum anteprima A3 (16/12/2026, sera)

Renato **non approva** «Gestisci permesso file» / formulazioni di accesso memoria generalizzato.
**Vincolo:** sede Locale = selettore cartelle Android (SAF) → grant persistente sulla sola cartella scelta → verifica → Attiva Catalogo.
**Vietato:** MANAGE_EXTERNAL_STORAGE / «tutti i file» non necessari.
Struttura Catalogo = la cartella scelta (default nome `MyMedia`, criteri già in UI).
Anteprima aggiornata: solo sezione A3 del PDF.
