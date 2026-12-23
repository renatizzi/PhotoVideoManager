# Guida test telefono — 0.16.119-preview (casi A/B)

**versionName:** `0.16.119-preview`  
**versionCode:** `160`  
**APK:** `/opt/cursor/artifacts/MediaManager-0.16.119-preview.apk`  
**LOCK:** `docs/fase2-setup/LOCK_CORREZIONE_SETUP_CASI_AB.md`  
**Conformità:** `docs/fase2-setup/VALUTAZIONE_CONFORMITA_APK160_SETUP_CASI_AB.md`  
**Anteprima:** `/opt/cursor/artifacts/PVM_Anteprima_Flusso_Setup_Casi_AB.pdf`

**Gate ambiente (OK):** unit 284/0 · assembleDebug OK · APK 160 in artifact.

**Scope prova:** solo caso **A** e caso **B**. Non testare NAS/Cloud/sede PC in questa sessione.

---

## Preparazione

1. Disinstallare eventuali MediaManager di prova precedenti (o clear data).
2. Installare `MediaManager-0.16.119-preview.apk`.
3. Per caso B: CIFS Documents Provider installato; PC Windows raggiungibile (share).
4. Annotare: modello telefono, Android, esito per ogni ID sotto (checkbox 1:1 sul LOCK).

---

## Caso A — Catalogo + Fonte su Questo dispositivo

**Obiettivo:** LOCK #1–#3.

| # | Passo | Atteso | Riscontro |
|---|-------|--------|-----------|
| A1 | Aprire Setup Catalogo | Pagina **Setup prima acquisizione**: dispositivi, sede, nome Catalogo, nome dispositivo, **Annulla · Conferma** | ☐ OK ☐ KO |
| A2 | Selezionare solo «Questo dispositivo», sede Locale, Conferma | Passa ad **Attivazione Catalogo** (W1); non torna ad Avvio legacy | ☐ OK ☐ KO |
| A3 | Toccare **Attiva** | Si apre il **selettore cartelle Android** (SAF). **Non** compare «Gestisci permesso file» / memoria generica | ☐ OK ☐ KO |
| A4 | Scegliere/creare cartella Catalogo (es. MyMedia) e concedere | Catalogo attivato → pagina **F7 — Aggiungi Fonti** | ☐ OK ☐ KO |
| A5 | Indietro da W1 (prima di Attiva) | Torna a **Setup prima acquisizione** con dati piano, non Avvio S0 | ☐ OK ☐ KO |
| A6 | In F7: **Scegli cartella (Fonte locale)** → cartella diversa dalla sede (o sottoalbero) | Messaggio «Fonte registrata…» | ☐ OK ☐ KO |
| A7 | Vai al riepilogo → **Vai ad Acquisisci** | Acquisisci elenca la Fonte scelta; Home con Catalogo definito | ☐ OK ☐ KO |

---

## Caso B — Catalogo telefono · Fonte PC

**Obiettivo:** LOCK #4 (ripete Attiva Locale come A, poi Fonte PC).

| # | Passo | Atteso | Riscontro |
|---|-------|--------|-----------|
| B1 | Setup: check Questo dispositivo **e** PC Windows; sede Locale; Conferma | W1 Attiva Locale | ☐ OK ☐ KO |
| B2 | Attiva via SAF (come A3–A4) | F7 con sezione PC | ☐ OK ☐ KO |
| B3 | **Scegli cartella** (Fonte PC) via SAF (provider CIFS se serve) | Fonte PC registrata | ☐ OK ☐ KO |
| B4 | Opzionale: **Nuovo PC / Apri CIFS** | Apre helper/store CIFS; si resta utilizzabile per ripick | ☐ OK ☐ KO |
| B5 | Riepilogo → Acquisisci | Elenco mostra Fonte PC (non solo sede) | ☐ OK ☐ KO |

---

## Errori da segnalare

- Comparsa di All-files / «Gestisci permesso tutti i file» su Attiva Locale.
- Reset ad Avvio / P-IN vuoto a metà flusso (Indietro da W1).
- F7 senza pulsanti Fonte o Fonte auto dalla sede senza pick.
- Crash, freeze, messaggio inventato fuori Registro.

---

## Esito sessione (Renato)

| LOCK # | OK / KO | Nota |
|--------|---------|------|
| 1 | | |
| 2 | | |
| 3 | | |
| 4 | | |
