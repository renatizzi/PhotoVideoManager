# Punto della situazione — Setup del Catalogo

**PDF (lettura tablet):** `docs/PUNTO_SITUAZIONE_SETUP_V6.pdf` · `/opt/cursor/artifacts/PUNTO_SITUAZIONE_SETUP_V6.pdf`

1 gennaio 2027. Nessun codice nuovo in questo documento. Inventario non OK.  
Aggiornamento 2 gennaio 2027: `docs/STATO_02_01_2027.md`. La prova Trova il PC ha trovato il PC sulla rete di casa. MediaManager non cerca ancora i dispositivi. I fac-simile v6.0 restano proposte non approvate.

## 1. Perché siamo qui

Hai cambiato approccio perché il Setup precedente era troppo farraginoso: cavo USB, script sul PC, file da copiare, e un’app esterna CIFS.

Hai chiesto di rivedere la documentazione ufficiale sul Setup. L’idea è usare la rete Wi‑Fi di casa per configurare PC, NAS e Catalogo.

La Nota Integrata v6.0, approvata da te il 1° gennaio 2027, è il testo ufficiale vigente. Il vecchio testo v5.6 resta solo come storia.

## 2. Cosa stavo facendo, e perché era difficile da seguire

Prima di toccare l’app, le regole chiedono di aggiornare i documenti di schermata, uno per uno, e di farteli approvare.

Ho iniziato dal primo file: il PowerPoint del Setup. Ho lasciato l’originale e ho preparato una copia con le nuove pagine PC e NAS.

Quel passaggio era corretto sul metodo, ma troppo tecnico per chi legge dal telefono. Dovevo prima spiegarti, in parole semplici, dove siamo e dove vogliamo andare. Questo foglio serve a quello.

## 3. Cosa fa oggi l’app (situazione attuale)

Versione in sviluppo: 0.16.120-preview. Aspetto e struttura restano quelli già definiti: Home, barre, Acquisisci.

**Questo dispositivo (caso A).** Funziona senza USB e senza CIFS. Scegli una cartella sul telefono o tablet. Questo percorso resta com’è.

**Google Drive / Cloud.** Resta il percorso attuale: account Google e scelta cartella. Non è il problema USB/CIFS.

**PC.** Oggi il Setup chiede il cavo USB, crea file sul telefono, li fa copiare sul PC, fa partire uno script, riporta indietro un file di dati, poi apre l’app esterna CIFS e infine fa scegliere la cartella.

**NAS / disco di rete.** Oggi chiede di installare e configurare CIFS Documents Provider, poi di tornare in MediaManager a scegliere la cartella.

**Acquisisci da PC o rete.** Anche lì compaiono ancora i comandi «Apri CIFS».

L’app, oggi, non cerca da sola PC e NAS sulla Wi‑Fi e non apre le cartelle di rete da sola. Il collegamento SMB interno non è ancora realizzato.

## 4. Soluzione che propongo

Sostituire solo il Setup di PC e NAS. Non rifare Home, layout, caso A e Cloud.

La soluzione è quella già scritta nella Nota v6.0. Non ne invento un’altra.

1. Telefono e PC o NAS sulla stessa Wi‑Fi di casa.
2. L’app cerca i dispositivi in rete e mostra un elenco. Se uno non compare, puoi scrivere a mano indirizzo IP o nome.
3. Scegli il dispositivo. Inserisci utente e password dentro MediaManager. La password resta protetta sul telefono, non in chiaro.
4. L’app mostra le cartelle condivise. Ne scegli una.
5. Confermi. Fine Setup.

Niente cavo USB. Niente script sul PC. Niente file DATI_CIFS. Niente app CIFS esterna.

Le foto e i video restano sul PC o sul NAS. L’app li legge dalla rete.

Dopo il primo accesso riuscito, l’app può ricordare la password. Nelle impostazioni della fonte ci sarà un pulsante chiaro per dimenticare le credenziali o disconnettersi.

Per chi programma, i pezzi tecnici già decisi sono: ricerca in rete Wi‑Fi, controllo della porta di condivisione, collegamento SMB dentro l’app, password custodita solo sul dispositivo. A te non serve usarli in chat.

## 5. Cosa non cambia

- Aspetto e struttura già definiti.
- Setup su questo dispositivo.
- Setup Google Drive / Cloud.
- Catalogo personale, Acquisisci, Importa, nel funzionamento già congelato. Cambia solo il modo di raggiungere le cartelle di PC e NAS.

## 6. Come intendo procedere, prima del codice

Il piano aggiornato al 2 gennaio 2027 è in `docs/PIANO_OPERATIVO_SETUP_V6_02_01_2027.md`.

1. Tu leggi il verbale di oggi e il piano, e mi dici se il quadro è chiaro.
2. Poi, un file alla volta, ti mostro le nuove pagine di Setup PC e NAS, in PDF, con i testi. I messaggi di errore (Wi‑Fi assente, nessun dispositivo, password errata) te li propongo; non sono già approvati.
3. Solo dopo la tua approvazione delle pagine si scrive il codice.
4. Dopo il codice: controlli interni, poi inventario riga per riga. Nessuna prova sul telefono finché quei controlli non sono a posto.

I sei documenti originali restano conservati. Non li sostituisco.

La PR #71 resta aperta e non va unita.

## 7. Cosa ti chiedo ora

Leggi il verbale `docs/STATO_02_01_2027.md` e il piano `docs/PIANO_OPERATIVO_SETUP_V6_02_01_2027.md`.

Dimmi se il quadro è chiaro, oppure quale punto non torna.

Non serve che tu scelga i dettagli tecnici. Quelli restano a me, dentro quanto già approvato nella Nota v6.0.
