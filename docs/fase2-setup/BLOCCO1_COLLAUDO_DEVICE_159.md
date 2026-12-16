# Blocco 1 — Collaudo device candidato 0.16.118 / 159

**Data:** 16 dicembre 2026 (Europe/Rome)  
**Branch:** `cursor/setup-blocco1-t1-t6-dbff`  
**Commit tip:** `6df03da`  
**Candidato:** `0.16.118-preview` / **versionCode 159**  
**APK:** `/opt/cursor/artifacts/MediaManager-0.16.118-preview-blocco1-candidate.apk`  
**T7–T8:** non avviati

PDF: `docs/fase2-setup/BLOCCO1_COLLAUDO_DEVICE_159.pdf` · `/opt/cursor/artifacts/BLOCCO1_COLLAUDO_DEVICE_159.pdf`

---

## 1. Esito complessivo

| Voce | Esito |
|------|-------|
| Installazione APK sul dispositivo | **Non eseguibile** — nessun `adb device`, nessun AVD, nessun self-hosted worker |
| Collaudo UI Wizard | **Non eseguito** (stesso impedimento) |
| Collaudo SAF/CIFS (5 scenari) | **Non eseguito** (richiede device + CIFS Documents Provider + rete) |
| Regressione L10 su device | **Non eseguita** |
| Unit / assemble (ambiente agente) | **OK** — 284/0; assembleDebug OK; APK 159 presente |
| Correzioni codice in questa sessione | **Nessuna** (nessun difetto device riscontrato perché collaudo non avviabile) |

**Impedimento (unica segnalazione):** l’ambiente Cloud Agent non ha accesso USB/wireless al telefono Renato e non dispone di system-image/emulatore né di worker self-hosted. `adb devices` è vuoto; `adb: found` in SDK ma nessun target.

---

## 2. Verifiche già verdi (pre-collaudo)

1. Unit `:app:testDebugUnitTest` → **284 / 0 fail** (include L0 acceptance + `SafCifsConnectionGateTest`)  
2. `:app:assembleDebug` → OK  
3. APK in artifact con `versionName=0.16.118-preview`, `versionCode=159`  
4. Gate CIFS→SAF e no-auto-L0 coperti da unit  

---

## 3. Protocollo collaudo da eseguire sul dispositivo

*(Obiettivo / preparazione / passi / atteso / errori / riscontro — REGOLE §6)*

### Preparazione comune
- Installare `MediaManager-0.16.118-preview-blocco1-candidate.apk` (159)  
- CIFS Documents Provider installato; PC/NAS di laboratorio disponibili  
- Annotare: modello telefono, Android, esito per ogni ID sotto

### W1 — Wizard UI Compose
1. Aprire Setup Catalogo (V1.5b)  
2. Percorrere F1→F7 senza crash; PC-ASK; exit A/B  
**Atteso:** navigazione completa, messaggi Registro, nessun testo inventato  
**Errore:** crash, passo saltato, messaggio errato  
**Riscontro:** OK / KO + passo

### S1 — Primo collegamento CIFS (stato A)
1. Slot/sede senza `lastTreeUri`  
2. Aprire CIFS helper (preparazione UX)  
3. Scegli cartella (SAF deve aprirsi)  
4. Concedi grant  
**Atteso:** SAF aperto; post-grant se AVAILABLE → pending/L2; se no → MSG-PC-B1-01 / MSG-NAS-CHECK-01, pending non tenuto  
**Riscontro:** OK / KO

### S2 — Connessione già configurata e raggiungibile (B)
1. Con URI L2 e share up  
2. Richiedere di nuovo «Scegli cartella»  
**Atteso:** SAF consentito (gate OK)  
**Riscontro:** OK / KO

### S3 — CIFS non raggiungibile (C1)
1. URI L2 presente; spegnere PC/share o togliere rete; permesso SAF ancora presente  
2. Tentare Scegli cartella  
**Atteso:** SAF **bloccato**; MSG-PC-B1-01 o MSG-NAS-CHECK-01; CTA CIFS; dopo ripristino rete, riprobe OK senza nuovo grant  
**Riscontro:** OK / KO

### S4 — Grant revocato + riautorizzazione (C2)
1. Revocare permesso URI in Impostazioni Android → App → MediaManager  
2. Tentare Scegli cartella  
**Atteso:** SAF **consentito**; MSG-PC-B1-03 / MSG-NAS-D1-03; riselezione → grant → AVAILABLE → L2 aggiornato  
**Riscontro:** OK / KO

### S5 — Post-grant e salvataggio L2
1. Dopo S1 o S4 riusciti, Salva / conferma sede  
**Atteso:** sede/profilo con `lastTreeUri` persistito; riapertura app mantiene L2  
**Riscontro:** OK / KO

### L10 — Regressione funzionale (smoke)
Per area: Acquisisci, Importa, Pulisci, Cestino, H1 (Catalogo/sede), B3 (USB/CIFS setup)  
**Atteso:** flussi base senza regressione rispetto a 0.16.117  
**Riscontro:** tabella area → OK/KO

---

## 4. Commit e versione finale candidata

- Commit collaudo-doc: (questo documento)  
- Codice Blocco 1: `6df03da` (gate CIFS) + `f8d99ee` (no auto L0)  
- **Versione finale candidata invariata:** **0.16.118-preview / 159**  
- Nessun bump: nessun difetto device corretto in questa sessione  

---

## 5. Residui

1. Collaudo device W1 + S1–S5 + L10 smoke: **da eseguire** quando il dispositivo è raggiungibile (USB/`adb connect`, o self-hosted worker con telefono).  
2. T7–T8: non avviati (come richiesto).

---

## 6. Stop

Attendo valutazione e istruzioni (es. worker self-hosted / `adb connect` / esecuzione protocollo §3 da parte vostra). Nessuna ulteriore attività senza OK.
