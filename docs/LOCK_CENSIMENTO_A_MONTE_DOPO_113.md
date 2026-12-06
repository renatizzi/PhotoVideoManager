# LOCK — Censimento a monte (dopo KO Caso 1 · 0.16.113)

**Stato:** in attesa OK Renato  
**Data:** 2026-12-06  
**Richiesta / test di riferimento:** prova `0.16.113-preview` Caso 1 · S25 (wipe)  
**Approvazione Renato:** in attesa  

**Blocco:** tornare all’idea originale — **censire a monte** il dispositivo della sede Catalogo e i dispositivi sorgente, **poi** Acquisisci. Niente altro micro-ciclo tip→CIFS→etichetta sbagliata.  
**Riferimenti:** `docs/reference/PVM_Piano_Migrazione_Censimento_Dispositivi_v1.pdf` · `docs/reference/PVM_Proposta_Acquisisci_Aggiungi_PC_CIFS_v1.pdf` · `docs/MATRICE_CASI_SEDE_SORGENTE_2026-12-06.md`

---

## Tabella LOCK

| # | Osservazione (Renato) | Risultato atteso (misurabile) | Fuori scope |
|---|----------------------|-------------------------------|-------------|
| 1 | PC C: / D: «disco non riconosciuto»; anche la vecchia cartella TEST non viene riconosciuta; stesso approccio di prima → circolo vizioso | (a) Esiste una fase **I miei dispositivi** (o equivalente) **prima** di Acquisisci dove si censisce il **PC** come dispositivo. (b) Ogni disco rilevante (C:, D:) è una **connessione** del PC censito, non un’etichetta euristica post-pick. (c) Da Acquisisci `+` → PC **già censito** → solo **Scegli cartella** sulla connessione nota; la fonte compare con nome/disco del profilo. (d) Prova wipe: dopo censimento PC+C:, pick su cartella TEST (o Users) → riga riconosciuta come quel PC, non Offline/NAS spurio. | Patch isolata su SafPathLabels; AGGIORNA da sede Offline 112 |
| 2 | NAS: OK solo se cartella già creata; KO se **nuovo** Disco di rete (CIFS non definito) | Due vie esplicite per NAS (e analoghe per PC): **(A) Connessione già in CIFS** → Scegli cartella. **(B) Disco/connessione nuova** → percorso guidato di **censimento** (stessa famiglia del Setup Catalogo per aprire CIFS una volta: assistente + Apri CIFS precompilato dove possibile + Salva profilo), **poi** Scegli cartella. Nessuna pagina CIFS vuota come unico passo. | SMB nativo in-app; redesign layout elenco Acquisisci |
| 3 | Per dischi collegati al PC e dischi di rete: se è un **nuovo** disco, «dobbiamo rifare lo stesso percorso del setup catalogo anche per i sorgenti» | Per **nuovo** PC-disco o **nuovo** NAS: il flusso di prima configurazione della connessione è **condiviso** (modulo unico riusato da Setup sede e da censimento sorgente), non un tip che rimanda a CIFS a mano. Dopo il salvataggio del profilo, Acquisisci non ripete quel percorso. | Rifare USB/script per ogni cartella foto sulla stessa share già censita |
| 4 | Tablet: KO — rimandare alla «soluzione del PC» non convince; servono le due situazioni (CIFS già ok vs da configurare) anche in quel contesto | (a) Il Tablet è un **profilo dispositivo** censito a monte (nome utente, es. «Tablet»). (b) Al primo censimento si sceglie **una volta** la **cartella di incontro** (su connessione PC già censita, NAS già censito, o Drive) — presentata come «dove il Tablet lascia le foto», non come «usa il flusso PC». (c) In Acquisisci `+` compare **Tablet** come voce di dispositivo; apre/riusa quella cartella di incontro. (d) Se la connessione sotto la cartella di incontro non esiste ancora → via **(B)** di `#2` prima, poi si lega al Tablet. | Peer Wi‑Fi / discovery LAN tra S25 e Tablet in v1 |
| 5 | Idea originale: censiamo a monte dispositivo Catalogo e dispositivi sorgenti, **poi** passiamo ad Acquisisci | Dopo Setup sede (Caso 1 = S25 OK già verificato): schermata/elenco **Dispositivi** mostra sede + sorgenti censite; **Acquisisci** aggiunge cartelle **solo** da dispositivi già in elenco (o avvia censimento nuovo da lì). Gate: non si chiede «riconosci il disco» solo dopo un pick SAF orfano. | Chiudere in questa tranche i Casi 2–4 sede; H1 Aggiorna |

---

## Note operative (agente)

- **Niente APK** finché Stato ≠ `approvato`.  
- Allineare implementazione a piano F2/F3 del censimento, non a nuovi tip in `StaticPageMocks`.  
- Commit: `fix(LOCK-N): …` · build dedicata solo a LOCK chiuso.  
- Guida test 1:1 su `#1`–`#5` con **wipe**.

## Esito test (dopo prova)

| # | OK / KO | Nota breve di Renato |
|---|---------|----------------------|
| 1 | | |
| 2 | | |
| 3 | | |
| 4 | | |
| 5 | | |
