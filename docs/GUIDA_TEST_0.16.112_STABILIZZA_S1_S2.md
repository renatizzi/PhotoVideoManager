# Richiesta di test telefono — 0.16.112-preview

**Data:** 6/12/2026 (Europe/Rome)  
**Versione da installare:** `0.16.112-preview` (`versionCode` **153**)  
**APK:** artifact `MediaManager-0.16.112-preview-vc153-debug.apk` (o `consegna-telefono.bat` sul PC)  
**Riferimenti:** `docs/CONTRATTO_SEDE_CATALOGO_S0.md` · PDF casistica tablet · assessment stallo

---

## Scheda richiesta (obbligatoria)

| Campo | Valore |
|---|---|
| **Disinstallare la versione precedente?** | **No.** Solo **AGGIORNA** / installa sopra (mantieni sede TEST su PC e fonti già collegate). |
| **Dispositivo** | **Uno solo:** il telefono/tablet dove gira già MediaManager con sede Catalogo **PC** Online (es. TEST su `C:\`). Non serve un secondo device. |
| **Quante sessioni** | **1** sessione. |
| **Quante volte ripetere ogni punto** | **1 volta** ciascuno. Se OK non ripetere. Se KO → stop (non riprovare «per vedere»). |
| **Cosa testare** | Solo i **2 punti obbligatori** sotto (A, B). Il punto C è opzionale / N/D. |
| **Fuori scope** | Non rifare Setup USB, non creare sede nuova, non stress Aggiorna H1, non NAS/Cloud se non già pronti. |

---

## Preparazione (una volta)

1. Sul PC: prendi APK `0.16.112-preview` (vc 153).  
2. Sul telefono: **AGGIORNA** (non disinstallare).  
3. Apri MediaManager → controlla in Acquisisci che la riga Catalogo mostri ancora la sede PC (es. TEST) — anche se Offline o «non verificabile», va bene per partire; l’atteso Online è nel punto A.  
4. Wi‑Fi / CIFS come di consueto quando la sede PC è raggiungibile.

---

## Punto A — Setup «sede già attiva» (obbligatorio · 1 volta)

| | |
|---|---|
| **Obiettivo** | Con sede PC già presente, Setup non riparte da USB. |
| **Procedura** | 1) Acquisisci → tap sulla **riga Catalogo**. 2) Leggi titolo/sottotitolo della prima schermata. 3) Tocca **Esc**. |
| **Risultato atteso** | Prima schermata = **«Stato della sede»** con Catalogo + riga PC Online (o Offline se CIFS spento). **Non** «Avvio procedura» e **non** checklist/USB. Esc torna ad Acquisisci. |
| **Segnali di errore (KO)** | Prima schermata = Avvio / USB / «Verifica disponibilità» / script; oppure app crash. |
| **Riscontro** | `A OK` oppure `A KO` + cosa hai visto al posto di «Stato della sede» (una riga). |

**Opzionale subito dopo A (solo se A OK e hai 30 secondi):** da Stato sede → **Ripeti scelta cartella** → deve aprire ramo corto / Scegli cartella, **non** USB. Poi Indietro/Esc. Annota solo se KO.

---

## Punto B — Acquisisci caso 2, telefono come sorgente (obbligatorio · 1 volta)

| | |
|---|---|
| **Obiettivo** | Con sede sul PC, il `+` presenta il telefono come sorgente (non chiede Setup). |
| **Procedura** | 1) Acquisisci → `+`. 2) Leggi il testo del dialog e la prima voce. 3) Tocca **Su questo telefono (sorgente)** (o equivalente). 4) Scegli una cartella foto locale già nota. 5) Se la fonte compare in elenco: **CONFERMA** (Importa solo se già abituato e veloce). |
| **Risultato atteso** | Testo che il Catalogo resta sul PC/NAS; voce telefono come **sorgente**; dopo la scelta cartella la fonte compare; **nessuna** richiesta di rifare Setup USB. |
| **Segnali di errore (KO)** | Testo generico senza «sorgente»; manca la voce telefono; si apre Setup/USB; crash. |
| **Riscontro** | `B OK` oppure `B KO` + cosa mancava (testo / voce / Setup forzato). |

---

## Punto C — Caso 1 sede locale (opzionale · 0 o 1 volta)

Solo se **già** hai (o puoi passare a) una sede **locale** Online sullo stesso telefono **senza** distruggere la prova A/B. Altrimenti segna **C N/D**.

| | |
|---|---|
| **Obiettivo** | Con sede sul telefono, `+` offre PC/NAS/Drive come fonti. |
| **Procedura** | Acquisisci → `+` → verifica testo standard e voci PC/NAS/Drive. |
| **Risultato atteso** | Dialog «Da dove vuoi prendere le foto?» con PC / NAS / Drive (e questo dispositivo). |
| **Riscontro** | `C OK` / `C KO` / `C N/D`. |

---

## Come rispondere (copia-incolla)

```
112 · dispositivo: <modello>
Install: AGGIORNA vc153
A: OK | KO — …
B: OK | KO — …
C: OK | KO | N/D — …
```

**Regola post-KO:** un solo messaggio di riscontro; non ripetere i passi. L’agente fa diagnosi + al massimo **una** build correttiva.
