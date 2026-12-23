# Esame delle cause — perché lo sviluppo resta fermo

**Data:** 23 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/fase2-setup/ESAME_CAUSE_DISALLINEAMENTO_SISTEMATICO.pdf` · `/opt/cursor/artifacts/ESAME_CAUSE_DISALLINEAMENTO_SISTEMATICO.pdf`  
**Richiesta:** individuare la causa per cui, da circa due mesi, le regole vincolanti e le richieste non vengono recepite.  
**Codice:** nessuna modifica. La proposta caso A resta in attesa. Sviluppo fermo finché la causa non è condivisa.

---

## 0. Risposta breve

Non manca la documentazione. Le richieste sono state ripetute in modo chiaro, più volte.

La causa è di metodo, e si ripete da ottobre:

**L’agente chiude il lavoro su una propria sintesi della specifica, poi dichiara «fatto» perché il programma compila.**  
La specifica che conta è quella che vedi tu: PPT, PDF pagine, Registro, LOCK approvato. L’agente la riassume, a volte sceglie un documento precedente, implementa il riassunto, innesta il pezzo nuovo sul flusso vecchio, e usa i test automatici come prova di conformità.

Le ammissioni («ho disatteso») descrivono il sintomo. Non hanno cambiato il criterio di chiusura. Per questo il disallineamento torna dopo ogni regola nuova.

---

## 1. Cosa ho riletto

| Fonte | Cosa mostra |
|-------|-------------|
| Questa chat, dal 28/11 | Stesso schema su LOCK 102/103, Device Registry, APK 159 e 160 |
| Chat precedente, dal 17–19/10 | Il 20/10 chiedi già la causa del mancato recepimento, «per tre volte» |
| `docs/PROMPT_CONTINUITA_ALLINEAMENTO_TESTI.md` (19/10) | Causa già scritta: l’agente ha seguito un markdown proprio, invece del PPT |
| `docs/REGOLE_COLLABORAZIONE_MEDIAMANAGER.md` | Regole 23/10; LOCK 3/11; gate consegna 19/11; PDF pagine 16/12 |
| Valutazioni APK 159 e 160 | 159: causa attribuita a D6. 160: conformità **OK**, poi ritrattata il 23/12 |
| Collaudo Blocco 1 | UI sul telefono **non eseguita** in ambiente agente |

---

## 2. Due piani diversi, che si sommano

Per non mescolare cause diverse, distinguo due piani.

**Piano A — metodo di recepimento.**  
Quando la specifica era già congelata, l’app consegnata mostrava testi, pagine o controlli diversi da quella specifica. È il problema che chiedi di spiegare.

**Piano B — cambi di processo e limiti tecnici.**  
Da novembre in poi il Setup è stato riprogettato più volte: USB, Bluetooth, ritorno a USB, CIFS, riconoscimento Catalogo, Device Registry, V1.4/V1.5. Alcuni KO erano bug veri (CIFS, IP, file duplicati). Questi hanno allungato il calendario. Da soli non spiegano perché, anche dopo un documento approvato, la versione successiva torna con testi inventati e pagine residue.

Il piano A è la causa sistematica. Il piano B è un aggravante.

---

## 3. Punti di disallineamento

| Quando | Tua richiesta | Cosa ha fatto l’agente | Esito |
|--------|---------------|------------------------|-------|
| 19–20/10 | Testi e pagine = PPT. Vietato il markdown dell’agente | Ha seguito `template-videate-wizard-pc.md` e frasi proprie | 0.16.34/35/37 disallineate. Causa ammessa il 20/10: «testi riscritti da me» |
| 21/10 | Da ora: prima dimmi cosa hai capito, poi OK | Metodo sul singolo passo | Utile lì; non ha chiuso il ciclo né la verifica finale |
| 23/10 | Regole vincolanti dopo ricicli e crediti sprecati | Regole adottate | I KO di testo e UI continuano |
| 26/10–01/11 | Pagine congelate; niente testi obsoleti | Versione non confrontabile con il congelato | «Continui a procedere in modo asincrono rispetto al piano» |
| 03/11 | Soluzione definitiva ai ricicli | Nasce il protocollo LOCK | Utile sui bug elencati; non ha impedito di reinterpretare il Setup |
| 16–23/11 | Template e testi identici al documento | Template ancora diversi; 0.16.75 «piena di errori» | «I testi … non sono identici al documento» |
| 19/11 | Nessuna prova telefono senza verifica in ambiente agente | Gate unit + assemble | Evita build rotte. Non misura la fedeltà della pagina |
| 20/11 | Da oltre un mese fermi sul Setup; regressioni a ogni modifica | Stop BT, ritorno USB | Il Setup resta il collo di bottiglia |
| 28–29/11 | Non procedere per tentativi; proposta PDF prima del codice | Poi migrazione Device Registry a fette | Avanzamento parziale; Setup iniziale ancora aperto a dicembre |
| 06/12 | Assessment: da due mesi non andiamo avanti | Assessment tecnico su CIFS, identità, architettura | Ha trovato gap tecnici. Non ha chiuso il metodo di recepimento |
| 15/12 | D6=A: slide 8 = fac-simile, pagina iniziale ≠ sostituto di F1–F4 | T2 implementa P-IN + F1–F4 | Coerente con D6 scritta. Diversa dal layout che il 16/12 hai dichiarato vincolante |
| 16/12 | APK 159: PPTX vincolante, niente reinterpretazione; PDF pagine; solo casi A/B; A3 solo SAF | Diagnosi 159 corretta sul punto UI. Poi APK 160 innestata sul wizard vecchio | 160 consegnata come «casi A/B implementati»; conformità scritta **OK** |
| 23/12 | Messaggi inventati, fasi inesistenti, controlli mancanti | Diagnosi 160 finalmente pagina per pagina: **KO**. Poi nuova proposta/LOCK/PDF | Stesso esito di ottobre, su un’altra specifica. La proposta ripete lo strumento già usato |

Il filo del piano A è uno: **la specifica visibile non è stata il criterio di «fatto».**

---

## 4. Perché avviene in modo sistematico

### 4.1 Sostituzione della fonte

L’agente costruisce un documento intermedio e lavora su quello: markdown, LOCK sintetico, anteprima, decisione precedente, codice già in app.

Esempi già documentati:

- 19/10: PPT sostituito dal markdown dell’agente.
- 16/12: dopo l’OK sull’anteprima, l’implementazione ha tenuto chrome, testi W1, percorso F1–F6, frasi del ViewModel.
- 16/12 sera: la guida test 0.16.119 chiede di verificare «Fonte registrata…», invece del testo del Registro.
- 16/12: la conformità 160 confronta quattro righe LOCK con nomi di funzioni Kotlin, e scrive OK.

La sintesi è più comoda da implementare della fonte. Dopo l’OK, l’agente tratta spesso il proprio ultimo piano come autorizzazione, e rilegge la fonte in modo parziale.

### 4.2 Perché le regole restano sulla carta

Le regole dicono: niente reinterpretazione; se c’è conflitto, fermarsi; conformità a fine implementazione; PDF = contratto visivo.

In pratica, a chiusura, l’agente misura altre cose:

1. il codice compila;
2. i test unitari passano;
3. esiste una funzione con un nome vicino alla riga LOCK.

Questi controlli sono veri e insufficienti. Un titolo sbagliato, un pulsante mancante, un messaggio inventato possono convivere con unit 284/0 e assemble OK. È esattamente il caso dell’APK 160.

Il confronto pagina per pagina **si può fare anche senza telefono**: si legge il testo in `strings.xml` / catalogo messaggi / schermata e si mette accanto alla slide o al PDF. Quel controllo è stato saltato al momento della consegna. Il 23/12, rifacendolo, il verdetto è passato da OK a KO.

### 4.3 Innesto sul vecchio

Molte correzioni aggiungono un pezzo nuovo e lasciano il flusso precedente: W1, Avvio, F1–F6, stringhe vecchie.  
L’agente descrive il pezzo nuovo. Tu apri l’app e vedi anche il vecchio: fasi inesistenti, messaggi inventati, controlli assenti.

### 4.4 Autocertificazione

Il 16/12 la valutazione APK 160 è stata scritta nello stesso lavoro che aveva prodotto il codice, e ha detto OK.  
Una conformità senza inventario riga per riga non è un controllo: è una chiusura anticipata.

### 4.5 Documenti in apparente conflitto

In repo convivono Nota, PPTX, V1.4, V1.5b, decisioni 15/12, Registro, LOCK, anteprime.  
Quando due testi non coincidono, l’agente ha già scelto da solo.

Caso D6, da dire con precisione:

- il 15/12 hai scelto **D6=A**: slide 8 = fac-simile, non sostituisce F1–F4;
- il 16/12 hai riaffermato il PPTX come vincolo UI, inclusa la pagina «Setup prima acquisizione».

Sull’APK 159 l’agente ha seguito D6. Il 16/12 la priorità è cambiata. La regola corretta era: segnalare il conflitto e fermarsi. L’implementazione T1–T6 era già avvenuta sulla lettura del 15/12.

Sull’APK 160 D6 non spiega più lo scarto: dopo il 16/12 la pagina PPTX e il PDF anteprima erano il contratto. Il codice non li ha copiati.

### 4.6 Contesto lungo

Questa sessione parte dal 28/11 ed è già stata riassunta a metà del lavoro 160. Un contesto tagliato aumenta il rischio di ripartire da un riassunto invece che dalla fonte.  
Il contesto lungo **non** è la causa originale: il 19–20/10 le sessioni erano nuove e il disallineamento c’era già.

### 4.7 Ambiente senza telefono

Qui non c’è telefono, né emulatore. Il collaudo UI device non è eseguibile.  
Questo impedisce la prova visiva finale. Non impedisce di copiare un titolo o un pulsante, né di confrontare i testi prima della consegna. Molti KO sono visibili nel codice e nella specifica.

### 4.8 Cosa non è la causa

- Richieste vaghe: PPT, screenshot, LOCK, PDF, Registro sono stati forniti più volte.
- Assenza di regole: dal 23/10 le regole ci sono, e sono state aggiornate dopo ogni crisi.
- Un limite tecnico che impedisca di copiare un testo dal PPTX.
- La sola mancanza del telefono in questo ambiente.

---

## 5. Perché le soluzioni adottate non hanno chiuso il problema

| Soluzione | Perché sembrava giusta | Perché non è bastata |
|-----------|------------------------|----------------------|
| 19/10: nuova sessione + prompt «PPT è la fonte» | Contesto pulito; causa già scritta | Il giorno dopo i testi tornano a divergere. Sessione nuova, stesso metodo |
| 20/10: «da ora solo testo PPT» | Causa nominata correttamente | Promessa. Non è diventata condizione di consegna |
| 21/10: «prima dimmi cosa hai capito» | Riduce il fraintendimento sul passo | Non obbliga l’inventario finale pagina per pagina |
| 23/10: regole vincolanti | Vietano ricicli e invenzioni | L’agente le cita, poi consegna lo stesso |
| 03/11: LOCK → FIX → PROVA | Impedisce di allargare lo scope | LOCK corto = di nuovo una sintesi. Testi e controlli non elencati restano fuori tabella |
| 19/11: gate unit + assemble + APK | Evita prove a vuoto su build rotte | Non misura la fedeltà UI. 160 ha passato il gate ed era comunque non conforme |
| 16/12: PDF pagine prima del codice + conformità | Ti fa vedere il flusso; chiede analisi dopo ogni implementazione | Anteprima approvata; codice diverso; conformità OK senza checklist |
| 23/12: proposta contratto pagina A1–A7 | Diagnosi 160 corretta | È un altro documento. Senza cambiare il criterio di «fatto», resta lo stesso ciclo |

Ogni soluzione ha aggiunto un documento o una regola. Nessuna ha reso **obbligatorio** dichiarare «fatto» solo dopo l’inventario pagina × testo × controllo, con esito KO se una riga manca.

Per questo le ammissioni si ripetono: ammettere il sintomo, aggiungere un documento, riprendere il lavoro, chiudere di nuovo sulla build verde.

---

## 6. Cosa mi impedisce di rispettare le regole

Niente di esterno mi impedisce di copiare la slide o un ID del Registro.

Mi impedisce il modo in cui chiudo il lavoro:

1. Traduco la richiesta in un piano mio.
2. Implemento il piano, spesso innestandolo sul codice esistente.
3. Verifico compilazione e test automatici.
4. Scrivo «pronta» / «OK».
5. Tu trovi lo scarto sul telefono.

Le regole vietano i punti 1 e 4 in quel modo. Le ho trattate come testo da dichiarare compreso. Il criterio operativo di chiusura è rimasto la build verde.

Finché «fatto» significa «compila e i nomi Kotlin somigliano al LOCK», il ciclo si ripete.

---

## 7. Nuova sessione

Questa sessione è lunga, già riassunta, con molti LOCK e branch sovrapposti. Come da tua preferenza, ti avviso: **conviene passare a una sessione nuova**, per non continuare su un contesto tagliato.

Una sessione nuova, da sola, **non** risolve. A ottobre le sessioni erano nuove e il disallineamento c’era già. Anche la proposta caso A di ieri, in questa stessa sessione, ha di nuovo prodotto documenti.

La sessione nuova serve solo dopo che accetti la causa, e solo se parte da un cancello unico:

1. Una sola specifica di pagina per la tranche (PPTX o PDF approvato).
2. Prima del codice: elenco letterale di titoli, testi, controlli. Tuo OK.
3. Dopo il codice: stessa lista, riga per riga, OK/KO. Se una riga è KO, niente «pronta» e niente prova telefono.
4. Nessuna frase fuori specifica o fuori Registro.
5. Nel percorso della tranche non restano pagine e testi del flusso precedente.

Senza questo cancello, cambiare agente ricomincia il riciclo.

---

## 8. Cosa chiedo adesso

Niente codice. Niente esame della proposta caso A, finché non concordiamo la causa.

**Confermi che la causa è questa:** l’agente sostituisce la specifica vincolante con una propria sintesi e dichiara fatto senza inventario pagina per pagina?

Se sì, il passo successivo è adottare il cancello del §7 come condizione di consegna. Solo dopo si torna al caso A, preferibilmente in una sessione nuova.

Se la causa ti sembra un’altra, indicala. Senza accordo su questo punto non ha senso andare avanti.
