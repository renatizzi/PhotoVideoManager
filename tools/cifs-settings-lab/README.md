# CIFS Settings Lab (0.1.0-lab)

Harness **minimo** e **separato** da MediaManager: genera un file `.settings` compatibile (best-effort) con CIFS Documents Provider 2.4.0 per prove di import sul telefono.

- Nessun client SMB.
- Nessuna modifica al wizard MediaManager.
- L’import resta manuale dentro CIFS (opzione **Ignore** o **Append**, mai Replace).

## Build

```bash
cd tools/cifs-settings-lab
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`  
(applicationId: `com.renatizzi.cifssettingslab.debug`)

## Uso rapido

1. Installa l’APK lab.
2. Compila Host / User / Password SMB / Folder / password file.
3. Genera → file in **Download**.
4. Apri **CIFS Documents Provider** → Impostazioni → Import → stessa password file → **Ignore** o **Append**.
5. Verifica che la connessione appaia e si apra.
6. (Opzionale) Da MediaManager: Setup Catalogo → scegli cartella SAF sulla connessione importata.

Vedi:

- `docs/RISULTATI_TEST_CIFS_SETTINGS_E_PROPOSTA_MM.md` — esiti test telefono (dic 2026) e proposta integrazione MediaManager
- `GUIDA_TEST.md` — piano macrofasi A–E
