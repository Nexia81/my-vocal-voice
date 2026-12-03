# My vocal voice — Android 0.10

Conversazione a mani libere nella app ufficiale ChatGPT, usando il suo comando **Leggi ad alta voce**. Variante Android derivata da [Black Bubble di Sin & Sarah](https://github.com/sinxsarah/black-bubble), con licenza MIT.

Questa repository contiene **sorgenti, test e istruzioni**. Non contiene foto personali, schermate delle conversazioni, diagnosi, APK o chiavi di firma. L’icona pubblica è un vettore neutro; ciascuno può scegliere la propria foto nell’app.

## Stato della versione

La 0.10 è stata confermata nuovamente funzionante dall’utente sul Samsung A55 con One UI 9 il 3 dicembre 2026. Corregge il blocco di invio della 0.9 durante i tentativi silenziosi del riconoscitore e conserva il menu Impostazioni riordinato. Include la gestione temporanea del percorso Bluetooth per l’ascolto.

Mantiene il riconoscimento sia della nuova interfaccia ChatGPT (campo compatto, modalità vocale nell’intestazione e navigazione inferiore) sia della struttura precedente. Foto, temi e ciclo di lettura restano disponibili. La conferma d’uso non è un collaudo di tutti i dispositivi, servizi vocali o modelli di cuffie.

[Modifiche e verifiche della 0.10](docs/VERIFICA_0.10.md). La 0.9 non è raccomandata per il blocco introdotto nella dettatura.

## Funzioni

- Dettatura, invio dopo una pausa e lettura con la voce nativa di ChatGPT.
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
