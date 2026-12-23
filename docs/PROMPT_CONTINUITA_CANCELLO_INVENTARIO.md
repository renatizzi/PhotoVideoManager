# Prompt di continuità — cancello inventario pagina

**Data:** 23 dicembre 2026 (Europe/Rome)  
**Uso:** primo messaggio di una **nuova** sessione, un solo agente.  
**PDF (lettura tablet):** `docs/PROMPT_CONTINUITA_CANCELLO_INVENTARIO.pdf` · `/opt/cursor/artifacts/PROMPT_CONTINUITA_CANCELLO_INVENTARIO.pdf`

Incolla questo intero documento come primo messaggio. Non spezzare in più agenti.

---

## Perché si apre una sessione nuova

La sessione precedente è lunga e già riassunta.  
La causa del fermo, confermata da Renato il 23/12/2026: l’agente sostituisce la specifica vincolante con una propria sintesi e dichiara fatto senza inventario pagina per pagina.

Una sessione nuova, da sola, non basta. Vale solo con il cancello sotto.

---

## Regole da leggere per prime

1. `AGENTS.md`
2. `docs/REGOLE_COLLABORAZIONE_MEDIAMANAGER.md` — in particolare **§4bis, §9, §11, §12**
3. `docs/INVENTARIO_PAGINA_TEMPLATE.md`
4. `docs/fase2-setup/ESAME_CAUSE_DISALLINEAMENTO_SISTEMATICO.md`

---

## Cancello (obbligatorio)

1. Una sola specifica di pagina per la tranche (PPTX o PDF approvato).
2. Prima del codice: inventario letterale di titoli, testi, controlli. Codice solo dopo OK di Renato.
3. Dopo il codice: stessa lista, riga per riga, OK/KO.
4. Se una riga è KO: niente «pronta», niente APK, niente prova telefono.
5. Nessuna frase fuori specifica o fuori Registro.
6. Nel percorso della tranche non restano pagine o testi del flusso precedente.
7. Unit test e assemble restano obbligatori. Da soli non autorizzano la consegna.

---

## Stato prodotto (23/12/2026)

- App: MediaManager. Candidato non conforme: **0.16.119-preview / versionCode 160** (casi A/B). Conformità del 16/12 dichiarata OK: **ritrattata**, verdetto KO.
- Scope aperto: **solo caso A**, ciclo intero (primo Acquisisci → Setup prima acquisizione → sede SAF → registra Fonte locale → riepilogo → Acquisisci → Home).
- Codice APK 160: branch `cursor/fix-setup-casi-ab-saf-9753`.
- Proposta / anteprima / LOCK caso A già scritti su `cursor/proposta-caso-a-ciclo-9753`. **Non implementarli** finché Renato non riapre quel riesame e non approva inventario + pagine.
- Vietato dichiarare fatto sulla sola build verde.

---

## Primo compito della nuova sessione

Nessun codice. Nessuna APK.

1. Confermare di aver letto regole §12 e causa.
2. Attendere che Renato dica se riesaminare le pagine del caso A.
3. Se autorizza il riesame: inventario `docs/INVENTARIO_SETUP_CASO_A.md` dalla specifica approvata, PDF tablet, poi stop fino all’OK.
