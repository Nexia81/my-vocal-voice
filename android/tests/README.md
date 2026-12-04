# Verifiche locali

I test Java senza Android si compilano con JDK 17 includendo le classi di produzione corrispondenti. `check_translations.py` controlla copertura e parametri nelle quattro lingue dopo `localize.py`.

Per il parser e la finestra, usare esclusivamente un emulatore di prova. `build_fixture.py` crea un APK isolato in `android/local-build/fixture-06`, con Target diretto alla app di prova invece di ChatGPT. Non modifica Target nei sorgenti distribuiti e non include le fixture nell’APK normale.

1. Impostare JAVA_HOME e ANDROID_HOME come per il build normale; eseguire `python android/tests/build_fixture.py`.
2. Installare fixture.apk nell’emulatore e avviare l’instrumentazione `app.blackbubble.reader.fixture/app.blackbubble.reader.FixtureTests` con `adb shell am instrument -w`.
3. Per la prova della finestra, abilitare il servizio Accessibilità della fixture nell’emulatore. Dopo l’instrumentazione può essere necessario disattivarlo e riattivarlo, perché il processo viene riavviato dal framework di test.
4. Avviare FixtureActivity e poi `python android/tests/test_overlay.py`. Lo script usa emulator-5554 e coordinate estratte dalla View tree della fixture, esposta soltanto dal receiver di prova FixtureProbe.
5. A fine verifica disattivare/rimuovere la fixture. Non distribuire la fixture come app finale.

Le fixture verificano il parser e i controlli reali Android. Non sostituiscono chiamate consecutive con ChatGPT sul telefono; gli elementi ancora da verificare sono elencati in docs/VERIFICA_0.12.md.

`test_voice_recovery.py` prova la ripresa effettiva degli stati della chiamata e dei callback Android con un RecognitionService deterministico, senza audio. Richiede fixture installata, servizio Accessibilità abilitato ed emulatore sbloccato. La copia di DeviceSpeech usa esclusivamente il provider di prova; Reader riceve una variabile controllata per l’attività multimediale. Queste sostituzioni sono applicate da build_fixture.py solo nella cartella locale di test. Non registrare questi esiti come collaudo della voce reale sul telefono. I casi della 0.7 sono descritti in docs/VERIFICA_0.12.md.


La 0.9 aggiunge AudioInputRouteTest (driver audio simulato; compilare con android.jar sul classpath) e test_speech_segments.py. Quest’ultimo richiede la stessa fixture e Accessibilità delle prove vocali, e attraversa i callback di fine segmento, nuova frase e riapertura del riconoscitore prima dell’invio. Non prova cuffie fisiche. Dettagli in docs/VERIFICA_0.12.md.

La 0.10 aggiunge test_speech_silence.py: dopo il risultato finale, il provider restituisce NO_MATCH su tentativi più brevi della pausa scelta. La bozza deve progredire senza richiedere un periodo continuo di onReady più lungo di ogni tentativo. La stabilizzazione iniziale dei window flags e la tastiera disabilitata sono esclusivamente nella fixture; le verifiche di focus dell’app reale non sono modificate.

La candidata 0.11 aggiunge SendPauseTest, SpeechTraceTest e test_pause_live.py. Le prove verificano intervallo e persistenza delle preferenze, timeline limitata e applicazione dei cambi di soglia alla politica esistente basata sui risultati. Non attestano silenzio reale o riconoscimento streaming; vedere docs/VERIFICA_0.12.md.

La 0.12 aggiunge test_empty_activity.py (begin/end duplicato/NO_MATCH dopo un finale, senza rinnovo infinito della soglia) e test_call_settings.py (tocchi reali sull’ingranaggio e su Chiudi senza perdita del focus della chat). Entrambi falliscono sulla 0.11 prima della correzione. Le fixture simulano il servizio vocale e non attestano silenzio acustico reale sul Samsung.
