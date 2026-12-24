# Inventario pagina — Setup caso A

**Stato:** approvato  
**Approvazione Renato:** 24/12/2026 — OK inventario  
**Data:** 2026-12-24  
**Specifica unica della tranche:** PPTX `docs/reference/Revisione_Setup_Iniziale_integrata_V1.5_336c.pptx` (slide 8 e slide 17–20) + correzioni e testi convalidati da Renato il 24/12/2026  
**Registro / terminologia:** Registro V1.5b approvato il 15/12/2026, solo per le righe non riscritte; per il caso A i testi riscritti da Renato il 24/12/2026 sostituiscono il Registro. `docs/TERMINOLOGIA_UI.md`  
**PDF (lettura tablet):** `docs/INVENTARIO_SETUP_CASO_A.pdf` · `/opt/cursor/artifacts/INVENTARIO_SETUP_CASO_A.pdf`

Ciclo: primo Acquisisci senza Catalogo → pagina slide 8 → Attiva Catalogo → Aggiungi Fonti → Riepilogo → Acquisisci → Home.

Una riga = un titolo, un testo o un controllo visibile. Colonne **In app** e **OK/KO** vuote fino al codice.

REGOLE §12: inventario approvato. Codice solo dopo OK di Renato anche sul PDF pagine (§4bis).

## Inventario

| # | Pagina | Elemento (titolo / testo / controllo) | Fonte | Atteso (letterale) | In app (dopo codice) | OK/KO |
|---|--------|----------------------------------------|-------|--------------------|----------------------|-------|
| 1 | Primo Acquisisci | Azione | Renato 24/12/2026; PPTX slide 8 | Dopo il tocco su Acquisisci, senza Catalogo, si apre la pagina della slide 8 | | |
| 2 | Setup prima acquisizione | Titolo | PPTX slide 8 | Setup prima acquisizione | | |
| 3 | Setup prima acquisizione | Sottotitolo | PPTX slide 8 | Censimento dei dispositivi e setup del Catalogo personale | | |
| 4 | Setup prima acquisizione | Testo stampa | PPTX slide 8; Renato ok | L'intera guida può essere stampata qui [stampa] | | |
| 5 | Setup prima acquisizione | Controllo stampa | PPTX slide 8 | [stampa] | | |
| 6 | Setup prima acquisizione | Descrizione | PPTX slide 8 | Questa procedura ti consente di censire i dispositivi dove hai le tue foto / video e di configurare il Catalogo personale dove raccoglierle. | | |
| 7 | Setup prima acquisizione | Sottotitolo dispositivi | Renato 24/12/2026; fac-simile slide 8 | Dove hai le tue foto e i video? | | |
| 8 | Setup prima acquisizione | Label cornice dispositivi | Renato 24/12/2026; PPTX slide 8 | Seleziona i dispositivi | | |
| 9 | Setup prima acquisizione | Voce elenco | PPTX slide 8 | Questo dispositivo | | |
| 10 | Setup prima acquisizione | Voce elenco | PPTX slide 8 | PC Windows | | |
| 11 | Setup prima acquisizione | Voce elenco | PPTX slide 8 | Disco di rete / NAS | | |
| 12 | Setup prima acquisizione | Voce elenco | PPTX slide 8 | Cloud | | |
| 13 | Setup prima acquisizione | Default elenco dispositivi | PPTX slide 8 | Questo dispositivo | | |
| 14 | Setup prima acquisizione | Sottotitolo scelta Catalogo | PPTX slide 8 | Dove vuoi tenere il Catalogo Personale? | | |
| 15 | Setup prima acquisizione | Label cornice scelta Catalogo | Fac-simile slide 8 | Seleziona il dispositivo | | |
| 16 | Setup prima acquisizione | Controllo scelta Catalogo | PPTX slide 8 | Combo con i soli dispositivi selezionati; una sola scelta | | |
| 17 | Setup prima acquisizione | Sottotitolo nome Catalogo | PPTX slide 8 | Come vuoi chiamare il Catalogo? | | |
| 18 | Setup prima acquisizione | Campo nome Catalogo | PPTX slide 8; fac-simile | Riquadro di input. Nel fac-simile il valore mostrato è MyMedia | | |
| 19 | Setup prima acquisizione | Sottotitolo nome dispositivo | PPTX slide 8 | Come vuoi chiamare Questo dispositivo? | | |
| 20 | Setup prima acquisizione | Campo nome dispositivo | PPTX slide 8; fac-simile | Riquadro di input. Nel fac-simile il valore mostrato è S25 Ultra di RENATO | | |
| 21 | Setup prima acquisizione | Bottone | PPTX slide 8 | Annulla | | |
| 22 | Setup prima acquisizione | Bottone | PPTX slide 8 | Conferma | | |
| 23 | Setup prima acquisizione | Errore nessun dispositivo | Registro MSG-F1-01; Renato ok | Seleziona almeno un dispositivo. | | |
| 24 | Setup prima acquisizione | Errore nessuna scelta Catalogo | Registro MSG-F2-01; Renato ok | Scegli su quale dispositivo tenere il Catalogo. | | |
| 25 | Setup prima acquisizione | Errore nome Catalogo | Renato 24/12/2026 | Nome Catalogo non valido: 3–20 caratteri alfanumerici, inizia con una lettera, (no caratteri speciali o spazi). | | |
| 26 | Setup prima acquisizione | Criterio nome Catalogo | Renato 24/12/2026 | Ammessi: lettere, numeri, `_` e `-`. Inizia con una lettera. Lunghezza 3–20. Niente spazi. | | |
| 27 | Setup prima acquisizione | Errore nome dispositivo vuoto | Renato 24/12/2026 | Assegna un nome al dispositivo dove hai installato l'app. | | |
| 28 | Attiva Catalogo | Titolo | PPTX slide 17, senza F7 | Configura sede: Questo dispositivo | | |
| 29 | Attiva Catalogo | Bottone | PPTX slide 17; Renato ok | Attiva Catalogo | | |
| 30 | Attiva Catalogo | Effetto di Attiva Catalogo | Renato ok | Apre il selettore cartelle Android | | |
| 31 | Attiva Catalogo | Bottone | Renato ok | Indietro | | |
| 32 | Attiva Catalogo | Effetto di Indietro | Renato ok | Torna a Setup prima acquisizione con i dati già inseriti | | |
| 33 | Attiva Catalogo | Errore autorizzazione | Renato 24/12/2026 | Per accedere alla cartella devi concedere la relativa autorizzazione | | |
| 34 | Attiva Catalogo | Errore cartella non scrivibile | Renato 24/12/2026 | La cartella selezionata non consente di salvare il Catalogo: scegline un'altra | | |
| 35 | Attiva Catalogo | Errore verifica | Renato 24/12/2026 | Al momento non è possibile verificare l’accesso. Riprova più tardi | | |
| 36 | Aggiungi Fonti | Titolo | PPTX slide 18; Renato: no F7 | Aggiungi Fonti | | |
| 37 | Aggiungi Fonti | Istanza | PPTX slide 18 | Questo dispositivo | | |
| 38 | Aggiungi Fonti | Bottone selettore | Registro, azione Scegli cartella; Renato | Scegli cartella | | |
| 39 | Aggiungi Fonti | Bottone conferma | Renato 24/12/2026 | Salva Fonte | | |
| 40 | Aggiungi Fonti | Successo | Renato 24/12/2026 | Fonte di acquisizione aggiunta. | | |
| 41 | Aggiungi Fonti | Cartella già presente | Renato 24/12/2026 | Questa cartella è già presente tra le Fonti di acquisizione. | | |
| 42 | Aggiungi Fonti | Fallimento | Renato 24/12/2026 | Non è stato possibile aggiungere la Fonte di acquisizione. Riprova. | | |
| 43 | Aggiungi Fonti | Stessa cartella del Catalogo | Renato 24/12/2026 | Usa una cartella per il Catalogo diversa da quella della Fonte di acquisizione. | | |
| 44 | Aggiungi Fonti | Azione stessa cartella | Renato 24/12/2026 | Non consentire l'uso della stessa cartella | | |
| 45 | Aggiungi Fonti | Azione stessa cartella | Renato 24/12/2026 | Seleziona un'altra cartella | | |
| 46 | Aggiungi Fonti | Catalogo attivo senza Fonte | Renato 24/12/2026 | Catalogo attivo. Ora puoi iniziare l'acquisizione di foto e video. Vai su Acquisisci per aggiungere la prima fonte. | | |
| 47 | Riepilogo | Titolo | PPTX slide 19 | Riepilogo | | |
| 48 | Riepilogo | Riga Catalogo | PPTX slide 19 | Catalogo: [nome] | | |
| 49 | Riepilogo | Riga scelta Catalogo | PPTX slide 19 | Sede: [istanza] — [stato] | | |
| 50 | Riepilogo | Elenco istanze | PPTX slide 19 | Istanze censite: elenco e stato per ciascuna | | |
| 51 | Riepilogo | Elenco Fonti | PPTX slide 19 | Fonti registrate: cartelle e stato | | |
| 52 | Riepilogo | Incomplete | PPTX slide 19; Renato ok | Da completare | | |
| 53 | Riepilogo | Testo | Renato 24/12/2026 | Il Catalogo è stato creato. In Acquisisci compaiono solo le Fonti di acquisizione già configurate. | | |
| 54 | Riepilogo | Testo fine Setup | Renato 24/12/2026 | Configurazione ultimata. Apri Acquisisci per acquisire le foto e i video nel Catalogo. | | |
| 55 | Riepilogo | Stato | PPTX slide 20; Renato ok | Online | | |
| 56 | Riepilogo | Stato | PPTX slide 20; Renato ok | Offline | | |
| 57 | Riepilogo | Bottone | Renato 24/12/2026 | Continua | | |
| 58 | Riepilogo | Effetto di Continua | Renato 24/12/2026 | Apre Acquisisci | | |
| 59 | Riepilogo | Bottone | PPTX slide 19 | Esci e riprendi successivamente | | |
| 60 | Riepilogo | Dialogo sospensione | Renato 24/12/2026 | Esci e riprendi successivamente dal punto della interruzione. | | |
| 61 | Riepilogo | Bottone | PPTX slide 19 | Chiudi definitivamente il censimento | | |
| 62 | Riepilogo | Dialogo chiusura con incomplete | Renato 24/12/2026 | Se chiudi ora il censimento dei dispositivi non potrai acquisire le foto e i video nel Catalogo. | | |
| 63 | Riepilogo | Dialogo chiusura completa | Renato 24/12/2026 | Configurazione completa | | |
| 64 | Riepilogo | Bottone se incomplete | PPTX slide 19 | Completa ora | | |
| 65 | Acquisisci | Titolo | PPTX slide 20 | Acquisisci | | |
| 66 | Acquisisci | Riga Catalogo | PPTX slide 20 | Catalogo: [nome] | | |
| 67 | Acquisisci | Elenco | PPTX slide 20 | Fonti / Cartelle registrate e usabili | | |
| 68 | Acquisisci | Riga Fonte | PPTX slide 20 | Nome dispositivo · percorso completo · stato Online/Offline | | |
| 69 | Acquisisci | Controllo | PPTX slide 20 | Selezione della cartella | | |
| 70 | Acquisisci | Bottone | TERMINOLOGIA_UI; Renato ok | CONFERMA | | |
| 71 | Acquisisci | Nessuna Fonte usabile | Renato 24/12/2026 | Fonti di acquisizione non fruibili. Aggiungine un’altra o completa la configurazione. | | |
| 72 | Home | Titolo blocco | Renato ok | Catalogo personale | | |
| 73 | Home | Nome Catalogo | Renato ok | [nome Catalogo] | | |
| 74 | Home | Scelta Catalogo | Renato ok | sede | | |
| 75 | Home | Stato | Renato ok | Online | | |
| 76 | Home | Stato | Renato ok | Offline | | |

## Residui vietati nel percorso della tranche

| # | Residuo del flusso precedente | Dove sarebbe visibile | Assente? OK/KO |
|---|-------------------------------|------------------------|----------------|
| R1 | Messaggio o bottone intermedi su Acquisisci prima della slide 8 | Primo Acquisisci senza Catalogo | |
| R2 | F7 — | Titoli Attiva Catalogo e Aggiungi Fonti | |
| R3 | Registra Fonte | Aggiungi Fonti | |
| R4 | Fonte registrata | Aggiungi Fonti | |
| R5 | Uso della stessa cartella per Catalogo e Fonte | Aggiungi Fonti | |
| R6 | Vai ad Acquisisci | Riepilogo | |
| R7 | Pagine F1–F6 | Dopo Conferma, nel ciclo caso A | |
| R8 | accesso ai file / Consenti nelle impostazioni | Attiva Catalogo | |
| R9 | Crea | Primo Acquisisci | |
| R10 | Prima di utilizzare questa funzione devi creare il Catalogo personale | Primo Acquisisci | |

## Note operative (agente)

- Inventario approvato il 24/12/2026. Colonne fino ad **Atteso** restano il contratto.
- Codice solo dopo OK anche sul PDF pagine. Implementare solo queste righe.
- Dopo il codice: riempire **In app** e **OK/KO**. Qualsiasi KO → niente consegna.
- Conformità senza questa tabella = non valida (REGOLE §12.7).
