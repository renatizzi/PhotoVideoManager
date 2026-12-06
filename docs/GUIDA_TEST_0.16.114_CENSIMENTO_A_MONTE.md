# 0.16.114 — Censimento a monte (fasi 1–4 + Ricollega)

**Versione:** `0.16.114-preview` (vc 155)  
**LOCK:** `docs/LOCK_CENSIMENTO_A_MONTE_DOPO_113.md` (`#1`–`#8`)  
**APK:** `/opt/cursor/artifacts/MediaManager-0.16.114-preview.apk`

---

## Scheda

| Campo | Valore |
|---|---|
| **Disinstallare?** | **Sì** — wipe MediaManager obbligatorio (reset Device Registry / sede). **Non** disinstallare CIFS Documents Provider. |
| **Dispositivo** | **Solo S25** (stesso della prova 113). |
| **Quante sessioni / ripetizioni** | **1 sessione**, ogni punto **1 volta** (punto 8 = un solo stress rete/CIFS). |
| **Cosa testare** | Punti **1–8** sotto (fasi 1→4, multi-disco, Tablet, Ricollega). |
| **Fuori scope** | Casi sede 2–4; AGGIORNA da 112 Offline; SMB nativo; peer Wi‑Fi S25↔Tablet; non diagnosticare tu — solo riscontro. |

---

## Punto 1 — Fase 1: sede Catalogo sul telefono

1. **Obiettivo:** sede su S25 OK (come Caso 1 già chiuso in 113).  
2. **Preparazione:** wipe fatto; installa `0.16.114-preview`.  
3. **Procedura:** Setup Catalogo → tieni Catalogo su **questo telefono** → completa e salva.  
4. **Atteso:** sede configurata Online / raggiungibile; nessuna richiesta di PC come sede.  
5. **KO:** Setup bloccato; sede Offline subito dopo salvataggio.  
6. **Riscontro:** `1: OK|KO — …`

## Punto 2 — Fase 2: censire PC C: e D: (root)

1. **Obiettivo:** due profili disco distinti; pick TEST sotto root = quel PC/disco.  
2. **Preparazione:** sul PC le share CIFS puntano alla **root** disco (`C:\`, `D:\`) se usi via B.  
3. **Procedura:** Configura → **I miei dispositivi** (oppure Acquisisci → + → I miei dispositivi) → **Aggiungi / aggiorna dispositivo** → PC → via A (CIFS già ok → Scegli cartella) o via B (apri CIFS, root, poi Scegli cartella). Ripeti per **C:** e **D:**. Poi da un profilo Scegli cartella su una sottocartella tipo `TEST`.  
4. **Atteso:** due righe PC (C: e D:); pick TEST etichettato come quel PC/disco, non NAS spurio.  
5. **KO:** un solo “PC” che collassa C/D; TEST → NAS / Offline / non riconosciuto.  
6. **Riscontro:** `2: OK|KO — …`

## Punto 3 — NAS: via A e/o via B

1. **Obiettivo:** NAS già in CIFS (A) vs nuovo Disco di rete (B).  
2. **Preparazione:** se puoi, prova entrambe; se una sola è praticabile, indica quale.  
3. **Procedura:** I miei dispositivi → Aggiungi → NAS. **A:** Scegli cartella sulla connessione esistente. **B:** Apri CIFS, crea connessione, poi Scegli cartella.  
4. **Atteso:** A senza pagina CIFS vuota obbligatoria; B una sola configurazione CIFS poi profilo.  
5. **KO:** A forza CIFS vuota; B non salva profilo / ripete Host ogni volta.  
6. **Riscontro:** `3: OK|KO — A=… B=…`

## Punto 4 — Secondo pick sulla stessa share

1. **Obiettivo:** non ripetere Host/User sulla stessa connessione.  
2. **Procedura:** con PC o NAS già censito, Scegli cartella su **altra** sottocartella della stessa root.  
3. **Atteso:** riuso profilo; niente nuova procedura CIFS.  
4. **KO:** riparte da Host/User/Password.  
5. **Riscontro:** `4: OK|KO — …`

## Punto 5 — Tablet = profilo + cartella di incontro

1. **Obiettivo:** voce Tablet dedicata (non solo «vai al PC»).  
2. **Procedura:** I miei dispositivi → Aggiungi → **Cartella di incontro Tablet** (scegli cartella su PC/NAS/locale). Poi Acquisisci → + → **Su un Tablet**.  
3. **Atteso:** riga Tablet in I miei dispositivi; in + compare Tablet / Scegli cartella su profilo noto.  
4. **KO:** solo tip «copia sul PC»; nessuna voce Tablet.  
5. **Riscontro:** `5: OK|KO — …`

## Punto 6 — Fase 3 gate → Fase 4 Acquisisci

1. **Obiettivo:** ordine 1→2→3→4.  
2. **Procedura:** con sede + almeno un dispositivo: in I miei dispositivi verifica «Primo censimento terminato» → **Vai ad Acquisisci**. Poi + → dispositivo già censito → Scegli cartella.  
3. **Atteso:** gate fase 3 visibile; Acquisisci parte da dispositivo noto.  
4. **KO:** nessun gate; + riparte «a freddo» senza elenco censiti.  
5. **Riscontro:** `6: OK|KO — …`

## Punto 7 — Root disco visibile in CIFS (via B)

1. **Obiettivo:** share = root → albero intero (non solo cartella Catalogo).  
2. **Procedura:** dopo censimento D: (o C:) via B, in CIFS apri quella connessione.  
3. **Atteso:** vedi più di una sola cartella Catalogo (es. Users, TEST, …).  
4. **KO:** solo una cartella stretta; root non navigabile.  
5. **Riscontro:** `7: OK|KO — …`

## Punto 8 — Stress H1/H2: Ricollega CIFS (obbligatorio)

1. **Obiettivo:** cambio IP **oppure** ricrea CIFS → Ricollega sullo **stesso** profilo.  
2. **Preparazione:** dopo punto 2 OK su almeno PC C: con cartella TEST raggiungibile.  
3. **Procedura:** (a) spegni/riaccendi Wi‑Fi o forza nuovo IP DHCP **oppure** ricrea la connessione in CIFS Documents Provider; (b) Configura → I miei dispositivi → sul profilo PC C: → **Ricollega CIFS** → Scegli cartella (nuova connessione / TEST); (c) Acquisisci → + → PC → stesso disco → Scegli cartella.  
4. **Atteso:** resta **una** riga PC C:; TEST di nuovo raggiungibile; niente secondo profilo gemello.  
5. **KO:** secondo PC creato; TEST Offline permanente; Ricollega assente/non funziona.  
6. **Riscontro:** `8: OK|KO — stress=IP|ricreaCIFS — …`

---

## Riscontro copia-incolla (invia così)

```
114 S25 wipe
1:
2:
3: A=  B=
4:
5:
6:
7:
8: stress=
```
