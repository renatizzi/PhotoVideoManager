# Guida test telefono — CIFS Settings Lab 0.1.0

**Obiettivo:** verificare se un file `.settings` generato fuori da CIFS viene importato correttamente e apre SMB (PC e/o NAS), senza toccare il wizard MediaManager.

**App sotto test:** `CIFS Settings Lab` (`com.renatizzi.cifssettingslab.debug`) — **non** MediaManager.  
**CIFS:** Documents Provider già installato (理想 Ver.2.4.x).

---

## Preparazione

- [ ] CIFS Documents Provider installato e funzionante.
- [ ] Almeno una condivisione SMB raggiungibile (PC **oppure** NAS) con utente/password noti.
- [ ] Annota: Host/IP, User, Password SMB, nome share/folder.
- [ ] Installa APK lab da artifacts (vedi nome file in consegna).
- [ ] Conta quante connessioni CIFS hai **prima** del test (foto schermata Home CIFS).

---

## Fase A — Export di riferimento (consigliata per prima)

Serve a validare il formato “ufficiale” prima di fidarsi del generatore.

1. In CIFS crea (o usa) una connessione **già funzionante** verso PC o NAS.
2. Impostazioni CIFS → **Export**.
3. Scegli solo quella connessione, imposta password file (es. `export-ref`), salva `.settings`.
4. Verifica che l’export riesca.
5. (Opzionale) Invia a Cursor il file export **senza** password SMB in chat se preferisci; oppure tieni il file sul telefono per confronto.

Atteso: file `.settings` creato.  
Riscontro: ☐ OK ☐ KO — note: ________

---

## Fase B — Generazione lab + Import (PC)

1. Apri **CIFS Settings Lab**.
2. Compila:
   - Nome connessione: es. `LabPC`
   - Host: IP del PC
   - Porta: `445`
   - User: `NOMEPC\account` (come in scheda CIFS attuale)
   - Password SMB: quella reale
   - Folder: nome share (es. `MyMedia`)
   - Password file: `mm-lab-test` (o altra ≤32)
3. Tocca **Genera .settings in Download**.
4. Apri **CIFS** → Impostazioni → **Import**.
5. Seleziona il file `MediaManagerLab_….settings` in Download.
6. Password = quella del passo 2.
7. Opzione: **Ignore** oppure **Append** — **non** Replace.
8. Conferma import.
9. Torna alla Home CIFS: compare la nuova connessione?
10. Aprila: elenco cartelle SMB ok?
11. Conta connessioni: quelle vecchie ci sono ancora?

Atteso: import OK, SMB raggiungibile, connessioni precedenti intatte.  
Riscontro: ☐ OK ☐ KO — note: ________

---

## Fase C — Stesso test su NAS

Ripeti Fase B con Host/User/Folder del NAS (User spesso senza `PC\`).

Atteso: come Fase B.  
Riscontro: ☐ OK ☐ KO — note: ________

---

## Fase D — Errori controllati (una per volta)

| Caso | Come | Atteso |
|---|---|---|
| Password SMB errata | Genera con password sbagliata, import, apri | Connessione presente ma accesso fallisce in CIFS |
| Host non raggiungibile | IP inventato | Import ok / apertura fallisce |
| Share inesistente | Folder sbagliato | Errore in CIFS |
| Import ripetuto | Stesso file due volte con Ignore | Nessun duplicato distruttivo; Ignore non aggiunge stesso id |
| Replace (da NON usare in produzione) | Solo se vuoi vedere l’effetto | Sostituisce tutto — **non** nel percorso ufficiale |

Riscontro: ☐ OK ☐ KO — note: ________

---

## Fase E — SAF da MediaManager (opzionale)

Solo se B o C ok:

1. MediaManager → Setup Catalogo → Disco di rete o PC noto.
2. Scegli cartella sulla connessione **importata**.
3. Salva sede se il flusso lo consente.

Atteso: picker vede il tree CIFS.  
Riscontro: ☐ OK ☐ KO — note: ________

---

## Dopo il test

- Elimina i file `MediaManagerLab_*.settings` da Download.
- Non lasciare password file scritte in appunti.
- Segnala a Cursor: esito A/B/C/D + screenshot Home CIFS prima/dopo + eventuale messaggio errore import.

Se l’import lab fallisce ma l’export Fase A funziona: inviare (o descrivere) l’export ufficiale per allineare il JSON.
