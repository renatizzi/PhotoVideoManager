# Fac-simile 6 — Messaggi UI v6.0 (proposta, non approvata)

**PDF (lettura tablet):** `docs/MESSAGGI_UI_V6_PROPOSTA.pdf` · `/opt/cursor/artifacts/MESSAGGI_UI_V6_PROPOSTA.pdf`

**Originale preservato, non sostituito:** `docs/MESSAGGI_UI.md`  
L’originale è un inventario da `strings.xml` a 0.16.16. I testi USB/CIFS più recenti stanno anche in `strings.xml` dell’app attuale. Questa copia non modifica l’app.

1 gennaio 2027. Inventario non OK. Nessun codice.

## A. Cosa resta

Restano i messaggi dell’originale che non riguardano PC, NAS, USB, CIFS o Disco di rete come ponte esterno. Restano Home, Catalogo, Acquisisci caso A, Importa, Cestino, Pulisci, Cloud.

## B. Righe dell’originale sul percorso PC da non riusare così come sono

Nell’originale, Acquisisci da PC dice ancora che l’app non elenca da sola i PC e che bisogna passare da Disco di rete.

| Chiave originale | Trattamento v6.0 |
|---|---|
| `acquisisci_da_pc_help_body` | Non riusare: parla di Gestione file / Samba e Disco di rete. |
| `acquisisci_da_pc_note` | Non riusare: dice che l’app non elenca da sola i PC. In v6.0 l’app cerca PC e NAS sulla Wi‑Fi. |
| `acquisisci_da_pc_step3` | Non riusare: apre Disco di rete. |
| `acquisisci_da_pc_rete` | Da rivedere: l’ingresso può restare, il percorso interno cambia. |
| `adapter_smb` | Oggi: «Tipo: rete / NAS (in arrivo)». In v6.0 l’accesso di rete è previsto. Testo nuovo in bozza sotto. |

I testi USB / CIFS / DATI_CIFS presenti in `strings.xml` e assenti da questo inventario 0.16.16 escono dal percorso utente v6.0. Restano nell’app finché non parte il codice.

## C. Bozze per Setup e Acquisisci PC/NAS

Da approvare in prova telefono. Non sono approvate.

- Titolo passo 1 PC: `Scegli il PC`
- Titolo passo 1 NAS: `Scegli il disco di rete / NAS`
- Titolo passo 2: `Accesso al PC` / `Accesso al NAS`
- Titolo passo 3: `Scegli la cartella del Catalogo`
- Titolo passo 4: `Conferma sede Catalogo`
- Campo: `Se il PC non compare: indirizzo IP o nome` (stesso schema per il NAS)
- Errori e cartella mancante: vedi Registro proposto, sezione C
- Impostazioni fonte: `Dimentica credenziali / Disconnetti`
- Tipo fonte rete, bozza: `Tipo: rete / NAS`

Guida sempre visibile: `L'intera guida può essere stampata qui [stampa]`

Nelle schermate utente non compaiono SMBJ, NsdManager, porta 445, CIFS, DATI_CIFS, script.

## D. Acquisisci

Restano elenco Fonti, CONFERMA, Importa. Escono «Apri CIFS» e i passi che mandano all’app esterna. Per aggiungere una cartella PC o NAS si riusa lo stesso accesso: dispositivo, utente e password se serve, elenco cartelle.
