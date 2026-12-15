# Registro messaggi Setup V1.5b — Fase 2 (**DA APPROVARE**)

**Stato globale:** **DA APPROVARE** — nessun ID di questo elenco è autorizzato in implementazione finché Renato non approva esplicitamente (anche per sottoinsieme).  
**Data:** 15 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/fase2-setup/REGISTRO_MESSAGGI_SETUP_V15b_DA_APPROVARE.pdf` · `/opt/cursor/artifacts/REGISTRO_MESSAGGI_SETUP_V15b_DA_APPROVARE.pdf`  
**Base:** `REGISTRO_UFFICIALE_MESSAGGI.md` (V1.4) · V1.5b · template F1–F7 · TERMINOLOGIA_UI · decisioni D1–D7 / R1–R4 / ML1–ML2  
**Prevalenza:** Nota Integrata **v5.5** > V1.4 > template F1–F7 > V1.5b > questo Registro (non inventa requisiti)  
**Codice:** non autorizzato · **Nota §7 / roadmap ufficiale:** non modificate

### Regole

1. Cursor non implementa né altera `strings.xml` / copy fuori da ID **approvati**.  
2. Testi grezzi CIFS/SAF di sistema → **MSG-EXT-01** (mai mostrare grezzo).  
3. Lemma: **Fonte** (non «Sorgente» in UI nuova Setup); **Archivio** (mai «Archivio personale»); **Catalogo** / **Catalogo personale**; **sede**; **dispositivo**.  
4. T0 già chiusa usa fallback generico (ML2-B) per remove bloccato; **MSG-SEATSRC-BLOCK-01** resta da approvare per sostituirlo in T5/UI dedicate.  
5. Riuso `MESSAGGI_UI.md` / filiera USB-B3: **senza riscrittura**; ogni modifica a quei testi richiede riga dedicata + nuova approvazione.

### Legenda

| Campo | Significato |
|-------|-------------|
| ID | Identificativo univoco |
| Punto | Schermata / componente (template P-*) |
| Condizione | Quando appare |
| Tipo | errore / avviso / conferma / info / istruzione |
| Testo | Formulazione proposta **integrale** (DA APPROVARE) |
| Formato | dialogo / inline / snackbar / banner / label |
| Azioni | Pulsanti e effetti |
| Conseguenze | Stato processo / dati dopo azione |
| Tranche | T1–T8 tipica |
| Stato | DA APPROVARE |

---

## A. Ingresso e ripresa

### MSG-IN-01
- **Punto:** P-IN  
- **Condizione:** Esiste bozza di sospensione A  
- **Tipo:** info  
- **Testo:** `Puoi riprendere la configurazione da dove l’avevi lasciata.`  
- **Formato:** inline sotto CTA  
- **Azioni:** —  
- **Conseguenze:** resta finché bozza A esiste; abilita `Completa configurazione`  
- **Tranche:** T2 / T6  
- **Stato:** DA APPROVARE

### MSG-IN-02
- **Punto:** P-IN  
- **Condizione:** Nessuna sede e nessuna bozza A (primo avvio)  
- **Tipo:** istruzione  
- **Testo:** `Per usare il Catalogo personale, configura prima dispositivi e sede.`  
- **Formato:** inline  
- **Azioni:** `Inizia` → P-F1  
- **Conseguenze:** avvia F1→F7; non crea Fonti  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

### MSG-IN-03
- **Punto:** P-IN / fac-simile orientamento (D6)  
- **Condizione:** Primo tocco Acquisisci senza Catalogo definito  
- **Tipo:** info  
- **Testo:** `Prima di acquisire foto e video, completa la configurazione del Catalogo.`  
- **Formato:** inline / banner  
- **Azioni:** `Configura Catalogo` → P-IN/F1  
- **Conseguenze:** non sostituisce F1–F4; nessun campo nome qui  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

### MSG-RESUME-01
- **Punto:** P-RESUME  
- **Condizione:** Apertura ripresa da sospensione A  
- **Tipo:** istruzione  
- **Testo:** `Continuiamo dalle risorse ancora da configurare. Quelle già completate non vanno rifatte.`  
- **Formato:** inline in cima  
- **Azioni:** —  
- **Conseguenze:** porta alla prima risorsa incomplete  
- **Tranche:** T6  
- **Stato:** DA APPROVARE

### MSG-CK-REVAL-01
- **Punto:** P-RESUME / rientro F7  
- **Condizione:** Risorsa già «done» ma grant/URI non più usabile in ripresa  
- **Tipo:** avviso  
- **Testo:** `Questa cartella non è più raggiungibile. Ripeti la scelta della cartella o verifica la connessione.`  
- **Formato:** inline  
- **Azioni:** `Riprova` · `Scegli cartella` · `Esci e riprendi successivamente`  
- **Conseguenze:** non marca done; non cancella sede/identità  
- **Tranche:** T6 / T3  
- **Stato:** DA APPROVARE

---

## B. F1 / identità PC (L0 · PC-ASK)

### MSG-F1-01
- **Punto:** P-F1  
- **Condizione:** Continua senza istanze  
- **Tipo:** errore  
- **Testo:** `Seleziona almeno un dispositivo.`  
- **Formato:** inline / snackbar  
- **Azioni:** chiusura snackbar  
- **Conseguenze:** resta su P-F1  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

### MSG-F1-02
- **Punto:** P-F1  
- **Condizione:** Due o più PC/NAS/Cloud senza etichetta  
- **Tipo:** errore  
- **Testo:** `Dai un nome a ogni dispositivo dello stesso tipo.`  
- **Formato:** inline  
- **Azioni:** —  
- **Conseguenze:** blocca Continua  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

### MSG-F1-03
- **Punto:** P-F1  
- **Condizione:** Tentativo di aggiungere un secondo «Questo dispositivo»  
- **Tipo:** errore  
- **Testo:** `Puoi avere un solo dispositivo locale in elenco.`  
- **Formato:** snackbar  
- **Azioni:** —  
- **Conseguenze:** non crea seconda istanza Locale  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

### MSG-F1-PC-ASK-01
- **Punto:** P-F1-PC-ASK  
- **Condizione:** Aggiungi PC e esiste già ≥1 PC censito  
- **Tipo:** conferma / istruzione  
- **Testo:** `Questo PC è già tra quelli censiti, oppure è un PC fisicamente distinto?`  
- **Formato:** dialogo  
- **Azioni:** `PC già censito` (scegli dalla lista) · `PC distinto` (nuovo slot L0) · `Annulla`  
- **Conseguenze:** nessun merge automatico su IP/hostname/rootKey; nuovo profilo solo se «PC distinto»  
- **Tranche:** T1–T2  
- **Stato:** DA APPROVARE

### MSG-PC-SLOT-01
- **Punto:** P-F7 PC (nuova connessione L1)  
- **Condizione:** Nuova connessione CIFS senza slot L0 associato  
- **Tipo:** errore / istruzione  
- **Testo:** `Associa questa connessione a un PC già censito, oppure indica che è un PC distinto.`  
- **Formato:** dialogo  
- **Azioni:** come MSG-F1-PC-ASK-01  
- **Conseguenze:** nessun profilo creato dal solo rootKey  
- **Tranche:** T1 / T3–T5  
- **Stato:** DA APPROVARE

---

## C. F2 / F3 / F4 / F5 / F6

### MSG-F2-01
- **Punto:** P-F2  
- **Condizione:** Continua senza sede  
- **Tipo:** errore  
- **Testo:** `Scegli su quale dispositivo tenere il Catalogo.`  
- **Formato:** inline  
- **Azioni:** —  
- **Conseguenze:** resta su P-F2; sede ≠ auto-Fonte  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

### MSG-CK1-FAIL-01
- **Punto:** F3 (checkpoint dopo F1+F2)  
- **Condizione:** Salvataggio checkpoint fallisce  
- **Tipo:** errore  
- **Testo:** `Non è stato possibile salvare. Controlla lo spazio sul dispositivo e riprova.`  
- **Formato:** dialogo  
- **Azioni:** `Riprova` · `Annulla`  
- **Conseguenze:** non avanza a F4; bozza precedente intatta se presente  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

### MSG-F4-01
- **Punto:** P-F4  
- **Condizione:** Nome Catalogo non valido (regole share PC quando applicabili)  
- **Tipo:** errore  
- **Testo:** `Nome Catalogo non valido: 3–20 caratteri, inizia con una lettera, solo lettere, numeri, _ e - (niente spazi).`  
- **Formato:** inline  
- **Azioni:** —  
- **Conseguenze:** resta su P-F4  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

### MSG-F4-LABEL-01
- **Punto:** P-F4 campo modello  
- **Condizione:** Sempre (etichetta campo)  
- **Tipo:** istruzione (label)  
- **Testo:** `Nome di questo telefono o tablet`  
- **Formato:** label  
- **Azioni:** —  
- **Conseguenze:** —  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

### MSG-F4-02
- **Punto:** P-F4  
- **Condizione:** Campo telefono/tablet vuoto quando richiesto  
- **Tipo:** errore  
- **Testo:** `Indica un nome per questo telefono o tablet.`  
- **Formato:** inline  
- **Azioni:** —  
- **Conseguenze:** blocca Continua  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

### MSG-F5-PWD-01
- **Punto:** P-F5-NAS / P-F5-PC (se UI mostra hint)  
- **Condizione:** Utente cerca dove inserire la password SMB  
- **Tipo:** info  
- **Testo:** `La password non si inserisce qui. La userai solo nell’app CIFS Documents Provider, se richiesta.`  
- **Formato:** inline  
- **Azioni:** —  
- **Conseguenze:** nessuna password in bozza Wizard (D4)  
- **Tranche:** T2 / T4  
- **Stato:** DA APPROVARE

### MSG-CK2-FAIL-01
- **Punto:** F6 (checkpoint dopo F4+F5)  
- **Condizione:** Salvataggio checkpoint fallisce  
- **Tipo:** errore  
- **Testo:** `Non è stato possibile salvare i dati. Riprova prima di attivare il Catalogo.`  
- **Formato:** dialogo  
- **Azioni:** `Riprova` · `Annulla`  
- **Conseguenze:** non entra in F7; Catalogo non attivo  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

---

## D. Exit A / B · Riepilogo

### MSG-EXIT-A-01
- **Punto:** P-EXIT-A  
- **Condizione:** Tocca «Esci e riprendi successivamente»  
- **Tipo:** conferma  
- **Testo:** `Esci e riprendi successivamente. Salviamo lo stato: potrai continuare senza rifare le parti già completate.`  
- **Formato:** dialogo  
- **Azioni:** `Esci e riprendi successivamente` · `Annulla`  
- **Conseguenze:** bozza A attiva; DeviceRegistry / sede / Fonti materializzate intatte; Home con Completa  
- **Tranche:** T6  
- **Stato:** DA APPROVARE

### MSG-EXIT-B-01
- **Punto:** P-EXIT-B  
- **Condizione:** «Chiudi definitivamente il censimento» con risorse incomplete  
- **Tipo:** conferma / avviso  
- **Testo:** `Chiudi definitivamente il censimento? Le risorse non ancora configurate non saranno disponibili in Acquisisci. Catalogo, dispositivi e cartelle già configurati restano.`  
- **Formato:** dialogo  
- **Azioni:** `Chiudi definitivamente il censimento` · `Annulla`  
- **Conseguenze:** clear solo pianificazione incompleta; identità e collegamenti persistenti restano  
- **Tranche:** T6  
- **Stato:** DA APPROVARE

### MSG-EXIT-B-02
- **Punto:** P-EXIT-B  
- **Condizione:** Chiusura B senza incomplete  
- **Tipo:** conferma  
- **Testo:** `Chiudi definitivamente il censimento? La configurazione risulta completa.`  
- **Formato:** dialogo  
- **Azioni:** `Chiudi definitivamente il censimento` · `Annulla`  
- **Conseguenze:** clear bozza sessione; persistenti intatti  
- **Tranche:** T6  
- **Stato:** DA APPROVARE

### MSG-SUM-01
- **Punto:** P-SUM  
- **Condizione:** Riepilogo con distinzione stati  
- **Tipo:** info  
- **Testo:** `Catalogo creato non significa configurazione completa. In Acquisisci compaiono solo le Fonti già usabili.`  
- **Formato:** inline  
- **Azioni:** —  
- **Conseguenze:** chiarisce i tre stati (creato / processo / Fonti usabili)  
- **Tranche:** T6  
- **Stato:** DA APPROVARE

---

## E. Locale / Archivio

### MSG-LOC-01
- **Punto:** P-F7-SEAT-LOC  
- **Condizione:** Serve permesso accesso file  
- **Tipo:** istruzione / errore  
- **Testo:** `Per creare la cartella del Catalogo su questo dispositivo serve l’accesso ai file. Tocca Consenti, attiva l’opzione, poi riprova.`  
- **Formato:** inline + CTA  
- **Azioni:** `Consenti` · `Riprova`  
- **Conseguenze:** apre impostazioni permesso; **non** registra Fonte  
- **Tranche:** T3  
- **Stato:** DA APPROVARE

### MSG-LOC-02
- **Punto:** P-SUM / P-F7-SRC-LOC  
- **Condizione:** Sede locale ok senza Fonti locali  
- **Tipo:** info  
- **Testo:** `Catalogo su questo dispositivo attivo. Nessuna cartella Fonte locale selezionata: puoi aggiungerla quando vuoi.`  
- **Formato:** inline  
- **Azioni:** —  
- **Conseguenze:** non blocca chiusura sede  
- **Tranche:** T3 / T5  
- **Stato:** DA APPROVARE

### MSG-LOC-03
- **Punto:** documentazione / label tecnica UI  
- **Condizione:** Riferimento all’Archivio (Nota v5.5)  
- **Tipo:** info (label)  
- **Testo:** `Archivio`  
- **Formato:** label (mai «sorgente»)  
- **Azioni:** —  
- **Conseguenze:** non compare come Fonte in Acquisisci  
- **Tranche:** T5 / lessicale  
- **Stato:** DA APPROVARE

### MSG-LOC-04
- **Punto:** P-F7-SEAT-LOC  
- **Condizione:** Spazio insufficiente / creazione cartella fallita  
- **Tipo:** errore  
- **Testo:** `Non c’è abbastanza spazio o non è stato possibile creare la cartella del Catalogo. Libera spazio e riprova.`  
- **Formato:** inline  
- **Azioni:** `Riprova`  
- **Conseguenze:** sede non attiva  
- **Tranche:** T3  
- **Stato:** DA APPROVARE

---

## F. Sede = Fonte / removeSource

### MSG-SEATSRC-01
- **Punto:** P-F7-SRC (path = sede)  
- **Condizione:** Utente sceglie lo stesso percorso della sede  
- **Tipo:** avviso  
- **Testo:** `Stai usando la stessa cartella del Catalogo anche come Fonte. È consentito, ma i file del Catalogo e le foto da acquisire resteranno insieme.`  
- **Formato:** dialogo  
- **Azioni:** `Continua` · `Scegli un’altra cartella`  
- **Conseguenze:** Continua → registerSafFolder con dedup (una StorageLocation)  
- **Tranche:** T5  
- **Stato:** DA APPROVARE

### MSG-SEATSRC-BLOCK-01
- **Punto:** Acquisisci / Configura Fonti · removeSource  
- **Condizione:** Tentativo di togliere Fonte il cui URI = sede Catalogo  
- **Tipo:** errore  
- **Testo:** `Questa cartella è anche la sede del Catalogo. Non puoi toglierla dalle Fonti finché non cambi o rimuovi la sede del Catalogo.`  
- **Formato:** dialogo  
- **Azioni:** `Ho capito` (chiude; nessuna rimozione)  
- **Conseguenze:** blocco funzionale (già in T0); grant sede intatto  
- **Nota T0:** fino ad approvazione, T0 mostra solo il fallback generico già in app (`Impossibile rimuovere la sorgente` — ML2-B).  
- **Tranche:** T5 (copy) · T0 (guard già chiusa)  
- **Stato:** DA APPROVARE

---

## G. PC B1 / B2 / B3

### MSG-PC-B1-01
- **Punto:** P-F7-SEAT-PC-B1  
- **Condizione:** URI presente ma availability non AVAILABLE  
- **Tipo:** errore  
- **Testo:** `Il PC non è raggiungibile in questo momento. Accendi il PC, controlla la rete Wi‑Fi, poi riprova. Non serve rifare la predisposizione Windows.`  
- **Formato:** inline  
- **Azioni:** `Riprova` · `Apri CIFS Documents Provider`  
- **Conseguenze:** non avvia B3  
- **Tranche:** T3  
- **Stato:** DA APPROVARE

### MSG-PC-B1-02
- **Punto:** P-F7-SEAT-PC-B1  
- **Condizione:** Read ok, probeWritable fallisce  
- **Tipo:** errore  
- **Testo:** `La cartella è raggiungibile ma non consente di salvare il Catalogo. Scegli una cartella con permesso di scrittura.`  
- **Formato:** inline  
- **Azioni:** `Scegli cartella`  
- **Conseguenze:** sede non done  
- **Tranche:** T3  
- **Stato:** DA APPROVARE

### MSG-PC-B2-01
- **Punto:** P-F7-SEAT-PC-B2  
- **Condizione:** Ramo share già pronta (no script)  
- **Tipo:** istruzione  
- **Testo:** `Se la condivisione sul PC è già pronta, apri CIFS Documents Provider, verifica la connessione, poi scegli la cartella del Catalogo.`  
- **Formato:** inline / guida  
- **Azioni:** `Apri CIFS Documents Provider` · `Scegli cartella`  
- **Conseguenze:** nessuno script USB; password solo in CIFS  
- **Tranche:** T4  
- **Stato:** DA APPROVARE

### MSG-PC-B2-02
- **Punto:** P-F7-SEAT-PC-B2  
- **Condizione:** Check CIFS non confermato prima di SAF  
- **Tipo:** avviso  
- **Testo:** `Nel provider CIFS la connessione deve risultare attiva (verifica riuscita) prima di scegliere la cartella. Vedere una voce nell’elenco non basta.`  
- **Formato:** inline  
- **Azioni:** `Apri CIFS Documents Provider`  
- **Conseguenze:** blocca SAF finché utente conferma / ripete  
- **Tranche:** T4  
- **Stato:** DA APPROVARE

### MSG-PC-B3-REUSE
- **Punto:** P-F7-SEAT-PC-B3  
- **Condizione:** Filiera USB Only  
- **Tipo:** —  
- **Testo:** *(nessun testo nuovo)* — **riuso** chiavi già in `docs/MESSAGGI_UI.md` / videate USB **già in produzione**, senza riscrittura in questa Fase 2.  
- **Formato:** —  
- **Azioni:** —  
- **Conseguenze:** qualsiasi modifica a quei testi → nuova riga Registro + OK Renato  
- **Tranche:** T3  
- **Stato:** DA APPROVARE (policy di riuso)

---

## H. NAS C1 / C2

### MSG-NAS-C2-01
- **Punto:** P-F7-SEAT-NAS-C2  
- **Condizione:** Utente indica NAS non predisposto  
- **Tipo:** istruzione  
- **Testo:** `Prima configura la condivisione sul NAS con l’app o il pannello del produttore (attiva SMB, crea la cartella condivisa, utente e permessi). Poi torna qui.`  
- **Formato:** pagina guida  
- **Azioni:** `Ho configurato il NAS` (→ C1) · `Esci e riprendi successivamente`  
- **Conseguenze:** stato `blocked_external`  
- **Tranche:** T4  
- **Stato:** DA APPROVARE

### MSG-NAS-CHECK-01
- **Punto:** P-F7 NAS C1  
- **Condizione:** Prima di SAF, Check CIFS non confermato  
- **Tipo:** avviso  
- **Testo:** `Nel provider CIFS la connessione deve risultare attiva (verifica riuscita) prima di scegliere la cartella in MediaManager. Vedere una voce nell’elenco non basta.`  
- **Formato:** inline  
- **Azioni:** `Apri CIFS Documents Provider`  
- **Conseguenze:** blocca SAF finché conferma  
- **Tranche:** T4  
- **Stato:** DA APPROVARE

### MSG-NAS-D1-01
- **Punto:** P-F7-SEAT-NAS-C1  
- **Condizione:** Host/share/utente incompleti in guida (non in bozza password)  
- **Tipo:** errore  
- **Testo:** `Indica indirizzo, cartella condivisa e utente. La password va solo nel provider CIFS.`  
- **Formato:** inline  
- **Azioni:** —  
- **Conseguenze:** non apre SAF  
- **Tranche:** T4  
- **Stato:** DA APPROVARE

### MSG-NAS-D1-02
- **Punto:** P-F7-SEAT-NAS-C1  
- **Condizione:** probeWritable fallisce dopo SAF  
- **Tipo:** errore  
- **Testo:** `La cartella sul NAS è raggiungibile in lettura ma non consente di salvare il Catalogo. Controlla i permessi di scrittura e riprova.`  
- **Formato:** inline  
- **Azioni:** `Scegli cartella` · `Riprova`  
- **Conseguenze:** sede non done  
- **Tranche:** T4  
- **Stato:** DA APPROVARE

---

## I. Cloud

### MSG-CLD-01
- **Punto:** P-F7-SEAT-CLD / honesty  
- **Condizione:** Cloud non disponibile o non ancora supportato nel perimetro tranche  
- **Tipo:** avviso  
- **Testo:** `La sede su Cloud non è ancora disponibile in questa versione. Scegli Questo dispositivo, PC o Disco di rete.`  
- **Formato:** inline  
- **Azioni:** `Indietro`  
- **Conseguenze:** non dichiara OK; honesty Nota  
- **Tranche:** T8  
- **Stato:** DA APPROVARE

### MSG-CLD-02
- **Punto:** P-F7-SEAT-CLD  
- **Condizione:** Account/SAF ok ma probeWritable fallisce  
- **Tipo:** errore  
- **Testo:** `La cartella Cloud non consente di salvare il Catalogo. Scegli un’altra cartella o un’altra sede.`  
- **Formato:** inline  
- **Azioni:** `Scegli cartella`  
- **Conseguenze:** sede non done  
- **Tranche:** T8  
- **Stato:** DA APPROVARE

---

## J. Fonti (F7-SRC) · Acquisisci

### MSG-SRC-01
- **Punto:** P-F7-SRC-* / Acquisisci «+»  
- **Condizione:** Registrazione Fonte riuscita (nuova)  
- **Tipo:** info  
- **Testo:** `Fonte aggiunta.`  
- **Formato:** snackbar  
- **Azioni:** —  
- **Conseguenze:** compare in elenco Fonti usabili se grant ok  
- **Tranche:** T5  
- **Stato:** DA APPROVARE

### MSG-SRC-02
- **Punto:** P-F7-SRC-* / Acquisisci «+»  
- **Condizione:** Fonte già presente (dedup URI)  
- **Tipo:** info  
- **Testo:** `Questa cartella è già tra le Fonti.`  
- **Formato:** snackbar  
- **Azioni:** —  
- **Conseguenze:** nessuna seconda StorageLocation  
- **Tranche:** T5  
- **Stato:** DA APPROVARE  
- **Nota lessicale:** sostituisce in Setup/Acquisisci nuovi flussi la dicitura legacy «Sorgente già presente in elenco» (vedi verifica vocabolario).

### MSG-SRC-03
- **Punto:** Acquisisci  
- **Condizione:** Tentativo di avviare censimento senza Fonti selezionate/usabili  
- **Tipo:** errore  
- **Testo:** `Seleziona almeno una Fonte da acquisire.`  
- **Formato:** snackbar  
- **Azioni:** —  
- **Conseguenze:** non avvia Importa/censimento  
- **Tranche:** T5  
- **Stato:** DA APPROVARE

### MSG-ACQ-FILTER-01
- **Punto:** Acquisisci (lista)  
- **Condizione:** Esistono risorse incomplete di Setup (non usabili)  
- **Tipo:** info (assenza in lista = comportamento)  
- **Testo:** *(nessun badge «incomplete» obbligatorio)* — le incomplete **non** compaiono come Fonti usabili (T15).  
- **Formato:** —  
- **Azioni:** da P-IN/Completa se sospensione A  
- **Conseguenze:** nessuna acquisizione su incomplete  
- **Tranche:** T5 / T6  
- **Stato:** DA APPROVARE (policy)

### MSG-ACQ-NOAUTO-01
- **Punto:** fine Setup / P-SUM  
- **Condizione:** Chiusura Setup (A o B o sede attiva)  
- **Tipo:** info  
- **Testo:** `Nessuna foto o video viene acquisito automaticamente. Quando vuoi, apri Acquisisci e scegli le Fonti.`  
- **Formato:** inline (opzionale in riepilogo)  
- **Azioni:** `Vai ad Acquisisci` (opz.)  
- **Conseguenze:** nessun avvio automatico Importa  
- **Tranche:** T6  
- **Stato:** DA APPROVARE

---

## K. Messaggi tecnici esterni

### MSG-EXT-01
- **Punto:** qualsiasi passo CIFS/SAF  
- **Condizione:** Errore grezzo da CIFS Documents Provider / sistema  
- **Tipo:** errore (policy)  
- **Testo:** *(non mostrare il grezzo)* — usare MSG-PC-B1-01 / MSG-NAS-CHECK-01 / MSG-CK-REVAL-01 o chiedere nuovo ID a Renato  
- **Formato:** —  
- **Azioni:** —  
- **Conseguenze:** stop se manca ID adeguato  
- **Tranche:** tutte F7  
- **Stato:** DA APPROVARE (policy)

---

## L. Indice ID (completo Fase 2)

| ID | Tipo | Punto |
|----|------|-------|
| MSG-IN-01…04 | info/istruzione | P-IN |
| MSG-RESUME-01 · CK-REVAL-01/02 | istruzione/avviso/errore | ripresa |
| MSG-F1-01…03 · PC-ASK-01 · PC-SLOT-01 | errore/conferma | F1 / F7 PC |
| MSG-F2-01 · CK1/CK2-FAIL · F4-* · F5-PWD/F5-01 | errore/info | F2–F6 |
| MSG-EXIT-* · SUM-01 | conferma/info | exit / riepilogo |
| MSG-LOC-01…04 | vari | Locale / Archivio |
| MSG-SEATSRC-01 / BLOCK-01 | avviso/errore | sede=Fonte |
| MSG-PC-B1-01…03 · B2-01…03 · B3-REUSE | vari | PC |
| MSG-NAS-C2-01 · CHECK-01 · D1-01…03 | vari | NAS |
| MSG-CLD-01/02 | avviso/errore | Cloud |
| MSG-SRC-01…03 · SRC-PERM/FAIL · ACQ-* | info/errore | Fonti / Acquisisci |
| MSG-F7-FINAL-KO-01 · MSG-EXT-01 | errore/policy | F7 / esterni |

---

## M. Criterio di chiusura Registro

Il Registro Fase 2 si considera **approvato** solo con dichiarazione esplicita di Renato (globale o per sottoinsieme di ID).  
Fino ad allora: **Stato globale = DA APPROVARE** · **nessuna implementazione copy**.

---

## N. Integrazione post-explore (gap residui)

*Aggiunti dopo conferma explore; stessi vincoli DA APPROVARE. Vedi anche `ADDENDUM_EXPLORE_FASE2.md`.*

### MSG-IN-04
- **Punto:** P-IN  
- **Condizione:** Sede già configurata; apertura Setup da Configura  
- **Tipo:** info  
- **Testo:** `Il Catalogo ha già una sede. Puoi aggiungere Fonti da Acquisisci, oppure modificare la configurazione con attenzione.`  
- **Formato:** inline  
- **Azioni:** `Aggiungi Fonte` · `Continua Setup` (se ammessi rami incompleti)  
- **Conseguenze:** non avvia F1 da zero se sede done; non cambia sede in automatico  
- **Tranche:** T2 / T5  
- **Stato:** DA APPROVARE

### MSG-CK-REVAL-02
- **Punto:** P-RESUME  
- **Condizione:** Sede già done ma probeWritable fallisce in ripresa  
- **Tipo:** errore  
- **Testo:** `La sede del Catalogo non consente più di salvare. Verifica la connessione o scegli di nuovo la cartella.`  
- **Formato:** inline  
- **Azioni:** `Riprova` · `Scegli cartella` · `Esci e riprendi successivamente`  
- **Conseguenze:** non marca done; non wipe identità  
- **Tranche:** T6 / T3  
- **Stato:** DA APPROVARE

### MSG-F5-01
- **Punto:** P-F5-*  
- **Condizione:** Campi obbligatori del tipo sede incompleti/invalidi (host/share/utente NAS, ecc.)  
- **Tipo:** errore  
- **Testo:** `Completa i campi richiesti prima di continuare.`  
- **Formato:** inline  
- **Azioni:** —  
- **Conseguenze:** blocca Continua verso F6; nessuna password richiesta qui  
- **Tranche:** T2  
- **Stato:** DA APPROVARE

### MSG-PC-B1-03
- **Punto:** P-F7-SEAT-PC-B1  
- **Condizione:** SAF/grant annullato o negato  
- **Tipo:** errore  
- **Testo:** `Non è stata scelta una cartella con accesso consentito. Riprova e concedi l’autorizzazione.`  
- **Formato:** snackbar / inline  
- **Azioni:** `Scegli cartella`  
- **Conseguenze:** sede non done  
- **Tranche:** T3  
- **Stato:** DA APPROVARE

### MSG-PC-B2-03
- **Punto:** P-F7-SEAT-PC-B2  
- **Condizione:** probeWritable fallisce dopo SAF (share già pronta)  
- **Tipo:** errore  
- **Testo:** `La cartella è raggiungibile ma non consente di salvare il Catalogo. Scegli una cartella con permesso di scrittura.`  
- **Formato:** inline  
- **Azioni:** `Scegli cartella`  
- **Conseguenze:** sede non done *(testo allineato a MSG-PC-B1-02; ID dedicato al ramo B2)*  
- **Tranche:** T4  
- **Stato:** DA APPROVARE

### MSG-NAS-D1-03
- **Punto:** P-F7-SEAT-NAS-C1  
- **Condizione:** SAF/grant annullato su NAS  
- **Tipo:** errore  
- **Testo:** `Non è stata scelta una cartella sul NAS. Riprova e concedi l’autorizzazione.`  
- **Formato:** inline  
- **Azioni:** `Scegli cartella`  
- **Conseguenze:** sede non done  
- **Tranche:** T4  
- **Stato:** DA APPROVARE

### MSG-SRC-PERM-01
- **Punto:** P-F7-SRC-* / Acquisisci  
- **Condizione:** Permesso lettura Fonte assente o revocato (T22)  
- **Tipo:** errore  
- **Testo:** `Questa Fonte non è più leggibile. Ripeti l’autorizzazione o togli la Fonte se non serve più.`  
- **Formato:** inline / snackbar  
- **Azioni:** `Riprova` · `Togli Fonte` (se ≠ sede)  
- **Conseguenze:** Fonte non usabile; sede intatta se distinta  
- **Tranche:** T5  
- **Stato:** DA APPROVARE

### MSG-SRC-FAIL-01
- **Punto:** P-F7-SRC-*  
- **Condizione:** Registrazione Fonte fallita o annullata  
- **Tipo:** errore  
- **Testo:** `Non è stato possibile aggiungere la Fonte. Riprova.`  
- **Formato:** snackbar  
- **Azioni:** `Riprova`  
- **Conseguenze:** nessuna nuova StorageLocation  
- **Tranche:** T5  
- **Stato:** DA APPROVARE

### MSG-ACQ-SETUP-01
- **Punto:** Acquisisci  
- **Condizione:** Acquisisci senza sede Catalogo  
- **Tipo:** istruzione  
- **Testo:** `Prima configura il Catalogo, poi potrai acquisire dalle Fonti.`  
- **Formato:** inline / banner  
- **Azioni:** `Configura Catalogo` → P-IN  
- **Conseguenze:** redirect Setup; nessun censimento  
- **Tranche:** T2 / T5  
- **Stato:** DA APPROVARE

### MSG-ACQ-EMPTY-01
- **Punto:** Acquisisci  
- **Condizione:** Nessuna Fonte usabile (incomplete escluse / elenco vuoto)  
- **Tipo:** info  
- **Testo:** `Non ci sono Fonti usabili. Aggiungi una cartella oppure completa la configurazione.`  
- **Formato:** empty-state  
- **Azioni:** `Aggiungi Fonte` · `Completa configurazione` (se bozza A)  
- **Conseguenze:** nessun Importa  
- **Tranche:** T5 / T6  
- **Stato:** DA APPROVARE

### MSG-F7-FINAL-KO-01
- **Punto:** P-F7-SEAT / P-F7-SRC (FINALIZZA)  
- **Condizione:** Accesso non verificabile o esito KO dopo i controlli previsti  
- **Tipo:** errore / avviso  
- **Testo:** `Non è stato possibile verificare l’accesso. Non dichiarare la configurazione completata: riprova o esci e riprendi successivamente.`  
- **Formato:** inline  
- **Azioni:** `Riprova` · `Esci e riprendi successivamente`  
- **Conseguenze:** nessun falso OK; stato non done  
- **Tranche:** T3–T5  
- **Stato:** DA APPROVARE

### Nota su MSG-EXIT-B-01
Il dialogo B può elencare le risorse incomplete come **parametro** dello stesso ID (template), senza nuovo ID. Formato elenco = dettaglio UI, testo base invariato.

---

*Fine Registro Fase 2 (con §N). Nessun codice.*
