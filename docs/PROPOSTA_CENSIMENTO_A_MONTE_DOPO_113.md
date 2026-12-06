# Proposta — Censimento a monte (dopo KO 0.16.113)

**Stato:** LOCK approvato · implementazione in `0.16.114-preview` (guida `docs/GUIDA_TEST_0.16.114_CENSIMENTO_A_MONTE.md`)  
**Data:** 6/12/2026 (Europe/Rome) · aggiornata con flusso a 4 fasi + root disco + analisi IP/TEST  
**Perché:** Caso 1 ha chiuso la sede telefono (OK) ma PC C:/D: e riconoscimento TEST restano KO. Renato chiede l’idea originale + fasi operative chiare.

---

## 1. Flusso operativo obbligatorio (4 fasi)

| Fase | Domanda / esito | Cosa si fa |
|---|---|---|
| **1** | Dove vuoi tenere il Catalogo? | Setup sede (W1–W4). Caso 1 = S25 già OK in 113. |
| **2** | Dove hai le foto da portare nel Catalogo? | Censimento **dispositivi sorgente** (PC con dischi, NAS, Cloud, Tablet…). Per ogni **nuovo disco**: condivisione **dalla root** del disco (intero albero visibile in CIFS), poi salvataggio profilo. |
| **3** | Primo censimento terminato | Riepilogo: sede + dispositivi/connessioni censiti. Gate esplicito «vai ad Acquisisci». |
| **4** | Acquisisci | `+` sceglie un **dispositivo già censito** → Scegli cartella (sotto-albero). Niente riconoscimento «a freddo» da pick SAF orfano. |

```
[1 Sede Catalogo] → [2 Sorgenti / dispositivi] → [3 Primo censimento OK] → [4 Acquisisci]
```

---

## 2. Nuovo dispositivo dopo il primo censimento — decisione

| Opzione | Valutazione |
|---|---|
| A — Stessa filiera della fase 2, ingresso dedicato «Aggiungi dispositivo» | **Scelta consigliata** |
| B — Wizard ad hoc separato (come oggi Setup Catalogo vs Acquisisci+) | No: è la doppia verità che ha generato il circolo vizioso |
| C — Solo tip dentro Acquisisci `+` | No: già fallito in 113 |

**Scelta agente:** come il Catalogo ha un ingresso dedicato (Setup) ma **un solo modello sede**, i dispositivi sorgente hanno ingresso dedicato **«Aggiungi / aggiorna dispositivo»** che **riusa la fase 2** (vie A/B), non un secondo prodotto.  
Dopo il primo censimento, da fase 3 o da Configura: *Aggiungi dispositivo* → stessa filiera della fase 2 → torna al riepilogo → Acquisisci resta fase 4.

---

## 3. Due vie (invariate, obbligatorie)

| Via | Quando | Flusso |
|---|---|---|
| **A** | Connessione **già** in CIFS Documents Provider | Scegli cartella (idealmente URI iniziale) → bind al profilo |
| **B** | **Nuovo** disco PC o **nuovo** Disco di rete | Modulo condiviso di prima configurazione (stessa famiglia Setup Catalogo: assistente → CIFS una volta → salva profilo) → Scegli cartella |

**Root disco (vincolo Renato):** in via **B** per PC (e analogo NAS se applicabile) la share SMB punta alla **radice del disco** (`C:\`, `D:\`, …), non solo a `C:\TEST`. Così in CIFS si vede l’albero intero; `TEST` / `Users\…` sono cartelle sotto la root, non connessioni separate «da indovinare».

(Lo script sede Catalogo **già** condivide `ShareRoot` = radice disco; il censimento sorgenti deve **imporre la stessa regola**, anche quando si aggiunge solo una fonte.)

---

## 4. Tablet

Profilo dispositivo + **cartella di incontro** (etichetta Tablet) su una connessione root già censita o da creare (via B). In Acquisisci la voce è **Tablet**, non «vai al PC».

---

## 5. Perché `C:\TEST` «prima ok» oggi non è riconosciuto — verifica codice

### Cosa fa oggi MediaManager

| Pezzo | Comportamento |
|---|---|
| Identità CIFS in registry | `rootKey` = `authority\|uuid` del **documentId** CIFS Documents Provider (`SafPathLabels.cifsConnectionRootKey`) — **non** contiene l’IP |
| Tree sede / fonte | `treeUri` SAF persistita (prefs sede, `lastTreeUri` profilo) |
| Online/Offline sede | Probe lettura/scrittura sul **treeUri** corrente |
| Riconoscimento UI | Spesso etichette da path/share (`SafPathLabels`) + registry passivo, non «stesso PC logico» |

### Cosa succede se cambia l’IP del PC

1. La connessione in **CIFS Documents Provider** (app terza) è tipicamente legata a `smb://IP:445/Share`.  
2. Se l’IP cambia, quella connessione **rompe** o l’utente ne **ricrea** una nuova.  
3. La ricreazione genera un **nuovo UUID** documentId → **nuovo `rootKey`**.  
4. MediaManager tiene ancora il vecchio `treeUri` / `rootKey` → la vecchia cartella TEST **non matcha** il profilo, il probe sede fallisce (**Offline**), e un nuovo pick sembra «un altro disco».  

Quindi il sospetto Renato è **fondato sul meccanismo reale**: non è che TEST sia sparito dal PC; è che **l’identità tecnica (UUID CIFS / treeUri) non sopravvive al cambio IP**, mentre noi trattavamo quella identità come stabile.

### Cosa deve fare il censimento a monte (mitigazione)

1. **Identità logica** del dispositivo/disco: es. nome PC + lettera disco + nome share (e/o account), **non** l’IP.  
2. **Host/IP** = attributo di connessione **aggiornabile** (via B / «Aggiorna connessione») senza creare un secondo PC.  
3. Alla riapertura: se `treeUri` morto ma profilo logico c’è → via **A′**: «Ricollega CIFS» (stesso profilo, nuovo UUID) → ripristina `lastTreeUri`/`rootKey` tecnici.  
4. Wipe MediaManager azzera il registry app ma **non** le connessioni CIFS: va gestito esplicitamente in fase 2 (elenco connessioni CIFS esistenti vs nuove).

---

## 6. Cosa non rifare

- Tip «apri CIFS» senza profilo.  
- Euristiche path come unica verità.  
- Peer Wi‑Fi S25↔Tablet in v1.  
- Condividere solo `C:\NomeCatalogo` come unica share se l’obiettivo è vedere tutto l’albero (salvo fallback già nello script sede).

---

## 7. Ordine dopo OK LOCK

1. Implementare fasi 1–4 + ingresso «Aggiungi dispositivo» = fase 2.  
2. Via A/B + root disco + identità logica ≠ IP.  
3. Tablet come profilo + cartella di incontro.  
4. Una APK wipe + guida 1:1 sul LOCK.
