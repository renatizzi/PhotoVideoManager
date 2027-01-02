# Guida test telefono — 0.16.120-preview (caso A)

**versionName:** `0.16.120-preview`  
**versionCode:** `161`  
**APK:** `/opt/cursor/artifacts/MediaManager-0.16.120-preview-code161-debug.apk`  
**Ambito:** Catalogo e Fonte solo su questo dispositivo.

## Obiettivo

Verificare il ciclo: primo Acquisisci senza Catalogo → Setup prima acquisizione → Sede → Aggiungi Fonti di acquisizione → Riepilogo → Acquisisci → Home.

## Preparazione

1. Disinstallare una eventuale versione precedente, oppure cancellare i dati dell’app.
2. Installare `MediaManager-0.16.120-preview-code161-debug.apk`.
3. Aprire MediaManager. Il Catalogo non deve essere già configurato.

## Procedura

1. Toccare **Acquisisci**.  
   Atteso: si apre **Setup prima acquisizione**. Nessun messaggio intermedio. Nessun bottone **Crea**.
2. Controllare la pagina: titolo, sottotitolo, stampa guida, descrizione, **Seleziona i dispositivi**, **Seleziona il dispositivo**, nome Catalogo, nome dispositivo, **Annulla**, **Conferma**.
3. Lasciare **Questo dispositivo**, nome Catalogo `MyMedia`, confermare il nome del dispositivo, toccare **Conferma**.  
   Atteso: **Sede: Questo dispositivo**.
4. Toccare **Attiva Catalogo** e scegliere una cartella.  
   Atteso: **Aggiungi Fonti di acquisizione** con **Questo dispositivo ·** nome dispositivo.
5. Toccare **Scegli cartella**, scegliere una cartella diversa da quella del Catalogo, poi **Salva Fonte**.  
   Atteso: **Riepilogo** con Catalogo, Sede, Dispositivi, Fonti di acquisizione e nome dispositivo.
6. Toccare **Annulla**, poi **NO**.  
   Atteso: si resta sul Riepilogo.
7. Toccare **Continua**.  
   Atteso: **Acquisisci** con Catalogo, nome dispositivo, Fonti di acquisizione, selezione cartella, **CONFERMA**, **Annulla**.
8. Toccare **Annulla**.  
   Atteso: ritorno al **Riepilogo**, senza acquisire.
9. Toccare **Continua**, selezionare la cartella, toccare **CONFERMA**.  
   Atteso: parte il censimento.
10. Tornare alla Home.  
    Atteso: **Catalogo personale**, nome Catalogo, **Questo dispositivo ·** nome dispositivo **·** percorso, **Online** oppure **Offline**.

## Errori da osservare, se si verificano

- Nessun dispositivo: `Seleziona almeno un dispositivo.`
- Nessuna sede: `Scegli su quale dispositivo tenere il Catalogo.`
- Nome Catalogo non valido: `Nome Catalogo non valido: 3–20 caratteri alfanumerici, inizia con una lettera, (no caratteri speciali o spazi).`
- Nome dispositivo vuoto: `Assegna un nome al dispositivo dove hai installato l'app.`
- Stessa cartella di Catalogo e Fonte: `Usa una cartella per il Catalogo diversa da quella della Fonte di acquisizione.` poi `Seleziona un'altra cartella`

## Riscontro

- [ ] 1 Setup prima acquisizione senza messaggio intermedio
- [ ] 2 Testi e controlli della pagina A
- [ ] 3 Sede: Questo dispositivo
- [ ] 4 Aggiungi Fonti di acquisizione
- [ ] 5 Riepilogo con nome dispositivo
- [ ] 6 NO resta sul Riepilogo
- [ ] 7 Acquisisci
- [ ] 8 Annulla torna al Riepilogo
- [ ] 9 CONFERMA avvia il censimento
- [ ] 10 Home con Catalogo personale
