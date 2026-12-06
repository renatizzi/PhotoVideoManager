# 0.16.114 — Censimento a monte (fasi 1–4 + Ricollega)

**Versione:** `0.16.114-preview` (vc 155)  
**LOCK:** `docs/LOCK_CENSIMENTO_A_MONTE_DOPO_113.md` (`#1`–`#8`)  
**Prova:** **wipe** MediaManager + stress rete/CIFS (H1/H2)

APK: `/opt/cursor/artifacts/MediaManager-0.16.114-preview.apk`

---

## Precondizioni

1. Disinstalla MediaManager (wipe prefs registry).  
2. CIFS Documents Provider resta installato (connessioni possono restare).  
3. PC raggiungibile in LAN; per via B: share **root disco** (`C:\`, `D:\`).  
4. Compila la tabella esito sul LOCK dopo la prova.

---

## Flusso obbligatorio (4 fasi)

| Fase | Dove | Cosa verificare |
|------|------|-----------------|
| **1** | Setup Catalogo | Sede telefono (Caso 1) o come da matrice — sede OK |
| **2** | Configura → **I miei dispositivi** (o Acquisisci → + → I miei dispositivi) | Aggiungi PC C: e/o D: (root), NAS, Tablet (cartella di incontro). Ogni disco PC = riga distinta |
| **3** | Stessa schermata | Compare «Primo censimento terminato» → **Vai ad Acquisisci** |
| **4** | Acquisisci → + | Scegli dispositivo **già censito** → Scegli cartella (sotto-albero). Multi-disco: picker «Quale disco PC?» |

---

## Casi LOCK (1:1)

| # | Azione | OK se |
|---|--------|-------|
| 1 | Censire C: e D:; pick cartella TEST sotto root | Riga = quel PC/disco; non NAS spurio / Offline per etichetta |
| 2 | NAS già in CIFS (A) vs nuovo Disco di rete (B) | A → Scegli cartella; B → CIFS una volta → profilo → cartella |
| 3 | Secondo pick sotto stessa share | Non ripete Host/User; riusa profilo |
| 4 | Tablet: cartella di incontro | Voce **Tablet** in + e in I miei dispositivi |
| 5 | Ordine 1→2→3→4 | Gate fase 3 prima di Acquisisci “felice” |
| 6 | Dopo fase 3: **Aggiungi / aggiorna dispositivo** | Stessa filiera fase 2 (Configura o +) |
| 7 | Via B: share = root disco | In CIFS si vede più di una sola cartella Catalogo |
| 8 | Cambia IP **oppure** ricrea connessione CIFS → **Ricollega CIFS** sul profilo | Stesso logicalKey; TEST di nuovo raggiungibile; **niente** secondo profilo |

---

## Stress anti-sorpresa (obbligatorio in questa sessione)

1. Dopo fase 2 OK su PC C:: spegni/riaccendi Wi‑Fi o cambia rete DHCP (nuovo IP).  
2. Se CIFS è morto: ricrea connessione in CIFS Documents Provider.  
3. In **I miei dispositivi** → **Ricollega CIFS** sul profilo esistente → Scegli cartella.  
4. **OK** se resta **una** riga PC C: e Acquisisci apre ancora TEST.

---

## Fuori scope (non segnalare come KO di questa build)

- SMB nativo in-app  
- Peer Wi‑Fi S25↔Tablet  
- Casi sede 2–4 della matrice (altra tranche)
