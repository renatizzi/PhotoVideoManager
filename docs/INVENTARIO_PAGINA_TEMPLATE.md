# Inventario pagina — \<tranche breve\>

**Stato:** bozza | in attesa OK Renato | approvato | inventario post-codice OK | inventario post-codice KO  
**Data:** AAAA-MM-GG  
**Specifica unica della tranche:** (PPTX o PDF approvato + data OK)  
**Registro / terminologia:** (file e data approvazione)  
**PDF (lettura tablet):** `docs/INVENTARIO_<tranche>.pdf` · `/opt/cursor/artifacts/INVENTARIO_<tranche>.pdf`

Copiare questo file come `docs/INVENTARIO_<tranche>.md`.  
Una riga = un titolo, un testo o un controllo visibile. Niente riassunti. Niente frasi inventate.

REGOLE §12: senza OK su questo inventario non si scrive codice. Dopo il codice, stessa lista. Una riga KO vieta «pronta», APK e prova telefono.

## Inventario

| # | Pagina | Elemento (titolo / testo / controllo) | Fonte (slide / PDF / MSG-ID) | Atteso (letterale) | In app (dopo codice) | OK/KO |
|---|--------|----------------------------------------|------------------------------|--------------------|----------------------|-------|
| 1 | | | | | | |
| 2 | | | | | | |

## Residui vietati nel percorso della tranche

| # | Residuo del flusso precedente | Dove sarebbe visibile | Assente? OK/KO |
|---|-------------------------------|------------------------|----------------|
| R1 | | | |

## Note operative (agente)

- Prima del codice: compilare solo le colonne fino ad **Atteso**. Stato `in attesa OK Renato`.
- Dopo OK: implementare solo queste righe + LOCK eventuale.
- Dopo il codice: riempire **In app** e **OK/KO**. Qualsiasi KO → niente consegna.
- Conformità senza questa tabella = non valida (REGOLE §12.7).
