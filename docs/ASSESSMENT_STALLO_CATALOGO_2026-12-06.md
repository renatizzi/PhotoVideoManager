# Assessment stallo Catalogo — 6 dicembre 2026 (Europe/Rome)

**Scopo:** fermarsi prima di nuovo codice. Capire perché da ottobre/novembre 2026 non si chiude la gestione della **sede Catalogo** e perché i casi d’uso base (sede telefono ↔ sorgenti remote; sede PC/NAS ↔ telefono) restano fragili.  
**Vincolo Renato:** niente patch posticce; prima template PDF; poi solo lavoro strutturato verso una baseline stabile.  
**Build tip di riferimento:** `0.16.111-preview` (vc 152) su branch `cursor/lock-cifs-acquisisci-107-dbff`.  
**Metodo:** multi-agente (architettura sede, Acquisisci vs sede, UX/template, processo/git) + lettura Nota/LOCK/codice.

---

## 1. Verdetto in tre frasi

1. Il prodotto ha un **vertical slice** (UI + Room Catalogo + Acquisisci/Importa + wizard sede + fascicolo H1) ma la **sede Catalogo** non è ancora un modello unico e stabile: dipende da CIFS esterno, da più “verità” (prefs sede, Device Registry, binding SAF, bozze wizard) e da un wizard pensato per **creare** la share PC, non per **vivere** con una sede già attiva.  
2. Lo stallo non è “manca un altro fix”: è un **ciclo processuale** (LOCK stretto → APK → KO telefono → micro-fix) che ha prodotto ~26 LOCK, ~47 guide test e decine di bump `0.16.96`→`0.16.111` senza una baseline accettata su entrambi i casi sede.  
3. Prima di altro codice serve: (a) **congelare i casi d’uso** 1–2 di Renato, (b) **template PDF** allineati all’app, (c) un **piano di stabilizzazione** a tranche con esiti misurabili — non un altro LOCK a tre righe.

---

## 2. Cosa dice il prodotto (Nota) vs cosa fa il codice

| Concetto Nota (`PVM_Nota_Integrata`) | Implementazione reale | Impatto |
|---|---|---|
| Catalogo logico **unico per utente**; sede di riferimento scelta in BL-17 | Sede in `CatalogSeatStore` (prefs); fascicolo `catalog_hub.json` | OK come idea; fragile in pratica |
| Sede locale (W1) | Hub spesso in storage **privato app** (`HubPackageIo.localFile`), mentre la cartella nome Catalogo su root è un’altra cosa | Utente e codice non parlano della stessa “cartella Catalogo” |
| Sede PC (W2) | Script USB + CIFS Documents Provider + tree SAF + probe scrittura | Dipendenza da app terza; “Online/Offline” = probe fascicolo, non “PC acceso” |
| Sede NAS/Cloud (W3/W4) | Guide/analoghi; non allo stesso livello di W2 | Falsa completezza percepita |
| Acquisisci da tutte le fonti W1–W4 | SAF/CIFS/Drive + Device Registry F0–F3 parziale | Funziona a tratti; etichette PC/NAS e riuso CIFS ancora instabili |
| Aggiorna H1 multi-dispositivo | Motore diff presente; non chiuso in prova stress | Secondario finché sede non è stabile |

---

## 3. Casi richiesti da Renato (matrice onesta)

### Caso 1 — Sede = telefono/tablet dove gira MediaManager

| Capacità | Stato | Nota |
|---|---|---|
| Creare/attivare sede locale | Parziale | W1 + All-files; path senza MediaManager (0.16.109) |
| Vedere sorgenti su PC/NAS/Drive/altro telefono | Parziale / fragile | Solo se CIFS/SAF già concessi; non “scopre” dispositivi da solo |
| Importare da quelle sorgenti nel Catalogo (copia di lavoro locale) | Parziale | Acquisisci/Importa ok quando le tree sono Online |
| Allineare schede verso sede locale da altri device | Non chiuso | H1 Aggiorna non stress-testato |

### Caso 2 — Sede = PC o Disco di rete

| Capacità | Stato | Nota |
|---|---|---|
| Creare sede PC (prima volta) | Parziale | USB→script→CIFS→Salva; molti KO storici |
| Riconoscere sede PC già attiva (senza rifare USB) | KO recente (110) / fix teorico 111 | Renato: «Catalogo non ancora riconosciuto» — non chiuso in prova |
| Usare il telefono stesso come **sorgente** foto | Possibile in teoria (SAF locale) | Non c’è flusso dedicato “questo telefono → sede PC” guidato e stabile |
| Altri dispositivi stesso utente | Solo se raggiungibili via CIFS/SAF sul telefono che opera | Il telefono è il cliente; non c’è peer-to-peer tra telefoni |
| Online/Offline sede | Proxy di probe fascicolo su CIFS | Offline ≠ “credenziali cancellate”; confonde sempre |

**Conclusione casi 1–2:** il codice **non** realizza ancora in modo affidabile il contratto “sede qui / sorgenti là”. Serve un modello operativo esplicito (vedi §6), non un altro micro-patch sul wizard.

---

## 4. Cause radice (non sintomi)

Ordinate per peso sullo stallo:

1. **Dipendenza strutturale da CIFS Documents Provider**  
   Credenziali, share, picker e permessi vivono fuori da MediaManager. Ogni “fix” UI non può garantire Online.

2. **Più fonti di verità sulla sede/dispositivo**  
   `CatalogSeatStore` + `DeviceRegistry` + `SafPathLabels` (share/disk binding) + `WizardDraftStore` + tree URI opache. Un aggiornamento APK o un upsert UNKNOWN può far sembrare il Catalogo “non riconosciuto” anche se i file ci sono.

3. **Wizard ottimizzato per setup lungo, non per sede già viva**  
   Percorso felice = USB/script. Il ramo “device noto / Scegli cartella” è arrivato tardi (F2/F3) e ancora KO in campo.

4. **Asimmetria hub locale vs hub remoto**  
   Locale: fascicolo in area privata app. Remoto: `catalog_hub.json` nella tree SAF. “Riconoscere il Catalogo” significa cose diverse nei due mondi.

5. **Processo LOCK→APK→telefono troppo stretto e troppo frequente**  
   Assessment 0.16.101 aveva chiesto di chiudere la sede prima di altro; invece si è entrati in F0–F3 e in LOCK 102–107–109–111. Contatore: 26 LOCK, 47 guide test, churn continuo su hub/wizard.

6. **Template PDF non aggiornati al prodotto attuale**  
   I PDF in `docs/reference/` coprono soprattutto USB/BT REV4–9; non la casistica completa (locale / PC noto / NAS noto / modifica sede / sede già Online) né i casi 1–2 Acquisisci. Si sviluppa senza contratto visuale condiviso.

7. **Etichettatura PC vs NAS e path**  
   Classificatore + binding + nomi tipo `MediaManager(sda1)` producono Offline/etichetta sbagliata anche quando la share esiste (LOCK 107/108).

---

## 5. Perché i bug “continuano”

| Pattern | Esempio | Perché ripete |
|---|---|---|
| Sintomo → LOCK 3 punti → APK | 107, 102, 103, F3 | Non ristruttura le fonti di verità |
| Fix sul ramo sbagliato | F3 solo su registry senza sede attiva | 110 KO; 111 non ancora validato |
| Cambio formato path a metà prova | MediaManager on/off | Rompe sedi già create |
| Prova telefono come debugger | Ogni KO genera nuova build | Viola REGOLE §9/§11 nello spirito (anti-spreco) |
| Template obsoleti | USB-only PDF vs app 0.16.111 | UX e codice divergono |

---

## 6. Contratto operativo proposto (da approvare prima del codice)

### 6.1 Definizioni chiare

- **Sede Catalogo** = dove vive il fascicolo di riferimento (`catalog_hub.json` o equivalente locale) + metadati prefs.  
- **Sorgente** = cartella da cui si acquisiscono foto/video (può essere lo stesso dispositivo della sede o un altro).  
- **Riconosciuto** = sede configurata **e** probe lettura/scrittura fascicolo OK (Online). Non significa “tutte le fonti Online”.

### 6.2 Caso 1 (sede telefono) — accettazione

1. Riga Catalogo: nome + path locale + Online.  
2. Acquisisci elenca almeno: questo dispositivo + ogni tree SAF/CIFS/Drive già autorizzata.  
3. CONFERMA → Importa aggiorna il Catalogo locale senza richiedere sede PC.

### 6.3 Caso 2 (sede PC/NAS) — accettazione

1. Riga Catalogo: `PC Windows C:\Nome` (o NAS) + Online **senza** rifare USB.  
2. Modifica sede / Continua su PC già attivo → **solo** Scegli cartella / conferma, non script.  
3. Acquisisci può aggiungere **questo telefono** e altre tree; Importa scrive copie/metadati coerenti con sede remota (H1 Aggiorna resta tranche successiva se serve rete).

### 6.4 Fuori scope stabilizzazione (esplicito)

- SMB nativo in-app; F4 riclassifica legacy; Componi/album; peer discovery LAN; Multi-user famiglia.

---

## 7. Piano di stabilizzazione (strutturato, non posticcio)

**Gate zero (questa pausa):**  
- [ ] Renato approva questo assessment + template PDF (`docs/reference/PVM_Template_Setup_Catalogo_Casistica_v1.*`)  
- [ ] Nessun codice finché il PDF non è “OK visuale”

**Tranche S0 — Congelare modello (solo docs/contratti/test harness, minimo codice se serve fixture)**  
- Un documento “Stato sede” leggibile: kind, path display, tree presente?, hub path, Online.  
- Matrice di accettazione casi 1–2 come checklist unica.

**Tranche S1 — Baseline sede già configurata (il dolore attuale)**  
- Un solo ingresso Setup quando sede esiste: riepilogo + “Cambia sede” / “Ripeti scelta cartella”.  
- Vietato ripartire da USB se sede PC/NAS Online o tree ancora valida.  
- Una sola verità per “device noto” (sede ∪ registry), senza demozione.

**Tranche S2 — Baseline Acquisisci rispetto alla sede**  
- Caso 1 e 2 nella stessa UI con testi diversi ma stesso elenco fonti.  
- “Questo dispositivo” sempre disponibile come sorgente quando ha senso.

**Tranche S3 — Solo dopo S1+S2 verdi in una sessione telefono**  
- H1 Aggiorna stress; W3/W4 honesty; Device Registry F4.

**Regola anti-riciclo:** una sessione telefono per tranche; KO → diagnosi in agente → **una** build correttiva; vietato “0.16.112 speranza”.

---

## 8. Deliverable di questa pausa

| Deliverable | Percorso |
|---|---|
| Questo assessment | `docs/ASSESSMENT_STALLO_CATALOGO_2026-12-06.md` |
| Template casistica (HTML) | `docs/reference/PVM_Template_Setup_Catalogo_Casistica_v1.html` |
| PDF generato | `docs/reference/PVM_Template_Setup_Catalogo_Casistica_v1.pdf` (+ artifact) |
| Canvas assessment | pubblicato in chat (Cursor Canvas) |

---

## 9. Decisione richiesta a Renato

1. **OK / KO** su verdetto §1 e cause §4.  
2. **OK / KO** sul contratto casi 1–2 (§6).  
3. **OK / KO** sul template PDF (pagine e flussi) — eventuali correzioni solo sul PDF.  
4. Solo dopo 1–3: autorizzare **Tranche S1** (niente F3/F4/altre feature nel mezzo).
