# Risultati test `.settings` CIFS (telefono) e proposta integrazione MediaManager

**Data:** 13 dicembre 2026 (Europe/Rome)  
**Stato:** report test + proposta pre-sviluppo — **nessuna modifica a MediaManager** in questo passaggio  
**Gate prodotto:** implementazione MM dopo consolidamento **workflow** e **template** (Renato, 13/12)  
**PDF (lettura tablet):** `docs/RISULTATI_TEST_CIFS_SETTINGS_E_PROPOSTA_MM.pdf` (stesso contenuto; generato con WeasyPrint)  
**Riferimenti:** `tools/cifs-settings-lab/`, `/opt/cursor/artifacts/FATTIBILITA_CIFS_SETTINGS_PC_NAS.md`, PR **#62** (`cursor/cifs-settings-lab-dbff`)

---

## 1. Sintesi esecutiva

| Domanda | Esito test dicembre 2026 |
|--------|---------------------------|
| Un file `.settings` generato **fuori** da CIFS si importa? | **Sì** (NAS e PC) |
| La connessione compare in Home CIFS? | **Sì** (`LabNas`, `LabPC_C`, `LabPC_D`) |
| Il formato crypto/JSON del lab è compatibile con CIFS 2.4.x? | **Sì** (import senza errore password file) |
| CIFS Home mostra le cartelle sul disco? | **No** (comportamento atteso: lista connessioni + scheda dettaglio) |
| Archivio Samsung / SMB nativo vede le connessioni CIFS? | **No** (percorso diverso; SAF + provider CIFS) |
| SAF da MediaManager verificato in questa sessione? | **No** (rimandato post template/workflow) |
| Condivisione «intero disco» PC per Catalogo **e** fonti con pochi passaggi? | **Sì in Windows** (una share per volume; es. `C_Media`, `D_Media`) + **una connessione CIFS per share** via `.settings` |

**Conclusione per Cursor:** trattare l’import `.settings` come **canale primario** per registrare connessioni SMB in CIFS Documents Provider (PC e NAS), sostituendo o affiancando la copia manuale campo-per-campo. Il codice di riferimento è già nel modulo `tools/cifs-settings-lab`; va estratto in libreria conmotione del wizard quando il gate si apre.

---

## 2. Ambiente e metodo

- **App lab:** `CIFS Settings Lab` `0.1.0` (`com.renatizzi.cifssettingslab.debug`)
- **CIFS target:** Documents Provider ~2.4.x (`com.wa2c.android.cifsdocumentsprovider`)
- **Import CIFS:** opzione **Append** (mai Replace); password file annotata in UI lab dopo **Genera**
- **Rete:** Wi‑Fi unica (mesh); NAS su `192.168.1.1`; PC su `192.168.68.83` (IP statico sul PC; DNS alternativo `1.1.1.1` necessario per stabilizzare client Grok Build / risoluzione nomi)

---

## 3. Esiti per scenario

### 3.1 NAS — `LabNas`

| Campo | Valore usato |
|-------|----------------|
| Host | `192.168.1.1` |
| Porta | `445` |
| Folder | `MediaManager(sda1)` |
| User / password | credenziali SMB NAS (non PC) |

**Esito:** import OK; voce in Home CIFS con URI `smb://192.168.1.1:445/MediaManager(sda1)/`.  
**Nota:** nome connessione (`LabNas`) **≠** cartella sul NAS; le cartelle si vedono solo navigando la share (X-plore su `SSD_SHARED`, o SAF sotto provider CIFS).

### 3.2 PC — account e formato User

- `whoami` sul PC: `dellrs\dell xps 15 7590`
- **User in lab/CIFS:** stringa completa con spazi, forma `COMPUTERNAME\account` (allineato a `WORKFLOW_SETUP_PC_UN_PERCORSO.md`: bare user storically KO)
- **Password SMB:** password **account Microsoft** usata al test (non PIN 4 cifre, non impronta); import connessione riuscito
- **Domain:** lasciato vuoto nel lab

### 3.3 PC — evoluzione share (obiettivo «pochi passaggi»)

| Fase | Share Windows | Connessione CIFS | Scope |
|------|---------------|------------------|--------|
| Lab iniziale | `C_Media` su `C:\MediaManager` | `LabPC_C` | solo sottocartella — **non** allineato all’obiettivo fonti su tutto C: |
| Allineamento finale | `C_Media` su **root `C:\`**; `D_Media` su **`D:\`** | `LabPC_C`, `LabPC_D` | una tantum per volume; Catalogo e sorgenti scelti **sotto** la share via SAF, senza nuove condivisioni |

**Home CIFS verificata (screenshot 13/12, 18:19):**

- `LabNas` → `smb://192.168.1.1:445/MediaManager(sda1)/`
- `LabPC_C` → `smb://192.168.68.83/C_Media/`
- `LabPC_D` → `smb://192.168.68.83/D_Media/`

### 3.4 Comportamento UI CIFS (da documentare nel wizard)

| Aspetto | Comportamento osservato |
|---------|-------------------------|
| Home | Elenco **connessioni** (nome + URI), non file manager |
| Tap su riga | **EditScreen** / dettaglio connessione (Host, Folder, User, …) |
| Browse file | **SAF** (File / MediaManager «Scegli cartella») → menu laterale → **CIFS Documents Provider** → connessione |
| Archivio Samsung → Spazio di rete | Solo share aggiunte nel client Samsung (`BoxManager`, `Famiglia`, `MediaManager` sul NAS), **non** le voci importate in CIFS |

### 3.5 Errori / pitfall risolti in sessione

| Problema | Causa | Mitigazione prodotto |
|----------|--------|----------------------|
| Import OK ma solo `LabNas` | file `.settings` precedente o password file errata | Mostrare password file in chiaro post-generazione; checksum nome file + timestamp |
| Utente cerca cartella `LabNas` su disco | Nome connessione ≠ cartella share | Copy wizard: «Nome in CIFS = etichetta connessione, non cartella sul NAS/PC» |
| Grok Build «Couldn't reach» sul PC | DNS solo gateway dopo IP statico | Guida breve: DNS alternativo pubblico; non blocca CIFS |
| Password incerta (PIN vs Microsoft) | SMB non accetta PIN | Wizard: «password account Windows / dedicato MediaManager»; script PC continua a creare utente dedicato in produzione |

### 3.6 Non ancora eseguito (out of scope sessione)

- Fase A guida lab: export di riferimento da CIFS → diff byte con generatore MM
- Fase D: errori controllati (password SMB errata, host inventato, Import ripetuto Ignore)
- Fase E: MediaManager → Scegli cartella → tree `LabPC_*` / `LabNas`
- Validazione scrittura sede (`probeWritable` / `configureCatalogSeat`)

---

## 4. Aggiornamento fattibilità (rispetto al 13/12 mattina)

Il documento `FATTIBILITA_CIFS_SETTINGS_PC_NAS.md` segnava fattibilità **parziale** «non confermata su dispositivo». Con i test Renato del 13/12 pomeriggio:

| Voce | Prima | Dopo test |
|------|-------|-----------|
| Import `.settings` generato lab | Plausibile | **Confermato** |
| Discriminatore JSON `StorageConnection.Cifs` | Da dimostrare | **Accettato da CIFS 2.4.x** (import senza reject) |
| PC + NAS stesso meccanismo | Proposta | **Confermato** (tre connessioni indipendenti) |
| End-to-end SAF + sede Catalogo | Aperto | **Aperto** (prossimo milestone post-template) |

---

## 5. Vincoli di prodotto da recepire (feedback Renato)

1. **Minimizzare passaggi di condivisione Windows:** non una share per ogni cartella Catalogo/fonte; **una share per volume** (o per host NAS: share già esistenti), poi pick SAF sul sottoalbero.
2. **Non confondere «Questo PC» con una share unica:** SMB non espone C: e D: in un solo mount; servono **N connessioni CIFS** per **N share** (`C_Media`, `D_Media`, eventuali share NAS).
3. **Uniformare PC e NAS** sul passo «registra connessione in CIFS»: generazione `.settings` + import guidato, invece di incollare 6+ campi a mano.
4. **Non toccare MediaManager** finché workflow/template non sono approvati; questo file è input per la tranche implementativa.

---

## 6. Proposta modifiche MediaManager (dopo gate workflow/template)

### 6.1 Architettura (invariati i confini)

- MediaManager **non** implementa client SMB.
- Credenziali SMB restano nel DB di **CIFS Documents Provider** dopo import.
- MediaManager continua su **SAF** (`OPEN_DOCUMENT_TREE`) per sede Catalogo e sorgenti.
- Modulo nuovo: **solo generazione** file `.settings` + guida import (no API private CIFS).

### 6.2 Modulo codice (da `tools/cifs-settings-lab`)

Spostare in `app` (o `core/network/cifs-settings/`):

| Componente lab | Ruolo in MM |
|----------------|-------------|
| `EncryptUtils.kt` | AES/CBC PKCS5, IV zero, pad 16/32 — allineato CIFS 2.4.0 |
| `CifsSettingsGenerator.kt` | JSON entity + doppia cifratura, `INNER_KEY = com.wa2c.android` |
| Unit test `CifsSettingsGeneratorTest` | Golden + round-trip decrypt |

**Estensioni necessarie:**

- Generazione **multi-connessione** in un solo `.settings` (es. PC con `C_Media` + `D_Media` + eventuale share NAS nella stessa sessione setup)
- Mapping da `SetupCifsBundle` / script Windows → `CifsSettingsGenerator.Input`
- Password file: generata in sessione, mostrata con Mostra/Copia, **mai** in log analytics

### 6.3 Flusso wizard — sostituzione / priorità rispetto a oggi

**Oggi (W2 PC):** script → `DATI_CIFS.json` → schermata Copia campo-per-campo → utente apre CIFS → incolla → Salva.

**Proposta (primario dopo gate):**

```mermaid
flowchart LR
  A[Predisposizione host] --> B[Bundle campi in MM]
  B --> C[Genera .settings + pwd file]
  C --> D[Apri CIFS + guida Import Append]
  D --> E[Checkpoint: connessione in Home]
  E --> F[SAF Scegli cartella]
  F --> G[Verifica sede]
```

| Step | PC | NAS |
|------|----|-----|
| Predisposizione | Script CONFIGURA (share root volumi, utente dedicato consigliato) | Share/utente già su pannello router (come oggi in famiglia) |
| Input MM | Da bundle LAN/USB + IP statico o DHCP noto | Form host/user/share (o preset da DeviceRegistry) |
| Output MM | `.settings` in Download/cache + password file | Stesso |
| Utente in CIFS | Import → **Append** | Stesso |
| Fallback | Copia campi (schermata attuale) se import fallisce o versione CIFS diversa | Stesso |

**Checkpoint UI obbligatori:**

1. «Hai importato il file?» con miniatura nomi connessioni attese (`MyMedia` / `C_Media` / nome NAS)
2. Link a «Apri selettore cartelle» (non «apri Home CIFS per vedere file»)
3. Messaggio fisso: *tap su connessione in Home CIFS = modifica, non esplora file*

### 6.4 Script Windows — allineamento share

Allineare output script (o guida CONFIGURA) al modello **share per volume**:

| Volume | Percorso share suggerito | Nome share default |
|--------|--------------------------|-------------------|
| Sistema + foto su C: | Root `C:\` o cartella `C:\MyMedia` se policy blocca root | `C_Media` o vocabolo unico prodotto (`MyMedia`) |
| Dischi aggiuntivi | Root `D:\`, `E:\`, … | `D_Media`, … |

Il bundle JSON / announce deve elencare **tutte** le share create (array), non una sola, così MM genera un `.settings` con più `ConnectionSettingEntity`.

**Account:** in produzione mantenere utente locale dedicato (`MyMedia` / `MediaManager`) e password solo Copia; il test con account Microsoft conferma solo che il **formato file** funziona, non che sia la scelta di rilascio.

### 6.5 NAS (W4) e DeviceRegistry

- Stesso generatore `.settings` per NAS già noto (campi da scheda dispositivo o form unico).
- Import una tantum per share (`MediaManager(sda1)`, ecc.); non sostituisce share create in X-plore/Samsung, ma **registra** il provider usato da MM.
- IP NAS: documentare rischio cambio subnet (1.x vs 68.x) come già visto; DeviceRegistry / guida «verifica IP».

### 6.6 Sicurezza e pulizia

| Tema | Scelta |
|------|--------|
| Import Replace | **Vietato** in guida MM |
| File temporanei | Scrub `.settings` + `DATI_CIFS*.json` dopo import OK (estendere `SetupCifsBundle` scrub) |
| Password file | Sessione wizard; opzione «rigenera» invalida file precedente |
| Pin CIFS `K` in APK | Accettabile (pubblico in sorgente CIFS); commento in codice + test golden su bump CIFS |

### 6.7 Test automatici (CI) — senza telefono

- Round-trip crypto (già in lab)
- Fixture: export reale CIFS 2.4.0 (quando Renato fornisce file Fase A) → assert structural equality campi critici
- Mapping bundle → N connessioni nel JSON plaintext pre-cifratura
- UI test: testo guida Import non contiene «Replace»

### 6.8 Fuori scope prima release `.settings`

- Auto-import in CIFS senza UI utente (nessuna API documentata)
- Sostituire Archivio/Samsung SMB nativo
- Configurazione automatica router/NAS
- Fase E completa in CI headless

---

## 7. Piano di lavoro suggerito (post-approvazione template)

| Ordine | Attività | Deliverable |
|--------|----------|-------------|
| 1 | LOCK testi wizard (CIFS = import `.settings`, share per volume, SAF) | Template F* + registro messaggi |
| 2 | Estrarre generatore in modulo MM + test | PR dedicato |
| 3 | Wizard W2/W4: bottone «Genera file per CIFS» + guida Import | UI + VM |
| 4 | Script/bundle: array share `C_Media`/`D_Media` | CONFIGURA / announce |
| 5 | Collaudo Fase E su dispositivo | `probeWritable` + sede |
| 6 | Deprecare gradualmente Copia multi-campo (fallback) | Doc + telemetria opzionale «import fail» |

---

## 8. Riferimenti file repository

| Path | Contenuto |
|------|-----------|
| `tools/cifs-settings-lab/GUIDA_TEST.md` | Piano macrofasi A–E |
| `tools/cifs-settings-lab/.../CifsSettingsGenerator.kt` | Implementazione formato |
| `docs/WORKFLOW_SETUP_PC_UN_PERCORSO.md` | User `PC\account`, vocabolo `MyMedia` |
| `docs/PROPOSTA_RECUPERO_BUNDLE_CIFS.md` | Bundle completo con password (complementare: canale USB/LAN **poi** `.settings`) |
| `app/.../SetupCifsBundle.kt` | JSON oggi usato per Copia |
| `docs/PVM_Nota_Integrata.md` | W2/W4 Scegli cartella + Disco di rete |

---

## 9. Decisioni da Renato (prima del codice MM)

- [ ] Conferma: **primario** import `.settings`, Copia manuale solo fallback  
- [ ] Vocabolo share prodotto: `C_Media`/`D_Media` vs `MyMedia` unico vs nome Catalogo logico  
- [ ] Script: share root volumi obbligatoria vs cartella `C:\MyMedia` se root C: vietata da policy Windows  
- [ ] Un file `.settings` multi-share per PC vs un file per volume  
- [ ] Eseguire Fase A (export golden da CIFS) e Fase E (SAF MediaManager) prima del merge generatore in `main`

---

*Documento redatto da Cursor Cloud Agent per continuità sviluppo; evidenza test: sessione Renato 13/12/2026 (Lab NAS + PC C/D).*