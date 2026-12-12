# Incongruenze e lacune rispetto alla Nota Integrata / asset condivisi

**Data:** 12 dicembre 2026  
**Nota Integrata:** `docs/PVM_Nota_Integrata.md` (prevale)  
**V1.4:** `V1_4_FINALE.md`

---

## 1. Terminologia «Archivio personale» vs «Archivio personale interno» — RISOLTA IN DOCUMENTAZIONE

| Fonte | Lemma |
|---|---|
| Nota Integrata (glossario) | **Archivio personale** — insieme logico di contenuti personali e copie fisiche gestiti dall’utente |
| `TERMINOLOGIA_UI.md` | In UI usare **Catalogo** (non «spazio app» / «archivio personale app»); le cartelle in Acquisisci sono **Cartella / Fonte** |
| V1.4 | Aveva introdotto «Archivio personale interno» per il bootstrap Room / area locale non-sorgente |

### Decisione documentale (allineamento obbligatorio)

1. **Si adotta il lemma della Nota Integrata: «Archivio personale».**  
2. **Non** si mantiene «Archivio personale interno» come nuovo concetto funzionale.  
3. Distinzione funzionale V1.4 **resta valida** nei contenuti:  
   - l’**Archivio personale** (area gestita dall’app / bootstrap locale) **non** è una **Fonte/Sorgente** di Acquisisci scelta nel censimento;  
   - le **sorgenti** sono solo cartelle registrate esplicitamente.  
4. In UI utente, per l’elenco Acquisisci, valgono `TERMINOLOGIA_UI.md` (**Fonte** / **Cartella**).  
5. Eventuali riferimenti tecnici (`PERSONAL_LOCATION_ID`) in documenti di progetto si glossano come *Archivio personale*, mai come «sorgente».

**Stato:** incongruenza **chiusa a livello documentale**. Richiede solo conferma di Renato al freeze; **non** modifica della Nota Integrata (vietata senza autorizzazione).

---

## 2. Asset template condivisi mancanti nel repository

| Asset richiesto | Stato in repo | Impatto |
|---|---|---|
| `Albero_template3_con_template_setup_catalogo_sorgenti.pptx` (slide 12–16) | **Assente** | I wireframe/template nel documento funzionale sono ricostruiti da V1.4 + template videate esistenti + Workflow PDF; **non** sono copia fedele delle slide 12–16 |
| `Workflow_Catalogo_e_Sorgenti_v2.docx` | **Assente** | Usato in sostituzione: `docs/reference/Workflow_Catalogo_Cartella_Condivisa_d6dc.pdf` (workflow correlato, data 18/10/2026; parte del contenuto è **pre-V1.4** e può divergere) |

**Richiesta a Renato:** caricare i due file in `docs/reference/` per allineare i template grafici alle slide ufficiali e chiudere la lacuna.

---

## 3. Divergenze note Workflow PDF (storico) vs V1.4

Il Workflow PDF in reference prevede in alcuni punti:

- client SMB in-app per verifiche (escluso dalla Nota / V1.4);  
- scelta sede come S0 monotipo (V1.4: F1 istanze poi F2 sede);  
- password in Keystore app (fuori dal modello CIFS Documents Provider attuale).

**Questi punti del Workflow PDF non sono requisiti V1.4.** Restano storico. Prevale Nota + V1.4.

---

## 4. Template ancora da arricchire graficamente (dopo upload PPTX)

Dopo ricezione del PPTX, andranno sostituiti/allineati i wireframe testuali delle pagine:

- F1 multi-istanza + dialogo PC già censito;  
- exit A/B;  
- riepilogo stati;  
- NAS C2;  
- soft-close «Completa configurazione».

Finché il PPTX manca, nel documento funzionale i template sono **schemi operativi testuali**, non mock grafici delle slide 12–16.
