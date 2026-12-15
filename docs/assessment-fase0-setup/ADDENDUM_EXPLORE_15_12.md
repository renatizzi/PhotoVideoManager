# Addendum — precisazioni da ricognizione parallela (15/12/2026)

**Ruolo:** integrazioni **non contraddittorie** rispetto a `ASSESSMENT_FASE0_COMPLETO.md`, emerse dagli explore paralleli (dominio, UI, SAF/CIFS, test/roadmap).  
**PDF tablet:** `/opt/cursor/artifacts/ADDENDUM_EXPLORE_15_12.pdf`  
**Nessuna modifica ai requisiti; nessun codice.**

---

## Conferme (già nel assessment)

| Tema | Conferma |
|------|----------|
| G1 | `removeSource` senza blocco sede=URI |
| G2/G3 | Nessun `CensusSlot`; identità = `upsertByRootKey` |
| Wizard | W1–W4 / USB-Only ≈ B3; non F1–F7 |
| Test V1.4 T* | Solo in docs; non in `app/src/test` |
| Draft | Nessuna password in `WizardDraftStore` |
| CIFS | Solo provider esterno + SAF |

---

## Precisazioni aggiuntive

1. **RAPIDA / `PC_SHARE_READY`:** UI e VM ancora presenti, ma **non** entrano dal Continua di Avvio attuale → coerente con D5 (non congelare RAPIDA/GUIDATA); non basare B2 su quel path senza ripristino esplicito.  
2. **Password a runtime:** bozza pulita (D4 OK); la password può restare in **stato UI** (`temporaryPassword`) e nel bundle USB `DATI_CIFS.json` durante B3 — da trattare in LOCK come canale di sessione, non come Keystore.  
3. **Lab `.settings`:** su questo branch `tools/cifs-settings-lab` risulta **untracked / residuo build**; sorgenti complete su `cursor/cifs-settings-lab-dbff` (D7 invariato).  
4. **Entry wizard:** Configura, Home (se Catalogo non pronto), Acquisisci, Aggiorna possono aprire lo stesso seat wizard — in F1–F7 andrà **gated** il first-run (solo F1–F7) vs `+` Fonti post-sede.  
5. **Baseline test:** ~57 unit test JVM; nessun `androidTest` Compose per wizard/Acquisisci.

---

## Impatto sul piano

Nessun cambio a T0–T8. In T1/T2 tenere presenti: gate entry first-run; non riusare `PC_SHARE_READY` come B2 senza analisi; scrub sessione password a fine B3.

*Fine addendum.*
