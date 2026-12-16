# Punto 3 — Verifica CIFS prima di SAF (proposta definitiva + recupero grant)

**Stato:** APPROVATA (con percorso recupero) — implementazione in corso  
**Versione contesto:** 0.16.118-preview / 159  
**Data:** 16 dicembre 2026 (Europe/Rome)

---

## Problema della circolarità (risolto in progetto)

La proposta precedente bloccava SAF finché non esisteva un URI verificabile.  
Al **primo** collegamento l’URI non esiste ancora → blocco circolare.

La soluzione distingue gli stati e consente il primo SAF come atto di primo collegamento.  
Il caso «grant revocato» **non** blocca SAF: altrimenti non potremmo mai riottenere AVAILABLE.

---

## Stati e comportamento

| Stato | Condizione tecnica | SAF | Azione |
|-------|--------------------|-----|--------|
| **A — Prima connessione** | Nessun `treeUri` L2 | Consentito | Primo grant |
| **B — Già configurata OK** | URI + permesso persistente + `availability()==AVAILABLE` | Consentito | Riuso / (ri)scelta |
| **C1 — CIFS non raggiungibile** | URI + permesso **ancora presente** + availability ≠ AVAILABLE | **Bloccato** | MSG + CTA CIFS provider; riprobe stesso URI |
| **C2 — Grant SAF revocato** | URI memorizzato ma **assente** da `persistedUriPermissions` | **Consentito** (ri-autorizzazione) | MSG + apri SAF; poi takePersistable + probe |

### Percorso minimo di recupero (caso C)

1. **CIFS non raggiungibile (C1)**  
   Discriminante: `hasPersistableAccess(uri)==true` e `availability()!=AVAILABLE`.  
   Non serve un nuovo grant: il permesso Android c’è ancora.  
   Percorso: messaggio (MSG-PC-B1-01 / MSG-NAS-CHECK-01) → apri CIFS Documents Provider → ripristina share/rete → riprobe sullo **stesso** URI → AVAILABLE senza nuovo SAF.

2. **Grant SAF revocato (C2)**  
   Discriminante: URI in registry/sede ma `hasPersistableAccess(uri)==false`.  
   Aprire solo il provider CIFS **non** ripristina il permesso Android.  
   Percorso: messaggio (MSG-PC-B1-03 / MSG-NAS-D1-03) → **consentire** `OpenDocumentTree` → utente riseleziona cartella → `takePersistableUriPermission` → probe `availability()`.

3. **Nuova autorizzazione riuscita**  
   Dopo SAF: grant persistito + `availability()==AVAILABLE` → aggiorna L2 (`lastTreeUri`) e prosegui.  
   Se post-grant availability fallisce → tratta come C1 (rete/share), non come nuovo blocco circolare.

---

## Cosa si può verificare (e cosa no)

### Prima connessione (stato A)
- Verifica automatica pre-SAF del provider: **impossibile**.  
- Dopo il grant: `SafTreeStorageAdapter.availability()`; L2 solo se AVAILABLE.

### Discriminante C1 vs C2
- `ContentResolver.persistedUriPermissions` (stesso criterio di `SourceRegistry.hasPersistableAccess`) + `availability()` sul tree.

### Non proposto
- Checkbox / conferma utente come verifica tecnica.  
- Fidarsi della sola voce nell’elenco del provider esterno.

---

## File / test

- `SafCifsConnectionGate` (decisioni pure)  
- `CatalogSeatWizardViewModel.requestOpenSaf` (gate prima del picker)  
- Messaggi Registro già in catalogo  

**Test:** primo URI assente → allow; AVAILABLE → allow; grant+UNAVAILABLE → block; grant assente → allow reauth.
