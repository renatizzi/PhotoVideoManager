# Punto 3 — Verifica CIFS prima di SAF (proposta definitiva, post-circolarità)

**Stato:** in attesa di OK — **nessun codice applicato**  
**Versione contesto:** 0.16.117-preview / 158  
**Data:** 16 dicembre 2026 (Europe/Rome)

---

## Problema della circolarità (risolto in progetto)

La proposta precedente bloccava SAF finché non esisteva un URI verificabile.  
Al **primo** collegamento l’URI non esiste ancora → blocco circolare.

La soluzione distingue tre stati e consente il primo SAF come atto di primo collegamento, non come aggiramento.

---

## Tre stati

| Stato | Condizione | Comportamento |
|-------|------------|---------------|
| **A — Prima connessione** | Nessun `treeUri` / L2 persistito per lo slot o `rootKey` in gioco | SAF **consentito** (è il primo collegamento). Nessuna verifica tecnica possibile prima del grant. |
| **B — Già configurata** | Esiste `lastTreeUri` (o tree URI di sede/profilo) per quella connessione | Prima di (ri)aprire SAF o riusare la connessione: probe `availability()`. Se ≠ AVAILABLE → SAF **bloccato**, messaggio Registro, CTA CIFS Documents Provider. |
| **C — Non raggiungibile / grant revocato** | URI presente ma `availability()` ≠ AVAILABLE (o probe fallisce) | Come B: blocco SAF + MSG (es. MSG-PC-B1-01 / MSG-NAS-CHECK-01 / MSG-PC-B2-02) + CTA provider. Nessuna conferma utente come “verifica”. |

---

## Cosa si può verificare (e cosa no)

### Prima connessione (stato A)
- **Verifica automatica della connessione CIFS del provider: impossibile.**  
  MediaManager non ha client SMB; CIFS Documents Provider non espone API pubblica di “connessione verificata” sulla sua lista.
- **Controllo reale dopo il primo grant:** appena SAF restituisce il `treeUri`, eseguire `DocumentFile.fromTreeUri` / `SafTreeStorageAdapter.availability()` (+ opz. probeWritable).  
  - AVAILABLE → materializzare L2 / proseguire.  
  - altrimenti → non trattare la connessione come verificata; messaggio Registro; non aprire ulteriori picker finché non torna AVAILABLE (stato C).

### Connessione già configurata (stati B/C)
- **Controllo:** `SafTreeStorageAdapter.availability()` sul URI persistito.  
- **Componente:** ViewModel F7 B2/C1 (`CatalogSeatWizardViewModel`) prima di lanciare `OpenDocumentTree`.  
- **Blocco:** se esito negativo o non verificabile → non lanciare il picker.

### Non proposto
- Checkbox / «confermo di aver verificato» come garanzia tecnica.  
- Fidarsi della sola presenza della voce nell’elenco del provider esterno.

---

## Flusso minimo (dopo OK)

1. B2/C1: se **nessun** URI per lo slot → consentire SAF (stato A); helper CIFS resta passo di preparazione UX già previsto, **non** esito verificabile.  
2. Dopo grant → probe immediato → salva L2 solo se AVAILABLE.  
3. Se URI già presente → probe prima di ogni nuovo SAF; fallimento → blocco (B/C).

**File previsti (solo dopo OK):** `CatalogSeatWizardViewModel` (gate), riuso `SafTreeStorageAdapter.availability`, messaggi già in catalogo.

**Test accettazione (dopo OK):**  
- senza URI → SAF si apre (primo collegamento);  
- post-grant AVAILABLE → L2 salvato;  
- URI revocato → SAF bloccato + MSG;  
- URI leggibile → SAF consentito.

---

## Limiti del provider esterno

Nessuna lettura dello stato interno «connected» della lista CIFS Documents Provider.  
L’unico segnale tecnico disponibile lato app è l’accessibilità del tree URI già concesso (DocumentFile / availability).
