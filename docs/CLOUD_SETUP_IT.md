# Preparazione dello sviluppo cloud

Il codice pubblico può essere modificato e compilato in un ambiente Codex Cloud dedicato. Questo non sposta l'app dal telefono: microfono, cuffie Bluetooth, Accessibilità e Read Aloud vanno comunque provati sul dispositivo reale.

## Ambiente

- Repository: `Nexia81/my-vocal-voice`, ramo `main`.
- Ambiente privato, utilizzabile soltanto dal proprietario.
- Python 3 e JDK 17; Android SDK Platform 35 e Build Tools 35.0.0.
- Impostare `ANDROID_HOME` e `JAVA_HOME`; installare gli strumenti soltanto dalle fonti ufficiali Android e dai gestori di pacchetti affidabili.
- Non sono richiesti servizi vocali a consumo o nuove API key.

Non occorre modificare la grafica o il ciclo della chiamata per preparare l'ambiente. I comandi e i controlli disponibili sono in [Compilazione](COMPILAZIONE_IT.md) e [Test](../android/tests/README.md).

## Due tipi di APK

La compilazione ordinaria genera una chiave locale di sviluppo se manca. La sua firma **non aggiorna** un'app installata con un'altra chiave. Non distribuire questa build come aggiornamento personale senza prima verificare il certificato.

Per aggiornare l'installazione personale preservando i dati è necessaria la stessa chiave privata già usata per l'APK funzionante. Va predisposta separatamente nell'ambiente privato; non è inclusa nel repository e non va incollata in chat, nei log o nelle istruzioni. La firma e lo scaricamento dell'APK aggiornabile devono essere verificati prima di dichiarare pronto il percorso dal telefono.

Le build pubbliche hanno un'icona neutra. Non trasferire nella repository pubblica immagini personali né APK contenenti tali immagini. Gli APK personali devono avere una consegna privata.

## Stato della preparazione

Queste istruzioni documentano i requisiti. La presenza del codice su GitHub non certifica che un ambiente cloud sia già configurato, che disponga della chiave personale o che sia stato collaudato un aggiornamento dal telefono.

La versione stabile resta la 0.12 confermata dall'utente. Conservare l'APK funzionante e non disinstallare l'app per risolvere differenze di firma.
