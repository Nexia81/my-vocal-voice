# Versione 0.10 — 3 dicembre 2026

## Risultato

Dopo l’installazione della 0.10, l’utente conferma che l’app funziona e ne richiede la pubblicazione. Il riscontro riguarda il Samsung A55 con One UI 9; non certifica ogni lingua, formato di risposta, servizio vocale o modello di cuffie.

## Correzione del blocco

La 0.9 richiedeva che il riconoscitore successivo restasse pronto continuativamente per l’intera pausa selezionata prima di permettere l’invio. Se il servizio terminava i tentativi silenziosi con NO_MATCH prima della scadenza, quel requisito non era mai soddisfatto: il testo già riconosciuto restava raccolto e il microfono veniva continuamente riavviato.

La 0.10 elimina questa finestra continua dopo onReady. L’invio richiede un microfono pronto, nessun risultato ancora atteso e la scadenza della pausa dalla dettatura. Rimane la pausa completa dal risultato finale; un nuovo inizio del parlato o un risultato parziale continua a bloccare l’invio. I tentativi vuoti senza nuova attività non impongono un’altra intera pausa dopo ogni riavvio.

## Altre modifiche dalla 0.8

- Impostazioni riordinate in Personalizzazione, Conversazione e Assistenza, con istruzioni, pausa e privacy in pagine dedicate; menu flottante con lo stesso stile.
- Gestione temporanea del percorso Bluetooth classico/BLE durante la dettatura, con attesa della selezione e rilascio prima della lettura. Cuffie con cavo/USB e modalità occupate restano alla gestione del sistema. Non vengono forzati uscita multimediale di ChatGPT o volumi.
- Permesso normale MODIFY_AUDIO_SETTINGS per la gestione audio.
- Diagnosi con stato del percorso, tipi dei dispositivi, contatori dei callback e numero di caratteri raccolti. Le nuove informazioni non includono il testo dettato né nomi o indirizzi delle cuffie.
- Conservati parser per vecchia e nuova UI ChatGPT, ciclo Read Aloud, lingue IT/EN/FR/ES e personalizzazioni dell’avatar.

## Verifiche

Il test Android con NO_MATCH ripetuto fallisce sulla 0.9 e passa dopo la correzione: la bozza progredisce senza ascolto infinito. Passano anche la continuazione del parlato oltre la scadenza precedente senza invio prematuro e le sei prove precedenti di recupero del microfono e del lettore nelle strutture vecchia e nuova.

Passano 28 controlli di recupero/scadenze, 26 controlli del percorso audio simulato e la verifica delle 149 stringhe nelle quattro lingue. Le prove vocali usano i callback Android con un RecognitionService simulato, senza registrare audio reale. Non sostituiscono il collaudo con cuffie fisiche.

La copia pubblica usa un’icona vettoriale neutra. Non include immagini personali, log diagnostici, APK o chiavi di firma. La 0.9 non è raccomandata.
