# Blocco 1 — Punto 3 implementato + recupero grant

**Data:** 16 dicembre 2026 (Europe/Rome)  
**Branch:** `cursor/setup-blocco1-t1-t6-dbff`  
**Versione:** `0.16.118-preview` / **159**  
**Punto 2:** già in 0.16.117 / 158  
**T7–T8 / APK telefono:** non avviati

PDF: `docs/fase2-setup/BLOCCO1_P3_IMPLEMENTATO.pdf` · `/opt/cursor/artifacts/BLOCCO1_P3_IMPLEMENTATO.pdf`

---

## 1. Chiarimento richiesto (prima del codice)

| Caso | Discriminante | Percorso di recupero |
|------|---------------|----------------------|
| **1. CIFS non raggiungibile** | URI presente + permesso persistente ancora in `persistedUriPermissions` + `availability()≠AVAILABLE` | SAF **bloccato**. MSG-PC-B1-01 / MSG-NAS-CHECK-01. CTA CIFS Documents Provider. Riprobe sullo **stesso** URI quando la share torna su — **senza** nuovo grant. |
| **2. Grant SAF revocato** | URI memorizzato ma **assente** da `persistedUriPermissions` | SAF **consentito** (ri-autorizzazione). MSG-PC-B1-03 / MSG-NAS-D1-03. L’utente riseleziona la cartella. |
| **3. Nuova autorizzazione OK** | Dopo SAF: `takePersistable` + `availability()==AVAILABLE` | Aggiorna L2 / pending; prosegui. Se post-grant availability fallisce → caso 1 (rete), non blocco circolare. |

Nessun nuovo circolo: AVAILABLE dopo revoca si ottiene solo riaprendo SAF (caso 2), non attendendo magicamente il vecchio URI.

---

## 2. Implementazione

- `SafCifsConnectionGate.kt` — decisioni A / B / C1 / C2  
- `CatalogSeatWizardViewModel.requestOpenSaf` — gate prima del picker  
- `onFolderPicked` — probe availability su URI CIFS post-grant  
- `CatalogSeatWizardScreen` / `PvmApp` — `onRequestOpenSaf` su DEVICE_KNOWN, W2_CIFS, W3, W4  
- Test: `SafCifsConnectionGateTest` (5)

**Non toccati:** Registro testi; punti 1/4/5; T7–T8.

---

## 3. Test

- Unit suite: **284 / 0 fail**  
- Gate: 5/0  
- AssembleDebug OK  

---

## 4. Residui

Collaudo UI/SAF su dispositivo (punto 4). Nessuna installazione APK senza OK.

---

## 5. Stop

Punto 2 e punto 3 nel candidato **159**. Attendo vostro OK per collaudo device / T7–T8.
