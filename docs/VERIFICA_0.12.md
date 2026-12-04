# Versione 0.12 — 4 dicembre 2026

## Conferma d’uso

L’utente conferma il funzionamento della 0.12 e il rispetto della pausa selezionata di cinque secondi sul Samsung A55 con One UI 9. È inoltre riferita la lettura automatica con Writing Block e almeno un ciclo completo Bluetooth. Non estendere i riscontri a ogni formato, lingua, dispositivo, cuffia o durata di dettatura.

## Pausa modificabile

Impostazioni → Conversazione → Pausa prima dell’invio offre un selettore 2–15 secondi, passo 1, con valore visibile e spiegazione. SharedPreferences conserva la scelta. Il valore iniziale è 5 soltanto senza una preferenza salvata; le scelte precedenti restano valide. Il ciclo della chiamata rilegge la preferenza e adegua la scadenza senza ricompilare né reinstallare.

## Correzione dell’attesa infinita

La 0.11 poteva rinnovare la scadenza quando il riconoscitore segnalava inizio/fine del parlato ma terminava senza nuove parole. Con tentativi vuoti più brevi della pausa, il messaggio già trascritto non arrivava alla preparazione automatica della bozza.

La 0.12 conserva la scadenza nei tentativi senza parole nuove. Un nuovo finale riconosciuto imposta ancora la pausa; un inizio del parlato o un parziale continua a bloccare l’invio mentre si attende il risultato. Non viene introdotto un invio direttamente da onError, né rimosso il requisito del microfono pronto. I parziali non risolti restano recuperabili.

## Correzione dell’ingranaggio

La finestra delle impostazioni durante la chiamata era focusabile e poteva togliere il focus a ChatGPT, facendo terminare la sessione. Il dialogo ora usa FLAG_NOT_FOCUSABLE e callback legati alla propria istanza. Apertura e Chiudi conservano la chiamata. Le verifiche della finestra autenticata ChatGPT restano attive; la voce esplicita delle impostazioni complete continua a terminare la chiamata come indicato dal nome.

## Diagnosi e limiti

Speech timeline registra in memoria timestamp monotoni, generazione, stati del riconoscitore/audio, callback, tentativi, timeout e passaggi a bozza/invio/esito. È limitata a 256 eventi ed esportabile con Salva diagnosi. Non registra audio, parole, nomi o indirizzi delle cuffie.

La politica attuale usa i risultati del riconoscitore. La conferma dei cinque secondi non dimostra l’implementazione di un rilevatore di silenzio acustico reale. RMS è registrato come livello sonoro non classificato; assenza di callback e NO_MATCH non vengono dichiarati prove acustiche del silenzio. Riconoscimento continuo, rumore, interruzioni durante lunghi discorsi e supporto effettivo dei timeout sul dispositivo restano aspetti da approfondire con tracce e collaudo.

## Prove automatiche

I difetti del menu e dei tentativi vuoti sono riprodotti sulla 0.11 e i rispettivi test passano dopo la correzione. Passano inoltre ripresa del parlato, NO_MATCH senza attività, modifiche della soglia in corso, timeline senza parole e le sei prove precedenti del ciclo audio/microfono. Verificati 107 controlli Android su parser/accumulo/preferenze e copertura delle 152 stringhe nelle quattro lingue. Sono verificati anche incremento del selettore e persistenza dopo riavvio del processo.

Le fixture usano un RecognitionService controllato: non sostituiscono le prove sul telefono. Routing Bluetooth, parser, lettura, foto, temi e grafica della chiamata sono conservati. La copia pubblica usa un’icona vettoriale neutra e non contiene foto personali, log diagnostici, APK o chiavi di firma.
