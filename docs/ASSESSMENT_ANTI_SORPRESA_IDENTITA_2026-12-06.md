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

1. ~~Completare inventario campo-per-campo~~ → **Appendice A** (audit codice 6/12/2026).  
2. Far firmare a Renato: OK metodo §3 + priorità H1/H2 nel LOCK censimento (`#7` root, `#8` identità≠IP).  
3. Solo dopo: implementazione T1b con recovery “Ricollega” obbligatorio in acceptance.

---

## Appendice A — Inventario identità persistite (da codice)

Catena critica: **UUID connessione CIFS → treeUri SAF → `seat_uri` / `lastTreeUri` / `opaqueLocator` / `rootKey`**.  
Se l’UUID ruota senza un nuovo “Scegli cartella”, MediaManager resta con legami morti.

### A.1 Device Registry — prefs `device_registry`

| Campo | Ruolo | Invalidato da | Recovery oggi |
|---|---|---|---|
| `id` | Id profilo MM | Wipe MediaManager | No stesso id |
| `rootKey` | `authority\|uuid` CIFS (o fallback sede) | Ricrea connessione CIFS / wipe app CIFS | No match automatico → nuovo profilo |
| `lastTreeUri` | URI per EXTRA_INITIAL_URI | Revoke SAF / nuovo UUID CIFS | Parziale: ripeti pick |
| `kind` / `displayName` | PC vs NAS / etichetta | Share rename / euristiche | Parziale |

### A.2 Sede Catalogo — prefs `pvm_catalog_seat`

| Campo | Ruolo | Invalidato da | Recovery oggi |
|---|---|---|---|
| `seat_uri` | Tree sede | Revoke / nuovo UUID CIFS / wipe CIFS | Manuale: Ripeti cartella / Apri CIFS |
| `seat_windows_folder` | Path UI `C:\…` | Cambio lettera disco | No auto |
| `seat_catalog_name` | Nome share/Catalogo | Share rinominata sul PC | Parziale |
| `seat_device_profile_id` | Link al registry | rootKey/profilo nuovo | Dual-write parziale |
| `hub_device_id` | Id sync di questo telefono | Wipe MM | Nuovo id |
| Online/Offline | Solo probe su `seat_uri` | PC spento / URI morto | Non ripara il binding |

### A.3 Binding etichette PC — prefs `pvm_pc_catalog_shares`

| Campo | Ruolo | Invalidato da | Recovery oggi |
|---|---|---|---|
| `shares` | Nomi share “PC” | Rename share | Solo ri-Attiva |
| `pc_disk_connections` | `rootKey → C:\…` | Nuovo UUID / lettera disco | Parziale, no repair IP |
| `pc_seat_tree_uri` / folder | Ultima sede PC | Come `seat_uri` | No auto |

### A.4 Fonti Acquisisci — Room `pvm_catalog.db`

| Campo | Ruolo | Invalidato da | Recovery oggi |
|---|---|---|---|
| `opaqueLocator` (location/copie) | URI SAF fonte/file | Revoke / nuovo UUID CIFS | No rewrite → UNAVAILABLE; `+` di nuovo (rischio duplicati) |
| `availability` | Cache Online fonte | Wi‑Fi / PC sleep | Sì, refresh |
| Permessi persistenti Android | Grant su tree | Revoke / clear storage | Re-pick |

### A.5 Solo in bozza Setup (non dopo Attiva)

| Campo | Note |
|---|---|
| `pc_host_ip` in `pvm_wizard_draft` | IP **solo durante** il wizard; dopo Attiva **non** resta in MediaManager — resta nell’app CIFS |
| Password SMB | Mai in prefs MM; solo CIFS app / bundle di sessione |

### A.6 Cheat sheet eventi (conferma H1/H2)

| Evento | Cosa si rompe | Recovery MM oggi |
|---|---|---|
| Cambio IP | Connessione in CIFS; Offline in MM | Manuale in CIFS + Ripeti cartella; **no** update IP da MM |
| Ricrea connessione CIFS | Nuovo UUID → tutti i tree/rootKey vecchi | Nuovo pick; profilo vecchio orfano |
| Solo Wi‑Fi down | Offline temporaneo | Probe torna se URI ancora valido |
| Wipe solo MediaManager | Prefs+Room; CIFS intatto | Re-setup; ri-bind SAF |
| Wipe/reinstall CIFS | Tutti gli URI/uuid | Ricrea connessione + Ripeti cartella / `+` |
| Rename share / cambio lettera | Etichette/path UI | Manuale / re-Attiva |

**Conclusione audit:** dopo Attiva, MediaManager **non** conserva l’IP come campo proprio; conserva URI/uuid. Il problema grosso resta: **ponte CIFS (IP+uuid) fuori controllo** + **nessun riaggancio logico** quando quel ponte si spezza.

---

## Appendice B — Dipendenze esterne e hazard latenti (stessa famiglia dell’IP)

Fonte: audit dipendenze 6/12/2026. Già ammessi H1–H8 e LOCK `#8`; sotto i **fratelli ancora sottopesati**.

### B.1 Per dipendenza (sintesi)

| Dipendenza | Se fallisce | Assunzione silenziosa ancora pericolosa |
|---|---|---|
| **CIFS Documents Provider** | Tutto PC/NAS (sede, fonti, Setup noto) | UUID connessione stabile; credenziali eterne nell’helper; authority/package fissi |
| **SAF / Scegli cartella** | Ogni sede remota e ogni fonte | Permesso persistente eterno; `EXTRA_INITIAL_URI` morto ancora “utile”; OEM espongono sempre le root rete |
| **Script Windows Setup** | Prima sede PC / disco nuovo (via B) | Share = root disco (ma c’è **fallback silenzioso** alla sola cartella Catalogo); ACL AccessBased = “vedo le foto”; password script = password ancora in CIFS; IP della NIC di default = Host giusto |
| **LAN announce** | Recupero bundle in rete | Stessa subnet/broadcast; annuncio abbastanza lungo; IP annunciato = Host duraturo |
| **Bluetooth / MTP** | Percorso classico script/DATI | Cartella ricezione nota; nomi file unici; bundle fresco (non DATI vecchio con IP/password obsoleti) |
| **Google Drive SAF** | Caso 4 / fonti Drive | Stesso account/docId per sempre; scrittura hub sempre ok |
| **Registry vs SafPathLabels** | Etichette / “noto” sbagliato | Registry = owner (oggi **falso**); un solo “PC noto” (`primary` per data) anche con più dischi/PC |

### B.2 Classifica residuale (oltre H1/H2 già in §4)

| Rank | Hazard | Sintomo tipico | Perché ancora latente |
|---:|---|---|---|
| 1 | Identità tecnica ≠ dispositivo logico (IP+UUID+tree morto) | Offline / non riconosciuto / USB di nuovo | Ammesso; **manca Ricollega** di prodotto |
| 2 | Doppie verità etichette (Registry ≠ SafPathLabels ≠ sede ≠ Room) | PC etichettato NAS (o viceversa); dialog “noto” assente | F0–F3 senza owner unico |
| 3 | Fallback share → sola cartella Catalogo + ACL parziali | In CIFS si vede poco / manca TEST **senza** Offline | Catch silenzioso nello script; timeout icacls |
| 4 | Grant SAF / INITIAL_URI zombie | Fonte UNAVAILABLE; picker vuoto su “device noto” | Recovery solo manuale, poco insegnata |
| 5 | Più dischi/PC collassati in un solo “noto” | D: o secondo PC non offerti | LOCK censimento lo punta; codice ancora `primary()` |
| 6 | Password / hostname / profilo rete dopo Setup “ok” | Offline giorni dopo | Re-run script ruota password; Private/firewall non eterni |
| 7 | Ciclo di vita app CIFS (clear data / update) | Prefs MM “configurato”, rete morta | Fuori controllo MM |
| 8 | Online = solo probe fascicolo | Utente crede Catalogo cancellato | Documentato, UX ancora ambigua |
| 9–14 | BT/MTP, LAN topology, Drive account, wipe asimmetrico, rename share, OEM SAF | Setup/fonti “perse” a file intatti | Stessa famiglia chiavi fragili |

### B.3 Chiavi che muoiono mentre i file restano (checklist anti-sorpresa)

1. UUID CIFS (ricrea / clear-data)  
2. Permesso SAF revocato  
3. Password script vs segreto ancora in CIFS  
4. Path share ristretto (root → solo Catalogo)  
5. Visibilità ACL ≠ connessione  
6. Chiavi sintetiche registry (`catalogSeatUri:hash`, `configured-seat:…`) che non matchano un ricollegamento  
7. Account/docId Drive  
8. Hostname in `PC\utente`  
9. “Primary known device” con più di un PC/disco  
10. `DATI_CIFS` vecchio (IP/password) accettato come verità attuale  

**Gate invariato (§5):** finché i rank 1–3 non hanno recovery progettato (o fuori scope firmato), altre feature UI su tip/etichette rischiano di riscoprire lo stesso stallo.