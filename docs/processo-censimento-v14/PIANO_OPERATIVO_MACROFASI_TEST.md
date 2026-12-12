# Piano operativo — Macrofasi di collaudo sul telefono

**Versione:** 1.0 — 12/12/2026  
**Riferimento:** V1.4 finale · Documento funzionale template · Registro messaggi (**DA APPROVARE**)  
**Dispositivo di controllo:** telefono/tablet con MediaManager (installazione corrente = «Questo dispositivo»)  
**Sequenza obbligatoria:** Macrofase **A → B → C → D**  
**Sviluppo:** non avviato; questo piano è per la validazione **dopo** implementazione approvata, e guida la preparazione.

Tipi test: **A** automatico · **I** integrazione · **R** manuale reale (rete/CIFS/device).

---

## 1. Matrice delle 16 combinazioni

| Sede Catalogo | Fonte Telefono | Fonte PC | Fonte NAS | Fonte Cloud |
|---|---|---|---|---|
| **Telefono** | A1 | A2 | A3 | A4 |
| **PC** | B1 | B2 | B3 | B4 |
| **NAS** | C1 | C2 | C3 | C4 |
| **Cloud** | D1 | D2 | D3 | D4 |

Per ogni cella: configurazione **e** successiva operazione **Acquisisci** (non basta il solo Setup).

Quando sede = sorgente stesso dispositivo: verificare **un solo profilo** e, se stesso path, **una sola** StorageLocation + protezione removeSource.

---

## 2. Prerequisiti comuni (tutte le macrofasi)

| Voce | Requisito |
|---|---|
| Telefono | MediaManager build sotto test; Wi‑Fi; CIFS Documents Provider installabile |
| PC | Acceso; rete stessa del telefono; per B3: USB dati; account admin per script |
| NAS | Acceso; SMB2/3; credenziali note; stessa rete (no guest isolation) |
| Cloud | Account Google sul telefono; Drive raggiungibile |
| Cartelle prova | Almeno una cartella foto/video per ciascuna tipologia Fonte |
| Verbale | Modello §7; evidenze: screenshot riepilogo, Acquisisci, eventuali errori |

**Bloccante tra macrofasi:** non passare a B se A ha anomalie bloccanti non risolte (e così via).

---

## 3. MACROFASE A — Catalogo sul telefono

### 3.1 Scheda operativa

1. **Prerequisiti:** come §2; spazio libero sul telefono; permesso file se richiesto.  
2. **Configurazione iniziale:** F1 include Questo dispositivo (+ PC, NAS, Cloud); F2 sede = Questo dispositivo; F4–F6.  
3. **Sorgenti:** registrare Fonti telefono, PC, NAS, Cloud (A1–A4).  
4. **Verifiche:** sede locale ok; Fonti availability; profili PC/NAS unici.  
5. **Acquisisci:** tutte e sole le Fonti done; import/conferma campione da ciascuna.  
6. **Persistenza:** kill app → sede e Fonti presenti.  
7. **Ripresa:** sospendi a metà NAS → Completa configurazione senza rifare locale/PC done.  
8. **Errori:** revoca SAF Fonte telefono; PC spento; NAS check fallito.  
9. **Atteso superamento:** A1–A4 ok in Acquisisci; Archivio personale non come Fonte censita; verbale A firmato.

### 3.2 Casi A1–A4

| ID | Sede | Fonte | Focus | Tipo |
|---|---|---|---|---|
| A1 | Telefono | Telefono | Path distinti sede vs Fonte; no auto-Fonte | R |
| A2 | Telefono | PC | Slot PC; B1/B2/B3 come da stato PC | R |
| A3 | Telefono | NAS | C1/C2; Check prima di SAF | R |
| A4 | Telefono | Cloud | SAF Drive read | R |

### 3.3 Criterio avanzamento → B
Tutti A1–A4: Setup ok + Acquisisci campione ok + persistenza ok. Nessun blocco aperto su sede telefono.

---

## 4. MACROFASE B — Catalogo su PC

### 4.1 Scheda operativa

1. **Prerequisiti:** PC predisposto o percorso B3; USB se B3.  
2. **Iniziale:** F1 con Telefono+PC+NAS+Cloud; F2 sede = PC (slot unico).  
3. **Sorgenti:** B1 telefono, B2 stesso PC (altra cartella o stesso con avviso), B3 NAS, B4 Cloud.  
4. **Verifiche:** probeWritable sede; 1 profilo PC anche con 2 dischi/connessioni.  
5. **Acquisisci:** tutte Fonti; campione da PC sede-path e da path distinto.  
6. **Persistenza / ripresa / errori:** come A; più PC offline; removeSource su path=sede **bloccata**.  
7. **Atteso:** B1–B4 ok; T08b-equivalente passato; verbale B.

### 4.2 Casi B1–B4

| ID | Focus extra | Tipo |
|---|---|---|
| B1 | Fonte telefono con sede PC | R |
| B2 | Stesso PC sede+Fonte; 1 profilo; protezione remove | R |
| B3 | NAS come Fonte | R |
| B4 | Cloud come Fonte | R |

### 4.3 Sottotest PC obbligatori (dentro B)
- B1/B2/B3 predisposizione (almeno un run B3 se PC vergine; B1 su telefono secondo).  
- Due dischi/connessioni → 1 profilo.  
- Domanda PC già censito vs distinto.

### 4.4 Criterio → C
Sede PC stabile; B1–B4 Acquisisci ok; protezione sede verificata.

---

## 5. MACROFASE C — Catalogo su NAS

### 5.1 Scheda operativa

1. **Prerequisiti:** NAS C1 (SMB+share+ACL write).  
2. **Iniziale:** F2 sede = NAS; write verificata.  
3. **Sorgenti:** C1 telefono, C2 PC, C3 stesso NAS (altra share/cartella o stesso path), C4 Cloud.  
4. **Verifiche:** sede write; Fonti read; C2 blocked se NAS non predisposto (test dedicato).  
5. **Acquisisci + persistenza + ripresa + errori** (share read-only, legacy connection).  
6. **Atteso:** C1–C4 ok; verbale C.

### 5.2 Criterio → D
Sede NAS ok; nessuna anomalia bloccante su write hub.

---

## 6. MACROFASE D — Catalogo su Cloud

### 6.1 Scheda operativa

1. **Prerequisiti:** Drive account; cartella scrivibile.  
2. **Iniziale:** F2 sede = Cloud; probeWritable.  
3. **Sorgenti:** D1 telefono, D2 PC, D3 NAS, D4 stesso Cloud path distinto o coincidente.  
4. **Verifiche / Acquisisci / persistenza / ripresa / errori** (offline Drive, sola lettura).  
5. **Atteso:** D1–D4 ok; verbale D + verbale conclusivo.

### 6.2 Criterio chiusura collaudo
Tutte e 16 le celle verdi; test §8 dedicati verdi o esplicitamente N/A motivati; verbale complessivo.

---

## 7. Test dedicati trasversali (oltre le 16)

| ID | Tema | Macrofase consigliata | Tipo | Atteso |
|---|---|---|---|---|
| X01 | PC multi disco/connessione, 1 profilo | B | R | 1 DeviceProfile |
| X02 | NAS multi cartella, 1 profilo NAS | C | R | 1 profilo |
| X03 | PC B1/B2/B3 | B | R | percorsi distinti |
| X04 | NAS C1/C2 | C | R | C2 non in Acquisisci |
| X05 | Sede=sorgente stesso path | B o C | R | 1 location; remove bloccata |
| X06 | Sede≠sorgente stesso device | B | R | 2 path, 1 profilo |
| X07 | Incomplete escluse da Acquisisci | A | R | non elencate come usabili |
| X08 | Sospensione A + ripresa | A | R | no rifare done |
| X09 | Chiusura definitiva B | A | R | mapping slot↔profilo resta |
| X10 | Protezione sede = Fonte | B | I+R | MSG-SEATSRC-BLOCK |
| X11 | Revoca SAF + ripristino | A/B | R | unreachable → ripara |
| X12 | Archivio personale ≠ Fonte | A | A+R | non in elenco Fonti censite |

---

## 8. Sequenza di esecuzione e gate

```
Prep prerequisiti
 → MACROFASE A (verbale A) — gate A
 → MACROFASE B (verbale B) — gate B
 → MACROFASE C (verbale C) — gate C
 → MACROFASE D (verbale D)
 → Verbale conclusivo
```

| Gate | Condizione di STOP |
|---|---|
| A→B | Sede telefono non ok; Acquisisci A fallisce su >1 Fonte |
| B→C | Sede PC non scrivibile; profilo PC duplicato |
| C→D | Sede NAS non write; hub non creato |
| Fine | Qualsiasi X0x bloccante aperto |

---

## 9. Modello verbale macrofase (da compilare sul campo)

```
Macrofase: __  Data: __  Build: __  Tester: __
Prerequisiti OK: sì/no
Combinazioni: A1/B1/... esito per riga (OK/KO + nota)
Acquisisci campione: OK/KO
Persistenza: OK/KO
Ripresa: OK/KO / N/A
Errori indotti: elenco
Anomalie bloccanti: …
Anomalie non bloccanti: …
Evidenze allegate: …
Esito macrofase: SUPERATA / NON SUPERATA
Autorizza macrofase successiva: sì/no
```

### Verbale conclusivo
Sintesi A–D; 16/16; X01–X12; decisione collaudo complessivo.

---

## 10. Distinzione tipi di test (preparazione sviluppo)

| Tipo | Esempi in questo piano | Quando |
|---|---|---|
| **A** automatico | Validazioni nome; dedup URI; blocco removeSource unitario | CI / unit post-implementazione |
| **I** integrazione | Draft A/B; mapping slot↔profilo dopo clear; listSources filtra pending | Emulator/JVM + mock SAF dove possibile |
| **R** reale | Tutte le 16 celle; CIFS; USB B3; NAS; Drive | Telefono Renato — unica sessione per macrofase |

Non dichiarare verificato in R ciò che è stato solo A/I.

---

## 11. Dipendenze dall’approvazione messaggi

I test R che mostrano dialoghi usano **solo** testi del Registro approvato.  
Se un MSG-* non è ancora approvato, il collaudo di quella condizione resta **sospeso** (non si improvvisa copy).
