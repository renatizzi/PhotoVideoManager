# LOCK — Test 0.16.103 W1 rename + disco PC in Acquisisci

**Stato:** in prova (`0.16.104-preview`)  
**Build FIX:** `0.16.104-preview` — guida `docs/GUIDA_TEST_0.16.104_LOCK_103.md`  
**Data:** 2026-11-28  
**Richiesta / test di riferimento:** prova Renato 28/11/2026 ~16:10–16:17 Europe/Rome — app `0.16.103-preview` vc144; Catalogo **MyMedia**; **S25 Ultra di RENATO**  
**Approvazione Renato:** 28/11/2026 — procedi con verifica in ambiente + 104 solo se ok  

**Screenshot:**
- `/opt/cursor/artifacts/test-103-w1-rename-error.png` — Attiva con nome `MyMedias` → errore cartella
- `/opt/cursor/artifacts/test-103-acquisisci-nas-no-c.png` — Pictures = NAS senza `C:`
- `/opt/cursor/artifacts/test-103-acquisisci-drive-no-c.png` — Drive ok; Pictures ancora NAS

**Blocco:** solo fix `#N`. Niente Fase B, redesign wizard, peer.  
**Metodo (Renato):** non a tentativi; criteri/formati PC Windows come riferimento; simulare in ambiente agente prima della APK.

LOCK precedente `docs/LOCK_TEST_0.16.102_W1_ACQUISISCI.md` (0.16.103 in prova): chiuso con KO residuali → qui.

---

## Tabella LOCK

| # | Osservazione (Renato) | Risultato atteso (misurabile) | Fuori scope |
|---|----------------------|-------------------------------|-------------|
| 1 | Se modifico il nome Catalogo (secondo campo) → errore; con nome originario `MyMedia` ok | (a) Nome valido diverso da quello attuale (es. `MyMedias`) → Attiva crea `<Nome>/MediaManager` su root e completa senza errore «Impossibile creare la cartella…». (b) Messaggio errore cartella mostrato **una sola volta**. (c) Validazione caratteri invariata (criteri CIFS). | Redesign Avvio; spostare Cataloghi già sotto Documenti |
| 2 | Stessi problemi 102 su Acquisisci: sorgenti senza `C:`; ancora «Disco di rete / NAS» invece di disco PC Windows (anche con Drive in elenco) | (a) Cartella PC via CIFS (es. Pictures sotto `Users\…`): etichetta **PC Windows** e path `C:\Users\…\Pictures` (niente `\C:\…` né `\Users\…` senza lettera). (b) Vale anche con sede Catalogo = Questo dispositivo (non serve ri-Attiva PC solo per l’etichetta). (c) `MediaManager(sda1)` / NAS restano **Disco di rete / NAS**. (d) + Drive: riga Drive in elenco; non manda Offline le altre senza motivo. | Account Google; CX File Explorer; Domain/DFS; alias cartelle CIFS; discovery peer |
| 3 | Dopo CONFERMA senza Importa, tornando indietro il Catalogo mostra già le foto | Comportamento **già deciso in Nota**: ingresso in Catalogo = **CONFERMA**; Importa = copia nello **spazio gestito dall’app**. Nessuna modifica codice su questo punto in 0.16.104; in guida: chiarimento esplicito. | Cambiare modello KPI / momento di ingresso |

## Note operative (agente)

- Causa #1 (verificata): `File.mkdirs()` su root storage con targetSdk 35 senza All-files → fallisce su nome nuovo; `MyMedia` ok solo se cartella già esiste.
- Causa #2 (verificata): etichetta PC ancora agganciata a sede/ricordo sede; con sede locale e ricordo vuoto → NAS. Approccio: binding disco PC (connessione CIFS + `C:`) indipendente dalla sede; intento `+` → PC; path Windows `Users\…` → stesso criterio; `displayPath` non anteporre `\` a `C:\…`.
- Commit: `fix(LOCK-N): …` · Build: `0.16.104-preview` solo dopo unit test + assembleDebug + controlli locali.

## Esito test (dopo prova)

| # | OK / KO | Nota breve di Renato |
|---|---------|----------------------|
| 1 | | |
| 2 | | |
| 3 | n/a | Chiarimento Nota — non è difetto da fix |
