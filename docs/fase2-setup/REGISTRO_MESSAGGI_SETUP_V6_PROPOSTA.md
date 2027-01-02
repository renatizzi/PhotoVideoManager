# Fac-simile 5 — Registro messaggi Setup v6.0 (proposta, non approvata)

**PDF (lettura tablet):** `docs/fase2-setup/REGISTRO_MESSAGGI_SETUP_V6_PROPOSTA.pdf` · `/opt/cursor/artifacts/REGISTRO_MESSAGGI_SETUP_V6_PROPOSTA.pdf`

**Originale preservato, non sostituito:** `docs/fase2-setup/REGISTRO_MESSAGGI_SETUP_V15b_DA_APPROVARE.md`  
Dentro l’originale: **APPROVATO 15/12/2026**. Quell’approvazione resta sull’originale. Questa copia non la estende alla v6.0.

1 gennaio 2027. Inventario non OK. Nessun codice.

## A. Messaggi che restano

Restano i messaggi dell’originale che non parlano di USB, CIFS, script o DATI_CIFS. Esempi: ingresso Setup, scelta sede, nome Catalogo, caso A / Locale, Cloud, Fonti, riepilogo, Acquisisci senza sede.

W1 e W3 restano sul percorso attuale.

## B. Messaggi dell’originale che escono dal percorso PC/NAS v6.0

Questi testi restano nell’originale come storia. Nel nuovo Setup PC/NAS non si usano:

| ID originale | Perché esce |
|---|---|
| MSG-F5-PWD-01 | Dice che la password si usa solo in CIFS. In v6.0 la password si inserisce nell’app. |
| MSG-PC-SLOT-01 | Parla di connessione CIFS. |
| MSG-PC-B1-01 | Azioni «Apri CIFS Documents Provider». |
| MSG-PC-B2-01 | Istruzione ad aprire CIFS. |
| MSG-PC-B2-02 | Check nel provider CIFS. |
| MSG-PC-B3-REUSE | Riuso testi USB. |
| MSG-NAS-C2-01 | Guida NAS con ritorno a CIFS. L’invito a creare la cartella resta, senza CIFS. Vedi bozza sotto. |
| MSG-NAS-CHECK-01 | Check nel provider CIFS. |
| MSG-NAS-D1-01 | Password solo nel provider CIFS. |
| MSG-NAS-D1-03 | SAF / autorizzazione di sistema sulla cartella NAS. |
| MSG-EXT-01 | Errori grezzi CIFS. |

MSG-PC-B1-02, MSG-PC-B2-03 e MSG-NAS-D1-02 (cartella non scrivibile) restano utili come senso: se la cartella non consente di salvare il Catalogo, si sceglie un’altra cartella. Il testo esatto v6.0 è in bozza sotto, senza CIFS e senza SAF di rete.

## C. Bozze nuove — da approvare in prova telefono

Nessuna di queste frasi è approvata. Non sono nell’originale.

### BOZZA-WIFI-OFF-PC
- **Quando:** Setup PC, telefono non in Wi‑Fi  
- **Testo:** `Questo dispositivo non è collegato alla rete Wi‑Fi. Collegalo alla stessa rete del PC, poi riprova.`  
- **Azioni:** `Riprova` · `Indietro`

### BOZZA-WIFI-OFF-NAS
- **Quando:** Setup NAS, telefono non in Wi‑Fi  
- **Testo:** `Questo dispositivo non è collegato alla rete Wi‑Fi. Collegalo alla stessa rete del NAS, poi riprova.`  
- **Azioni:** `Riprova` · `Indietro`

### BOZZA-NO-PC
- **Quando:** ricerca finita, nessun PC trovato  
- **Testo:** `Non è stato trovato nessun PC. Controlla che sia acceso e sulla stessa rete Wi‑Fi. Puoi anche inserire a mano l’indirizzo IP o il nome.`  
- **Azioni:** `Riprova` · `Indietro`

### BOZZA-NO-NAS
- **Quando:** ricerca finita, nessun NAS trovato  
- **Testo:** `Non è stato trovato nessun disco di rete / NAS. Controlla che sia acceso e sulla stessa rete Wi‑Fi. Puoi anche inserire a mano l’indirizzo IP o il nome.`  
- **Azioni:** `Riprova` · `Indietro`

### BOZZA-PWD-PC
- **Quando:** utente o password del PC non accettati  
- **Testo:** `Utente o password non corretti. Controlla i dati di accesso al PC e riprova.`  
- **Azioni:** `Riprova` · `Indietro`  
- La password non compare nel messaggio.

### BOZZA-PWD-NAS
- **Quando:** utente o password del NAS non accettati  
- **Testo:** `Utente o password non corretti. Controlla i dati di accesso al NAS e riprova.`  
- **Azioni:** `Riprova` · `Indietro`

### BOZZA-NO-SHARE-PC
- **Quando:** dopo l’accesso, nessuna cartella condivisa sul PC  
- **Titolo:** `Crea una cartella condivisa sul PC`  
- **Testo:**  
  `1. Sul PC crea una cartella, ad esempio Foto Catalogo.`  
  `2. Condividi quella cartella in rete.`  
  `3. Torna su questo telefono e tocca Ho creato la cartella.`  
- **Azioni:** `Ho creato la cartella` · `Indietro`

### BOZZA-NO-SHARE-NAS
- **Quando:** dopo l’accesso, nessuna cartella condivisa sul NAS  
- **Titolo:** `Crea una cartella condivisa sul NAS`  
- **Testo:**  
  `1. Apri l’app o il pannello del NAS.`  
  `2. Crea la cartella e rendila visibile in rete.`  
  `3. Torna su questo telefono e tocca Ho creato la cartella.`  
- **Azioni:** `Ho creato la cartella` · `Indietro`

### BOZZA-WRITE-PC
- **Quando:** cartella PC raggiungibile ma non scrivibile  
- **Testo:** `La cartella è raggiungibile ma non consente di salvare il Catalogo. Scegli una cartella con permesso di scrittura.`  
- **Azioni:** `Scegli cartella`

### BOZZA-WRITE-NAS
- **Quando:** cartella NAS raggiungibile ma non scrivibile  
- **Testo:** `La cartella sul NAS è raggiungibile in lettura ma non consente di salvare il Catalogo. Controlla i permessi di scrittura e riprova.`  
- **Azioni:** `Scegli cartella` · `Riprova`

### BOZZA-CREDENZIALI
- **Quando:** impostazioni della fonte PC o NAS, dopo login già riuscito  
- **Comando deciso:** `Dimentica credenziali / Disconnetti`  
- Non è una nuova pagina di Setup.

## D. Cosa non è deciso qui

Accesso ospite: nessun messaggio. Punto aperto.
