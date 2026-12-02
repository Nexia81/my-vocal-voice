# My vocal voice — Android 0.7

Conversazione a mani libere nella app ufficiale ChatGPT, usando il suo comando **Leggi ad alta voce**. Variante Android derivata da [Black Bubble di Sin & Sarah](https://github.com/sinxsarah/black-bubble), con licenza MIT.

Questa repository contiene **sorgenti, test e istruzioni**. Non contiene foto personali, schermate delle conversazioni, diagnosi, APK o chiavi di firma. L’icona pubblica è un vettore neutro; ciascuno può scegliere la propria foto nell’app.

## Stato della versione

La 0.7 è stata segnalata funzionante per più messaggi consecutivi su Samsung A55 con One UI 9. È la versione di riferimento da preservare. È annotata una lieve attesa nel riconoscimento della fine del parlato, da valutare in futuro. Non è una garanzia per tutti i dispositivi o versioni di ChatGPT.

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
