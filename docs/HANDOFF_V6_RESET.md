# Handoff v6.0 — cambio rotta USB Only

**Data della decisione:** 01/01/2027  
**Autore della decisione:** Renato Stefanizzi, responsabile di progetto  
**Autore di questo handoff:** sessioni di sola documentazione  
**Aggiornamento di questa copia:** 01/01/2027, dopo l’approvazione di Renato della Nota v6.0.  
**Aggiornamento successivo:** 02/01/2027, verbale `docs/STATO_02_01_2027.md`. Il censimento sotto resta quello del 01/01/2027.  
**Perimetro:** nessun codice in questa consegna. Non si modificano file Kotlin, `build.gradle`, `strings.xml`, script, asset APK o altro codice. Non si fa merge. Non si adattano i fac-simile.  
**Branch di partenza di questa consegna:** `cursor/docs-v6-handoff-nota-8b0e` (PR #74, bozza v6.0).  
**Branch di partenza del censimento originario:** `cursor/docs-aggiornamento-sessione-656a` (contiene la Nota v5.6). `main` non contiene il progetto: su `main` c’è solo `README.md`.  
**Build documentata sul branch di partenza:** `0.16.120-preview` / `versionCode` 161 (`app/build.gradle.kts`).

Questo file **non** dichiara inventario OK. **Non** dichiara il pacchetto fac-simile approvato per la v6.0. I percorsi sotto sono stati controllati uno per uno. Se un file citato nei documenti non c’è, è scritto che non esiste.

---

## 0. Cosa è vigente, dopo l’approvazione di Renato del 01/01/2027

1. La **Nota Integrata v6.0** è **UFFICIALE E VIGENTE**. Fonte operativa: `docs/PVM_Nota_Integrata.md`. Testo di versione: `docs/PVM_Nota_Integrata_v6.0.md`. Copia PDF: `docs/PVM_Nota_Integrata_v6.0.pdf`.
2. La **Nota Integrata v5.6** è **superata** dalla v6.0 vigente. Copia storica markdown: `docs/PVM_Nota_Integrata_v5.6.md`. Copia storica PDF: `docs/PVM_Nota_Integrata_v5.6.pdf`. Il testo storico della v5.6 resta leggibile; **non** è più il testo vigente.
3. Renato ha approvato la v6.0 e ha sciolto i punti della sezione 0.5. Le decisioni sotto sono recepite alla lettera.

### Revoca approvata (non da reinterpretare)

Il flusso USB Only (cavo, script PC, `DATI_CIFS.json`, app CIFS esterna) è giudicato troppo complesso.

Sono **revocati** nella Nota v6.0 vigente:

- USB Only come percorso obbligatorio;
- `DATI_CIFS.json`;
- CIFS esterno + SAF di rete;
- il divieto di client SMB nativo;
- il divieto di scansione Wi‑Fi.

Catalogo e Acquisisci vanno sganciati dal vecchio flusso USB/CIFS **senza** alterare funzionamento e aspetto già congelati.

### Decisioni di Renato 01/01/2027 (alla lettera)

1. Password di rete: custodirla esclusivamente sul dispositivo, in un deposito cifrato protetto dell’app (Android Keystore / EncryptedSharedPreferences) dietro AuthPort. Mai in chiaro, mai fuori dal dispositivo.
2. Ricordare la password dopo il primo login riuscito, con un pulsante chiaro «Dimentica credenziali / Disconnetti» nelle impostazioni della fonte.
3. Scansione Wi-Fi: NsdManager / mDNS per scoprire PC e NAS, più verifica rapida della porta SMB 445 sulla rete Wi-Fi locale. L’utente può comunque inserire a mano indirizzo IP o nome del PC/NAS se non compare subito.
4. Client SMB: libreria SMBJ (`com.hierynomus:smbj`, SMBv2/SMBv3) dietro StorageAdapter (`StorageAdapterKind.SMB`).
5. Ordine W2 e W4: (1) Scansione Wi-Fi / scelta dispositivo, (2) Utente e Password, (3) Elenco e scelta della cartella condivisa, (4) Conferma e fine Setup.
6. W1 (Questo dispositivo / Caso A) e W3 (Google Drive / Cloud) restano obbligatori in v1 e mantengono il percorso attuale.
7. I 6 documenti confermati restano fac-simile. Prima di qualsiasi codice, nella sessione successiva, si adatteranno uno per uno testi e schermate di W2/W4, inclusi i messaggi di errore per Wi-Fi assente, nessun dispositivo trovato o password errata, per approvazione esplicita di Renato. I tre file assenti (Albero_template3, Workflow_Catalogo_e_Sorgenti_v2, integrazione_template.pdf) non sono necessari.

Il codice resta quello del flusso attuale finché i fac-simile non sono adattati e riapprovati. Questa consegna **non** autorizza sviluppo. Questo handoff censisce cosa preservare, cosa non toccare, e cosa andrà rimosso o sostituito dopo l’adattamento dei fac-simile.

---

## 0bis. Conferma di Renato — 01/01/2027 (documenti di riferimento)

Renato ha indicato i documenti di riferimento ufficiale da **preservare e non sostituire**. Questa conferma **non** approva quei file come specifica già adattata alla v6.0. **Non** dichiara il pacchetto approvato. **Non** dichiara inventario OK.

### Pagine (percorsi esatti)

| Percorso | Ruolo in questa conferma |
|---|---|
| `docs/reference/Revisione_Setup_Iniziale_integrata_V1.5_336c.pptx` | documento di riferimento da preservare |
| `docs/fase2-setup/RISPOSTA_REVISIONE_TEMPLATE_SETUP_CASO_A.pdf` | documento di riferimento da preservare |
| `docs/fase2-setup/PVM_Anteprima_Pagine_Setup_Caso_A.pdf` | documento di riferimento da preservare |
| `docs/analisi-setup-v15/V1_5b_WORKFLOW_SETUP.md` | documento di riferimento da preservare |

### Messaggi (percorsi esatti)

| Percorso | Ruolo in questa conferma |
|---|---|
| `docs/fase2-setup/REGISTRO_MESSAGGI_SETUP_V15b_DA_APPROVARE.md` | documento di riferimento da preservare. Dentro il file: **APPROVATO 15/12/2026** |
| `docs/MESSAGGI_UI.md` | documento di riferimento da preservare |

### Regola del Fac-simile (vincolante)

Questi documenti sono **solo fac-simile** per la v6.0: grafica, struttura delle schermate, tono.

**Non** sono approvati in automatico per la v6.0. Renato li approverà **solo dopo** che saranno contestualizzati e adattati **uno per uno** al nuovo processo Wi‑Fi / SMB nativo.

In questa consegna **non** si riscrivono quei template e **non** si adattano ancora. Si registrano la regola e l’obbligo di adattamento successivo.

Un markdown, un’anteprima o una sintesi dell’agente **non** sostituiscono questi file.

### File di ottobre

I file di ottobre restano **solo storici**. Non sono i documenti di riferimento confermati il 01/01/2027. Esempi già nel repository: `docs/reference/revisione_guida.pptx`, `docs/reference/revisione_guida_V2.pptx`, template USB/BT e `integrazione` citata nei backlog di ottobre. Conservarli; non usarli al posto dei file confermati.

### File citati e ancora assenti

Restano **assenti** dal repository (e dalla storia git già cercata):

- `Albero_template3` (né `.pptx` né `.pdf`);
- `Workflow_Catalogo_e_Sorgenti_v2`;
- `integrazione_template.pdf`.

Renato ha deciso il 01/01/2027 che questi tre file **non sono necessari**. Questa consegna **non** li ricostruisce e **non** li sostituisce.

### Cosa resta da fare prima del codice

- I 6 documenti confermati restano **fac-simile**.
- Prima di qualsiasi codice, nella sessione successiva, si adatteranno uno per uno testi e schermate di W2/W4, inclusi i messaggi di errore per Wi-Fi assente, nessun dispositivo trovato o password errata, per approvazione esplicita di Renato.
- Il pacchetto fac-simile **non** è dichiarato approvato per la v6.0.
- L’adattamento uno per uno **non** è iniziato in questa consegna del 01/01/2027.
- Dopo quella consegna esistono copie v6.0 proposte. Non sono approvate. Stato al 02/01/2027: `docs/STATO_02_01_2027.md`.

---

## 1. Incongruenze aperte (viste in questa consegna)

Questo elenco **non** chiude i contrasti tra documenti storici, fac-simile e codice. La Nota v6.0 vigente ha già revocato i vincoli USB/CIFS e ha recepito le decisioni tecniche. Il testo storico della v5.6 resta copiato e **non** è vigente.

| ID | Contrasto | Dove si vede |
|---|---|---|
| H-01 | Il testo storico della v5.6, conservato in coda alla v6.0 e in `docs/PVM_Nota_Integrata_v5.6.md`, contiene ancora i vincoli revocati: USB Only; CIFS esterno + SAF; niente client SMB nativo in v1; Scan LAN fuori v1. La v6.0 vigente li supera. | testo storico v5.6 §7.1decies / §7.1undecies · parte nuova v6.0 §0.1 |
| H-02 | Il caso A (Catalogo e Fonte su questo dispositivo) non passa da USB né da CIFS. USB Only resta il percorso documentato del Setup PC. I due fili convivono. | `docs/GUIDA_TEST_0.16.120_SETUP_CASO_A.md` · Nota §7.1undecies · incongruenza I-08 in `docs/processo-censimento-v14/INCONGRUENZE_NOTA_INTEGRATA.md` |
| H-03 | W1–W4 restano obbligatori in v1. Renato ha deciso che W1 e W3 mantengono il percorso attuale. W2/W4 seguono l’ordine v6.0. I testi e le schermate W2/W4, incluso il caso B sul nuovo processo, restano da adattare sui fac-simile prima del codice. | Nota v6.0 §0.2 / §0.5 · guida 0.16.120 · incongruenza I-07 |
| H-04 | Il testo storico v5.6 §7.1septies / §7.1octies / §7.1quinquies descrive ancora guida + selettore e preferisce non fare lo scanner LAN. La v6.0 vigente decide scansione Wi‑Fi NsdManager / mDNS più porta SMB 445, con inserimento manuale di IP o nome. | testo storico v5.6 · Nota v6.0 §0.2 |
| H-05 | La v6.0 vigente decide SMBJ, NsdManager / mDNS, porta 445 e deposito cifrato dietro AuthPort. Il codice attuale non ha SMBJ, non ha NsdManager, non implementa l’adapter `StorageAdapterKind.SMB`. `AuthPort` in v1 è `LocalTrustAuthPort`. Questa consegna non cambia codice. | `app/build.gradle.kts` · `app/src/main/java/com/renatizzi/photovideomanager/data/storage/StorageAdapterFactory.kt` · `app/src/main/java/com/renatizzi/photovideomanager/domain/policy/LocalTrustAuthPort.kt` · `app/src/main/java/com/renatizzi/photovideomanager/domain/port/AuthPort.kt` |
| H-06 | Esiste un recupero LAN del bundle CIFS (`SetupLanAnnounce`), distinto dalla scansione Wi‑Fi di PC/NAS chiesta in v6.0. La Nota chiama la LAN «recupero silenzioso, fuori dalla guida». | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/SetupLanAnnounce.kt` · Nota §7.1undecies |
| H-07 | Catalogo H1 è nell’elenco «non toccare», ma il wizard W2 oggi è USB Only + CIFS. Senza una delimitazione esplicita, «non toccare H1» e «sostituire USB/CIFS in W2/W4» si contraddicono. | package `ui.hub` · `data.hub` · `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/CatalogSeatWizardScreen.kt` |
| H-08 | Acquisisci è nell’elenco «non toccare», ma le stringhe e i passi «Apri CIFS» per PC/NAS sono nel flusso Acquisisci. | `app/src/main/res/values/strings.xml` · `app/src/main/java/com/renatizzi/photovideomanager/ui/census/CensusViewModel.kt` · `app/src/main/java/com/renatizzi/photovideomanager/ui/preview/StaticPageMocks.kt` |
| H-09 | I template Immagine/Blocco citano PPTX `Albero_template3` (slide 12–16). **Il file non esiste** nel repository. Renato ha deciso che non è necessario. | `docs/processo-censimento-v14/DOCUMENTO_FUNZIONALE_TEMPLATE_PAGINE.md` · `docs/processo-censimento-v14/DECISIONI_REVISIONE_13_12_2026.md` |
| H-10 | I documenti citano `Workflow_Catalogo_e_Sorgenti_v2` (DOCX). **Il file non esiste** nel repository. Renato ha deciso che non è necessario. Esiste invece `docs/reference/Workflow_Catalogo_Cartella_Condivisa_d6dc.pdf` (storico). | `docs/processo-censimento-v14/DOCUMENTO_FUNZIONALE_TEMPLATE_PAGINE.md` |
| H-21 | I documenti di ottobre citano `integrazione_template.pdf`. **Il file non esiste** nel repository né nella storia git già cercata. Renato ha deciso che non è necessario. | backlog ottobre · ricerca documenti 01/01/2027 |
| H-22 | I documenti confermati il 01/01/2027 descrivono ancora, in più punti, CIFS esterno, niente SMB nativo, niente scansione Wi‑Fi. Per la v6.0 sono fac-simile: vanno adattati uno per uno e riapprovati. Questa consegna non li adatta. | file elencati al §0bis · `docs/analisi-setup-v15/V1_5b_WORKFLOW_SETUP.md` §1 · `docs/fase2-setup/REGISTRO_MESSAGGI_SETUP_V15b_DA_APPROVARE.md` |
| H-11 | `DATI_CIFS.json`, `CONFIGURA.cmd`, `sup.ps1` e `no_pw.json` **non esistono come file versionati**. Sono prodotti a runtime dallo script generato. | ricerca sul branch · `app/src/main/java/com/renatizzi/photovideomanager/data/hub/WindowsCatalogSetupScript.kt` |
| H-12 | Client SMBJ / dipendenza SMB: **non presente** in `app/build.gradle.kts`. La v6.0 vigente decide `com.hierynomus:smbj`. Questa consegna non modifica Gradle. | `app/build.gradle.kts` |
| H-13 | Inventario caso A: il file dichiara «Stato: inventario post-codice OK» e «Nessun KO». Questa consegna **non** rifà il confronto riga per riga con le schermate e **non** conferma quell’esito. | `docs/INVENTARIO_SETUP_CASO_A.md` |
| H-14 | `docs/fase2-setup/LOCK_SETUP_CASO_A_CICLO.md` è ancora «bozza — in attesa OK». Il 30/12 risultano PDF template approvato e sviluppo caso A. | `docs/fase2-setup/LOCK_SETUP_CASO_A_CICLO.md` · I-04 |
| H-15 | Store di progetto: ultima Nota lì depositata come operativa di sessione include anche file v5.1. La fonte operativa in repo è ora la v6.0 vigente. `README.md` e `AGENTS.md` citano ancora la v5.6 e non sono stati modificati in questa consegna. | I-13 · `README.md` · `AGENTS.md` |
| H-16 | `docs/NAVIGATION_CONSOLIDATION.md` punta ancora alla Nota v5.3. La Nota corrente in repo è v5.6. | quel file |
| H-17 | `docs/MESSAGGI_UI.md` è un inventario da `strings.xml` a 0.16.16. Non è il Registro V1.4 né il Registro V1.5b. Renato lo ha confermato il 01/01/2027 come documento di riferimento da preservare; per la v6.0 resta fac-simile, da riapprovare dopo adattamento. | quel file · I-14 · §0bis |
| H-18 | Aggiorna in codice usa `AggiornaStaticScreen` dentro `StaticPageMocks.kt`, non un file `AggiornaScreen.kt`. Quel mock contiene anche rami CIFS di Acquisisci. | `app/src/main/java/com/renatizzi/photovideomanager/ui/navigation/PvmApp.kt` · `app/src/main/java/com/renatizzi/photovideomanager/ui/preview/StaticPageMocks.kt` |
| H-19 | `docs/GUIDA_PC_BAMBINO_SETUP_CATALOGO.md` e `docs/WORKFLOW_SETUP_PC_UN_PERCORSO.md` descrivono ancora CIFS / script PC. Restano testo di tranche precedenti. | quei file |
| H-20 | Permessi già in Manifest: `INTERNET`, `ACCESS_WIFI_STATE`, `CHANGE_WIFI_MULTICAST_STATE`. Non risultano un client SMB nativo né NsdManager. | `app/src/main/AndroidManifest.xml` |

Incongruenze già verbalizzate il 01/01/2027 e ancora aperte: I-01 … I-14 in `docs/processo-censimento-v14/INCONGRUENZE_NOTA_INTEGRATA.md`. Questo handoff non le chiude.

---

## 2. Sezione A — Da preservare rigorosamente

Documenti, regole di collaborazione, template UI/PDF/PPTX e vincoli di layout congelato (`0.14.6-preview` / shell condivisa BoxManager). Conteggio voci: **vedi totale in fondo alla sezione**.

### A.1 Specifica di prodotto vigente

| # | Percorso | Nota |
|---|---|---|
| A-01 | `docs/PVM_Nota_Integrata.md` | Nota v6.0, testo ufficiale vigente |
| A-02 | `docs/PVM_Nota_Integrata_v5.6.pdf` | copia storica PDF della Nota v5.6; **non** vigente |
| A-03 | `docs/PVM_Nota_Integrata_v5.5.pdf` | versione precedente, da non cancellare |
| A-04 | `docs/PVM_Nota_Integrata_v5.2.docx` | storico navigazione; non è la fonte corrente |
| A-05 | `docs/PVM_Interlocuzione_Cursor_v3.9.md` | archivio decisioni già recepite |
| A-06 | `docs/TERMINOLOGIA_UI.md` | lemma vincolante |
| A-07 | `docs/TERMINOLOGIA_UI.pdf` | copia tablet terminologia |
| A-08 | `README.md` | puntatore ancora alla Nota v5.6; **non** aggiornato in questa consegna; la fonte operativa vigente è `docs/PVM_Nota_Integrata.md` (v6.0) |

### A.2 Regole di collaborazione e processo

| # | Percorso | Nota |
|---|---|---|
| A-09 | `AGENTS.md` | istruzioni permanenti; puntatore alle REGOLE |
| A-10 | `docs/REGOLE_COLLABORAZIONE_MEDIAMANAGER.md` | regole vincolanti, §4bis PDF pagine, §11 LOCK, §12 inventario, §13 lettura completa |
| A-11 | `docs/REGOLE_COLLABORAZIONE_MEDIAMANAGER.pdf` | copia tablet |
| A-12 | `docs/REGOLE_COLLABORAZIONE_MEDIAMANAGER.html` | copia HTML |
| A-13 | `docs/LOCK_TEMPLATE.md` | modello LOCK |
| A-14 | `docs/INVENTARIO_PAGINA_TEMPLATE.md` | modello inventario pagina |
| A-15 | `docs/PROMPT_CONTINUITA_CANCELLO_INVENTARIO.md` | handoff 23/12; metodo inventario |
| A-16 | `docs/PROMPT_CONTINUITA_CANCELLO_INVENTARIO.pdf` | copia tablet |
| A-17 | `docs/PROMPT_CONTINUITA_CANCELLO_INVENTARIO.html` | copia HTML |
| A-18 | `docs/PROMPT_CONTINUITA_ALLINEAMENTO_TESTI.md` | verbale 19/10: PPT sostituito da markdown dell’agente |
| A-19 | `docs/PROMPT_CONTINUITA_AGENTE.md` | handoff storico |
| A-20 | `docs/fase2-setup/ESAME_CAUSE_DISALLINEAMENTO_SISTEMATICO.md` | causa 23/12: sintesi al posto della specifica |
| A-21 | `docs/fase2-setup/ESAME_CAUSE_DISALLINEAMENTO_SISTEMATICO.pdf` | copia tablet |
| A-22 | `docs/fase2-setup/ESAME_CAUSE_DISALLINEAMENTO_SISTEMATICO.html` | copia HTML |
| A-23 | `docs/processo-censimento-v14/INCONGRUENZE_NOTA_INTEGRATA.md` | verbale incongruenze; non è inventario OK |
| A-24 | `docs/processo-censimento-v14/INCONGRUENZE_NOTA_INTEGRATA.pdf` | copia tablet |
| A-25 | `docs/ALLINEAMENTO_DOCUMENTALE_01_01_2027.md` | verbale allineamento mattina 01/01; **non** recepisce la decisione SMB/Wi‑Fi del pomeriggio |
| A-26 | `docs/ALLINEAMENTO_DOCUMENTALE_01_01_2027.pdf` | copia tablet |

### A.3 Layout congelato `0.14.6-preview` e shell BoxManager

| # | Percorso | Nota |
|---|---|---|
| A-27 | `docs/PVM_Nota_Integrata.md` §5 / §5.6 | congelamento layout 09/10/2026, build `0.14.6-preview` |
| A-28 | `docs/SHELL_PARITY.md` | checklist shell vs BoxManager |
| A-29 | `docs/BOXMANAGER_REUSE_ASSESSMENT.md` | perimetro riuso shell |
| A-30 | `docs/ARCHITECTURE.md` | M02; layout congelato; porte `StorageAdapter` / `AuthPort` |
| A-31 | `docs/NAVIGATION_CONSOLIDATION.md` | recepito in Nota; puntatore ancora v5.3 (H-16) |
| A-32 | `docs/BACKLOG_WIZARD_UX.md` | backlog; corpo 28/11; non sostituisce i template |

Cosa è congelato (Nota §5.6), da non riaprire senza decisione esplicita di Renato:

- Bottom Bar: Home · Organizza · Componi · Utility · Impostazioni (solo icona);
- Home: titolo, KPI a colonne, ricerca, Accesso rapido 2×3 (Acquisisci · Aggiorna · Crea · Edita · Backup · Ripristina);
- Acquisisci → Importa: processo unico, azioni in alto, riquadro selezione 3 stati;
- Componi landing;
- Aggiorna: ricerca + elenco + Pulisci in alto.

Shared shell BoxManager (M18): Top Bar, Bottom Bar, tema, `PvmScaffold`. Adattamenti PVM: branding e contenuti.

### A.4 Template UI / PDF / PPTX di Renato (specifica visiva)

I template di Renato restano la specifica visiva. Un markdown o un’anteprima dell’agente **non** li sostituisce. I template Immagine/Blocco mostrano il corpo pagina, senza Top Bar e Bottom Bar.

**Conferma 01/01/2027 — documenti di riferimento ufficiale.** I percorsi sotto, marcati **FAC-SIMILE v6.0**, sono da preservare e non sostituire. Per la v6.0 valgono solo come fac-simile (grafica, struttura, tono). Vanno riapprovati da Renato **dopo** adattamento uno per uno al processo Wi‑Fi / SMB nativo. Questa consegna non li riscrive e non li adatta. **Non** si dichiara il pacchetto approvato.

| # | Percorso | Nota |
|---|---|---|
| A-33 | `docs/reference/Revisione_Setup_Iniziale_integrata_V1.5_336c.pptx` | **FAC-SIMILE v6.0** — confermato 01/01/2027; da preservare; da riapprovare dopo adattamento |
| A-34 | `docs/reference/revisione_guida.pptx` | **storico ottobre**; non è documento di riferimento confermato il 01/01/2027 |
| A-35 | `docs/reference/revisione_guida_V2.pptx` | **storico ottobre**; non è documento di riferimento confermato il 01/01/2027 |
| A-36 | `docs/reference/Richiesta_analisi_Cursor_ripresa_sviluppo_Setup_V1.5_1949.docx` | richiesta Renato ripresa Setup |
| A-37 | `docs/fase2-setup/RISPOSTA_REVISIONE_TEMPLATE_SETUP_CASO_A.pdf` | **FAC-SIMILE v6.0** — confermato 01/01/2027; da preservare; da riapprovare dopo adattamento |
| A-38 | `docs/fase2-setup/REVISIONE_TEMPLATE_SETUP_CASO_A_PROPOSTA.docx` | proposta intermedia; il vincolante resta il PDF A-37, oggi fac-simile per la v6.0 |
| A-39 | `docs/INVENTARIO_SETUP_CASO_A.md` | inventario caso A; **non** confermato in questa consegna |
| A-40 | `docs/INVENTARIO_SETUP_CASO_A.pdf` | copia tablet inventario |
| A-41 | `docs/processo-censimento-v14/DOCUMENTO_FUNZIONALE_TEMPLATE_PAGINE.md` | template pagine V1.4, base preparatoria |
| A-42 | `docs/processo-censimento-v14/DOCUMENTO_FUNZIONALE_TEMPLATE_PAGINE.pdf` | copia tablet |
| A-43 | `docs/analisi-setup-v15/V1_5b_WORKFLOW_SETUP.md` | **FAC-SIMILE v6.0** — confermato 01/01/2027; da preservare; da riapprovare dopo adattamento |
| A-44 | `docs/analisi-setup-v15/V1_5b_WORKFLOW_SETUP.pdf` | copia tablet del workflow V1.5b; non sostituisce il markdown confermato |
| A-45 | `docs/analisi-setup-v15/DECISIONI_V1_5_RENATO_15_12_2026.md` | decisioni D1–D7 |
| A-46 | `docs/analisi-setup-v15/DECISIONI_V1_5_RENATO_15_12_2026.pdf` | copia tablet |
| A-47 | `docs/fase2-setup/REGISTRO_MESSAGGI_SETUP_V15b_DA_APPROVARE.md` | **FAC-SIMILE v6.0** — confermato 01/01/2027; dentro il file: APPROVATO 15/12/2026; da riapprovare dopo adattamento |
| A-48 | `docs/fase2-setup/REGISTRO_MESSAGGI_SETUP_V15b_DA_APPROVARE.pdf` | copia tablet del Registro V1.5b; non sostituisce il markdown confermato |
| A-49 | `docs/processo-censimento-v14/REGISTRO_UFFICIALE_MESSAGGI.md` | Registro V1.4 preliminare, non approvato al 13/12 |
| A-50 | `docs/processo-censimento-v14/REGISTRO_UFFICIALE_MESSAGGI.pdf` | copia tablet |
| A-51 | `docs/processo-censimento-v14/V1_4_FINALE.md` | pacchetto V1.4, non approvato integralmente al 13/12 |
| A-52 | `docs/processo-censimento-v14/V1_4_FINALE.pdf` | copia tablet |
| A-53 | `docs/processo-censimento-v14/DECISIONI_REVISIONE_13_12_2026.md` | lemma Archivio |
| A-54 | `docs/processo-censimento-v14/DECISIONI_REVISIONE_13_12_2026.pdf` | copia tablet |
| A-55 | `docs/GUIDA_TEST_0.16.120_SETUP_CASO_A.md` | guida caso A; USB/CIFS non sono il suo percorso |
| A-56 | `app/src/main/assets/setup_guide/Guida_Setup_Caso_A.pdf` | guida stampabile caso A in APK |
| A-62 | `docs/fase2-setup/PVM_Anteprima_Pagine_Setup_Caso_A.pdf` | **FAC-SIMILE v6.0** — confermato 01/01/2027; da preservare; da riapprovare dopo adattamento |
| A-63 | `docs/MESSAGGI_UI.md` | **FAC-SIMILE v6.0** — confermato 01/01/2027; da preservare; da riapprovare dopo adattamento |
| A-64 | `docs/PVM_Nota_Integrata_v6.0.md` | Nota v6.0 **UFFICIALE E VIGENTE** |
| A-66 | `docs/PVM_Nota_Integrata_v6.0.pdf` | copia PDF della Nota v6.0 vigente |
| A-67 | `docs/PVM_Nota_Integrata_v5.6.md` | copia storica markdown della v5.6; **non** vigente |

### A.5 File citati nei documenti e **assenti** dal repository

| # | Percorso cercato | Esito |
|---|---|---|
| A-57 | `docs/reference/Albero_template3.pptx` | **NON ESISTE** — non necessario (decisione Renato 01/01/2027) |
| A-58 | `docs/reference/Albero_template3.pdf` | **NON ESISTE** — non necessario (decisione Renato 01/01/2027) |
| A-59 | `docs/Workflow_Catalogo_e_Sorgenti_v2.docx` | **NON ESISTE** — non necessario (decisione Renato 01/01/2027) |
| A-60 | `docs/reference/Workflow_Catalogo_e_Sorgenti_v2.docx` | **NON ESISTE** — non necessario (decisione Renato 01/01/2027) |
| A-61 | `docs/HANDOFF_V6_RESET.md` | creato dal censimento originario; aggiornato in questa consegna |
| A-65 | `integrazione_template.pdf` | **NON ESISTE** — non necessario (decisione Renato 01/01/2027) |

**Conteggio sezione A:** 67 voci (A-01 … A-67). Di queste, 5 percorsi citati non esistono (A-57 … A-60 e A-65) e **non sono necessari**. A-61, A-64, A-66 e A-67 sono file di questa linea documentale. Il pacchetto fac-simile **non** è dichiarato approvato.

---

## 3. Sezione B — Moduli e classi consolidati da NON toccare

Elenco di file/package reali. «Non toccare» vale per la struttura consolidata indicata. I file che oggi mescolano H1/Acquisisci con USB/CIFS sono anche in sezione C: la delimitazione è l’incongruenza H-07 / H-08. Questa consegna non modifica nessuno di questi file.

M01 è specifica/roadmap: non ha classi Kotlin dedicate.

### B.1 M02 — Architettura

Package: `di`, `domain.port`, `domain.policy` (porte), composition root.

| # | Percorso |
|---|---|
| B-01 | `docs/ARCHITECTURE.md` |
| B-02 | `app/src/main/java/com/renatizzi/photovideomanager/PvmApplication.kt` |
| B-03 | `app/src/main/java/com/renatizzi/photovideomanager/MainActivity.kt` |
| B-04 | `app/src/main/java/com/renatizzi/photovideomanager/di/AppContainer.kt` |
| B-05 | `app/src/main/java/com/renatizzi/photovideomanager/domain/port/AuthPort.kt` |
| B-06 | `app/src/main/java/com/renatizzi/photovideomanager/domain/port/CatalogStore.kt` |
| B-07 | `app/src/main/java/com/renatizzi/photovideomanager/domain/port/PermissionGate.kt` |
| B-08 | `app/src/main/java/com/renatizzi/photovideomanager/domain/port/StorageAdapter.kt` |
| B-09 | `app/src/main/java/com/renatizzi/photovideomanager/domain/port/SyncPort.kt` |
| B-10 | `app/src/main/java/com/renatizzi/photovideomanager/domain/policy/DisabledSyncPort.kt` |
| B-11 | `app/src/main/java/com/renatizzi/photovideomanager/domain/policy/LocalOwnerPermissionGate.kt` |
| B-12 | `app/src/main/java/com/renatizzi/photovideomanager/domain/policy/LocalTrustAuthPort.kt` |
| B-13 | `app/src/test/java/com/renatizzi/photovideomanager/domain/DomainContractsTest.kt` |
| B-14 | `settings.gradle.kts` |
| B-15 | `build.gradle.kts` |
| B-16 | `app/build.gradle.kts` |

Nota H-05: `AuthPort` è predisposta; l’implementazione v1 è fiducia locale. La v6.0 vigente decide: password di rete solo sul dispositivo, deposito cifrato (Android Keystore / EncryptedSharedPreferences) dietro AuthPort; client SMBJ dietro StorageAdapter. In questa consegna non si cambia codice. Prima del codice: adattamento e riapprovazione dei fac-simile.

### B.2 M03 — Modello dati e Catalogo

Package: `domain.model`, `data.catalog`.

| # | Percorso |
|---|---|
| B-17 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/ArchiveRef.kt` |
| B-18 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/Availability.kt` |
| B-19 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/CensusResult.kt` |
| B-20 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/DashboardSnapshot.kt` |
| B-21 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/DedupModels.kt` |
| B-22 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/DomainScope.kt` |
| B-23 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/ImportSession.kt` |
| B-24 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/MediaCopy.kt` |
| B-25 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/MediaFingerprint.kt` |
| B-26 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/MediaItem.kt` |
| B-27 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/MediaKind.kt` |
| B-28 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/RegisterSourceResult.kt` |
| B-29 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/ScanSession.kt` |
| B-30 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/SearchModels.kt` |
| B-31 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/SourceSummary.kt` |
| B-32 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/StorageAdapterKind.kt` |
| B-33 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/StorageCapability.kt` |
| B-34 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/StorageLocation.kt` |
| B-35 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/TrashArchiveModels.kt` |
| B-36 | `app/src/main/java/com/renatizzi/photovideomanager/domain/model/AcquisisciAddKind.kt` |
| B-37 | `app/src/main/java/com/renatizzi/photovideomanager/data/catalog/CatalogDaos.kt` |
| B-38 | `app/src/main/java/com/renatizzi/photovideomanager/data/catalog/CatalogDatabase.kt` |
| B-39 | `app/src/main/java/com/renatizzi/photovideomanager/data/catalog/CatalogEntities.kt` |
| B-40 | `app/src/main/java/com/renatizzi/photovideomanager/data/catalog/RoomCatalogStore.kt` |
| B-41 | `app/src/main/java/com/renatizzi/photovideomanager/application/CatalogFacade.kt` |
| B-42 | `app/src/test/java/com/renatizzi/photovideomanager/data/catalog/RoomUpsertCascadeContractTest.kt` |
| B-43 | `app/src/test/java/com/renatizzi/photovideomanager/domain/ImportSessionTest.kt` |
| B-44 | `app/src/test/java/com/renatizzi/photovideomanager/domain/StorageModelTest.kt` |
| B-45 | `app/src/test/java/com/renatizzi/photovideomanager/domain/policy/MediaKindDetectorTest.kt` |
| B-46 | `app/src/main/java/com/renatizzi/photovideomanager/domain/policy/MediaKindDetector.kt` |

`StorageAdapterKind.SMB` esiste come valore enum. L’adapter concreto **non** è implementato (`StorageAdapterFactory` solleva errore).

### B.3 Catalogo H1 (sede, fascicolo, Aggiorna Catalogo)

Documenti H1 da preservare come specifica già consolidata (la decisione v6.0 non riscrive H1 in questa consegna):

| # | Percorso |
|---|---|
| B-47 | `docs/PVM_H1_Approfondimento_Tecnico.md` |
| B-48 | `docs/PVM_Nota_Integrata.md` §7.1octies |

File H1 di fascicolo / sede / aggiornamento Catalogo (non sono lo script USB):

| # | Percorso |
|---|---|
| B-49 | `app/src/main/java/com/renatizzi/photovideomanager/application/CatalogHubService.kt` |
| B-50 | `app/src/main/java/com/renatizzi/photovideomanager/application/CatalogSeatSourceGuard.kt` |
| B-51 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/CatalogSeatStore.kt` |
| B-52 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/HubPackageIo.kt` |
| B-53 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/WizardDraftStore.kt` |
| B-54 | `app/src/main/java/com/renatizzi/photovideomanager/domain/hub/CatalogListRowFormat.kt` |
| B-55 | `app/src/main/java/com/renatizzi/photovideomanager/domain/hub/CatalogSeat.kt` |
| B-56 | `app/src/main/java/com/renatizzi/photovideomanager/domain/hub/CatalogSeatStatus.kt` |
| B-57 | `app/src/main/java/com/renatizzi/photovideomanager/domain/hub/HubDiffEngine.kt` |
| B-58 | `app/src/main/java/com/renatizzi/photovideomanager/domain/hub/HubPackageModels.kt` |
| B-59 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/CatalogUpdateScreen.kt` |
| B-60 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/CatalogUpdateViewModel.kt` |
| B-61 | `app/src/main/java/com/renatizzi/photovideomanager/ui/common/CatalogSeatStatusRow.kt` |
| B-62 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/WizardChecklist.kt` |
| B-63 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/WizardStepChrome.kt` |
| B-64 | `app/src/main/java/com/renatizzi/photovideomanager/ui/navigation/PvmDestination.kt` (route `CatalogSeatWizard`, `CatalogUpdate`) |
| B-65 | `app/src/test/java/com/renatizzi/photovideomanager/application/CatalogSeatSourceGuardTest.kt` |
| B-66 | `app/src/test/java/com/renatizzi/photovideomanager/domain/hub/CatalogListRowFormatTest.kt` |
| B-67 | `app/src/test/java/com/renatizzi/photovideomanager/domain/hub/CatalogSeatStatusTest.kt` |
| B-68 | `app/src/test/java/com/renatizzi/photovideomanager/domain/hub/HubDiffEngineTest.kt` |
| B-69 | `app/src/test/java/com/renatizzi/photovideomanager/ui/hub/WizardStepChromeTest.kt` |
| B-70 | `app/src/test/java/com/renatizzi/photovideomanager/ui/hub/SeatVerificationErrorMappingTest.kt` |

Setup caso A (W1, senza USB) — struttura da non riscrivere in questa consegna:

| # | Percorso |
|---|---|
| B-71 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/SetupCasoASteps.kt` |
| B-72 | `app/src/main/java/com/renatizzi/photovideomanager/domain/setup/SetupCasoACopy.kt` |
| B-73 | `app/src/main/java/com/renatizzi/photovideomanager/domain/setup/SetupMessageCatalog.kt` |
| B-74 | `app/src/main/java/com/renatizzi/photovideomanager/domain/setup/SetupPlanCodec.kt` |
| B-75 | `app/src/main/java/com/renatizzi/photovideomanager/domain/setup/SetupPlanModels.kt` |
| B-76 | `app/src/main/java/com/renatizzi/photovideomanager/domain/setup/SetupPlanValidator.kt` |
| B-77 | `app/src/main/java/com/renatizzi/photovideomanager/ui/common/SetupGuidePrint.kt` |
| B-78 | `app/src/test/java/com/renatizzi/photovideomanager/domain/setup/SetupCasoACopyTest.kt` |
| B-79 | `app/src/test/java/com/renatizzi/photovideomanager/domain/setup/SetupDraftIsolationTest.kt` |
| B-80 | `app/src/test/java/com/renatizzi/photovideomanager/domain/setup/SetupPlanValidatorTest.kt` |

File H1/wizard che **oggi contengono anche USB/CIFS** (elenco completo in sezione C; qui solo richiamo, non autorizzazione a modificarli ora):

- `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/CatalogSeatWizardScreen.kt`
- `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/CatalogSeatWizardViewModel.kt`
- `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/SetupV15bSteps.kt`
- `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/SetupKnownDeviceSteps.kt`
- `app/src/main/java/com/renatizzi/photovideomanager/data/hub/PcCatalogSeatGate.kt`

### B.4 Acquisisci

| # | Percorso |
|---|---|
| B-81 | `app/src/main/java/com/renatizzi/photovideomanager/application/AcquisitionService.kt` |
| B-82 | `app/src/main/java/com/renatizzi/photovideomanager/application/CensusService.kt` |
| B-83 | `app/src/main/java/com/renatizzi/photovideomanager/application/SourceRegistry.kt` |
| B-84 | `app/src/main/java/com/renatizzi/photovideomanager/ui/acquire/AcquireFlow.kt` |
| B-85 | `app/src/main/java/com/renatizzi/photovideomanager/ui/acquire/AcquireScreen.kt` |
| B-86 | `app/src/main/java/com/renatizzi/photovideomanager/ui/acquire/AcquireSelectionLogic.kt` |
| B-87 | `app/src/main/java/com/renatizzi/photovideomanager/ui/acquire/AcquireViewModel.kt` |
| B-88 | `app/src/main/java/com/renatizzi/photovideomanager/ui/census/CensusSourcesScreen.kt` |
| B-89 | `app/src/main/java/com/renatizzi/photovideomanager/ui/census/CensusViewModel.kt` |
| B-90 | `app/src/main/java/com/renatizzi/photovideomanager/ui/census/SourceBrowseScreen.kt` |
| B-91 | `app/src/main/java/com/renatizzi/photovideomanager/ui/census/SourceBrowseViewModel.kt` |
| B-92 | `app/src/main/java/com/renatizzi/photovideomanager/ui/census/SourceSelectionBox.kt` |
| B-93 | `app/src/main/java/com/renatizzi/photovideomanager/data/device/DeviceRegistry.kt` |
| B-94 | `app/src/main/java/com/renatizzi/photovideomanager/data/device/DeviceRegistryStore.kt` |
| B-95 | `app/src/main/java/com/renatizzi/photovideomanager/data/SourceLabelStore.kt` |
| B-96 | `app/src/main/java/com/renatizzi/photovideomanager/domain/device/AcquisisciKnownDevices.kt` |
| B-97 | `app/src/main/java/com/renatizzi/photovideomanager/domain/device/DeviceClassification.kt` |
| B-98 | `app/src/main/java/com/renatizzi/photovideomanager/domain/device/DeviceClassificationReason.kt` |
| B-99 | `app/src/main/java/com/renatizzi/photovideomanager/domain/device/DeviceKind.kt` |
| B-100 | `app/src/main/java/com/renatizzi/photovideomanager/domain/device/DeviceKindClassifier.kt` |
| B-101 | `app/src/main/java/com/renatizzi/photovideomanager/domain/device/DeviceProfile.kt` |
| B-102 | `app/src/main/java/com/renatizzi/photovideomanager/domain/device/MissingL0SlotException.kt` |
| B-103 | `app/src/main/java/com/renatizzi/photovideomanager/domain/device/PcAskChoice.kt` |
| B-104 | `app/src/main/java/com/renatizzi/photovideomanager/data/storage/LocalFilesystemStorageAdapter.kt` |
| B-105 | `app/src/main/java/com/renatizzi/photovideomanager/data/storage/SafTreeStorageAdapter.kt` |
| B-106 | `app/src/main/java/com/renatizzi/photovideomanager/data/storage/SafTreeIdentity.kt` |
| B-107 | `app/src/main/java/com/renatizzi/photovideomanager/data/storage/SafTreeIntents.kt` |
| B-108 | `app/src/main/java/com/renatizzi/photovideomanager/data/storage/SafPathLabels.kt` |
| B-109 | `app/src/main/java/com/renatizzi/photovideomanager/data/storage/StorageAdapterFactory.kt` |
| B-110 | `app/src/test/java/com/renatizzi/photovideomanager/ui/acquire/AcquireListedCandidatesTest.kt` |
| B-111 | `app/src/test/java/com/renatizzi/photovideomanager/ui/acquire/AcquireSelectionLogicTest.kt` |
| B-112 | `app/src/test/java/com/renatizzi/photovideomanager/ui/census/CensusUiStateGroupingTest.kt` |
| B-113 | `app/src/test/java/com/renatizzi/photovideomanager/application/AcquisisciOpenCrashHardeningTest.kt` |
| B-114 | `app/src/test/java/com/renatizzi/photovideomanager/application/CensusRecursionContractTest.kt` |
| B-115 | `app/src/test/java/com/renatizzi/photovideomanager/application/CensusSkipRegisteredChildrenTest.kt` |
| B-116 | `app/src/test/java/com/renatizzi/photovideomanager/application/SafFolderExpandContractTest.kt` |
| B-117 | `app/src/test/java/com/renatizzi/photovideomanager/application/SafFolderExpandWithRootMediaTest.kt` |
| B-118 | `app/src/test/java/com/renatizzi/photovideomanager/application/SourceRegistryPcSeatMatchTest.kt` |
| B-119 | `app/src/test/java/com/renatizzi/photovideomanager/data/device/DeviceRegistryTest.kt` |
| B-120 | `app/src/test/java/com/renatizzi/photovideomanager/data/device/DeviceRegistryL0Test.kt` |
| B-121 | `app/src/test/java/com/renatizzi/photovideomanager/domain/device/AcquisisciKnownDevicesTest.kt` |
| B-122 | `app/src/test/java/com/renatizzi/photovideomanager/domain/device/DeviceKindClassifierTest.kt` |
| B-123 | `app/src/test/java/com/renatizzi/photovideomanager/data/storage/SafListingContractTest.kt` |
| B-124 | `app/src/test/java/com/renatizzi/photovideomanager/data/storage/SafPathLabelsTest.kt` |
| B-125 | `app/src/test/java/com/renatizzi/photovideomanager/data/storage/SafTreeIdentityTest.kt` |
| B-126 | `app/src/test/java/com/renatizzi/photovideomanager/domain/SourceCensusSelectionTest.kt` |

`SafTreeStorageAdapter` resta l’adapter SAF locale (caso A e cartelle del dispositivo). L’accesso PC/NAS oggi passa da URI CIFS esposti da quell’adapter: è il punto da sostituire in v6.0, non in questa consegna.

### B.5 Aggiorna

| # | Percorso | Nota |
|---|---|---|
| B-127 | `app/src/main/java/com/renatizzi/photovideomanager/ui/preview/StaticPageMocks.kt` | contiene `AggiornaStaticScreen`; contiene anche mock CIFS (H-18) |
| B-128 | `app/src/main/java/com/renatizzi/photovideomanager/ui/search/SearchScreen.kt` | Ricerca; Aggiorna riusa `SearchViewModel` |
| B-129 | `app/src/main/java/com/renatizzi/photovideomanager/ui/search/SearchViewModel.kt` | ViewModel usato dalla route Aggiorna |
| B-130 | `app/src/main/java/com/renatizzi/photovideomanager/application/SearchService.kt` | elenco/filtro Catalogo |
| B-131 | `app/src/main/java/com/renatizzi/photovideomanager/application/ExportService.kt` | Copia su dispositivo da Aggiorna |
| B-132 | `app/src/main/java/com/renatizzi/photovideomanager/application/ArchiveService.kt` | elenco copie personali |
| B-133 | `app/src/main/java/com/renatizzi/photovideomanager/ui/archive/ArchiveScreen.kt` | schermata Archivia, distinta da Aggiorna |
| B-134 | `app/src/main/java/com/renatizzi/photovideomanager/ui/archive/ArchiveViewModel.kt` | |
| B-135 | `app/src/main/java/com/renatizzi/photovideomanager/ui/navigation/PvmApp.kt` | route `organizza/aggiorna` |
| B-136 | `app/src/test/java/com/renatizzi/photovideomanager/ui/search/SearchSelectionIdsTest.kt` | |
| B-137 | `app/src/test/java/com/renatizzi/photovideomanager/application/SearchServiceLimitTest.kt` | |
| B-138 | `app/src/test/java/com/renatizzi/photovideomanager/domain/SearchFilterTest.kt` | |

**Non esiste** un file `app/src/main/java/com/renatizzi/photovideomanager/ui/archive/AggiornaScreen.kt` né un file `AggiornaScreen.kt` in altri package di `app/src/main/java`.

### B.6 Pulisci

| # | Percorso |
|---|---|
| B-139 | `app/src/main/java/com/renatizzi/photovideomanager/application/DedupService.kt` |
| B-140 | `app/src/main/java/com/renatizzi/photovideomanager/domain/policy/ExactDedupGrouping.kt` |
| B-141 | `app/src/main/java/com/renatizzi/photovideomanager/domain/policy/ScrapHeuristics.kt` |
| B-142 | `app/src/main/java/com/renatizzi/photovideomanager/ui/clean/CleanScreen.kt` |
| B-143 | `app/src/main/java/com/renatizzi/photovideomanager/ui/clean/CleanViewModel.kt` |
| B-144 | `app/src/test/java/com/renatizzi/photovideomanager/domain/ExactDedupGroupingTest.kt` |
| B-145 | `app/src/test/java/com/renatizzi/photovideomanager/domain/ScrapHeuristicsTest.kt` |
| B-146 | `app/src/test/java/com/renatizzi/photovideomanager/ui/clean/DuplicateAgeFilterTest.kt` |
| B-147 | `app/src/test/java/com/renatizzi/photovideomanager/ui/navigation/CleanRouteTest.kt` |

### B.7 Cestino

| # | Percorso |
|---|---|
| B-148 | `app/src/main/java/com/renatizzi/photovideomanager/application/TrashService.kt` |
| B-149 | `app/src/main/java/com/renatizzi/photovideomanager/ui/trash/TrashScreen.kt` |
| B-150 | `app/src/main/java/com/renatizzi/photovideomanager/ui/trash/TrashViewModel.kt` |
| B-151 | `app/src/main/java/com/renatizzi/photovideomanager/ui/restore/RipristinaLandingScreen.kt` |
| B-152 | `app/src/test/java/com/renatizzi/photovideomanager/domain/TrashGroupingTest.kt` |
| B-153 | `app/src/test/java/com/renatizzi/photovideomanager/domain/TrashPolicyTest.kt` |

### B.8 Shell UI M18

| # | Percorso |
|---|---|
| B-154 | `app/src/main/java/com/renatizzi/photovideomanager/ui/shell/PvmScaffold.kt` |
| B-155 | `app/src/main/java/com/renatizzi/photovideomanager/ui/shell/PvmTopBar.kt` |
| B-156 | `app/src/main/java/com/renatizzi/photovideomanager/ui/shell/PvmBottomBar.kt` |
| B-157 | `app/src/main/java/com/renatizzi/photovideomanager/ui/shell/ShellContract.kt` |
| B-158 | `app/src/main/java/com/renatizzi/photovideomanager/ui/theme/Theme.kt` |
| B-159 | `app/src/main/java/com/renatizzi/photovideomanager/ui/theme/ShellThemeTokens.kt` |
| B-160 | `app/src/main/java/com/renatizzi/photovideomanager/ui/theme/ThemePreferences.kt` |
| B-161 | `app/src/main/java/com/renatizzi/photovideomanager/ui/navigation/TabNavigation.kt` |
| B-162 | `app/src/main/java/com/renatizzi/photovideomanager/ui/home/HomeScreen.kt` |
| B-163 | `app/src/main/java/com/renatizzi/photovideomanager/ui/home/HomeViewModel.kt` |
| B-164 | `app/src/main/java/com/renatizzi/photovideomanager/ui/home/HomeModels.kt` |
| B-165 | `app/src/main/java/com/renatizzi/photovideomanager/ui/home/MacroHubScreen.kt` |
| B-166 | `app/src/main/java/com/renatizzi/photovideomanager/ui/home/FeatureStubScreen.kt` |
| B-167 | `app/src/main/java/com/renatizzi/photovideomanager/ui/config/ConfigScreen.kt` |
| B-168 | `app/src/main/java/com/renatizzi/photovideomanager/ui/config/ArchiveSourcesScreen.kt` |
| B-169 | `app/src/main/java/com/renatizzi/photovideomanager/ui/config/ArchiveSourcesViewModel.kt` |
| B-170 | `app/src/main/java/com/renatizzi/photovideomanager/ui/common/ByteFormat.kt` |
| B-171 | `app/src/main/java/com/renatizzi/photovideomanager/ui/common/MediaThumbnail.kt` |
| B-172 | `app/src/main/java/com/renatizzi/photovideomanager/ui/common/ThumbnailResolver.kt` |
| B-173 | `app/src/main/res/values/themes.xml` |
| B-174 | `app/src/main/res/values/colors.xml` |
| B-175 | `app/src/test/java/com/renatizzi/photovideomanager/ui/shell/ShellContractTest.kt` |
| B-176 | `app/src/test/java/com/renatizzi/photovideomanager/ui/navigation/TabNavigationTest.kt` |
| B-177 | `app/src/test/java/com/renatizzi/photovideomanager/ui/common/ByteFormatTest.kt` |
| B-178 | `docs/SHELL_PARITY.md` |

`app/src/main/res/values/strings.xml` **non** è in questa sezione: contiene testi USB/CIFS (sezione C).

**Conteggio sezione B:** 178 voci (B-01 … B-178).

---

## 4. Sezione C — Flusso USB Only / `DATI_CIFS.json` / CIFS esterno

Distinzione: **rimuovere**, **sostituire**, **conservare come storico**. Nessuna di queste azioni è eseguita in questa consegna.

### C.1 Rimuovere (dopo consolidamento v6.0; oggi restano)

Percorso operativo USB (cavo, script PC, file bundle). I file versionati sotto esistono. I file generati a runtime **non** sono nel repository.

| # | Percorso | Azione futura |
|---|---|---|
| C-01 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/WindowsCatalogSetupScript.kt` | rimuovere: genera lo script PC |
| C-02 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/WindowsSetupScriptExporter.kt` | rimuovere |
| C-03 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/WindowsSetupResult.kt` | rimuovere |
| C-04 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/SetupCifsBundle.kt` | rimuovere: parse/nomi `DATI_CIFS.json` |
| C-05 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/SetupSetFileNames.kt` | rimuovere: set `CONFIGURA.cmd` e duplicati `(1)/(2)` |
| C-06 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/SetupHandoffCodec.kt` | rimuovere: handoff/QR del setup USB |
| C-07 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/SetupLanAnnounce.kt` | rimuovere: recupero LAN del bundle, non è la scansione v6.0 |
| C-08 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/UsbSetupCheckpointMessages.kt` | rimuovere |
| C-09 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/PcSetupGuideContent.kt` | rimuovere i passi USB/CIFS della guida PC |
| C-10 | `app/src/main/assets/setup_guide/Guida_Setup_Catalogo_USB_ONLY.pdf` | rimuovere dall’APK |
| C-11 | `app/src/main/assets/setup_guide/Template_Videate_Setup_USB.pdf` | rimuovere dall’APK |
| C-12 | `app/src/main/assets/windows_setup/QRCoder.dll` | rimuovere: asset script PC |
| C-13 | `app/src/main/assets/windows_setup/QRCoder-LICENSE.txt` | rimuovere |
| C-14 | `app/src/main/res/xml/file_paths.xml` | togliere il `cache-path` `windows_setup` se il flusso USB esce |
| C-15 | `.github/workflows/windows-ps1-syntax.yml` | rimuovere: CI dello script PC |
| C-16 | `app/src/test/java/com/renatizzi/photovideomanager/data/hub/WindowsCatalogSetupScriptTest.kt` | rimuovere con lo script |
| C-17 | `app/src/test/java/com/renatizzi/photovideomanager/data/hub/WindowsCatalogSetupScriptMaggiordomoTest.kt` | rimuovere |
| C-18 | `app/src/test/java/com/renatizzi/photovideomanager/data/hub/WindowsSetupResultParserTest.kt` | rimuovere |
| C-19 | `app/src/test/java/com/renatizzi/photovideomanager/data/hub/SetupCifsBundleTest.kt` | rimuovere |
| C-20 | `app/src/test/java/com/renatizzi/photovideomanager/data/hub/SetupCifsBundleNameTest.kt` | rimuovere |
| C-21 | `app/src/test/java/com/renatizzi/photovideomanager/data/hub/SetupSetFileNamesTest.kt` | rimuovere |
| C-22 | `app/src/test/java/com/renatizzi/photovideomanager/data/hub/SetupHandoffCodecTest.kt` | rimuovere |
| C-23 | `app/src/test/java/com/renatizzi/photovideomanager/data/hub/SetupLanAnnounceTest.kt` | rimuovere |
| C-24 | `app/src/test/java/com/renatizzi/photovideomanager/data/hub/SetupLanAnnounceSimulationTest.kt` | rimuovere |
| C-25 | `app/src/test/java/com/renatizzi/photovideomanager/ui/hub/UsbRev4ContentGateTest.kt` | rimuovere |
| C-26 | `app/src/test/java/com/renatizzi/photovideomanager/ui/hub/UsbSetupCheckpointMessagesTest.kt` | rimuovere |
| C-27 | `app/src/test/java/com/renatizzi/photovideomanager/ui/hub/PcSetupGuideContentTest.kt` | rimuovere/sostituire con la nuova guida W2 |
| C-28 | `DATI_CIFS.json` (file versionato) | **NON ESISTE** nel repository |
| C-29 | `CONFIGURA.cmd` / `CONFIGURA.CMD` (file versionato) | **NON ESISTE** nel repository |
| C-30 | `sup.ps1` (file versionato in radice) | **NON ESISTE** nel repository |
| C-31 | `no_pw.json` (file versionato) | **NON ESISTE** nel repository |

### C.2 Sostituire (dopo consolidamento v6.0; oggi restano)

Accesso CIFS esterno + SAF, guide NAS/PC, wizard W2/W4, stringhe, query Manifest.

| # | Percorso | Azione futura |
|---|---|---|
| C-32 | `app/src/main/java/com/renatizzi/photovideomanager/data/storage/NetworkDriveAssistant.kt` | sostituire: apre CIFS Documents Provider (`com.wa2c.android.cifsdocumentsprovider`) |
| C-33 | `app/src/main/java/com/renatizzi/photovideomanager/domain/storage/SafCifsConnectionGate.kt` | sostituire |
| C-34 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/PcCatalogSeatGate.kt` | sostituire il pin cartella CIFS |
| C-35 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/AnalogSetupGuideContent.kt` | sostituire la guida W4 «CIFS Documents Provider» |
| C-36 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/CatalogSeatWizardScreen.kt` | sostituire i passi W2/W4 USB/CIFS; non riscrivere W1/caso A |
| C-37 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/CatalogSeatWizardViewModel.kt` | come C-36 |
| C-38 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/SetupV15bSteps.kt` | sostituire i passi CIFS del setup V1.5b |
| C-39 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/SetupKnownDeviceSteps.kt` | sostituire il riuso CIFS dispositivo noto |
| C-40 | `app/src/main/java/com/renatizzi/photovideomanager/ui/hub/WizardUiContract.kt` | sostituire: contratto dichiarato «USB-only» |
| C-41 | `app/src/main/java/com/renatizzi/photovideomanager/data/storage/StorageAdapterFactory.kt` | sostituire il ramo `SMB` oggi non implementato, con SMBJ (`com.hierynomus:smbj`, SMBv2/SMBv3) dietro `StorageAdapter` (`StorageAdapterKind.SMB`) |
| C-42 | `app/src/main/java/com/renatizzi/photovideomanager/domain/policy/LocalTrustAuthPort.kt` | sostituire per le credenziali SMB; la porta `AuthPort` resta |
| C-43 | `app/src/main/AndroidManifest.xml` | sostituire `<queries>` del package CIFS; aggiungere i permessi di rete che serviranno dopo specifica approvata |
| C-44 | `app/src/main/res/values/strings.xml` | sostituire le stringhe USB/CIFS/DATI_CIFS (hub PC, Acquisisci PC/NAS) |
| C-45 | `app/src/main/java/com/renatizzi/photovideomanager/ui/census/CensusViewModel.kt` | sostituire i rami LOCK 107 CIFS, senza riscrivere il resto di Acquisisci |
| C-46 | `app/src/main/java/com/renatizzi/photovideomanager/ui/preview/StaticPageMocks.kt` | sostituire i mock CIFS; la pagina Aggiorna resta |
| C-47 | `app/src/main/java/com/renatizzi/photovideomanager/di/AppContainer.kt` | aggiornare il wiring quando esisterà l’adapter SMB |
| C-48 | `app/src/main/java/com/renatizzi/photovideomanager/data/storage/SafPathLabels.kt` | aggiornare le etichette URI CIFS |
| C-49 | `app/src/main/java/com/renatizzi/photovideomanager/data/storage/SafTreeIntents.kt` | aggiornare gli intent verso il provider CIFS |
| C-50 | `app/src/main/java/com/renatizzi/photovideomanager/application/SourceRegistry.kt` | aggiornare il riconoscimento fonti CIFS |
| C-51 | `app/src/main/java/com/renatizzi/photovideomanager/data/device/DeviceRegistry.kt` | aggiornare chiavi `cifs\|…` |
| C-52 | `app/src/main/java/com/renatizzi/photovideomanager/data/device/DeviceRegistryStore.kt` | come C-51 |
| C-53 | `app/src/main/java/com/renatizzi/photovideomanager/data/hub/CatalogSeatStore.kt` | aggiornare sede PC/NAS se oggi è tree URI CIFS |
| C-54 | `app/src/main/java/com/renatizzi/photovideomanager/domain/device/AcquisisciKnownDevices.kt` | aggiornare il riuso connessione CIFS |
| C-55 | `app/src/test/java/com/renatizzi/photovideomanager/data/storage/NetworkDriveAssistantTest.kt` | sostituire |
| C-56 | `app/src/test/java/com/renatizzi/photovideomanager/domain/storage/SafCifsConnectionGateTest.kt` | sostituire |
| C-57 | `app/src/test/java/com/renatizzi/photovideomanager/data/hub/PcCatalogSeatGateTest.kt` | sostituire |
| C-58 | `app/src/test/java/com/renatizzi/photovideomanager/ui/hub/SetupKnownDeviceStepsTest.kt` | sostituire |
| C-59 | `app/build.gradle.kts` | aggiungere `com.hierynomus:smbj` solo dopo adattamento e riapprovazione dei fac-simile; oggi **nessuna** libreria SMB. Questa consegna non modifica Gradle |
| C-60 | `docs/PVM_Nota_Integrata.md` | fonte operativa della Nota v6.0 vigente. La v5.6 è superata; copia storica in `docs/PVM_Nota_Integrata_v5.6.md` |
| C-61 | `docs/ARCHITECTURE.md` | aggiornare M04 (oggi: SAF/CIFS esterno) dopo consolidamento |
| C-62 | `docs/BACKLOG_WIZARD_UX.md` | il corpo dice ancora «Percorso ufficiale Setup PC: USB-only» |
| C-63 | `docs/fase2-setup/BLOCCO1_PUNTO3_CIFS_SAF_PROPOSTA.md` | proposta CIFS+SAF; da sostituire nella specifica v6 |
| C-64 | `docs/analisi-setup-v15/V1_5b_WORKFLOW_SETUP.md` | vincolo «Nessun SMB/CIFS nativo in-app» da riallineare in v6 |
| C-65 | `app/src/main/assets/setup_guide/Guida_Setup_Catalogo_MediaManager_REV9.pdf` | guida asset; contenuto CIFS/USB da rivedere in v6 |

### C.3 Conservare come storico

Non riscrivere: riscrivere cancellerebbe la prova delle tranche. Dopo v6.0 restano archivio, non percorso utente.

| # | Percorso |
|---|---|
| C-66 | `docs/LOCK_SETUP_USB_ONLY.md` |
| C-67 | `docs/LOCK_SETUP_USB_REV4.md` |
| C-68 | `docs/LOCK_SETUP_USB_REV4_TEST_TELEFONO.md` |
| C-69 | `docs/LOCK_SETUP_USB75_FIX.md` |
| C-70 | `docs/LOCK_SETUP_PC_UN_PERCORSO.md` |
| C-71 | `docs/LOCK_SETUP_PC_SHARE_DISCO.md` |
| C-72 | `docs/LOCK_SETUP_BT_BUNDLE_CIFS.md` |
| C-73 | `docs/LOCK_SETUP_BT_V3_ANALOGIA.md` |
| C-74 | `docs/LOCK_SETUP_BT_V7.md` |
| C-75 | `docs/LOCK_CIFS_LOCALE_DATI_SCRUB.md` |
| C-76 | `docs/LOCK_RECUPERO_BUNDLE_CIFS.md` |
| C-77 | `docs/LOCK_RECUPERO_PC_HANDOFF_QR.md` |
| C-78 | `docs/LOCK_INTERSCAMBIO_WIFI_SEMPLICE.md` |
| C-79 | `docs/LOCK_SETUP_MTP_SCRUB_DOMAIN.md` |
| C-80 | `docs/LOCK_TEST_0.16.107_CIFS_ACQUISISCI.md` |
| C-81 | `docs/LOCK_CATALOGO_SENZA_MEDIAMANAGER.md` |
| C-82 | `docs/GUIDA_TEST_0.16.75_USB_ONLY.md` |
| C-83 | `docs/GUIDA_TEST_0.16.76_USB_ONLY.md` |
| C-84 | `docs/GUIDA_TEST_0.16.82_USB_REV4.md` |
| C-85 | `docs/GUIDA_TEST_0.16.84_USB_REV4_LOCK.md` |
| C-86 | `docs/GUIDA_TEST_0.16.65_INTERSCAMBIO_WIFI.md` |
| C-87 | `docs/GUIDA_TEST_0.16.66_SETUP_PC_UN_PERCORSO.md` |
| C-88 | `docs/GUIDA_TEST_0.16.67_CIFS_ATTIVA_MANUALE.md` |
| C-89 | `docs/GUIDA_TEST_0.16.68_CIFS_FOLDER_PIN.md` |
| C-90 | `docs/GUIDA_TEST_0.16.69_HANDOFF_QR.md` |
| C-91 | `docs/GUIDA_TEST_0.16.73_BT_V3.md` |
| C-92 | `docs/GUIDA_TEST_0.16.74_BT_V7.md` |
| C-93 | `docs/GUIDA_TEST_0.16.86_PC_VISIBILITA.md` |
| C-94 | `docs/GUIDA_TEST_0.16.89_PC_VS_NAS.md` |
| C-95 | `docs/GUIDA_TEST_0.16.90_SEDE_PC_PATH.md` |
| C-96 | `docs/GUIDA_TEST_0.16.91_ACQUISISCI_PC.md` |
| C-97 | `docs/GUIDA_TEST_0.16.92_SHARE_DISCO.md` |
| C-98 | `docs/GUIDA_TEST_0.16.93_SCRIPT_ICACLS_OVERWRITE.md` |
| C-99 | `docs/GUIDA_TEST_0.16.95_PROCESSO_INTERO.md` |
| C-100 | `docs/GUIDA_TEST_0.16.96_ESITO_UX_ACL.md` |
| C-101 | `docs/GUIDA_TEST_0.16.97_SCRIPT_NO_HANG.md` |
| C-102 | `docs/GUIDA_TEST_0.16.98_CIFS_ORDER_SALVA.md` |
| C-103 | `docs/GUIDA_TEST_0.16.99_SET_CIFS_STRESS.md` |
| C-104 | `docs/GUIDA_TEST_0.16.100_MTP_SCRUB_DOMAIN.md` |
| C-105 | `docs/GUIDA_TEST_0.16.101_CIFS_LOCALE_SCRUB.md` |
| C-106 | `docs/GUIDA_TEST_0.16.108_CIFS_ACQUISISCI.md` |
| C-107 | `docs/GUIDA_PC_BAMBINO_SETUP_CATALOGO.md` |
| C-108 | `docs/export/Guida_PC_MediaManager_bambino.docx` |
| C-109 | `docs/WORKFLOW_SETUP_PC_UN_PERCORSO.md` |
| C-110 | `docs/PROPOSTA_INTERSCAMBIO_WIFI_SEMPLICE.md` |
| C-111 | `docs/PROPOSTA_RECUPERO_BUNDLE_CIFS.md` |
| C-112 | `docs/PVM_BoxManager_CIFS_Analisi.md` |
| C-113 | `docs/PROMPT_CONTINUITA_WIZARD_W2.md` |
| C-114 | `docs/ASSESSMENT_CODICE_0.16.101.md` |
| C-115 | `docs/TABELLA_5_DISPOSITIVI_SETUP_VS_ACQUISISCI.md` |
| C-116 | `docs/reference/PVM_Proposta_Setup_USB_ONLY_v1.html` |
| C-117 | `docs/reference/PVM_Proposta_Setup_USB_ONLY_v1.pdf` |
| C-118 | `docs/reference/PVM_Template_Setup_USB_ONLY_v1.html` |
| C-119 | `docs/reference/PVM_Template_Setup_USB_ONLY_v1.pdf` |
| C-120 | `docs/reference/Guida_Setup_Catalogo_USB_ONLY.html` |
| C-121 | `docs/reference/Guida_Setup_Catalogo_USB_ONLY.pdf` |
| C-122 | `docs/reference/Template_Videate_Setup_USB.html` |
| C-123 | `docs/reference/Template_Videate_Setup_USB.pdf` |
| C-124 | `docs/reference/Template_Setup_USB_REV4_SOLI_TESTI.html` |
| C-125 | `docs/reference/PVM_Template_Verifica_Setup_USB_REV4.html` |
| C-126 | `docs/reference/PVM_Template_Verifica_Setup_USB_REV4.pdf` |
| C-127 | `docs/reference/PVM_Osservazioni_Ripristino_USB_v1.html` |
| C-128 | `docs/reference/PVM_Osservazioni_Ripristino_USB_v1.pdf` |
| C-129 | `docs/reference/PVM_Verifica_USB21_campi_e_fasi.html` |
| C-130 | `docs/reference/PVM_Verifica_USB21_campi_e_fasi.pdf` |
| C-131 | `docs/reference/PVM_Verifica_USB23_campi_e_fasi.html` |
| C-132 | `docs/reference/PVM_Verifica_USB23_campi_e_fasi.pdf` |
| C-133 | `docs/reference/ripristino_USB.pdf` |
| C-134 | `docs/reference/ripristino_USB2.1.pdf` |
| C-135 | `docs/reference/ripristino_USB2.3.pdf` |
| C-136 | `docs/reference/PVM_Proposta_Setup_BT_REV5_v4.html` |
| C-137 | `docs/reference/PVM_Proposta_Setup_BT_REV5_v4.pdf` |
| C-138 | `docs/reference/PVM_Proposta_Setup_BT_REV9_v5.html` |
| C-139 | `docs/reference/PVM_Proposta_Setup_BT_REV9_v5.pdf` |
| C-140 | `docs/reference/PVM_Proposta_Setup_BT_REV9_v7.html` |
| C-141 | `docs/reference/PVM_Proposta_Setup_BT_REV9_v7.pdf` |
| C-142 | `docs/reference/PVM_Template_Statici_Ottimizzazione_Setup_PC_BT_v2.html` |
| C-143 | `docs/reference/PVM_Template_Statici_Ottimizzazione_Setup_PC_BT_v2.pdf` |
| C-144 | `docs/reference/PVM_Template_Statici_Ottimizzazione_Setup_PC_BT_v3.html` |
| C-145 | `docs/reference/PVM_Template_Statici_Ottimizzazione_Setup_PC_BT_v3.pdf` |
| C-146 | `docs/reference/PVM_Proposta_Acquisisci_Aggiungi_PC_CIFS_v1.html` |
| C-147 | `docs/reference/PVM_Proposta_Acquisisci_Aggiungi_PC_CIFS_v1.pdf` |
| C-148 | `docs/reference/cifs-form-screenshots/cifs-connection-form.jpg` |
| C-149 | `docs/reference/template-videate-wizard-pc.md` | markdown dell’agente; **non** è specifica; conservare come prova del disallineamento 19–20/10 |
| C-150 | `docs/reference/videate-utente-setup-catalogo-pc.md` |
| C-151 | `docs/reference/Guida_Setup_Catalogo_MediaManager_REV9.pdf` |
| C-152 | `docs/reference/Guida_Setup_Catalogo_MediaManager_4_fasi_REV5.pdf` |
| C-153 | `docs/reference/Guida_wizard_cartella_condivisa.pdf` |
| C-154 | `docs/reference/Workflow_Catalogo_Cartella_Condivisa_d6dc.pdf` |
| C-155 | `docs/fase2-setup/BLOCCO1_PUNTO3_CIFS_SAF_PROPOSTA.pdf` |
| C-156 | testo storico v5.6 §7.1undecies | fotografia USB Only / no SMB / no scan LAN; **superata** dalla v6.0 vigente |

Altre guide test 0.16.51–0.16.64 e 0.16.102–0.16.111 / 0.16.119 restano verbali di tranche (I-11). Non sono state ricopiate tutte qui: esistono nel repository e non vanno riscritte in questa consegna.

**Conteggio sezione C:** 156 voci (C-01 … C-156).  
- Rimuovere: 31 (C-01 … C-31), di cui 4 file generati assenti dal repo (C-28 … C-31).  
- Sostituire: 34 (C-32 … C-65).  
- Conservare come storico: 91 (C-66 … C-156).

---

## 5. Cosa questa consegna non fa

- Non modifica codice, script, Gradle, Manifest, `strings.xml`, asset.
- Non riscrive il testo storico della v5.6; lo conserva e lo marca superato.
- Non dichiara inventario OK.
- Non dichiara il pacchetto fac-simile approvato per la v6.0.
- Non riscrive e non adatta i template fac-simile.
- Non autorizza sviluppo del client SMB nativo né della scansione Wi‑Fi. Prima di qualsiasi codice: adattamento e riapprovazione uno per uno dei fac-simile.
- Non unisce la PR.
- Non usa anteprime o sintesi al posto dei template di Renato.

Checkpoint di processo: la specifica vincolante resta la documentazione ufficiale e i template di Renato (form Immagine/Blocco). Per la v6.0 quei template confermati sono fac-simile, da riapprovare dopo adattamento. Questo handoff è un censimento di percorsi, non una nuova specifica di pagina e non un inventario di schermate.

---

## 6. Totali

| Sezione | Voci |
|---|---|
| A — preservare | 67 |
| B — non toccare | 178 |
| C — USB/CIFS (rimuovere / sostituire / storico) | 156 |
| Incongruenze di questo handoff | 22 (H-01 … H-22) |
