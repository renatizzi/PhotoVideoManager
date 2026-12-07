# LOCK — Censimento a monte (dopo KO Caso 1 · 0.16.113)

**Stato:** chiuso KO in prova `0.16.114-preview` (7/12/2026)  
**Data:** 2026-12-06  
**Richiesta / test di riferimento:** prova `0.16.113-preview` Caso 1 · S25 (wipe); follow-up flusso 4 fasi + root disco + IP/TEST  
**Approvazione Renato:** 6/12/2026 — «Ok, procedi» (anti-sorpresa H1/H2 + Ricollega vincolanti)  
**Esito prova:** Renato fermo al punto 1 — `C:\TEST` (vecchia) non riconosciuto; stessi problemi; **niente nuove proposte** su questo stallo.  

**Blocco:** flusso operativo **1→2→3→4** (sede → sorgenti → primo censimento terminato → Acquisisci). Identità dispositivo **logica** (non IP). Share **root disco** per nuovi dischi.  
**Dettaglio:** `docs/PROPOSTA_CENSIMENTO_A_MONTE_DOPO_113.md`  
**Riferimenti:** piano censimento F0–F4 · proposta Acquisisci PC/CIFS · matrice casi sede×sorgenti

---

## Tabella LOCK

| # | Osservazione (Renato) | Risultato atteso (misurabile) | Fuori scope |
|---|----------------------|-------------------------------|-------------|
| 1 | PC C:/D: non riconosciuti; anche vecchia cartella TEST; circolo tip→CIFS | Fase **2** censisce il PC con connessioni per disco; Acquisisci (fase **4**) parte solo da dispositivi censiti; pick TEST sotto root → riga = quel PC/disco, non NAS spurio / Offline per etichetta | Patch solo SafPathLabels; AGGIORNA da 112 Offline |
| 2 | NAS OK se cartella già creata; KO se nuovo Disco di rete (CIFS non definito) | Vie **A** (CIFS già ok → Scegli cartella) e **B** (nuovo → modulo guidato tipo Setup → CIFS una volta → profilo → cartella). Stesso per dischi PC | SMB nativo in-app |
| 3 | Nuovo disco PC o rete = stesso percorso del Setup Catalogo anche per le sorgenti | Modulo **unico** di prima configurazione connessione, riusato da sede e da fase 2; dopo salvataggio profilo non si ripete per ogni cartella foto sulla stessa share | USB/script per ogni sotto-cartella della stessa share |
| 4 | Tablet: rimando al PC non convince; servono A/B anche lì | Tablet = profilo in fase 2 + cartella di incontro; in fase 4 voce **Tablet**; se manca connessione sotto → via B prima | Peer Wi‑Fi S25↔Tablet |
| 5 | Censire a monte sede + sorgenti, poi Acquisisci | Flusso fisso: **(1)** Dove tenere il Catalogo → **(2)** Dove hai le foto → **(3)** Primo censimento terminato → **(4)** Acquisisci. Gate esplicito tra 3 e 4 | Chiudere Casi 2–4 sede in questa tranche; H1 |
| 6 | Dopo il primo censimento: nuovo dispositivo con stessa filiera o funzione ad hoc? | **Stessa filiera (fase 2)**, ingresso dedicato «Aggiungi / aggiorna dispositivo» (come Setup è l’ingresso della sede). Non un secondo wizard parallelo; non solo tip in Acquisisci `+` | Redesign completo Configura oltre questo ingresso |
| 7 | Condividere l’**intero nuovo disco dalla root** per piena visibilità dell’albero | In via B, share SMB = **radice disco** (`C:\`, `D:\`, …). In CIFS si naviga tutto l’albero; `TEST`/foto sono sotto-cartelle. Verificabile: dopo censimento D: si vede più di una sola cartella Catalogo | Condivisione sola cartella come unico modo (salvo fallback già nello script sede) |
| 8 | Perché C:\TEST prima ok ora non riconosciuto? Timore cambio IP → CIFS | (a) Documentato: `rootKey` oggi = UUID CIFS, non IP; cambio IP / ricrea connessione CIFS → nuovo UUID → treeUri morto → Offline / «non riconosciuto». (b) Mitigazione in prodotto: identità **logica** (PC+disco+share) + IP aggiornabile + «Ricollega CIFS» senza secondo profilo. (c) Prova: stesso PC, IP cambiato o connessione CIFS ricreata → ricollega sul profilo esistente → TEST di nuovo raggiungibile | Client SMB che ignora CIFS Documents Provider |

---

## Note operative (agente)

- **Niente APK** finché Stato ≠ `approvato`.  
- Implementazione = fasi 1–4 + `#6`–`#8`, non nuovi tip in `StaticPageMocks`.  
- Commit: `fix(LOCK-N): …` · build dedicata solo a LOCK chiuso.  
- Guida test 1:1 su `#1`–`#8` con **wipe**.

## Esito test (dopo prova)

| # | OK / KO | Nota breve di Renato |
|---|---------|----------------------|
| 1 | **KO** | `C:\TEST` (vecchia) non riconosciuto; fermato qui |
| 2 | — | non eseguito |
| 3 | — | non eseguito |
| 4 | — | non eseguito |
| 5 | — | non eseguito |
| 6 | — | non eseguito |
| 7 | — | non eseguito |
| 8 | — | non eseguito |
