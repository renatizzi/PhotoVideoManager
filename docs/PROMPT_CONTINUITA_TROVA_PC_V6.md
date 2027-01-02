# Prompt di continuità — dopo la prova Trova il PC

**Data:** 2 gennaio 2027 (Europe/Rome)  
**Uso:** primo messaggio di una **nuova** sessione, un solo agente.  
**PDF (lettura tablet):** `docs/PROMPT_CONTINUITA_TROVA_PC_V6.pdf` · `/opt/cursor/artifacts/PROMPT_CONTINUITA_TROVA_PC_V6.pdf`

Incolla questo intero documento come primo messaggio. Non spezzare in più agenti.

---

## Dove aprire la nuova chat

La nuova chat va aperta sul progetto **PhotoVideoManager** (app: MediaManager).

- Repository: `renatizzi/PhotoVideoManager`
- Branch di lavoro: `cursor/inventario-setup-caso-a-b89a`
- Ultimo commit di questa sessione: vedere `git log -1` sul branch. Dopo la prova: verbale `docs/STATO_02_01_2027.md`

Non aprire la nuova chat su `main`: su `main` il progetto non c’è.  
Non continuare nella chat della simulazione web: quella chat non è il progetto PhotoVideoManager.

---

## Perché si apre una sessione nuova

La sessione precedente è lunga e già riassunta.  
La prova sul telefono, per trovare il PC, è conclusa con esito positivo.

---

## Regole da leggere per prime

1. `AGENTS.md`
2. `docs/REGOLE_COLLABORAZIONE_MEDIAMANAGER.md` — in particolare **§4bis, §9, §11, §12, §13**
3. `docs/PVM_Nota_Integrata.md` — Nota Integrata **v6.0**, ufficiale e vigente dal 01/01/2027
4. `docs/HANDOFF_V6_RESET.md`
5. `docs/INVENTARIO_PAGINA_TEMPLATE.md`
6. `docs/STATO_02_01_2027.md`
7. `docs/PIANO_OPERATIVO_SETUP_V6_02_01_2027.md`

---

## Stato raggiunto (2 gennaio 2027)

### Prodotto

- Nota vigente: v6.0. USB Only, `DATI_CIFS.json`, app CIFS esterna, divieto di client SMB nativo e divieto di scansione Wi‑Fi sono revocati.
- W1 (Questo dispositivo / Caso A) e W3 (Google Drive / Cloud) restano sul percorso attuale.
- W2 e W4, ordine già deciso: (1) scansione Wi‑Fi / scelta dispositivo, (2) utente e password, (3) elenco e scelta della cartella condivisa, (4) conferma e fine Setup.
- I fac-simile restano da adattare uno per uno, prima del codice di prodotto, per approvazione di Renato.
- L’app MediaManager, oggi, non cerca ancora da sola il PC sulla Wi‑Fi.

### Prova web

- Simulazione pubblicata: punti 2 e 3 OK.
- Punto 1 della simulazione web resta aperto in `docs/LOCK_SIMULAZIONE_SETUP_PC.md`: una pagina sul cloud non può scandire la rete di casa.
- Quella strada web non risolve la ricerca del PC.

### Prova Android Trova il PC

App di sola prova, separata da MediaManager. Non sostituisce MediaManager.

- APK: `TrovaPC-0.1.0-prova-vc1-debug.apk`, versione `0.1.0-prova`, codice `1`
- Modulo: `:trovapc`
- Specifica: `docs/ANTEPRIMA_PROVA_TROVA_PC.md`
- Inventario: `docs/INVENTARIO_PROVA_TROVA_PC.md`
- Guida: `docs/GUIDA_TEST_TROVA_PC.md`

Esito della prova di Renato, 2 gennaio 2027:

1. Dopo **Cerca il PC** il telefono ha mostrato **192.168.68.59**.
2. Sul PC, in Impostazioni → Rete → Wi‑Fi → proprietà, IPv4 era **192.168.68.59**. Rete Wi‑Fi: WINDTRE-FE1BEB.
3. Dopo il tocco su **192.168.68.59** è comparso: **PC scelto, con il nome o l’indirizzo usato.** e sotto **192.168.68.59**.
4. L’inserimento a mano non è servito.
5. In questa prova il PC è comparso con l’indirizzo, senza il nome del dispositivo.

Conclusione di questa prova: sulla rete di casa il telefono ha trovato il PC. La ricerca Android è utilizzabile come base per il passo successivo. Non è ancora dentro MediaManager.

### Annotazione ancora da approfondire

`docs/ANNOTAZIONE_CONDIVISIONE_INTERO_PC_V6.md`: condividere l’intero PC, per usare dischi interni ed esterni. Solo annotata. Non analizzata e non decisa.

---

## Dopo le prove del 2 gennaio 2027

- Documentazione aggiornata: `docs/STATO_02_01_2027.md`.
- Piano operativo proposto, in attesa di Renato: `docs/PIANO_OPERATIVO_SETUP_V6_02_01_2027.md`.
- Regola di lettura completa: REGOLE §13.

## Primo compito della nuova sessione

Nessun codice. Nessuna APK. Nessuna nuova prova sul telefono.

1. Confermare di aver letto le regole, questo stato e il piano operativo.
2. Attendere che Renato dica se il piano è chiaro, oppure quale punto non torna.
3. Non integrare la ricerca in MediaManager, non adattare i fac-simile e non aprire la condivisione dell’intero PC, finché Renato non lo chiede.

---

## Non fare

- Non ripartire da `main`.
- Non riaprire USB, script, `DATI_CIFS.json` o CIFS esterno.
- Non dichiarare MediaManager pronta per il Setup PC v6.0.
- Non sostituire la Nota, i fac-simile o l’inventario con una sintesi propria.
