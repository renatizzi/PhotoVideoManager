# Inventario pagina — prova Trova il PC

**Stato:** in attesa OK Renato sull’aggiunta  
**Data:** 2027-01-02  
**Specifica unica della tranche:** `docs/ANTEPRIMA_PROVA_TROVA_PC.pdf`. OK di Renato alla pagina il 02/01/2027; aggiunta chiesta dopo: istruzioni più precise per l’inserimento manuale  
**Registro / terminologia:** bozze in `docs/fase2-setup/REGISTRO_MESSAGGI_SETUP_V6_PROPOSTA.md`; altri testi bozza di questa prova  
**PDF (lettura tablet):** `docs/INVENTARIO_PROVA_TROVA_PC.pdf` · `/opt/cursor/artifacts/INVENTARIO_PROVA_TROVA_PC.pdf`

Senza OK su questo inventario non si scrive codice.

## Inventario

| # | Pagina | Elemento (titolo / testo / controllo) | Fonte (slide / PDF / MSG-ID) | Atteso (letterale) | In app (dopo codice) | OK/KO |
|---|--------|----------------------------------------|------------------------------|--------------------|----------------------|-------|
| 1 | Trova il PC | Titolo | Anteprima prova Trova il PC | Trova il PC | | |
| 2 | Trova il PC | Guida | Preferenza guida sempre disponibile | L'intera guida può essere stampata qui [stampa] | | |
| 3 | Trova il PC | Testo | Anteprima prova Trova il PC | Telefono e PC devono essere sulla stessa rete Wi‑Fi di casa. Il PC resta acceso. | | |
| 4 | Trova il PC | Pulsante | Anteprima prova Trova il PC | Cerca il PC | | |
| 5 | Trova il PC | Testo durante la ricerca | Anteprima prova Trova il PC | Ricerca in corso | | |
| 6 | Trova il PC | Elenco | Anteprima prova Trova il PC | Nome di ciascun PC trovato. Si tocca il PC. | | |
| 7 | Trova il PC | Testo Wi‑Fi assente | BOZZA-WIFI-OFF-PC | Questo dispositivo non è collegato alla rete Wi‑Fi. Collegalo alla stessa rete del PC, poi riprova. | | |
| 8 | Trova il PC | Testo nessun PC | BOZZA-NO-PC | Non è stato trovato nessun PC. Controlla che sia acceso e sulla stessa rete Wi‑Fi. Puoi anche inserire a mano l’indirizzo IP o il nome. | | |
| 9 | Trova il PC | Istruzioni se il PC non compare | Nota v6.0, ramo W2; guida PC, nome in Informazioni | 1. Sul PC apri Impostazioni. 2. Per il nome: Sistema → Informazioni. Leggi il nome del dispositivo. 3. Per l’indirizzo: Rete → Wi‑Fi → proprietà. Leggi IPv4. Esempio: 192.168.1.20. 4. Sul telefono scrivi uno solo dei due: il nome oppure l’indirizzo. 5. Non scrivere qui utente e password. | | |
| 10 | Trova il PC | Campo | MESSAGGI_UI_V6_PROPOSTA | Se il PC non compare: indirizzo IP o nome | | |
| 11 | Trova il PC | Pulsante | BOZZA-NO-PC | Riprova | | |
| 12 | Trova il PC | Pulsante | BOZZA-NO-PC | Indietro | | |
| 13 | Trova il PC | Esito | Anteprima prova Trova il PC | PC scelto, con il nome o l’indirizzo usato. | | |

## Residui vietati nel percorso della tranche

| # | Residuo del flusso precedente | Dove sarebbe visibile | Assente? OK/KO |
|---|-------------------------------|------------------------|----------------|
| R1 | PC-STUDIO | Elenco PC | |
| R2 | 192.168.1.24 come unico indirizzo fisso | Campo o esito | |
| R3 | USB, script, DATI_CIFS, CIFS | Pagina della prova | |

## Note operative (agente)

- Prima del codice: Stato `in attesa OK Renato`.
- Dopo OK: implementare solo queste righe.
- Dopo il codice: riempire **In app** e **OK/KO**. Qualsiasi KO → niente consegna.
