# T0/G1 — Prova pratica controllata del grant SAF

**Data:** 15 dicembre 2026 (Europe/Rome)  
**Branch invariato:** `cursor/t0-g1-seat-remove-dbff` @ `7f7abee` (`0.16.112-preview` / 153)  
**PDF (lettura tablet):** `docs/assessment-fase0-setup/T0_G1_PROVA_GRANT_SAF.pdf` · `/opt/cursor/artifacts/T0_G1_PROVA_GRANT_SAF.pdf`  
**Autorizzazione:** prosecuzione sola T0/G1; **nessuna** modifica al codice T0; **nessun** avvio T1–T8

---

## 1. Obiettivo

Verificare in ambiente di sviluppo che, sul codice T0 già consegnato, un `removeSource` bloccato perché URI = sede **non** invochi `ContentResolver.releasePersistableUriPermission` e **non** cancelli la `StorageLocation`.

---

## 2. Ambiente e limiti

| Voce | Esito |
|------|--------|
| Device/emulator Android con grant SAF reale | **Non disponibile** (`adb devices` vuoto; nessun system-image/emulator avviato in questa VM) |
| Prova su ContentResolver di sistema / permessi persistenti OS | **Non eseguita** |
| Harness JVM su `SourceRegistry.removeSource` reale (codice T0) | **Eseguita** (vedi §3) |

Quindi: **non** si dichiara verificato il comportamento del grant a livello OS Android. Si dichiara verificato il contratto applicativo «blocco → zero chiamate a release / zero delete».

---

## 3. Metodo (controllato)

1. Lasciato intatto il commit T0 `7f7abee` (nessun patch a `SourceRegistry` / guard).  
2. Harness **temporaneo** (non committato, poi rimosso): Mockito su `ContentResolver` + `CatalogStore` in memoria + `SourceRegistry` reale.  
3. Dipendenze Mockito e `unitTests.isReturnDefaultValues` abilitate **solo** per la sessione di prova; `app/build.gradle.kts` ripristinato al commit T0.  
4. Casi:
   - **T04c pratico:** location URI = `catalogSeatTreeUri` → atteso `SeatProtectedSourceRemoval`, `releasePersistableUriPermission` **never**, location ancora presente, delete=0.  
   - **T04d pratico:** location URI ≠ sede → atteso 1 invocazione a `releasePersistableUriPermission`, location eliminata.

Nota tecnica JVM: senza emulator, `Uri.parse` è stub; con `returnDefaultValues` il percorso consentito raggiunge comunque `releasePersistableUriPermission` (argomento Uri stub/null). La prova conta le **invocazioni** al resolver mock, non un grant OS reale.

---

## 4. Esito eseguito

| Caso | Eseguito | Risultato |
|------|----------|-----------|
| Harness T04c — zero release + location intatta | Sì | **PASS** (0.026 s) |
| Harness T04d — release tentata + delete | Sì | **PASS** (1.644 s) |
| Grant SAF persistente su device/emulator | No | **Non eseguito** — non dichiarato superato |

Suite XML: `/opt/cursor/artifacts/t0_grant_saf_practical_results.xml`  
Log Gradle: `/opt/cursor/artifacts/t0_grant_saf_practical.log`  
`tests="2" failures="0" errors="0"`

---

## 5. Stato branch dopo la prova

- Working tree allineato a `origin/cursor/t0-g1-seat-remove-dbff` (`7f7abee`).  
- Harness e dipendenze temporanee **rimossi**.  
- Unica aggiunta documentale: questo report (+ PDF).  
- Codice T0 / versionCode **invariati**.

---

## 6. Criteri per chiusura formale T0/P0 (Renato)

| Elemento | Stato |
|----------|-------|
| Implementazione G1 (ML1) | Implementata + CI verde (sessione precedente) |
| ML2-B UI generica | Documentata / invariata |
| Prova applicativa release non chiamata su blocco | **Eseguita OK** (questo report) |
| Prova grant OS su device/emulator | **Non eseguita** (registrata; non bloccante per chiusura) |
| Chiusura formale T0/P0 | **Sì** — Renato 15/12 (`T0_P0_CHIUSURA_FORMALE.md`) |
| T1–T8 | Non autorizzati |

---

*Fine report prova grant. T0/P0 chiusa formalmente.*
