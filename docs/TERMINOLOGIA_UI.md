# Legenda termini UI — MediaManager / Photo&VideoManager

**Vincolante per messaggi, avvisi e etichette** (decisione Renato 10/10/2026; aggiornamento lessicale **Archivio** 13/12/2026).  
Stile comunicativo: semplice e chiaro, come in BoxManager.

## Termini da usare

| Usa sempre | Non usare (evitare) | Significato |
|---|---|---|
| **Catalogo** / **Catalogo personale** | Spazio app, spazio interno, archivio personale app, file interno | L’elenco gestito dall’app: foto/video conosciuti e organizzabili. Non è una cartella del telefono. **Catalogo personale** = Catalogo logico dell’utente (≠ **Archivio**). |
| **Archivio** | Archivio personale, Archivio personale interno, Archivio dell’app | Dominio personale di contenuti e copie (Nota Integrata v5.5, confermata in v5.6). Distinto dal Catalogo personale; **non** è una Fonte di Acquisisci. |
| **File del dispositivo** / **originali** (KPI Home) | File interno, «originali» come sinonimo di Catalogo; Cestino app contati come originali | File fisico sulle fonti. KPI: originali ≥ Catalogo; **Cestino app escluso** (≠ cartella Cestino del telefono). |
| **Cestino** | Soft-delete, trash | Elementi tolti dal Catalogo; si possono ripristinare. |
| **Dispositivo** | Device, sorgente tecnica | Telefono, tablet, PC, Drive, disco di rete… come li vede l’utente. |
| **Cartella / Fonte** | StorageLocation, albero SAF | Una cartella aggiunta in Acquisisci (non confondere con **Archivio**). |
| **Importa** | Acquisisci copia, sync | Copia nello **spazio gestito dall’app** (gli originali restano sulle fonti). L’ingresso in **Catalogo** avviene con **CONFERMA** (censimento). |
| **Elimina** (dal Catalogo) | Cancella file | Toglie dal Catalogo → Cestino; **non** cancella il file del dispositivo. |
| **Modifica** | Edit, editing | Modifica di una singola foto/video (funzione in preparazione). |
| **Ripristina** | Restore | Tornare indietro: dal Cestino e (in seguito) da Backup. |
| **Backup** | Sync, cloud obbligatorio | Copia di protezione dell’Archivio Condiviso (funzione in preparazione). |

## Messaggi di conferma (stile BoxManager)

- Titolo breve tipo: **«Conferma eliminazione?»**
- Pulsanti: **SÌ** / **NO**
- Se serve una precisazione (solo quando evita un dubbio reale), una o due frasi sotto il titolo, non un paragrafo lungo.

### Elimina dal Catalogo (testo di riferimento)

- Titolo: `Conferma eliminazione?`
- Testo: `Il file del dispositivo non viene cancellato. Potrai ripristinarlo da Utility → Ripristina → Cestino.`
- Pulsanti: `SÌ` · `NO`

### Riquadro a 3 stati (liste)

| Schermata | Default | Ciclo al tocco | Significato della X |
|---|---|---|---|
| **Acquisisci** (fonti) | ✓ selezionata | ✓ → vuoto → X → ✓ | Togli cartella dall’elenco fonti |
| **Aggiorna** (Catalogo) | vuoto (deselezionata) | vuoto → ✓ → X → vuoto | Elimina dal Catalogo → Cestino |

In Aggiorna l’elenco resta sempre visibile (i filtri Tutti/Foto/Video lavorano sull’elenco completo).  
Con X in Aggiorna non serve la voce «Elimina» nel menu ⋮.  
Menu ⋮ = **solo la riga** aperta; i ✓ multipli servono a **Pulisci** (non al menu).  
Ingresso al Cestino: solo **Utility → Ripristina** (non da Pulisci).

### Pulisci — doppia funzione (BL-12)

1. **Elementi selezionati** — ✓ portati da Aggiorna → bottone `Elimina selezionati`  
2. **Duplicati** — sottotitolo unico + bottone `Analizza duplicati`  

Conferme: `Conferma eliminazione?` + **SÌ** / **NO**.  
Recupero: Utility → Ripristina → Cestino.

## Note

- «Spazio interno app» non si mostra all’utente in Acquisisci (BL-05).
- In testi tecnici interni (Nota, codice) si può ancora parlare di copie locali; in UI no.
