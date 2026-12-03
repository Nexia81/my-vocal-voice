# Compatibilità Android 0.8 — 3 dicembre 2026

## Problema e correzione

Il nuovo ChatGPT sposta il pulsante della modalità vocale dal campo di composizione all’intestazione e aggiunge una barra di navigazione inferiore. La 0.7 riconosceva il campo ma richiedeva ancora il pulsante vocale nella sua coda prima di aprire il microfono: la sessione restava quindi nella scelta della chat.

La 0.8 conserva il percorso precedente e riconosce anche il campo compatto editor / allegato / dettatura, invio o arresto. Richiede una conversazione identificata e un riferimento strutturale aggiuntivo: navigazione esterna 1x3 oppure un controllo vocale riconosciuto fuori dal campo. Supporta Invia che sostituisce la dettatura e continua a bloccare l’ascolto durante la generazione. Campi sconosciuti o ambigui non autorizzano l’invio.

Il filtro della diagnosi riconosce ora la seconda collezione di navigazione senza esporre contenuti delle conversazioni o nomi personalizzati. Player snapshot aggiunge layout, campo pronto, presenza di Invia e generazione attiva.

Il comando di navigazione di My vocal voice sospende il microfono e lascia scegliere progetto e chat manualmente. Nella nuova UI il percorso osservato è Altro → Progetti; aprire la conversazione e premere il microfono di My vocal voice.

Grafica, lingue, personalizzazioni, tempi della dettatura, controlli delle risposte e ciclo Read Aloud restano invariati. Il codice Java di produzione modificato riguarda NativeScreen, ScreenDescription e le informazioni diagnostiche di NativeCall.

## Verifiche

- Riprodotto il rifiuto della nuova struttura con il parser precedente.
- Superate 70 verifiche Android del parser su schermate controllate: struttura vecchia e nuova, inserimento e invio, bozze, generazione, Read Aloud nel footer, lettore audio e strutture da rifiutare.
- Superate sei prove del ciclo di ascolto con Android SpeechRecognizer e provider simulato, compresi avvio sul nuovo campo e ripresa dopo lettura conclusa. Le prove non registrano audio reale.
- Superate le prove della finestra: microfono, trascinamento, posizione salvata, navigazione e tocchi esterni.
- Verificate le 134 stringhe nelle quattro lingue, compilazione, firma e assenza delle fixture nell’APK di produzione.

Dopo l’installazione della 0.8 l’utente ha confermato il ripristino del funzionamento sul Samsung A55 con One UI 9. Questa conferma non equivale al collaudo di tutte le lingue, i formati di risposta o i dispositivi. Le fixture restano prove simulate e non sostituiscono ChatGPT reale.

La copia pubblica usa un’icona vettoriale neutra. Non include immagini personali, log diagnostici, APK o chiavi di firma.
