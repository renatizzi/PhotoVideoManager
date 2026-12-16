# Valutazione di conformità — APK 160 (Setup casi A/B)

**Data:** 16 dicembre 2026 (Europe/Rome)  
**Candidato:** `0.16.119-preview` · **versionCode 160** · branch `cursor/fix-setup-casi-ab-saf-9753`  
**Riferimenti:** LOCK `LOCK_CORREZIONE_SETUP_CASI_AB.md` (approvato) · PDF anteprima A/B (+ A3 SAF) · PPTX V1.5 · Nota Integrata · Registro  

**Scope:** solo casi **A** (Catalogo+Fonte telefono) e **B** (Catalogo telefono · Fonte PC). Fuori scope: sede PC/NAS/Cloud, Fonte NAS/Cloud, multi-PC.

---

## 0. Verdetto

Conformità **OK** rispetto al LOCK #1–#4 e all’anteprima PDF (A2 + A3 SAF), a livello di codice e build agente. Prova telefono ancora da eseguire (gate REGOLE §9).

| LOCK # | Requisito | Esito codice |
|--------|-----------|--------------|
| 1 | Pagina «Setup prima acquisizione» (4 blocchi, Annulla·Conferma) | **OK** — `SetupPinStep` |
| 2 | Indietro da Attiva Locale → P-IN con piano (no Avvio legacy) | **OK** — `backFromLocalActivate` |
| 3 | Caso A: F7 Registra Fonte locale SAF esplicita | **OK** — `registerF7SourceFromSaf` + UI |
| 4 | Caso B: F7 Fonte PC (Scegli cartella + Apri CIFS) | **OK** — pick PC + `NetworkDriveAssistant` |
| 5 | Gate PDF prima del codice | **OK** — PDF approvato 16/12; codice dopo OK Renato |

---

## 1. Mappa requisito → codice

| Area | Atteso | Implementazione |
|------|--------|-----------------|
| P-IN UI | Titolo PPTX, dispositivi, sede Locale, nomi, Conferma | `SetupV15bSteps.SetupPinStep` → `confirmPrimaAcquisizione` |
| Attiva sede | Solo SAF (niente All-files / MANAGE_EXTERNAL_STORAGE) | `LocalActivateStep` apre `OpenDocumentTreeAdvanced`; `confirmLocalSeat` usa `pendingTreeUri` |
| Post-Attiva | F7 Fonti | `confirmSeat` con `setupV15b` → `WizardStep.F7_SOURCES` |
| F7 A | Scegli cartella Fonte locale | `beginF7SourcePick(LOCAL)` + `onFolderPicked` → `registerSafFolder` |
| F7 B | Scegli cartella Fonte PC + Nuovo PC/Apri CIFS | `beginF7SourcePick(PC)` + `openHelperOrStore` |
| Anti-reset | Annulla → P-IN (V15B); Indietro W1 → P-IN | `annullaProceduraToAvvio`, `backFromLocalActivate` |

---

## 2. Controlli ambiente agente

| Controllo | Esito |
|-----------|-------|
| Unit test (`:app:testDebugUnitTest`) | **284 / 0** — `/opt/cursor/artifacts/test-assemble-160.log` |
| `assembleDebug` | **OK** |
| APK artifact | `/opt/cursor/artifacts/MediaManager-0.16.119-preview.apk` (`versionCode=160`) |
| Nessun All-files su W1 | UI senza `ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION` |

---

## 3. Residui / fuori scope

- Hint stampa guida PPTX non obbligatorio in LOCK A/B.
- Percorso F1–F6 multi-pagina resta per flag/legacy; casi A/B usano Conferma → W1 → F7.
- NAS/Cloud/sede PC: bloccati fino a nuova condivisione Renato.
