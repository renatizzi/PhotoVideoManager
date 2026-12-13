# MEDIAMANAGER — Revisione processo censimento e configurazione Catalogo

**Versione:** V1.4 (chiusura obbligatori + **precisazioni finali** pre-congelamento)  
**Data:** 12 dicembre 2026 (Europe/Rome)  
**Tipo:** documentazione progettuale — **riferimento univoco** per la successiva implementazione  
**Vincolo:** **nessuna implementazione in questa fase** (no codice, script Windows, CIFS, migrazioni, strutture dati)

> **Allineamento Nota Integrata v5.5 (13/12/2026):** lemma ufficiale **Archivio** (sostituisce «Archivio personale»). «Archivio personale interno» **eliminato**. **Catalogo personale** ≠ **Archivio**. Nessuna modifica funzionale. Dettaglio: `DECISIONI_REVISIONE_13_12_2026.md`, `INCONGRUENZE_NOTA_INTEGRATA.md`.

La V1.4 **recepisce integralmente** l’impostazione V1.3 (F1–F7, B1–B3, C1–C2, Locale, Cloud, L0/L1/L2, vincoli architetturali) e interviene **solo** sui quattro punti sotto, chiudendoli come **requisiti funzionali vincolanti** — non come proposte rinviabili.  
Le **precisazioni finali** (§1 creazione slot, §2 sede locale vs sorgenti locali, §3 clear bozza vs identità persistenti) sono parte integrante del congelamento. **Aggiornamento terminologico 13/12:** sola nomenclatura, nessun cambio di comportamento.

---

## 0. Stato decisioni

| ID | Stato in V1.4 |
|---|---|
| **D-ID-V13** | **Chiusa — requisito funzionale** (§1) |
| **D-LOC1** | **Chiusa — requisito funzionale** (§2) |
| **D-SC1** | **Chiusa — requisito funzionale** (+ distinzione A/B) (§3) |
| **D-SEATSRC** | Confermata (stesso path consentito con avviso) — V1.3 |
| **D-SEATSRC2** | **Chiusa — regola inderogabile** (§4) |
| D-F1-V13, D-B1-V13, D-S1, D-ID3, D-SMB1, D-CK2, D-MOD, D-CHIUS, D-F12 | Invariate rispetto a V1.3 / V1.2 (non riaperte) |

**Nessuna decisione rinviata** sui quattro argomenti di questa integrazione.

---

## 1. Identità PC — prevenzione profili duplicati

### Criticità (chiusa)
In V1.3 la garanzia «1 PC = 1 profilo» dipendeva ancora da formulazioni da approvare. Qui diventa obbligatoria.

### Requisito vincolante
Un PC fisico = **un solo** profilo logico in MediaManager.  
Dischi, condivisioni CIFS, connessioni e cartelle **non** creano mai ulteriori profili per lo stesso PC.

### Comportamento obbligatorio

1. In **F1** ogni PC fisico è censito **una sola volta** e riceve uno **slot identificativo** (`censusSlotId` → `DeviceProfile.id` a configurazione).  
2. **Prima di creare un nuovo slot PC in F1**, se esiste già almeno uno slot/profilo PC censito, MediaManager **chiede sempre** all’utente, in modo esplicito:  
   - «È un **PC già censito**?» → **non** creare un nuovo slot; associare allo slot esistente scelto dall’utente; **oppure**  
   - «È un **PC fisicamente distinto**?» → solo allora creare il nuovo slot.  
   Questa verifica è **obbligatoria e interattiva**. **Non** è affidata a riconoscimento automatico (IP, hostname, rootKey, computerName, o altro).  
3. Ogni connessione CIFS si associa a uno **slot PC già esistente** oppure a un **nuovo slot** creato solo dopo la verifica del punto 2 — mai a un profilo inventato al momento del SAF.  
4. Una **nuova** connessione CIFS **non** genera automaticamente un nuovo profilo PC.  
5. Ulteriore disco / seconda condivisione dello stesso PC → associazione al **profilo già censito**.  
6. Se in un passo successivo (F7 / nuova connessione) l’operazione *potrebbe* corrispondere a un PC già presente, MM **chiede esplicitamente** di nuovo: associa al PC già censito **oppure** (solo se l’utente conferma un PC distinto e ha creato/autorizza lo slot) usa l’altro slot.  
7. **Mai** merge automatico tra profili su sola base di IP, hostname o altri ID non univoci.  
8. La scelta utente è **esplicita** e **persistita**; le configurazioni successive dello stesso PC riusano quello slot.

### Separazione L0 / L1 / L2 (vincolante)

| Livello | Ruolo | Regola |
|---|---|---|
| **L0** | Profilo PC fisico | Uno per PC; creato dallo slot F1 |
| **L1** | Connessione CIFS (`connectionRootKey`) | Una o più, **sempre** agganciate a un L0; la chiave CIFS identifica la **connessione**, non il PC |
| **L2** | Percorso/cartella (tree URI) | Uno o più per connessione; sede e/o sorgenti |

### Impatti sulle componenti (solo a implementazione futura)
- `DeviceRegistry` / `upsertByRootKey`: non può più creare un secondo PC solo perché il rootKey è nuovo; serve bind allo slot L0.  
- `registerFromSafFolder` / `registerFromCatalogSeat`: richiedono o risolvono lo slot PC esplicito.  
- `CatalogSeat.deviceProfileId`: obbligatorio per sede PC.  
- Script Windows / CIFS: **nessuna modifica** in questa fase.

### Limite tecnico (documentato, non rinvio)
Senza scelta esplicita di slot, MM non può dimostrare l’identità fisica del PC (niente SMB nativo / niente MachineGuid obbligatorio). Per questo la **scelta utente** è parte del requisito, non un optional UX.

### Test obbligatori

| ID | Caso | Risultato atteso | Tipo |
|---|---|---|---|
| T08a | Due dischi / due cartelle, stesso slot PC, stessa o diversa L1 | **1 profilo** | R+A |
| T08b | Due connessioni CIFS distinte, stesso slot | **1 profilo**; 2 binding L1 | R |
| T08c | Due PC fisici (due slot F1) | **2 profili** | R |
| T08e | Nuova connessione **senza** associazione esplicita allo slot | **Nessun** profilo autonomo; obbligo scelta / blocco | I+R |
| T02b | Due istanze PC in F1 | Due slot distinti in pianificazione | A+I |
| T02c | Tentativo di aggiungere PC con già slot censiti | Domanda obbligatoria già censito vs distinto; nuovo slot solo se «distinto» | I+R |
| T02d | Nessun riconoscimento automatico | Anche con stesso IP/hostname suggerito in UI, la scelta resta solo utente | I |

**D-ID-V13 = requisito funzionale.**

---

## 2. Dispositivo locale — sede Catalogo vs sorgenti locali

### Criticità (chiusa)
D-LOC1 era aperta. Qui è chiusa senza alternative.

### Requisito vincolante — concetti distinti

| Concetto | Definizione |
|---|---|
| **Catalogo personale** (sede locale) | Catalogo logico dell’utente; può avere sede sul dispositivo locale. La persistenza tecnica locale (es. Room / ID legacy tipo `PERSONAL_LOCATION_ID`) supporta il Catalogo: **non** è una Fonte/Sorgente di Acquisisci e **non** si denomina «Archivio», «Archivio personale» né «Archivio personale interno». |
| **Archivio** | Lemma Nota Integrata v5.5: insieme logico di contenuti personali e copie fisiche. **Distinto** dal Catalogo personale. **Non** è una Fonte del censimento F1–F7. |
| **Sorgenti locali di acquisizione** | Cartelle foto/video che l’utente seleziona esplicitamente come origini per Acquisisci (SAF/locale). Il termine **«sorgente» / «Fonte»** è riservato **solo** a queste cartelle registrate. |

**Terminologia vincolante (13/12/2026):** vietato «Archivio personale», «Archivio personale interno», «Archivio dell’app». Vietato chiamare la persistenza locale del Catalogo «sorgente built-in» o «sorgente di sistema».

### Comportamento obbligatorio

1. Creare il Catalogo sul dispositivo locale **non** registra automaticamente una sorgente Acquisisci.  
2. Per usare il locale come sorgente, l’utente **seleziona esplicitamente** una o più cartelle contenuti.  
3. Quelle cartelle si registrano con il meccanismo sorgenti locali/SAF e si verificano in **lettura**.  
4. L’**Archivio** e la persistenza tecnica del Catalogo restano **distinti** dalle Fonti e **non** vengono registrati automaticamente come sorgente; restano fuori dal set delle sorgenti censite del processo F1–F7.  
5. L’assenza di cartelle sorgente locali **non** impedisce la creazione del Catalogo locale.  
6. Il riepilogo distingue: **Catalogo locale configurato** vs **sorgenti locali configurate** (mai etichettare Archivio o persistenza tecnica come «sorgente»).

### Chiusura D-LOC1 (testo vincolante)

> Il dispositivo locale può essere sede del Catalogo senza essere necessariamente una sorgente. Per diventare sorgente richiede la selezione esplicita di una o più cartelle contenenti foto/video. L’Archivio e la persistenza tecnica del Catalogo non costituiscono una sorgente.

### Impatti componenti (implementazione futura)
- `confirmLocalSeat` / `configureSeat(LOCAL)`: solo sede.  
- `registerSafFolder` (o equivalente locale): solo su selezione esplicita post-sede o in F7 sorgente.  
- `listSources` / UI Acquisisci: né l’Archivio né la persistenza tecnica del Catalogo vanno etichettati o trattati come «sorgente» del censimento.  
- Riepilogo S6: due righe di stato distinte (Catalogo locale / sorgenti locali).

### Test obbligatori

| ID | Caso | Risultato atteso | Tipo |
|---|---|---|---|
| T20 | Catalogo locale **senza** sorgenti | Seat ok; nessuna nuova sorgente utente da censimento | I |
| T21 | Catalogo locale + **una** sorgente selezionata | Seat + 1 fonte; lettura ok | I+R |
| T21b | **Più** cartelle locali come sorgenti | N fonti; 0 profili CIFS; seat unico locale | I+R |
| T22 | Autorizzazione lettura assente/revocata | Sorgente non done / unreachable; sede può restare ok | R |
| T21c | Archivio / persistenza Catalogo | Non registrati come sorgente del censimento; in UI/doc mai etichettati «sorgente» | A+I |

---

## 3. Soft-close — sospensione vs chiusura definitiva

### Criticità (chiusa)
D-SC1 non distingueva in modo inequivocabile sospensione e chiusura. Vietata l’opzione generica «Non mostrare più».

### Requisito vincolante — sole due modalità

#### A. Sospensione temporanea («Esci e riprendi successivamente»)

Obbligatorio:
- conservare integralmente pianificazione F1/F2;  
- conservare dati F4/F5;  
- conservare stato di ogni risorsa/istanza;  
- conservare quanto serve a riprendere le configurazioni interrotte;  
- mantenere sede, profili, sorgenti, grant SAF già completati negli store persistenti;  
- **non** cancellare profili, sorgenti, sede, autorizzazioni;  
- consentire ripresa con **«Completa configurazione»**.

Alla ripresa:
- **non** ripetere F1/F2;  
- **non** ripetere configurazioni `done` ancora valide;  
- **rivalidare** le risorse completate (availability / probe se sede);  
- riprendere solo `pending` / `failed` / `blocked_external` / `unreachable`.

La **bozza** resta disponibile per tutta la sospensione.

#### B. Chiusura definitiva del censimento («Chiudi definitivamente il censimento»)

Obbligatorio:
- **conferma esplicita** prima di chiudere;  
- informare che le risorse incomplete **non** saranno disponibili in Acquisisci;  
- rimuovere dalla **pianificazione di processo** soltanto ciò che è ancora incompleto (passi pending, flag di ripresa F7 non conclusi);  
- mantenere **integralmente** sede, profili, sorgenti, autorizzazioni già configurate;  
- **non** eliminare mai automaticamente configurazioni completate;  
- **non** perdere l’identità né i collegamenti delle risorse già configurate (vedi sotto).

La chiusura definitiva **non** è cancellazione del Catalogo né rimozione sorgenti.

### Precisazione obbligatoria — bozza vs identità persistenti

| Dove vivono i dati | Alla chiusura definitiva B |
|---|---|
| Pianificazione incompleta (passi non conclusi, coda F7 pending, UI «Completa configurazione») | **Eliminata** |
| Slot già **completati** (`done`) e relativo legame `censusSlotId` ↔ `DeviceProfile.id` | **Conservati** negli store persistenti (`DeviceRegistry` / sede / Room). Non dipendono dalla bozza di processo |
| `CatalogSeatStore`, grant SAF, `StorageLocation`, binding L1/L2 | **Intatti** |
| Preferenze di ripresa wizard (stato mid-F7, flag USB, ecc.) | **Eliminate** (non più necessarie) |

**Chiarimento su `WizardDraftStore.clear()`:**  
l’API attuale di clear azzera l’intero file di bozza wizard. In V1.4 questo è ammesso **solo** come cancellazione della **sessione di pianificazione/ripresa**, a patto che:

1. `censusSlotId` delle risorse già configurate sia già materializzato come `DeviceProfile.id` (e/o riferimenti equivalenti) negli store persistenti **prima** del clear;  
2. il clear **non** sia l’unico deposito del collegamento slot↔profilo;  
3. dopo il clear restino disponibili sede, profili, sorgenti e binding senza bisogno della bozza.

Se in implementazione la bozza fosse ancora l’unica sede di quel collegamento, andrebbe prima **promosso** allo store persistente — **mai** perso con la chiusura B.  
**Risultato obbligatorio:** nessuna chiusura definitiva perde l’identità o i collegamenti delle risorse già configurate.

### Interfaccia obbligatoria (etichette)

| Azione | Label |
|---|---|
| Sospensione | **Esci e riprendi successivamente** |
| Chiusura | **Chiudi definitivamente il censimento** (+ dialogo conseguenze) |

Vietato: «Non mostrare più» o equivalenti ambigui.

### Chiusura D-SC1 (testo vincolante)

> Soft-close = sospensione con bozza integra e ripresa via «Completa configurazione».  
> Chiusura definitiva = conferma esplicita; elimina solo la pianificazione/ripresa incompleta; **preserva** sede, profili, sorgenti, grant e i collegamenti `censusSlotId`↔`DeviceProfile.id` già materializzati.  
> `WizardDraftStore.clear()` può svuotare la bozza di sessione solo dopo che tali collegamenti vivono negli store persistenti.

### Impatti componenti (implementazione futura)
- Draft / CensusPlanStore: due exit path distinti.  
- Prima di `WizardDraftStore.clear()` in chiusura B o a completamento totale: assicurare persistenza del mapping slot↔profilo fuori dalla bozza.  
- Clear bozza: **mai** su sospensione A; su B solo come cleanup sessione, non come delete identità.  
- CTA home/hub: «Completa configurazione» se bozza attiva post-A.  
- `CatalogSeatStore` / `DeviceRegistry` / Room: intoccati da A e da B.

### Test obbligatori

| ID | Caso | Risultato atteso | Tipo |
|---|---|---|---|
| T16a | Sospensione con pending | Bozza presente; store persistenti intatti | I+R |
| T16b | Kill app dopo sospensione | Stesso stato; Completa configurazione | I |
| T16c | Ripresa | No F1/F2; no rifare done; solo pending… | I+R |
| T16d | Chiusura definitiva con incomplete | Conferma; bozza sessione cleared; seat/profili/sorgenti **e** `censusSlotId`↔`DeviceProfile.id` restano; incomplete fuori Acquisisci | I+R |
| T16e | Dopo B, nessun «Completa» da bozza | Solo eventuale nuovo flusso distinto | I |
| T16f | Dopo B con PC già configurato | Stesso `DeviceProfile.id` riusabile; nessuna perdita binding L1/L2 | I+R |
| T15 | Incomplete mai in Acquisisci come usabili | | A+I |

---

## 4. Sede coincidente con sorgente — protezione obbligatoria

### Criticità (chiusa)
D-SEATSRC2 non poteva restare «conferma generica». Serve blocco funzionale.

### Requisito vincolante
Stesso percorso sede + sorgente: consentito (D-SEATSRC).  
La rimozione della sorgente **non deve mai** compromettere sede, grant SAF o accessibilità del Catalogo.

### Comportamento obbligatorio

1. Configurazione sede **prima** della registrazione sorgente.  
2. Stesso path → la sorgente **riusa** il grant SAF esistente.  
3. **Una sola** `StorageLocation` per percorso canonico.  
4. **Un solo** profilo dispositivo.  
5. Acquisisci può mostrare il path come sorgente, **non** come secondo dispositivo.  
6. Rimozione sorgente **non** revoca il grant necessario alla sede.  
7. Se URI sorgente = URI sede → `removeSource` è **bloccata**.  
8. Non basta una conferma generica: la rimozione di quella sorgente è consentita **solo dopo** modifica o rimozione esplicita della sede tramite la procedura sede, e solo dopo aver verificato che la **nuova** sede (se sostituita) sia valida.  
9. Rimozione di una sorgente **diversa** dalla sede: comportamento normale (incluso eventuale release grant di *quella* URI, se non più usata dalla sede).

### Chiusura D-SEATSRC2 (regola inderogabile)

> Nessuna operazione di rimozione di una sorgente può eliminare o compromettere il percorso, il grant SAF o l’accessibilità della sede del Catalogo.  
> La protezione è **funzionale** (regola in `removeSource` / layer applicazione), non solo prudenza UI.

### Impatti componenti (implementazione futura)
- `SourceRegistry.removeSource`: confrontare URI/canonical key con `CatalogSeat.treeUri`; se coincidenti → errore/blocco, nessun `releasePersistableUriPermission`.  
- Cambio sede: solo dopo `configureSeat` della nuova sede ok si può rimuovere l’ex path se era anche fonte.  
- Dedup `registerOneSafTarget` / `alreadyPresent`: invariato, supporta il punto 3.

### Test obbligatori

| ID | Caso | Risultato atteso | Tipo |
|---|---|---|---|
| T04a | Sede + sorgente path diversi stesso device | 1 profilo; grant distinti ok | R |
| T04b | Stesso tree sede=sorgente | 1 profilo; 1 StorageLocation; hub ok | R+I |
| T04c | `removeSource` su URI = sede | **Bloccata**; seat e grant sede intatti | I |
| T04d | `removeSource` su sorgente ≠ sede | Consentita; sede intatta | I+R |
| T04e | Cambia sede (nuova valida) poi rimuovi vecchio path-fonte | Consentita solo dopo sede nuova ok; Catalogo accessibile | R |
| T04f | Dopo ogni operazione consentita | `seatReachable` / probe ok | R |

---

## 5. Diagramma aggiornato (exit e identità)

```
F1 istanze (PC: uno slot per PC fisico)
 → F2 sede tra istanze
 → F3 ckpt → F4 → F5 → F6 ckpt
 → F7 sede poi sorgenti
      PC: L0 slot ← L1 connessioni ← L2 path
      Locale: sede ≠ auto-sorgente; built-in ≠ sorgente censita
 → Riepilogo
      ├─ Esci e riprendi successivamente  → bozza resta; Completa configurazione
      └─ Chiudi definitivamente il censimento → conferma; clear solo bozza incompleta
 → Acquisisci: solo sorgenti registrate e usabili
 → removeSource: bloccata se URI = sede Catalogo
```

---

## 6. Impatti riepilogativi sulle componenti esistenti

| Componente | Impatto V1.4 (a implementazione) |
|---|---|
| F1 / draft / CensusPlanStore | Slot PC univoci; exit A/B; clear bozza solo B o done totale |
| `DeviceRegistry*` | Bind L1→L0; no profilo da solo rootKey nuovo |
| `CatalogSeatStore` / `configureSeat` | Sede prima; locale senza auto-source |
| `SourceRegistry.registerSafFolder` | Sorgenti esplicite; dedup; attach slot |
| `SourceRegistry.removeSource` | Blocco se URI=sede; no release grant sede |
| `listSources` / Acquisisci | No incomplete; no secondo device per seat=source; Archivio / persistenza Catalogo non etichettati come sorgente |
| UI exit | Due azioni etichettate; niente «Non mostrare più» |
| Script Windows / CIFS provider | Nessuna modifica in questa fase |

---

## 7. Piano test — integrazioni V1.4 (oltre V1.3)

Restano validi T01–T26 della V1.3 dove non contraddetti. Obbligatori in più / rafforzati:

- **Identità:** T08a, T08b, T08c, **T08e**, T02b  
- **Locale:** T20, T21, **T21b**, **T21c**, T22  
- **Soft-close:** T16a–c, **T16d**, **T16e**, T15  
- **Sede=sorgente:** T04a–c, **T04d**, **T04e**, **T04f**

Tipi A/I/R come in V1.3. Non dichiarare verificato ciò che non è eseguito.

---

## 8. Delta rispetto a V1.3 / precisazioni finali

| Punto | V1.3 | V1.4 (+ precisazioni finali) |
|---|---|---|
| Identità PC | D-ID-V13 da approvare | **Requisito**; **prima di nuovo slot** domanda obbligatoria già censito vs distinto; no riconoscimento automatico; T02c/T02d/T08e |
| D-LOC1 | Aperta | **Chiusa**: sede locale senza auto-sorgente; **Archivio** e persistenza Catalogo non sono Fonti (lemma 13/12; mai «sorgente …») |
| Soft-close | Draft resta / dismiss vago | **A/B** etichette obbligatorie; clear bozza = solo sessione; **mapping slot↔profilo persistente**; T16d/T16f |
| D-SEATSRC2 | Conferma / policy da fissare | **Blocco funzionale** removeSource se URI=sede |

---

## 9. Criterio di completezza

Su questi quattro argomenti la V1.4 è **funzionalmente completa** e **priva di decisioni rinviate**.

**Attendere approvazione esplicita della V1.4 prima di qualsiasi implementazione.**  
Nessuna modifica a codice, script, configurazioni o strutture dati in questa fase.
