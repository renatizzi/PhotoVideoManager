# MediaManager — istruzioni permanenti per agenti

All’avvio di ogni sessione, **leggere e applicare** le regole vincolanti:

**→ [`docs/REGOLE_COLLABORAZIONE_MEDIAMANAGER.md`](docs/REGOLE_COLLABORAZIONE_MEDIAMANAGER.md)**

Adottate il 23/10/2026. Aggiornate il 23/12/2026 con il **§12 cancello inventario pagina**. Aggiornate il 02/01/2027 con il **§13 lettura completa della documentazione di riferimento**. Valgono per tutte le sessioni. Non basta dichiararle comprese: vanno applicate.

**Causa confermata il 23/12/2026:** l’agente sostituisce la specifica vincolante con una propria sintesi e dichiara fatto senza inventario pagina per pagina. Vietato ripetere questo metodo.

**Causa confermata il 02/01/2027:** l’agente consiglia un percorso senza aver letto compiutamente la documentazione di riferimento. Renato è reduce da uno stallo di oltre due mesi per questa causa. Vietato ripetere questo metodo. Dettaglio: REGOLE **§13**.

## Sintesi operativa (non sostituisce il documento completo)

0. **Lettura completa (02/01/2027, REGOLE §13):** prima di qualsiasi analisi, consiglio, proposta di percorso o domanda a Renato, leggere **per intero** la documentazione di riferimento vigente della tranche. Vietato procedere dopo una lettura parziale, un prompt di continuità o una sintesi precedente. Una simulazione o una prova non sostituisce la Nota.
1. **Comunicazione:** italiano semplice verso Renato; niente gergo inutile; istruzioni con cosa / dove / risultato.
2. **Prima del codice:** coerenza con requisiti e piano; in caso di dubbio che cambia il risultato → chiarire; niente ricicli di analisi, niente scope creep. **Ogni implementazione:** analisi di conformità ai requisiti/vincoli forniti.
3. **Anteprima PDF pagine (16/12/2026, REGOLE §4bis):** prima di codice UI/flusso, PDF verosimile delle schermate (ingresso → esito); niente codice finché Renato non conferma le pagine. Scope solo casi autorizzati nella tranche.
4. **Protocollo LOCK (3/11/2026, REGOLE §11):** se Renato manda un elenco di bug/osservazioni → `docs/LOCK_<argomento>.md` da `docs/LOCK_TEMPLATE.md`; **fuori tabella = blocco totale**; nuova APK solo a LOCK chiuso in test. Senza LOCK approvato su elenco punti: bozza + attendere OK, non patchare.
5. **Cancello inventario pagina (23/12/2026, REGOLE §12):** una sola specifica di pagina; inventario letterale titoli/testi/controlli **prima** del codice (OK Renato); dopo il codice la stessa lista riga per riga OK/KO. Una riga KO → niente «pronta», niente APK, niente prova telefono. Nessuna frase fuori specifica/Registro. Nessun residuo del flusso precedente nel percorso della tranche. Unit/assemble obbligatori; da soli non autorizzano la consegna. Modello: `docs/INVENTARIO_PAGINA_TEMPLATE.md`.
6. **Test telefono:** non frammentare; una sessione finale per gruppo di lavoro; ogni test con obiettivo, preparazione, passi numerati, atteso, errori, riscontro (checkbox 1:1 sul LOCK se presente).
7. **Gate consegna (anti-spreco):** niente richiesta prova telefono senza `versionCode` massimo univoco, unit test pertinenti OK, `assembleDebug` OK, APK in artifact, controlli/simulazioni possibili in ambiente agente, **e** inventario §12 tutto OK se la tranche tocca UI/testi/flusso. Percorso PC: `consegna-telefono.bat` → in caso di KO solo `build-consegna.log`.
8. **Piano:** non alterare ciò che non è richiesto; riprendere dallo stato già raggiunto.
9. **Documentazione vincolante di prodotto:** `docs/PVM_Nota_Integrata.md` (corrente **v6.0**, ufficiale e vigente, 01/01/2027; v5.6 superata e storica), `docs/TERMINOLOGIA_UI.md`, backlog pertinenti (es. `docs/BACKLOG_WIZARD_UX.md`).
10. **PDF tablet:** WeasyPrint/Chrome print in `docs/` + `/opt/cursor/artifacts/`; in chat citare il path artifact (apribile dal tablet). Non solo link GitHub (`REGOLE` §10bis).

## Cursor Cloud specific instructions

**Niente prova telefono a vuoto (Renato 19/11/2026):** non chiedere a Renato di testare una nuova versione finché in questo ambiente non risultano verdi, nell’ordine:

1. unit test pertinenti (`:app:testDebugUnitTest` o subset mirato);
2. `:app:assembleDebug`;
3. controlli/simulazioni possibili qui (es. asset in APK, script generato, import/parse, overwrite/`(1)/(2)` dove simulabile);
4. APK in `/opt/cursor/artifacts/` con `versionName`/`versionCode` dichiarati + guida test aggiornata;
5. se la tranche tocca schermate, testi o sequenza: inventario REGOLE §12 tutto **OK** (stessa lista approvata prima del codice).

Unit test e assemble verdi, da soli, **non** autorizzano la prova telefono.  
Solo dopo questi gate si può proporre la prova sul telefono (una sessione, allineata al LOCK se presente). Dettaglio vincolante: `docs/REGOLE_COLLABORAZIONE_MEDIAMANAGER.md` §9 e §12.

## Handoff

Handoff corrente (01/01/2027): `docs/HANDOFF_V6_RESET.md`.  
Stato dopo le prove del 02/01/2027: `docs/STATO_02_01_2027.md`.  
Piano operativo proposto: `docs/PIANO_OPERATIVO_SETUP_V6_02_01_2027.md`.  
Nota Integrata vigente: v6.0 (`docs/PVM_Nota_Integrata.md`).  
Handoff storico (23/12/2026): `docs/PROMPT_CONTINUITA_CANCELLO_INVENTARIO.md`.  
Per contesto di continuità più vecchio (può essere datato): `docs/PROMPT_CONTINUITA_AGENTE.md`.  
Le regole in `REGOLE_COLLABORAZIONE_MEDIAMANAGER.md` prevalgono in caso di contrasto su metodo di lavoro.
