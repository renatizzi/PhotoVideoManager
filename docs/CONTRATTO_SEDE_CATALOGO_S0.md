# Contratto sede Catalogo — S0 (congelato)

**Data:** 2026-12-06  
**Stato:** approvato a procedere (Renato: requisiti funzionali originali + piano assessment; PDF da leggere su tablet)  
**Versione target implementazione:** `0.16.112-preview` (tranche unica S1+S2)  
**Riferimenti:** `docs/ASSESSMENT_STALLO_CATALOGO_2026-12-06.md` · `docs/reference/PVM_Template_Setup_Catalogo_Casistica_v1.pdf`

---

## 1. Definizioni (immutabili in questa tranche)

| Termine | Significato |
|---|---|
| **Sede** | Dove vive il fascicolo di riferimento (`catalog_hub.json` in tree SAF per PC/NAS/Cloud; hub app-private per locale) + prefs `CatalogSeat` |
| **Sorgente** | Cartella aggiunta in Acquisisci con `+` (SAF/CIFS/Drive/locale) |
| **Online** | Probe lettura/scrittura fascicolo OK |
| **Riconosciuto** | Sede configurata; in Setup non si riparte da USB se PC/NAS già attivi |

Path display sede PC: `L:\NomeCatalogo` **senza** `\MediaManager`. Hub nuovo in **radice** sede; lettura legacy da `MediaManager/` ammessa.

---

## 2. Setup — comportamento obbligatorio

| Situazione | Ingresso Setup | Vietato |
|---|---|---|
| Nessuna sede | Avvio (nome + dove) | — |
| Sede già configurata | Pagina **Stato sede** (Online/Offline) | Avvio USB come prima schermata |
| PC/NAS Online | Da Stato: Esc · Ripeti scelta cartella · Cambia sede | Script USB obbligatorio |
| PC/NAS Offline | Ripristina: Scegli cartella / Apri CIFS | Nuovo script come unico percorso |
| Nuovo PC esplicito | Solo da «Nuovo PC / procedura» | — |

---

## 3. Acquisisci — casi 1 e 2

| Caso | Sede | Sorgenti attese |
|---|---|---|
| 1 | Telefono | `+` PC/NAS/Drive/questo dispositivo (già autorizzati) |
| 2 | PC/NAS | `+` **questo telefono** in evidenza + PC/NAS/Drive |

CONFERMA/Importa: dipendono dalle fonti AVAILABLE, non dal probe sede.  
Aggiorna H1: fuori tranche (S3).

---

## 4. Consegna e prove

- **Una** APK `0.16.112-preview` per S1+S2.  
- **Una** sessione telefono (guida unica).  
- Gate agente: unit mirati + `assembleDebug` + APK in artifact **prima** della prova.
