# My vocal voice — Android 0.12

Conversazione a mani libere nella app ufficiale ChatGPT, usando il suo comando **Leggi ad alta voce**. Variante Android derivata da [Black Bubble di Sin & Sarah](https://github.com/sinxsarah/black-bubble), con licenza MIT.

Questa repository contiene **sorgenti, test e istruzioni**. Non contiene foto personali, schermate delle conversazioni, diagnosi, APK o chiavi di firma. L’icona pubblica è un vettore neutro; ciascuno può scegliere la propria foto nell’app.

## Stato della versione

Il 4 dicembre 2026 l’utente ha confermato il funzionamento della **0.12** sul Samsung A55 con One UI 9, compreso il rispetto della pausa selezionata di **cinque secondi**.

La versione aggiunge il selettore persistente **2–15 secondi**, corregge il rinnovo continuo dell’attesa nei tentativi del riconoscitore senza nuove parole e la perdita di focus all’apertura dell’ingranaggio durante la chiamata. Mantiene il riconoscimento della vecchia e della nuova interfaccia ChatGPT, la gestione Bluetooth e le personalizzazioni.

Sono stati riferiti anche Read Aloud con Writing Block e almeno un ciclo completo con Bluetooth. Questi riscontri non certificano ogni formato, servizio vocale, modello di cuffie o durata della dettatura. La misura del silenzio acustico reale resta distinta dalla politica attuale basata sui risultati del riconoscitore.

[Modifiche e verifiche della 0.12](docs/VERIFICA_0.12.md). Le versioni 0.9 e 0.11 non sono i riferimenti da usare.

## Funzioni

- Dettatura, invio dopo una pausa e lettura con la voce nativa di ChatGPT.
- Pausa configurabile da 2 a 15 secondi, passo 1, salvata sul dispositivo. Il valore iniziale è 5 soltanto senza una scelta precedente.
- Ripresa del microfono e comando di recupero manuale.
- Navigazione nei progetti e nelle chat esistenti, finestra trascinabile.
- Foto inquadrabile o sfera, animazioni e temi personalizzabili.
- Interfaccia e riconoscimento delle etichette IT/EN/FR/ES.

## Da dove iniziare

1. Scarica i sorgenti con **Code → Download ZIP**, oppure clona la repository.
2. Segui [Compilazione](docs/COMPILAZIONE_IT.md) per generare il tuo APK.
3. Segui [Installazione e primo utilizzo](docs/INSTALLAZIONE_IT.md), comprese le sezioni Accessibilità e Play Protect quando applicabili.

La compilazione genera una chiave locale sul tuo computer. **La chiave privata della distribuzione personale non è inclusa**: un APK firmato con una nuova chiave non aggiorna un’installazione firmata diversamente. Conserva la versione funzionante già installata e non disinstallarla per fare prove.

## Accesso e dati

L’app richiede microfono e Accessibilità per controllare la app ufficiale ChatGPT. I messaggi dettati vengono inviati automaticamente dopo la pausa impostata. Il progetto non aggiunge una propria API o un servizio a pagamento. Se il riconoscimento sul dispositivo non è disponibile, viene chiesto il consenso per il servizio vocale del telefono, che può avere un comportamento diverso.

Progetto indipendente, non approvato né supportato da OpenAI. [Origine e licenze](docs/ORIGINE.md) · [Test](android/tests/README.md).
