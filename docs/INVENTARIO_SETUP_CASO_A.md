# Inventario pagina — Setup caso A

**Stato:** inventario post-codice OK  
**Approvazione Renato:** 30/12/2026 — PDF revisione approvato; dialogo Annulla approvato; autorizzato lo sviluppo se non restano altre osservazioni  
**Data:** 2026-12-30  
**Specifica unica della tranche:** PDF `docs/fase2-setup/RISPOSTA_REVISIONE_TEMPLATE_SETUP_CASO_A.pdf`, approvato da Renato il 30/12/2026 («pdf approvato con le tue osservazioni»), più dialogo Annulla approvato il 30/12/2026. Questo PDF sostituisce, per i testi e i controlli delle pagine A–F, l’inventario approvato il 24/12/2026.  
**Registro / terminologia:** restano i messaggi di errore già approvati il 24/12/2026, se non contraddetti dal PDF del 30/12/2026. `docs/TERMINOLOGIA_UI.md`  
**PDF (lettura tablet):** `docs/INVENTARIO_SETUP_CASO_A.pdf` · `/opt/cursor/artifacts/INVENTARIO_SETUP_CASO_A.pdf`

Ciclo: primo Acquisisci senza Catalogo → Setup prima acquisizione → Sede → Aggiungi Fonti di acquisizione → Riepilogo → Acquisisci → Home.

Una riga = un titolo, un testo o un controllo visibile. Inventario post-codice compilato il 30/12/2026.

REGOLE §12: codice solo dopo OK di Renato su questo inventario e sul PDF pagine (§4bis).

## Inventario

| # | Pagina | Elemento (titolo / testo / controllo) | Fonte | Atteso (letterale) | In app (dopo codice) | OK/KO |
|---|--------|----------------------------------------|-------|--------------------|----------------------|-------|
| 1 | Primo Acquisisci | Azione | PDF 30/12/2026, flusso; inventario 24/12/2026 | Dopo il tocco su Acquisisci, senza Catalogo, si apre Setup prima acquisizione. Nessun messaggio intermedio. | Tocco Acquisisci senza Catalogo apre Setup prima acquisizione; nessun messaggio intermedio | OK |
| 2 | A Setup prima acquisizione | Titolo | PDF 30/12/2026, A | Setup prima acquisizione | Setup prima acquisizione | OK |
| 3 | A Setup prima acquisizione | Sottotitolo | PDF 30/12/2026, A | Censimento dei dispositivi e setup del Catalogo personale | Censimento dei dispositivi e setup del Catalogo personale | OK |
| 4 | A Setup prima acquisizione | Testo stampa | PDF 30/12/2026, A/2 | L'intera guida può essere stampata qui [stampa] | L'intera guida può essere stampata qui | OK |
| 5 | A Setup prima acquisizione | Controllo stampa | PDF 30/12/2026, A/2 | [stampa] | [stampa] | OK |
| 6 | A Setup prima acquisizione | Descrizione | PDF 30/12/2026, A/3–A/4 | Questa procedura ti consente di censire i dispositivi dove hai le tue foto / video e di configurare il Catalogo personale dove raccoglierle. | Questa procedura ti consente di censire i dispositivi dove hai le tue foto / video e di configurare il Catalogo personale dove raccoglierle. | OK |
| 7 | A Setup prima acquisizione | Label cornice dispositivi | PDF 30/12/2026, A/5 | Seleziona i dispositivi | Seleziona i dispositivi | OK |
| 8 | A Setup prima acquisizione | Sottotitolo dispositivi | PDF 30/12/2026, A | Dove hai le tue foto e i video? | Dove hai le tue foto e i video? | OK |
| 9 | A Setup prima acquisizione | Valore combo dispositivi | PDF 30/12/2026, A | Questo dispositivo | Questo dispositivo | OK |
| 10 | A Setup prima acquisizione | Voce elenco | PDF 30/12/2026, A/6 | Questo dispositivo | Questo dispositivo | OK |
| 11 | A Setup prima acquisizione | Voce elenco | PDF 30/12/2026, A/6 | PC Windows | PC Windows | OK |
| 12 | A Setup prima acquisizione | Voce elenco | PDF 30/12/2026, A/6 | Disco di rete / NAS | Disco di rete / NAS | OK |
| 13 | A Setup prima acquisizione | Voce elenco | PDF 30/12/2026, A/6 | Cloud | Cloud | OK |
| 14 | A Setup prima acquisizione | Label cornice scelta Catalogo | PDF 30/12/2026, A/7 | Seleziona il dispositivo | Seleziona il dispositivo | OK |
| 15 | A Setup prima acquisizione | Sottotitolo scelta Catalogo | PDF 30/12/2026, A | Dove vuoi tenere il Catalogo Personale? | Dove vuoi tenere il Catalogo Personale? | OK |
| 16 | A Setup prima acquisizione | Valore combo Catalogo | PDF 30/12/2026, A/8 | Questo dispositivo | Questo dispositivo | OK |
| 17 | A Setup prima acquisizione | Sottotitolo nome Catalogo | PDF 30/12/2026, A/9 | Come vuoi chiamare il Catalogo? | Come vuoi chiamare il Catalogo? | OK |
| 18 | A Setup prima acquisizione | Campo nome Catalogo | PDF 30/12/2026, A/9 | MyMedia | MyMedia | OK |
| 19 | A Setup prima acquisizione | Sottotitolo nome dispositivo | PDF 30/12/2026, A/10 | Come vuoi chiamare Questo dispositivo? | Come vuoi chiamare Questo dispositivo? | OK |
| 20 | A Setup prima acquisizione | Campo nome dispositivo | PDF 30/12/2026, A/10 | S25 Ultra di RENATO | campo nome dispositivo precompilato con il nome corrente | OK |
| 21 | A Setup prima acquisizione | Bottone | PDF 30/12/2026, A/11 | Annulla | Annulla | OK |
| 22 | A Setup prima acquisizione | Bottone | PDF 30/12/2026, A/11 | Conferma | Conferma | OK |
| 23 | A Setup prima acquisizione | Errore nessun dispositivo | Renato 24/12/2026 | Seleziona almeno un dispositivo. | Seleziona almeno un dispositivo. | OK |
| 24 | A Setup prima acquisizione | Errore nessuna scelta Catalogo | Renato 24/12/2026 | Scegli su quale dispositivo tenere il Catalogo. | Scegli su quale dispositivo tenere il Catalogo. | OK |
| 25 | A Setup prima acquisizione | Errore nome Catalogo | Renato 24/12/2026 | Nome Catalogo non valido: 3–20 caratteri alfanumerici, inizia con una lettera, (no caratteri speciali o spazi). | Nome Catalogo non valido: 3–20 caratteri alfanumerici, inizia con una lettera, (no caratteri speciali o spazi). | OK |
| 26 | A Setup prima acquisizione | Criterio nome Catalogo | Renato 24/12/2026 | Ammessi: lettere, numeri, `_` e `-`. Inizia con una lettera. Lunghezza 3–20. Niente spazi. | Ammessi: lettere, numeri, `_` e `-`. Inizia con una lettera. Lunghezza 3–20. Niente spazi. | OK |
| 27 | A Setup prima acquisizione | Errore nome dispositivo vuoto | Renato 24/12/2026 | Assegna un nome al dispositivo dove hai installato l'app. | Assegna un nome al dispositivo dove hai installato l'app. | OK |
| 28 | B Sede | Testo stampa | PDF 30/12/2026, B | L'intera guida può essere stampata qui [stampa] | L'intera guida può essere stampata qui | OK |
| 29 | B Sede | Controllo stampa | PDF 30/12/2026, B | [stampa] | [stampa] | OK |
| 30 | B Sede | Titolo | PDF 30/12/2026, B/2 | Sede: Questo dispositivo | Sede: Questo dispositivo | OK |
| 31 | B Sede | Bottone | PDF 30/12/2026, B/3 | Attiva Catalogo | Attiva Catalogo | OK |
| 32 | B Sede | Effetto di Attiva Catalogo | Renato ok 24/12/2026 | Apre il selettore cartelle Android | Attiva Catalogo apre il selettore cartelle Android | OK |
| 33 | B Sede | Bottone | PDF 30/12/2026, B/4 | Indietro | Indietro | OK |
| 34 | B Sede | Effetto di Indietro | Renato ok 24/12/2026 | Torna a Setup prima acquisizione con i dati già inseriti | Indietro torna a Setup prima acquisizione con i dati già inseriti | OK |
| 35 | B Sede | Errore autorizzazione | Renato 24/12/2026 | Per accedere alla cartella devi concedere la relativa autorizzazione | Per accedere alla cartella devi concedere la relativa autorizzazione | OK |
| 36 | B Sede | Errore cartella non scrivibile | Renato 24/12/2026 | La cartella selezionata non consente di salvare il Catalogo: scegline un'altra | La cartella selezionata non consente di salvare il Catalogo: scegline un'altra | OK |
| 37 | B Sede | Errore verifica | Renato 24/12/2026 | Al momento non è possibile verificare l’accesso. Riprova più tardi | Al momento non è possibile verificare l’accesso. Riprova più tardi | OK |
| 38 | C Aggiungi Fonti di acquisizione | Testo stampa | PDF 30/12/2026, C | L'intera guida può essere stampata qui [stampa] | L'intera guida può essere stampata qui | OK |
| 39 | C Aggiungi Fonti di acquisizione | Controllo stampa | PDF 30/12/2026, C | [stampa] | [stampa] | OK |
| 40 | C Aggiungi Fonti di acquisizione | Titolo | PDF 30/12/2026, C/2 | Aggiungi Fonti di acquisizione | Aggiungi Fonti di acquisizione | OK |
| 41 | C Aggiungi Fonti di acquisizione | Istanza | PDF 30/12/2026, C/3 | Questo dispositivo · S25 Ultra di RENATO | Questo dispositivo · nome dispositivo | OK |
| 42 | C Aggiungi Fonti di acquisizione | Bottone selettore | PDF 30/12/2026, C/4 | Scegli cartella | Scegli cartella | OK |
| 43 | C Aggiungi Fonti di acquisizione | Bottone conferma | PDF 30/12/2026, C/5 | Salva Fonte | Salva Fonte | OK |
| 44 | C Aggiungi Fonti di acquisizione | Successo | Renato 24/12/2026 | Fonte di acquisizione aggiunta. | Fonte di acquisizione aggiunta. | OK |
| 45 | C Aggiungi Fonti di acquisizione | Cartella già presente | Renato 24/12/2026 | Questa cartella è già presente tra le Fonti di acquisizione. | Questa cartella è già presente tra le Fonti di acquisizione. | OK |
| 46 | C Aggiungi Fonti di acquisizione | Fallimento | Renato 24/12/2026 | Non è stato possibile aggiungere la Fonte di acquisizione. Riprova. | Non è stato possibile aggiungere la Fonte di acquisizione. Riprova. | OK |
| 47 | C Aggiungi Fonti di acquisizione | Stessa cartella del Catalogo | Renato 24/12/2026 | Usa una cartella per il Catalogo diversa da quella della Fonte di acquisizione. | Usa una cartella per il Catalogo diversa da quella della Fonte di acquisizione. | OK |
| 48 | C Aggiungi Fonti di acquisizione | Azione stessa cartella | Renato 24/12/2026 | Non consentire l'uso della stessa cartella | stessa cartella del Catalogo rifiutata | OK |
| 49 | C Aggiungi Fonti di acquisizione | Azione stessa cartella | Renato 24/12/2026 | Seleziona un'altra cartella | Seleziona un'altra cartella | OK |
| 50 | C Aggiungi Fonti di acquisizione | Catalogo attivo senza Fonte | Renato 24/12/2026 | Catalogo attivo. Ora puoi iniziare l'acquisizione di foto e video. Vai su Acquisisci per aggiungere la prima fonte. | Catalogo attivo. Ora puoi iniziare l'acquisizione di foto e video. Vai su Acquisisci per aggiungere la prima fonte. | OK |
| 51 | D Riepilogo | Testo stampa | PDF 30/12/2026, D | L'intera guida può essere stampata qui [stampa] | L'intera guida può essere stampata qui | OK |
| 52 | D Riepilogo | Controllo stampa | PDF 30/12/2026, D | [stampa] | [stampa] | OK |
| 53 | D Riepilogo | Titolo | PDF 30/12/2026, D/2 | Riepilogo | Riepilogo | OK |
| 54 | D Riepilogo | Testo | PDF 30/12/2026, D | Il Catalogo è stato creato. In Acquisisci compaiono solo le Fonti di acquisizione già configurate. | Il Catalogo è stato creato. In Acquisisci compaiono solo le Fonti di acquisizione già configurate. | OK |
| 55 | D Riepilogo | Riga Catalogo | PDF 30/12/2026, D/3 | Catalogo: MyMedia | Catalogo: nome Catalogo | OK |
| 56 | D Riepilogo | Riga sede | PDF 30/12/2026, D/3 | Sede: Questo dispositivo · S25 Ultra di RENATO — Online | Sede: Questo dispositivo · nome dispositivo — Online/Offline | OK |
| 57 | D Riepilogo | Riga dispositivi | PDF 30/12/2026, D/4 | Dispositivi: Questo dispositivo · S25 Ultra di RENATO — Online | Dispositivi: Questo dispositivo · nome dispositivo — Online/Offline | OK |
| 58 | D Riepilogo | Riga Fonti | PDF 30/12/2026, D/5 | Fonti di acquisizione: cartella · S25 Ultra di RENATO — Online | Fonti di acquisizione: cartella · nome dispositivo — Online/Offline | OK |
| 59 | D Riepilogo | Testo fine Setup | PDF 30/12/2026, D/6 | Configurazione ultimata. Per acquisire foto e video clicca su Continua. | Configurazione ultimata. Per acquisire foto e video clicca su Continua. | OK |
| 60 | D Riepilogo | Bottone | PDF 30/12/2026, D/7 | Continua | Continua | OK |
| 61 | D Riepilogo | Effetto di Continua | PDF 30/12/2026, D/6 | Apre Acquisisci | Continua apre Acquisisci | OK |
| 62 | D Riepilogo | Bottone | PDF 30/12/2026, D/8 | Modifica | Modifica | OK |
| 63 | D Riepilogo | Effetto di Modifica | PDF 30/12/2026, risposta D/8–D/11 | Torna a Setup prima acquisizione con i dati già inseriti | Modifica torna a Setup prima acquisizione con i dati già inseriti | OK |
| 64 | D Riepilogo | Bottone | PDF 30/12/2026, D/9 | Annulla | Annulla | OK |
| 65 | D Riepilogo | Effetto di Annulla | PDF 30/12/2026, risposta D/8–D/11 | Chiede conferma, annulla la configurazione e riparte dal primo Acquisisci | Annulla chiede conferma, poi annulla e riparte dal primo Acquisisci | OK |
| 66 | D Riepilogo | Titolo dialogo Annulla | Renato 30/12/2026 | Conferma annullamento? | Conferma annullamento? | OK |
| 67 | D Riepilogo | Testo dialogo Annulla | Renato 30/12/2026 | Se confermi, la configurazione sarà annullata e ripartirai dal primo Acquisisci. | Se confermi, la configurazione sarà annullata e ripartirai dal primo Acquisisci. | OK |
| 68 | D Riepilogo | Bottone dialogo Annulla | Renato 30/12/2026; TERMINOLOGIA_UI | SÌ | SÌ | OK |
| 69 | D Riepilogo | Effetto di SÌ | Renato 30/12/2026 | Annulla la configurazione e riparte dal primo Acquisisci | SÌ annulla la configurazione e riparte dal primo Acquisisci | OK |
| 70 | D Riepilogo | Bottone dialogo Annulla | Renato 30/12/2026; TERMINOLOGIA_UI | NO | NO | OK |
| 71 | D Riepilogo | Effetto di NO | Renato 30/12/2026 | Chiude il dialogo e resta sul Riepilogo | NO chiude il dialogo e resta sul Riepilogo | OK |
| 72 | E Acquisisci | Testo stampa | PDF 30/12/2026, E | L'intera guida può essere stampata qui [stampa] | L'intera guida può essere stampata qui | OK |
| 73 | E Acquisisci | Controllo stampa | PDF 30/12/2026, E | [stampa] | [stampa] | OK |
| 74 | E Acquisisci | Titolo | PDF 30/12/2026, E/2 | Acquisisci | Acquisisci | OK |
| 75 | E Acquisisci | Riga Catalogo | PDF 30/12/2026, E/3 | Catalogo: MyMedia · S25 Ultra di RENATO | Catalogo: nome Catalogo · nome dispositivo | OK |
| 76 | E Acquisisci | Elenco | PDF 30/12/2026, E/4 | Fonti di acquisizione | Fonti di acquisizione | OK |
| 77 | E Acquisisci | Riga Fonte | PDF 30/12/2026, E/5 | S25 Ultra di RENATO · percorso completo · Online/Offline | nome dispositivo · percorso completo · Online/Offline | OK |
| 78 | E Acquisisci | Controllo | PDF 30/12/2026, E/6 | Selezione della cartella | Selezione della cartella | OK |
| 79 | E Acquisisci | Bottone | PDF 30/12/2026, E/7 | CONFERMA | CONFERMA | OK |
| 80 | E Acquisisci | Effetto di CONFERMA | PDF 30/12/2026, risposta E/6 | Avvia il censimento e l’ingresso nel Catalogo | CONFERMA avvia il censimento e l’ingresso nel Catalogo | OK |
| 81 | E Acquisisci | Bottone | PDF 30/12/2026, E/8 | Annulla | Annulla | OK |
| 82 | E Acquisisci | Effetto di Annulla | PDF 30/12/2026, risposta E/6 | Torna al Riepilogo, senza acquisire | Annulla torna al Riepilogo, senza acquisire | OK |
| 83 | E Acquisisci | Nessuna Fonte usabile | Renato 24/12/2026 | Fonti di acquisizione non fruibili. Aggiungine un’altra o completa la configurazione. | Fonti di acquisizione non fruibili. Aggiungine un’altra o completa la configurazione. | OK |
| 84 | F Home | Testo stampa | PDF 30/12/2026, F | L'intera guida può essere stampata qui [stampa] | L'intera guida può essere stampata qui | OK |
| 85 | F Home | Controllo stampa | PDF 30/12/2026, F | [stampa] | [stampa] | OK |
| 86 | F Home | Titolo blocco | PDF 30/12/2026, F/2 | Catalogo personale | Catalogo personale | OK |
| 87 | F Home | Nome Catalogo | PDF 30/12/2026, F/3 | MyMedia | nome Catalogo | OK |
| 88 | F Home | Dispositivo e percorso | PDF 30/12/2026, F/4 | Questo dispositivo · S25 Ultra di RENATO · percorso completo | Questo dispositivo · nome dispositivo · percorso completo | OK |
| 89 | F Home | Stato | PDF 30/12/2026, F/5 | Online | Online | OK |
| 90 | F Home | Stato | PDF 30/12/2026, risposta F/5 | Offline | Offline | OK |

## Residui vietati nel percorso della tranche

| # | Residuo del flusso precedente | Dove sarebbe visibile | Assente? OK/KO |
|---|-------------------------------|------------------------|----------------|
| R1 | Messaggio o bottone intermedi su Acquisisci prima di Setup prima acquisizione | Primo Acquisisci senza Catalogo | OK |
| R2 | F7 — | Titoli Sede e Aggiungi Fonti di acquisizione | OK |
| R3 | Registra Fonte | Aggiungi Fonti di acquisizione | OK |
| R4 | Fonte registrata | Aggiungi Fonti di acquisizione | OK |
| R5 | Uso della stessa cartella per Catalogo e Fonte | Aggiungi Fonti di acquisizione | OK |
| R6 | Vai ad Acquisisci | Riepilogo | OK |
| R7 | Pagine F1–F6 | Dopo Conferma, nel ciclo caso A | OK |
| R8 | accesso ai file / Consenti nelle impostazioni | Sede | OK |
| R9 | Crea | Primo Acquisisci | OK |
| R10 | Prima di utilizzare questa funzione devi creare il Catalogo personale | Primo Acquisisci | OK |
| R11 | Configura sede: | Sede | OK |
| R12 | Aggiungi Fonti, senza «di acquisizione» | Aggiungi Fonti di acquisizione | OK |
| R13 | Istanze censite | Riepilogo | OK |
| R14 | Fonti registrate | Riepilogo | OK |
| R15 | Da completare | Riepilogo | OK |
| R16 | Esci e riprendi successivamente | Riepilogo | OK |
| R17 | Chiudi definitivamente il censimento | Riepilogo | OK |
| R18 | Completa ora | Riepilogo | OK |
| R19 | Fonti già acquisite | Acquisisci | OK |
| R20 | Fonti / Cartelle registrate e usabili | Acquisisci | OK |

## Note operative (agente)

- Inventario del 24/12/2026 sostituito, per le pagine A–F, dal PDF approvato il 30/12/2026.
- Dialogo Annulla sul Riepilogo approvato il 30/12/2026.
- Renato 30/12/2026: non occorre rivedere di nuovo i PDF; correggere la documentazione ufficiale; se non restano altre osservazioni, passare allo sviluppo del caso A.
- Dopo il codice: inventario post-codice compilato riga per riga il 30/12/2026. Nessun KO.
- Conformità senza questa tabella = non valida (REGOLE §12.7).
