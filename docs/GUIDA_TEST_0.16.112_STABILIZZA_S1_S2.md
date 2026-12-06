# Guida telefono — 0.16.112-preview (S1+S2, una sessione)

**Europe/Rome · 6/12/2026**  
**Obiettivo:** una sola prova telefono per chiudere Setup «sede già attiva» + Acquisisci casi 1–2.  
**Regola:** AGGIORNA APK (non disinstalla). Se un punto KO → stop, niente micro-ciclo.

Riferimenti: `docs/CONTRATTO_SEDE_CATALOGO_S0.md` · PDF casistica tablet · assessment stallo.

---

## Prima (agente, già fatto)

- [x] Unit: `SetupSeatStatusSteps` · `WizardStepChrome` SEAT_STATUS  
- [x] `assembleDebug` → APK `0.16.112-preview`  
- [x] PDF tablet-ready in `docs/reference/`

---

## Sessione telefono (max 5 tocchi utili)

### A — S1 Setup sede già attiva (PC Online)

1. AGGIORNA a `0.16.112-preview`.  
2. Acquisisci → tap riga Catalogo (sede PC già TEST/Online).  
3. **OK se** prima schermata = **Stato della sede** (Online), **non** Avvio USB.  
4. Esc → torna. Opzionale: «Ripeti scelta cartella» → ramo corto / Scegli cartella, **non** checklist USB.

### B — S2 Caso 2 (telefono come fonte)

5. Acquisisci → `+` → testo «Catalogo resta sul PC…» e voce **Su questo telefono (sorgente)**.  
6. Scegli cartella foto locale → CONFERMA (se hai tempo: Importa). **OK se** fonte compare e non chiede Setup.

### C — (solo se sede locale disponibile) Caso 1

7. Con sede locale Online: `+` mostra testo standard + PC/NAS/Drive; Importa da fonte remota già collegata.

---

## Esito

| # | Esito | Nota |
|---|---|---|
| A | OK / KO | |
| B | OK / KO | |
| C | OK / KO / N/D | |

KO → una diagnosi agente + **una** build correttiva. Vietato 0.16.113 “speranza”.
