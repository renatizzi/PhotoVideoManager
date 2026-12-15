# Addendum explore Fase 2 — conferma e gap residui

**Data:** 15 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/fase2-setup/ADDENDUM_EXPLORE_FASE2.pdf` · `/opt/cursor/artifacts/ADDENDUM_EXPLORE_FASE2.pdf`  
**Fonti explore:** [Inventario messaggi V1.5b](bc-3f89db39-4ca6-560b-b0e4-88a8013bc3a4) · [Input LOCK T1-T8](bc-cc493d44-b84f-571a-9fa7-4845b8dd13a1)  
**Sintesi centrale:** questo addendum + aggiornamento Registro §N (nessun codice)

---

## 1. Conferma rispetto al pacchetto già consegnato

| Tema explore | Esito vs `REGISTRO` / `LOCK` Fase 2 |
|--------------|-------------------------------------|
| 23+ ID V1.4 base + policy EXT | **Già inclusi** e ampliati |
| Alias `MSG-SEAT-REMOVE-01` → `MSG-SEATSRC-BLOCK-01` | **Confermato** — canonico BLOCK-01 |
| Alias `MSG-NAS-C2-BLOCKED` → `MSG-NAS-C2-01` | **Confermato** |
| Alias `MSG-EXIT-B-CONFIRM` → `MSG-EXIT-B-01/02` | **Confermato** |
| Gap B2 / CK fail / LOC spazio / CLD / CK-REVAL | **Già coperti** in gran parte (B2-01/02, CK*-FAIL, LOC-04, CLD-01/02, CK-REVAL-01) |
| LOCK T1→T8, esclusioni, gate Registro | **Allineato** a `LOCK_IMPLEMENTATIVO_SETUP_V15b.md` |
| File impatto DeviceRegistry / Wizard / SourceRegistry | **Confermato** (nessuna modifica path) |

---

## 2. Riconciliazione ID (non rinumerare SRC-01/02)

L’explore proponeva `MSG-SRC-01` = permesso revocato (T22). Nel Registro Fase 2:

| ID Fase 2 | Uso |
|-----------|-----|
| **MSG-SRC-01** | Fonte aggiunta (ok) |
| **MSG-SRC-02** | Fonte già presente |
| **MSG-SRC-03** | Nessuna Fonte selezionata |
| **MSG-SRC-PERM-01** *(nuovo §N)* | Permesso lettura assente/revocato (T22) |
| **MSG-SRC-FAIL-01** *(nuovo §N)* | Registrazione Fonte fallita/annullata |

---

## 3. Vocabolario (explore)

Confermato: in UI Setup nuova usare **Fonte**; «sorgente» solo riuso legacy `MESSAGGI_UI` (F2-S). «Istanza» = doc interno; UI = **dispositivo**.

---

## 4. LOCK — dettaglio opzionale

Le righe granulari T1-1…T8-1 dell’explore sono **equivalenti** alla tabella L1–L10 del LOCK consegnato; non cambiano requisiti. In implementazione si possono usare come checklist interna sotto L1–L8.

---

## 5. Decisioni indispensabili

Invariate: **F2-R**, **F2-L**, **F2-B**, **F2-S**, **N7** (`DECISIONI_INDISPENSABILI_FASE2.md`).

---

*Nessun codice. Nessuna riapertura requisiti.*
