# Proposta — Censimento a monte (dopo KO 0.16.113)

**Stato:** in attesa OK sulla tabella in `docs/LOCK_CENSIMENTO_A_MONTE_DOPO_113.md`  
**Data:** 6/12/2026 (Europe/Rome)  
**Perché:** Caso 1 ha chiuso la sede telefono (OK) ma PC C:/D: e riconoscimento TEST restano KO con lo stesso schema tip→CIFS. Renato chiede di recuperare l’idea originale.

---

## 1. Cosa non rifare

- Nuovi tip «apri CIFS» / «le foto sono sul PC» senza profilo stabile.  
- Euristiche path (`C:\…`, `MediaManager(sda1)`) come unica verità.  
- Peer Wi‑Fi S25↔Tablet in v1.

---

## 2. Modello (scelta agente, allineata al piano F0–F4)

```
Setup sede Catalogo (già OK per Caso 1 = S25)
        ↓
I miei dispositivi  ← censimento a monte
  · sede (S25)
  · PC (connessioni: share C:, share D:, …)
  · NAS (connessioni)
  · Cloud
  · Tablet (cartella di incontro legata a una connessione sopra)
        ↓
Acquisisci → + → scegli dispositivo GIÀ censito → Scegli cartella
```

| Situazione | Flusso |
|---|---|
| **A — Connessione già in CIFS** | Dispositivo noto → **Scegli cartella** (URI iniziale se c’è) |
| **B — Disco / connessione nuova** | Stesso **modulo di prima configurazione** usato dal Setup Catalogo (assistente → CIFS una volta → salva profilo) → poi Scegli cartella. Vale per dischi PC e per nuovi Dischi di rete |

Sede ≠ sorgente resta: si censisce il **dispositivo**; l’uso (sede vs fonte) è una scelta successiva sulla cartella.

---

## 3. Tablet (alternativa più onesta)

Non «usa il flusso PC».  
Si censisce **Tablet** come dispositivo; alla prima volta si definisce la **cartella di incontro** (etichetta del Tablet) su una connessione già esistente o da creare (via B).  
In Acquisisci la voce è **Tablet**, non un rimando al PC.

---

## 4. Ordine dopo OK LOCK

1. Implementare `#5` + `#1`–`#3` (Dispositivi + due vie PC/NAS).  
2. `#4` Tablet come profilo + cartella di incontro.  
3. Una APK wipe + guida 1:1 sul LOCK.  
4. Solo dopo: ripresa matrice Caso 1 sorgenti / Caso 2 sede PC.
