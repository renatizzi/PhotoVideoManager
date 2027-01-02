# LOCK — simulazione Setup PC

**Stato:** approvato, punto 1 aperto  
**Data:** 2027-01-02  
**Richiesta / test di riferimento:** prova tablet e telefono del 02/01/2027 sulla simulazione pubblicata  
**Approvazione Renato:** 02/01/2027, «Ok»

| # | Osservazione (Renato) | Risultato atteso (misurabile) | Fuori scope |
|---|----------------------|-------------------------------|-------------|
| 1 | Dopo aver premuto su il PC è acceso non vedo il PC trovato sulla rete ma il nome preimpostato di PC-STUDIO | Dopo «Il PC è acceso» compare il PC trovato sulla rete, non il nome preimpostato PC-STUDIO. | App Android, APK, NAS, codice reale di creazione utenti Windows, condivisione dell’intero PC. |
| 2 | Dopo aver selezionato PC-STUDIO viene visualizzata la pagina di Prepara il PC con l'indirizzo 192.168.1.24 | Sulla pagina «Prepara il PC» l’indirizzo mostrato è quello raggiungibile dal PC di casa, non l’indirizzo di esempio 192.168.1.24. | Come riga 1. |
| 3 | Se l'ip lo copio sul browser (chrome) del PC non succede nulla (impossibile raggiungere il sito) | Se l’indirizzo mostrato si apre in Chrome sul PC, la pagina risponde. | Come riga 1. |

## Note operative (agente)

- Prima del codice: se Stato ≠ `approvato`, chiedere OK su questa tabella.
- FIX: solo righe `#N`; commit preferiti `fix(LOCK-N): …`.
- PROVA: guida test con gli stessi `#N`; nuova APK solo a checklist LOCK completa (REGOLE §11).
- Chiusura: Renato conferma OK per riga o elenco residuale.

## Esito test (dopo prova)

| # | OK / KO | Nota breve di Renato |
|---|---------|----------------------|
| 1 | KO | 02/01/2027: resta aperto. Il PC trovato sulla rete non compare. |
| 2 | OK | 02/01/2027: Ok sui tre punti letti dalle foto. |
| 3 | OK | 02/01/2027: Ok sui tre punti letti dalle foto. |
