# Inventario pagina — prova Trova il PC

**Stato:** inventario post-codice OK  
**Data:** 2027-01-02  
**Specifica unica della tranche:** `docs/ANTEPRIMA_PROVA_TROVA_PC.pdf`. OK di Renato il 02/01/2027, pagina e istruzioni manuali  
**Registro / terminologia:** bozze in `docs/fase2-setup/REGISTRO_MESSAGGI_SETUP_V6_PROPOSTA.md`; altri testi bozza di questa prova  
**PDF (lettura tablet):** `docs/INVENTARIO_PROVA_TROVA_PC.pdf` · `/opt/cursor/artifacts/INVENTARIO_PROVA_TROVA_PC.pdf`  
**APK di prova:** `TrovaPC-0.1.0-prova-vc1-debug.apk` · `/opt/cursor/artifacts/TrovaPC-0.1.0-prova-vc1-debug.apk`

Confronto fatto sulle stringhe dentro l’APK e sul codice della pagina. La ricerca vera sulla rete di casa si vede solo sul telefono.

## Inventario

| # | Pagina | Elemento (titolo / testo / controllo) | Fonte (slide / PDF / MSG-ID) | Atteso (letterale) | In app (dopo codice) | OK/KO |
|---|--------|----------------------------------------|------------------------------|--------------------|----------------------|-------|
| 1 | Trova il PC | Titolo | Anteprima prova Trova il PC | Trova il PC | Trova il PC | OK |
| 2 | Trova il PC | Guida | Preferenza guida sempre disponibile | L'intera guida può essere stampata qui [stampa] | L'intera guida può essere stampata qui [stampa] | OK |
| 3 | Trova il PC | Testo | Anteprima prova Trova il PC | Telefono e PC devono essere sulla stessa rete Wi‑Fi di casa. Il PC resta acceso. | Telefono e PC devono essere sulla stessa rete Wi‑Fi di casa. Il PC resta acceso. | OK |
| 4 | Trova il PC | Pulsante | Anteprima prova Trova il PC | Cerca il PC | Cerca il PC | OK |
| 5 | Trova il PC | Testo durante la ricerca | Anteprima prova Trova il PC | Ricerca in corso | Ricerca in corso | OK |
| 6 | Trova il PC | Elenco | Anteprima prova Trova il PC | Nome di ciascun PC trovato. Si tocca il PC. | Ogni PC trovato è un pulsante. Mostra il nome e, se c’è, l’indirizzo. Si tocca il PC. | OK |
| 7 | Trova il PC | Testo Wi‑Fi assente | BOZZA-WIFI-OFF-PC | Questo dispositivo non è collegato alla rete Wi‑Fi. Collegalo alla stessa rete del PC, poi riprova. | Questo dispositivo non è collegato alla rete Wi‑Fi. Collegalo alla stessa rete del PC, poi riprova. | OK |
| 8 | Trova il PC | Testo nessun PC | BOZZA-NO-PC | Non è stato trovato nessun PC. Controlla che sia acceso e sulla stessa rete Wi‑Fi. Puoi anche inserire a mano l’indirizzo IP o il nome. | Non è stato trovato nessun PC. Controlla che sia acceso e sulla stessa rete Wi‑Fi. Puoi anche inserire a mano l’indirizzo IP o il nome. | OK |
| 9 | Trova il PC | Istruzioni se il PC non compare | Nota v6.0, ramo W2; guida PC, nome in Informazioni | 1. Sul PC apri Impostazioni. 2. Per il nome: Sistema → Informazioni. Leggi il nome del dispositivo. 3. Per l’indirizzo: Rete → Wi‑Fi → proprietà. Leggi IPv4. Esempio: 192.168.1.20. 4. Sul telefono scrivi uno solo dei due: il nome oppure l’indirizzo. 5. Non scrivere qui utente e password. | Stesso testo, in cinque righe numerate. | OK |
| 10 | Trova il PC | Campo | MESSAGGI_UI_V6_PROPOSTA | Se il PC non compare: indirizzo IP o nome | Se il PC non compare: indirizzo IP o nome | OK |
| 11 | Trova il PC | Pulsante | BOZZA-NO-PC | Riprova | Riprova | OK |
| 12 | Trova il PC | Pulsante | BOZZA-NO-PC | Indietro | Indietro | OK |
| 13 | Trova il PC | Esito | Anteprima prova Trova il PC | PC scelto, con il nome o l’indirizzo usato. | PC scelto, con il nome o l’indirizzo usato. Sotto compare il valore scelto. | OK |
| 14 | Trova il PC | Pulsante per l’inserimento a mano | Necessario per arrivare all’esito. Non era nel PDF approvato. | Usa questo nome o indirizzo | Usa questo nome o indirizzo | OK |

## Residui vietati nel percorso della tranche

| # | Residuo del flusso precedente | Dove sarebbe visibile | Assente? OK/KO |
|---|-------------------------------|------------------------|----------------|
| R1 | PC-STUDIO | Elenco PC | Assente. OK |
| R2 | 192.168.1.24 come unico indirizzo fisso | Campo o esito | Assente. L’esempio nelle istruzioni è 192.168.1.20. OK |
| R3 | USB, script, DATI_CIFS, CIFS | Pagina della prova | Assente. OK |

## Note operative (agente)

- Unit test `:trovapc:testDebugUnitTest`: 2 test, 0 errori.
- `:trovapc:assembleDebug`: OK.
- Inventario post-codice: confronto su stringhe APK e codice pagina.

## Esito prova telefono — 2 gennaio 2027

Renato ha eseguito la guida `docs/GUIDA_TEST_TROVA_PC.md`.

- PC trovato: sì, **192.168.68.59**.
- Stesso IPv4 sul PC. Rete Wi‑Fi: WINDTRE-FE1BEB.
- Esito dopo il tocco: **PC scelto, con il nome o l’indirizzo usato.** e sotto **192.168.68.59**.
- Inserimento a mano: non servito.
- Nome del dispositivo: non comparso. In elenco c’era l’indirizzo.

Questo esito non mette la ricerca dentro MediaManager e non approva i fac-simile v6.0.
