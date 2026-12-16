# Decisioni indispensabili — Fase 2 (solo bloccanti)

**Data:** 15 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/fase2-setup/DECISIONI_INDISPENSABILI_FASE2.pdf` · `/opt/cursor/artifacts/DECISIONI_INDISPENSABILI_FASE2.pdf`

Dopo consegna Registro + LOCK, restano **solo** queste decisioni per sbloccare lo sviluppo Setup (T1+).

| # | Decisione | Perché è bloccante | Default consigliato |
|---|-----------|--------------------|---------------------|
| **F2-R** | Approvare il **Registro** `REGISTRO_MESSAGGI_SETUP_V15b_DA_APPROVARE` (globale o sottoinsieme per T1–T2)? | Nessun copy implementabile senza OK | Approvare almeno il sottoinsieme T1–T2 per partire |
| **F2-L** | Approvare il **LOCK** `LOCK_IMPLEMENTATIVO_SETUP_V15b`? | Nessuna tranche T1–T8 senza LOCK | Approvare com’è se coerenza OK |
| **F2-B** | Per **MSG-SEATSRC-BLOCK-01**: sostituire il fallback T0 generico quando si fa T5? | Copy dedicata vs ML2-B | Sì, in T5 dopo OK testo Registro |
| **F2-S** | Allineare snackbar legacy «Sorgente …» → «Fonte …» fuori Setup (MESSAGGI_UI)? | Lessico Nota vs debito UI esistente | **Differire** (task lessicale dedicato); Setup nuovi usano Fonte |
| **N7** | Quando aggiornare Nota §7 dalla roadmap operativa R2? | Doc ufficiale vs operativa | Commit dedicato quando vuoi; **non** blocca T1 se R2 resta il riferimento operativo |

**Non richieste** (già consolidate): D1–D7, R1–R4, ML1–ML2, chiusura T0/P0, freeze V1.5b, no SMB nativo, no password in bozza, L0/PC-ASK, D-SEATSRC2.

---

*Fine elenco decisioni. Attesa approvazione esplicita prima di qualsiasi codice T1–T8.*
