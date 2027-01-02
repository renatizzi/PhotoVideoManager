# Guida prova — Trova il PC

**PDF (lettura tablet):** `docs/GUIDA_TEST_TROVA_PC.pdf` · `/opt/cursor/artifacts/GUIDA_TEST_TROVA_PC.pdf`

**APK:** `/opt/cursor/artifacts/TrovaPC-0.1.0-prova-vc1-debug.apk`  
Versione `0.1.0-prova`, codice `1`. Si installa accanto a MediaManager. Non la sostituisce.

Una sola sessione. Telefono e PC sulla stessa Wi‑Fi di casa.

## Obiettivo

Vedere se il telefono trova il PC. Se non lo trova, usare le istruzioni per scrivere nome o indirizzo.

## Preparazione

1. Accendi il PC e lascialo sulla Wi‑Fi di casa.
2. Collega il telefono alla stessa Wi‑Fi. Non usare i dati mobili.
3. Installa l’APK della prova.
4. Se il telefono chiede il permesso di trovare i dispositivi vicini, consenti.

## Procedura

1. Apri l’app **Trova il PC**.
2. Tocca **Cerca il PC**.
3. Attendi la fine di **Ricerca in corso**.
4. Se compare il tuo PC, toccalo.
5. Se non compare, leggi **Se il PC non compare**, scrivi il nome oppure l’indirizzo, poi tocca **Usa questo nome o indirizzo**.
6. Controlla l’esito: **PC scelto, con il nome o l’indirizzo usato.**

## Risultato atteso

- Il PC compare nell’elenco, con il suo nome o il suo indirizzo.
- Oppure, se non compare, le istruzioni permettono di scrivere nome o indirizzo e arrivare all’esito.

## Segnali di errore

- Il telefono dice che non è collegato alla rete Wi‑Fi.
- La ricerca finisce e il PC non compare, e le istruzioni non bastano a trovare nome o indirizzo.
- L’esito non compare dopo aver scelto il PC o dopo l’inserimento a mano.

## Riscontro

Invia:
- PC trovato sì/no
- nome o indirizzo comparso, oppure quello scritto a mano
- una foto della schermata finale

## Esito della prova di Renato — 2 gennaio 2027

1. Dopo **Cerca il PC** il telefono ha mostrato **192.168.68.59**.
2. Sul PC, IPv4 era **192.168.68.59**. Rete Wi‑Fi: WINDTRE-FE1BEB.
3. Dopo il tocco è comparso: **PC scelto, con il nome o l’indirizzo usato.** e sotto **192.168.68.59**.
4. L’inserimento a mano non è servito.
5. Il PC è comparso con l’indirizzo, senza il nome del dispositivo.

Esito: positivo per trovare il PC sulla rete di casa. La ricerca non è ancora dentro MediaManager.
