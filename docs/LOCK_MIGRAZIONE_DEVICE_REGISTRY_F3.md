# LOCK — Migrazione Device Registry F3 — Setup Catalogo riusa il registro

**Stato:** in prova (0.16.111-preview — fix KO #1 su 110)  
**Data:** 2026-11-30  
**Richiesta / test di riferimento:** piano F3 (`PVM_Piano_Migrazione_Censimento_Dispositivi_v1`); Renato 30/11/2026 — prova campo OK su Catalogo/Acquisisci 0.16.109, «continua con il successivo»  
**Approvazione Renato:** 30/11/2026 — mandato a proseguire (F3 dopo prova sul campo)

**Blocco:** solo F3 (Setup Catalogo da device censito + riferimento profilo su sede). Niente F4, niente SMB interno, niente eliminazione wizard per PC nuovi.

**Build prevista:** `0.16.111-preview`

---

## Tabella LOCK

| # | Osservazione (Renato) | Risultato atteso (misurabile) | Fuori scope |
|---|----------------------|-------------------------------|-------------|
| 1 | Setup PC riparte da procedure/CIFS anche se il PC è già censito | (a) Se esiste profilo **PC** con `rootKey`, Setup → PC mostra ramo **dispositivo noto**: primaria **Scegli cartella** (SAF, `EXTRA_INITIAL_URI` se `lastTreeUri` c’è). (b) Secondaria **Nuovo PC / procedura** (flusso attuale). (c) Senza profilo PC, flusso nuovo invariato. | Mini-form host/password; togliere guide per PC nuovi |
| 2 | Stesso dolore sul NAS in Setup | Stessa logica di `#1` per profili **NAS**. | Client SMB; riclassifica legacy (F4) |
| 3 | Sede e fonte devono condividere l’identità | (a) Dopo Attiva/Salva sede PC/NAS, `CatalogSeat` persiste `deviceProfileId`. (b) Stesso PC sede+fonte **non** crea un secondo profilo (stesso `rootKey`). (c) Guide lunghe solo sul ramo «nuovo». | Redesign layout Setup oltre ingresso PC/NAS; F4 |

## Note operative (agente)

- Riuso `AcquisisciKnownDevices` / F2 pattern; non copiare Acquisisci.
- Commit: `fix(LOCK-N): …` · Build `0.16.110-preview` dopo unit + assembleDebug.
- Guida test 1:1 su `#1`–`#3`.

## Esito test (dopo prova)

| # | OK / KO | Nota breve di Renato |
|---|---------|----------------------|
| 1 | KO (0.16.110) | Riparte da USB/script; fix 0.16.111: fallback sede PC già attiva |
| 2 | | |
| 3 | | |
