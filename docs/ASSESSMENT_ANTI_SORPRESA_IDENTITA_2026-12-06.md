# Assessment anti-sorpresa — perché due mesi di stallo e come non farsi cogliere ancora

**Data:** 6/12/2026 (Europe/Rome)  
**Motivo:** dopo che l’instabilità IP↔CIFS è emersa solo in dialogo con Renato, è legittimo dubitare che altre assunzioni silenziose siano ancora nascoste.  
**Scopo:** (1) metodo per **fugare il dubbio** quanto possibile; (2) primo **registro hazard** (classe “identità che muore mentre i file restano”).

---

## 1. Risposta diretta a Renato

**Non esiste certezza assoluta** su un’app che dipende da rete, CIFS di terzi e permessi Android.  
**Si può** ridurre drasticamente le sorprese *di questa classe* con un protocollo fisso, obbligatorio **prima** di ogni nuova tranche di codice:

1. **Registro delle assunzioni** (cosa diamo per stabile).  
2. **Matrice evento × identità persistita** (cosa si rompe).  
3. **Owner di recupero** (c’è un flusso utente “riaggancia” o no?).  
4. **Gate:** niente APK di feature se un hazard ALTO non ha recovery o non è esplicitamente fuori scope firmato.

L’IP/CIFS è il prototipo dell’hazard che le analisi UI/LOCK **non** avevano messo in cima: non era “sconosciuto nel codice”, era **sottopesato come rischio di prodotto**.

---

## 2. Perché le analisi precedenti non l’hanno messo al centro

| Bias | Effetto |
|---|---|
| Focus sui **sintomi UI** (etichetta, wizard, tip, sede vs fonte) | Si patchava la maschera, non il ponte rete |
| IP trattato come **dettaglio Setup** (Host nello script) | Non come identità quotidiana di riconoscimento |
| Assunzione implicita: *treeUri / connessione CIFS restano valide* | Falsa appena cambia IP o si ricrea CIFS |
| LOCK stretti a 3 punti | Fuori tabella = non analizzato a fondo |
| “CIFS è fragile” detto in astratto | Senza legarlo alla **frequenza** degli eventi DHCP/Wi‑Fi |

Questo assessment **non** sostituisce il lavoro sul censimento a monte: lo **precede** come condizione per non ripetere lo stesso errore di metodo.

---

## 3. Metodo obbligatorio da ora (protocollo anti-sorpresa)

### Passo A — Inventario identità persistite
Elenco di tutto ciò che MediaManager **ricorda** su dispositivi/sede/fonti (prefs, Room, registry, binding).

### Passo B — Inventario eventi esterni frequenti
Almeno: cambio IP/DHCP, cambio Wi‑Fi/hotspot, ricrea connessione CIFS, revoke permesso SAF, wipe solo MediaManager, wipe/reinstall CIFS app, PC spento, share rinominata, lettera disco diversa, aggiornamento APK, secondo disco sullo stesso PC.

### Passo C — Matrice
Per ogni cella: **rompe?** / **sintomo utente** / **recovery in app?** / **severity**.

### Passo D — Hazard register
Solo hazard con: descrizione in italiano semplice, trigger, sintomo, mitigazione o “accettato con recovery”.

### Passo E — Review avversaria
Prima di OK su un LOCK di feature: una passata *solo* su “cosa invalida le chiavi salvate”, indipendente dal flusso UI della feature.

### Passo F — Prova telefono mirata hazard (quando c’è APK)
Non solo “felice path”: almeno **un** evento della matrice (es. cambio rete / ricollega CIFS) nella sessione di accettazione.

---

## 4. Primo registro hazard (bozza da codice — da arricchire)

Legenda priorità: **P0** = spiega stallo attuale / può sembrare “Catalogo perso”; **P1** = grave ma più raro; **P2** = fastidio.

| ID | Hazard (semplice) | Cosa salviamo oggi | Evento tipico | Sintomo | Recovery oggi |
|---|---|---|---|---|---|
| H1 | **Civico rete ≠ disco** | Host IP in CIFS (app terza) + treeUri in MediaManager | DHCP, altro Wi‑Fi, hotspot, altra scheda di rete | Offline / non riconosciuto anche se `C:\TEST` c’è | Quasi assente: utente ricrea CIFS; app non “riaggancia” sul profilo logico |
| H2 | **UUID CIFS = identità** | `rootKey` = authority\|uuid Documents Provider | Ricreare la connessione in CIFS | Vecchio profilo non matcha; sembra un altro disco | Debole (nuovo upsert, vecchio orfano) |
| H3 | **Permesso cartella Android** | treeUri con permesso persistente | Revoke, clear storage app, a volte update provider | Fonte/sede irraggiungibile | Ripeti Scegli cartella (se l’utente sa) |
| H4 | **Doppie verità** | CatalogSeat + DeviceRegistry + SafPathLabels + Room locations | Aggiornamento parziale / wipe / classificazione sbagliata | Etichetta PC vs NAS, “non riconosciuto” | Parziale (F0–F3); ancora euristiche |
| H5 | **Sede hub vs tree** | Hub locale privato vs `catalog_hub.json` su SAF | Sede remota Offline | Aggiorna H1 KO; confusione Online | Diverso per tipo sede |
| H6 | **Share / nome Catalogo** | Nome share memorizzato | Share rinominata sul PC o script diverso | CIFS non apre la share nota | Manuale |
| H7 | **Draft wizard** | WizardDraftStore | App kill a metà / AGGIORNA | Riparte USB o bozza inconsistente | Clear draft in alcuni rami |
| H8 | **Dipendenza app terza CIFS** | Tutta la rete PC/NAS | Update/crash/uninstall CIFS Documents Provider | Tutto PC/NAS morto | Fuori controllo MediaManager |

**Analogo a IP già visibile in codice ma sottopesato:** H2 (UUID), H3 (SAF), H4 (multi-store). Sono della **stessa famiglia**: *ricordo tecnico fragile trattato come identità stabile*.

---

## 5. Come “essere certi” quanto basta (criterio pratico)

Siamo **pronti a riprendere feature** solo se:

1. Il registro hazard P0 ha ciascuno: **mitigazione progettata** nel LOCK (es. identità logica + Ricollega) **oppure** esclusione esplicita firmata da Renato.  
2. Ogni nuova tranche dichiara quali hazard tocca e come li prova.  
3. Una sessione telefono di accettazione include **almeno un** stress “rete/CIFS” se la tranche tocca PC/NAS.  
4. Niente chiusura “OK” su solo percorso felice wipe senza evento H1/H2.

Finché H1/H2 non hanno recovery di prodotto, **è corretto non spingere** altri casi sede: le sorprese continueranno.

---

## 6. Collegamento al lavoro già aperto

- Censimento a monte + fasi 1–4: `docs/LOCK_CENSIMENTO_A_MONTE_DOPO_113.md`  
- IP/TEST spiegato in: `docs/PROPOSTA_CENSIMENTO_A_MONTE_DOPO_113.md` §5  
- Questo documento = **metodo e hazard register**; va aggiornato quando emergono nuovi hazard (non sostituito da un altro LOCK UI).

---

## 7. Prossimi passi agente (senza APK)

1. Completare inventario campo-per-campo (prefs/Room) nella matrice allegata (appendice sotto).  
2. Far firmare a Renato: OK metodo §3 + priorità H1/H2 nel LOCK censimento (`#7` root, `#8` identità≠IP).  
3. Solo dopo: implementazione T1b con recovery “Ricollega” obbligatorio in acceptance.
