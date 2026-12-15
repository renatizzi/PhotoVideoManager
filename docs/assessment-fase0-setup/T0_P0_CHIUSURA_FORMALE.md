# Chiusura formale T0/P0 — Mini-LOCK G1

**Data chiusura:** 15 dicembre 2026 (Europe/Rome)  
**Atto:** Renato conferma la chiusura formale della tranche **T0/P0**  
**PDF (lettura tablet):** `docs/assessment-fase0-setup/T0_P0_CHIUSURA_FORMALE.pdf` · `/opt/cursor/artifacts/T0_P0_CHIUSURA_FORMALE.pdf`

---

## 1. Stato

| Voce | Valore |
|------|--------|
| Tranche | **T0** ≡ roadmap **P0** (sicurezza sede / G1) |
| Stato | **FORMALMENTE COMPLETATO** |
| Branch | `cursor/t0-g1-seat-remove-dbff` (**invariato** nel risultato codice) |
| Commit codice T0 | `7f7abee` — `0.16.112-preview` / versionCode **153** |
| Nota Integrata §7 | **Non modificata** |
| Roadmap ufficiale Nota | **Non sostituita** (N7 ancora aperto) |

---

## 2. Evidenze conservate

| Evidenza | Percorso |
|----------|----------|
| Mini-LOCK G1 | `MINI_LOCK_G1_SEAT_REMOVE.md` (+ PDF) |
| Esito implementazione | `T0_G1_ESITO_IMPLEMENTAZIONE.md` (+ PDF) |
| Prova grant applicativa | `T0_G1_PROVA_GRANT_SAF.md` (+ PDF) |
| Log unit T0 | `/opt/cursor/artifacts/t0_unit_tests.log` |
| Log assemble | `/opt/cursor/artifacts/t0_assemble.log` |
| XML harness grant | `/opt/cursor/artifacts/t0_grant_saf_practical_results.xml` |
| Log harness grant | `/opt/cursor/artifacts/t0_grant_saf_practical.log` |

---

## 3. Limitazione registrata (non bloccante)

Il test del **grant SAF persistente su dispositivo Android o emulatore** **non** è stato eseguito.  
La limitazione è registrata e **non impedisce** la chiusura formale di T0/P0 (conferma Renato 15/12/2026).

---

## 4. Cosa resta bloccato

| Attività | Condizione |
|----------|------------|
| **T1–T8** | Non autorizzate |
| Avvio implementazione Setup generale | Completamento **Registro messaggi** → approvazione Renato → **LOCK implementativo generale** (percorso R3) |
| Aggiornamento Nota §7 | Autorizzazione dedicata **N7** |

---

## 5. Distinzione stati (T0/P0)

| Documentato | Implementato | Testato | Formalmente completato |
|:-----------:|:------------:|:-------:|:----------------------:|
| sì | sì | sì (unit + harness applicativo; OS device no) | **sì** (Renato 15/12) |

---

*Chiusura formale registrata. Stop — attesa indicazioni Renato.*
