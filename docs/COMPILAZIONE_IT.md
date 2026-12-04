# Compilare My vocal voice

## Requisiti

- Python 3 e JDK 17.
- Android SDK con Platform 35 e Build Tools 35.0.0.
- Variabili ANDROID_HOME (cartella SDK) e JAVA_HOME (cartella JDK).

Non servono Gradle, API key o servizi esterni per la compilazione.

## Comando

Dalla radice della repository:

```sh
python android/build_local.py
```

Il comando rigenera le traduzioni da android/translations.json, compila Java e risorse, produce DEX e firma l’APK. Il risultato è:

```text
android/local-build/My-vocal-voice-0.12.apk
```

Alla prima esecuzione viene generata una chiave di sviluppo locale in android/local-build/same-room-local.p12. Il build script usa una password di sviluppo pubblica; questa impostazione non è una configurazione di firma per una distribuzione commerciale. Conserva la chiave localmente se vuoi aggiornare le tue build, e non caricarla nella repository. La chiave privata della copia personale originale non è distribuita.

Due APK con lo stesso identificativo e firme diverse non si aggiornano a vicenda. Per sperimentare, usa un dispositivo/emulatore separato o un identificativo differente; conserva l’installazione funzionante. Non cancellarne i dati per risolvere un problema di firma.

## Test e personalizzazioni

```sh
python android/tests/check_translations.py
```

Gli altri test sono descritti in android/tests/README.md. Le fixture sono app di prova, non l’app finale. I test simulati non sostituiscono una conversazione reale con ChatGPT sul telefono.

Il codice Java dell’app e il catalogo delle traduzioni corrispondono alla versione 0.12. Nella copia pubblica l’avatar dell’icona è stato sostituito da un vettore neutro, i test usano ANDROID_HOME invece di percorsi personali e il modulo build non include il vecchio sistema di firma del progetto originale. La copia locale e l’APK personale funzionante non sono stati modificati.
