# My vocal voice — installazione e primo utilizzo

Guida per un APK compilato dai sorgenti di questa repository. L’APK non è incluso: partire da [Compilazione](COMPILAZIONE_IT.md). Versione di riferimento: **0.12**, aggiornata il **4 dicembre 2026**.

**Stato della 0.12:** il 4 dicembre 2026 l’utente ha confermato il funzionamento sul Samsung A55 / One UI 9, compresa la pausa selezionata di cinque secondi. Writing Block e almeno un ciclo completo con cuffie Bluetooth sono stati riferiti funzionanti. Non è una garanzia per ogni dispositivo o motore vocale. Vedere [verifiche e limiti](VERIFICA_0.12.md).

## Se hai già installato l’app

**Non devi ripetere tutta la configurazione.**

1. Termina l’eventuale chiamata in corso.
2. Apri il nuovo APK e scegli **Aggiorna**.
3. Apri My vocal voice, poi la rotellina **Impostazioni** e controlla che Accessibilità risulti attiva.
4. Se Android ha disattivato il servizio, riattivalo seguendo la sezione Accessibilità qui sotto. Autorizza nuovamente il microfono soltanto se viene richiesto.
5. Sul Samsung, per avviare la prova apri la chat e tocca il **collegamento laterale di My vocal voice creato da Accessibilità**, come spiegato nella sezione 8.

Un aggiornamento con lo stesso pacchetto e la stessa firma conserva normalmente foto, colori, lingua e autorizzazioni. **Non disinstallare l’app e non cancellarne i dati** per aggiornarla: perderesti le impostazioni locali. Anche Same Room 0.1 può essere aggiornato a questa versione.

Play Protect o il permesso di installazione possono chiedere un nuovo intervento anche durante un aggiornamento: usa le relative sezioni solo se compare un blocco.

Con la nuova interfaccia ChatGPT, per scegliere un progetto apri **Altro → Progetti**, poi la conversazione. Il pulsante di navigazione di My vocal voice lascia la scelta a te; premi il suo microfono dopo aver aperto la chat. Anche la struttura precedente resta supportata.

Il semplice tocco dell’ingranaggio durante la chiamata apre il menu e **Chiudi** conserva la sessione. La voce esplicita **Impostazioni complete · termina la chiamata** termina prima di aprire le impostazioni principali.

## Che cosa fa

My vocal voice consente una conversazione a mani libere dentro la **app ufficiale ChatGPT**:

1. Trascrive quello che dici.
2. Invia automaticamente il messaggio dopo una pausa.
3. Aspetta la risposta completa.
4. Preme **Leggi ad alta voce** sulla nuova risposta.
5. Attende la fine della lettura e riapre il microfono. Se non riesce a confermare la riproduzione, sospende l’ascolto e richiede un tocco sul pulsante del microfono.

L’altoparlante sotto la risposta di ChatGPT è il comando di lettura. Il microfono viene spento durante la riproduzione. Non viene avviata la modalità vocale nativa di ChatGPT.

L’app è indipendente da OpenAI ed è una variante di Black Bubble di Sin & Sarah. Usa Accessibilità per operare i controlli di ChatGPT e il microfono per la dettatura. I messaggi dettati vengono **inviati senza una conferma aggiuntiva**.

## Prima installazione: requisiti

- Android **13 o successivo**.
- App ufficiale **ChatGPT**, installata e con accesso al proprio account già effettuato.
- Connessione internet per ChatGPT.
- Un servizio di riconoscimento vocale che supporti la lingua scelta.
- Il file **My-vocal-voice-0.12.apk**, compilato localmente o ricevuto da un distributore attendibile.

Le indicazioni si riferiscono soprattutto ai Samsung Galaxy. I nomi delle voci possono cambiare con la versione di Android o One UI. Il funzionamento della versione 0.2 è stato confermato dall’utente su Samsung A55 con One UI 9; non è una garanzia per ogni modello o versione di ChatGPT.

Se è installato anche **Black Bubble Reader originale**, disattiva il suo servizio in **Impostazioni → Accessibilità → Applicazioni installate**. Non tenere attivi entrambi i servizi durante l’uso.

## 1. Salva e apri l’APK

1. Salva il file sul telefono, ad esempio in **Download**.
2. Apri **Archivio → Download** e tocca l’APK.
3. Se richiesto, consenti ad **Archivio** di installare app da questa origine, poi torna all’installazione.
4. Tocca **Installa**. Se l’app è già presente, scegli **Aggiorna**.

Il permesso riguarda l’app da cui apri il file. Se lo apri direttamente da Telegram, il telefono potrebbe chiedere l’autorizzazione per Telegram anziché per Archivio. Puoi usare la ricerca delle Impostazioni per trovare **Installa app sconosciute**, se il percorso sul tuo telefono è diverso.

## 2. Se Samsung mostra “Blocco automatico”

Segui questa sezione soltanto se il messaggio di blocco indica questa funzione Samsung.

1. Apri **Impostazioni → Sicurezza e privacy → Blocco automatico**.
2. Se scegli di procedere con l’APK attendibile, disattivalo temporaneamente.
3. Torna al file e riprova l’installazione.
4. Riattiva la protezione dopo il tentativo e verifica che il servizio dell’app resti utilizzabile.

Questa funzione è distinta sia dal permesso “app sconosciute” sia da Google Play Protect. [Guida ufficiale Samsung sul Blocco automatico](https://www.samsung.com/it/support/mobile-devices/come-proteggere-il-dispositivo-galaxy-con-la-nuova-funzione-blocco-automatico/).

## 3. Se Google Play Protect blocca l’installazione

**Non è necessario disattivarlo se l’installazione procede normalmente.**

Se compare **“Analisi dell’app consigliata”**, premi **Analizza l’app**, attendi l’esito e procedi con **Installa/Aggiorna** soltanto se consentito. È una richiesta di controllo di un APK sconosciuto a Google, distinta dal blocco riportato sotto: per questo avviso non serve disattivare Play Protect. Se la scansione segnala un problema, conserva il messaggio e chiedi assistenza. [Spiegazione ufficiale Google](https://developers.google.com/android/play-protect/warning-dev-guidance#app_scan_recommended).

Dopo l’aggiornamento puoi verificare la versione in **Impostazioni → Applicazioni → My vocal voice → Informazioni app**: la versione di questa guida è **0.12-local**. La posizione della versione può variare in base al telefono.

Un blocco relativo ai permessi sensibili può riguardare app esterne che richiedono Accessibilità; da solo non certifica la sicurezza del file.

Se compare **“App bloccata per proteggere il tuo dispositivo”**, non è disponibile un pulsante per procedere e hai verificato di avere l’APK attendibile di questa versione, puoi tentare così:

1. Premi **OK** e chiudi l’installazione.
2. Apri **Google Play Store**.
3. Tocca la tua **immagine del profilo**, in alto a destra.
4. Apri **Play Protect**.
5. Tocca l’**ingranaggio** delle impostazioni.
6. Disattiva temporaneamente **Analizza le app con Play Protect** e conferma l’eventuale richiesta.
7. Riprova a installare l’APK.
8. **Riattiva subito Analizza le app con Play Protect**, anche se il tentativo non è riuscito.

La disattivazione sospende i controlli generali sulle app: durante questo intervallo installa soltanto l’APK verificato. Non è garantito che questo passaggio rimuova ogni tipo di blocco. Se l’interruttore non è modificabile, oppure viene indicato uno specifico rilevamento di malware, interrompi la procedura e chiedi assistenza riportando il messaggio esatto. Se Play Protect blocca di nuovo l’app dopo la riattivazione, segnala anche questo comportamento.

Percorso e raccomandazione di mantenere attiva la protezione: [Guida ufficiale Google Play Protect](https://support.google.com/googleplay/answer/2812853?hl=it).

## 4. Apri My vocal voice

1. Al termine dell’installazione, tocca **Apri** oppure cerca **My vocal voice** tra le app.
2. Leggi la nota iniziale su funzionamento e autorizzazioni.
3. Premi **Ho capito**.

## 5. Consenti le impostazioni con restrizioni, se richiesto

Se Android impedisce di abilitare Accessibilità per l’app:

1. Apri **Impostazioni → Applicazioni → My vocal voice**.
2. Tocca i **tre puntini ⋮** in alto a destra.
3. Se presente, scegli **Consenti impostazioni con restrizioni**. Su altri dispositivi può chiamarsi **Consenti impostazioni con limitazioni**.
4. Conferma con PIN, impronta o il metodo richiesto dal telefono.

Se non compare questa voce e puoi già attivare il servizio Accessibilità, passa alla sezione successiva. Questo consenso permette di abilitare funzioni sensibili: concedilo soltanto alla copia attendibile dell’app. [Guida ufficiale Android](https://support.google.com/android/answer/12623953?hl=it).

## 6. Attiva il servizio Accessibilità

1. Vai in **Impostazioni → Accessibilità → Applicazioni installate**.
2. Apri **My vocal voice**.
3. Attiva il servizio e conferma la richiesta di Android.
4. Torna in My vocal voice e apri la rotellina **Impostazioni** e controlla che non mostri più **Accessibilità da attivare**.

Su alcuni Samsung il controllo può essere presentato con un nome che include “collegamento”. Verifica lo stato mostrato dall’app dopo l’attivazione.

**Mantieni visibile il collegamento laterale di My vocal voice creato da Accessibilità**: può apparire come una piccola etichetta o icona flottante sul bordo dello schermo. Se non compare, controlla le opzioni del collegamento nella voce Accessibilità di My vocal voice e scegli il pulsante sullo schermo, se disponibile.

**Passaggio emerso dalla prova su Samsung A55 / One UI 9:** l’utente ha segnalato di aver risolto avviando prima dal collegamento di Accessibilità. Per questa configurazione usa quindi il percorso della sezione 8, senza limitarti ad abilitare l’interruttore del servizio.

## 7. Scegli le lingue

Apri **⚙ Impostazioni → Lingue** e imposta:

- **Lingua dell’app:** italiano, inglese, francese o spagnolo per menu e avvisi.
- **Lingua della dettatura:** la lingua in cui parlerai al microfono, scelta separatamente dai menu.

Per usare l’app in italiano, scegli **Italiano** in entrambe le voci. L’opzione automatica della dettatura segue la lingua di sistema del telefono.

I pulsanti di ChatGPT vengono riconosciuti automaticamente tra le quattro lingue previste. Le etichette possono cambiare con gli aggiornamenti di ChatGPT, quindi la compatibilità va verificata sul dispositivo.

## 8. Autorizza il microfono e avvia dal collegamento Accessibilità

### Solo la prima volta: autorizza il microfono

1. Apri **My vocal voice** e premi la **cornetta di avvio in basso** (Inizia a parlare) per far comparire la richiesta del microfono.
2. Consenti il microfono **Mentre usi l’app**.
3. Se parte una chiamata di prova o compare la finestra di attesa, premi la **cornetta rossa** prima di seguire il percorso qui sotto.

Se il microfono è già autorizzato, passa direttamente all’avvio dalla chat.

### Avvio dalla chat — percorso da usare sul Samsung provato

1. Apri la app ufficiale **ChatGPT**.
2. Entra nella conversazione desiderata, nuova o esistente, non soltanto nell’elenco delle chat.
3. Lascia il campo messaggio vuoto, senza bozze o allegati, e chiudi eventuali letture già in corso.
4. **Tocca il collegamento laterale, l’etichetta o l’icona di My vocal voice creato da Accessibilità.** È il pulsante sul bordo dello schermo, non l’altoparlante sotto una risposta e non il pulsante rosa della modalità vocale di ChatGPT.
5. Attendi il tono e la scritta **Ti ascolto**, poi pronuncia una frase breve.

**Il tocco sul collegamento avvia già la chiamata.** Dopo questo tocco non occorre premere nuovamente Inizia a parlare nell’app. Se una chiamata è già in corso, termina quella chiamata prima di riprovare l’avvio dal collegamento.

L’utente ha segnalato che questo passaggio ha risolto il problema sul proprio A55 / One UI 9. È un riscontro d’uso su quella configurazione, non una garanzia per ogni dispositivo o conversazione.

L’avvio dalla schermata di My vocal voice resta disponibile su altre configurazioni: premendo Inizia a parlare puoi poi aprire un progetto e scegliere la chat desiderata. La piccola finestra che invita ad aprire ChatGPT è uno stato di attesa: parla soltanto dopo il tono e Ti ascolto.

Senza una scelta salvata la pausa iniziale è di **5 secondi**; le preferenze esistenti vengono conservate. Dopo ogni segmento della dettatura, l’invio aspetta la pausa selezionata e un microfono pronto. I tentativi che non aggiungono parole non ricominciano l’attesa del messaggio già trascritto. Riprendere a parlare mantiene l’invio in attesa. In **Impostazioni → Conversazione → Pausa prima dell’invio** puoi scegliere una pausa da **2 a 15 secondi**, con incremento di un secondo. Il valore mostrato è salvato sul dispositivo, anche dopo chiusura e riavvio. Dopo questa installazione, per cambiarlo non occorrono altri APK o ricompilazioni.

Durante l’uso tieni ChatGPT in primo piano e lo schermo acceso e sbloccato. Quando compare **Sto parlando**, ascolta la risposta e attendi il ritorno a **Ti ascolto** prima di intervenire.

Se il riconoscimento privato sul dispositivo non è disponibile, l’app può chiedere di usare il servizio vocale del telefono. Quel servizio potrebbe inviare la voce online. La scelta vale soltanto per la chiamata corrente; mantenere il riconoscimento privato in quel caso termina la chiamata.

## Finestra flottante, progetti e recupero

- **Naviga in ChatGPT** (icona del pannello, tra microfono e cornetta rossa) mette in pausa la dettatura e riduce la schermata. Puoi scegliere liberamente un progetto e una chat esistente; l’app non crea una nuova conversazione.
- Trascina la finestra dai **sei puntini in alto**. La posizione viene ricordata e riutilizzata. I tocchi nelle zone libere raggiungono ChatGPT.
- Dopo aver scelto la chat, lascia il campo messaggio vuoto e premi il **microfono** della finestra. Attendi **Ti ascolto**. La ripresa da una navigazione è esplicita, per evitare invii nella chat sbagliata.
- Il microfono di recupero è disponibile anche durante le attese e quando il riconoscitore è rimasto fermo nello stato interno di ascolto. **Attivo il microfono** indica che è in attesa della disponibilità del servizio; parla dopo **Ti ascolto**. Se l’audio sta suonando, aspetta che si fermi: il tocco non interrompe la lettura.
- La presenza della barra audio non equivale ad audio attivo. L’app usa lo stato Play/Pausa, l’attività audio osservata e, quando disponibile, il progresso numerico. Può chiudere il lettore al termine anche se il valore percentuale rimane indietro. Non usa il colore dell’onda né una durata presunta della risposta.
- Una barra già aperta e ferma all’avvio può essere chiusa dopo la richiesta esplicita di avvio. Una pausa premuta sul lettore durante la sessione viene distinta dalla fine automatica quando il relativo evento è disponibile.
- Se compare **Audio fermo** e non riparte, usa il microfono. Il recupero può chiudere una barra verificata con audio fermo anche se il nome del pulsante di riproduzione non è riconosciuto. Se mancano anche i riferimenti per identificare in modo sicuro la barra, chiudila manualmente e riprova il microfono: non serve chiudere tutta la chiamata.
- Se il riconoscimento viene interrotto con parole parziali, il testo viene tenuto in memoria per il recupero. Dalla rotellina durante la chiamata usa **Recupera testo come bozza** con campo vuoto e nessun lettore aperto. Controlla la bozza e inviala da ChatGPT; non viene inviata automaticamente. Dopo la chiamata puoi usare **Impostazioni → Copia testo recuperato**. Il recupero temporaneo non sopravvive alla chiusura del processo da parte di Android.
- Se una risposta non offre Leggi ad alta voce, la sessione resta aperta per la scelta manuale o il recupero. I controlli interni Copia/Condividi di un riquadro di scrittura non vengono scambiati con il comando di lettura dell’intera risposta.

## 9. Foto, colori e inquadratura

Termina la chiamata prima di modificare l’aspetto.

1. Apri **⚙ Impostazioni → Aspetto e foto**.
2. Scegli un tema (anche **Ambra e oro**, sulle tonalità gialle), oppure personalizza sfondo e colore di accento. Pulsanti, sfera e cerchio usano lo stesso colore di accento.
3. Premi **Scegli una foto** e seleziona l’immagine.
4. Trascinala e regola lo zoom: il cerchio mostra l’inquadratura finale.
5. Usa **Centra** per ripartire dal centro, oppure **Adatta** per mostrare tutta la foto nel cerchio.
6. Premi **Salva inquadratura**.

Per cambiare l’inquadratura successivamente usa **Riposiziona la foto**. **Annulla** conserva quella precedente. **Usa la sfera** torna alla sfera animata senza cancellare la foto: **Usa la foto** la ripristina con l’inquadratura salvata. **Anteprima animazioni** è una dimostrazione visiva, senza registrazione né invio di messaggi.

Durante la lettura la sfera pulsa e il cerchio luminoso ruota nel colore del tema; anche la foto mantiene il cerchio animato. L’indicatore reagisce al microfono durante l’ascolto quando il servizio vocale fornisce i livelli. L’animazione della lettura segue lo stato del lettore, senza sincronizzazione delle labbra.

## 10. Terminare e riavviare una chiamata

Premi la **cornetta rossa in basso**. Uscire dalla chat o bloccare il telefono interrompe la chiamata. La rotellina durante la chiamata permette di ridurre/espandere la schermata; la voce **Impostazioni complete · termina la chiamata** chiude prima la chiamata e apre i menu completi.

Per le chiamate successive sul Samsung provato: apri ChatGPT nella conversazione con il campo vuoto, **tocca il collegamento laterale di Accessibilità di My vocal voice** e attendi Ti ascolto. Le autorizzazioni non vanno riconfigurate ogni volta, salvo richieste o revoche di Android.

## Cuffie Bluetooth

1. Collega le cuffie prima di iniziare la chiamata.
2. In Android → Bluetooth → impostazioni delle cuffie, controlla che siano abilitati **Audio chiamate** e **Audio multimediale** (i nomi possono variare).
3. Per la risposta di ChatGPT, verifica anche l’uscita multimediale scelta dal telefono e il volume multimediale.
4. Dalla 0.9 l’app prova ad attivare il percorso Bluetooth per l’ascolto e lo rilascia prima della lettura. Non sposta automaticamente l’uscita multimediale di ChatGPT.
5. Se non funziona, termina e salva la diagnosi. Specifica se non viene riconosciuta la tua voce, se non senti la risposta, oppure entrambe le cose. Le righe Speech stop e Audio input aiutano a distinguere i casi.

Le verifiche automatiche del percorso audio usano dispositivi simulati; la conferma d’uso sul telefono non estende il collaudo a ogni modello di cuffie.

## Problemi comuni

| Cosa succede | Cosa controllare |
| --- | --- |
| Installazione bloccata | Leggi chi emette il blocco: app sconosciute, Blocco automatico Samsung e Play Protect sono controlli distinti. |
| Non compare “Aggiorna” o l’aggiornamento fallisce | Controlla che l’APK provenga dalla stessa distribuzione. Non disinstallare subito: una firma diversa richiede prima una verifica. |
| Accessibilità è disattivata dopo l’aggiornamento | Riapri la voce My vocal voice in Accessibilità e attiva il servizio. |
| Rimane su “Apri una chat…” | Apri una conversazione, svuota il campo messaggio e chiudi eventuali audio già attivi. |
| Arriva a “Ti ascolto” ma non trascrive | Controlla permesso del microfono, lingua della dettatura e disponibilità del servizio o pacchetto vocale. |
| Invia prima che tu abbia finito | Modifica la pausa in Impostazioni → Conversazione → Pausa prima dell’invio; puoi provare 5–10 secondi secondo preferenza. Se accade ancora, salva la diagnosi. |
| Chiede di scegliere una risposta | Termina la chiamata e riprova avviandola dal collegamento laterale di Accessibilità, con la chat già aperta e il campo vuoto. È il passaggio segnalato come risolutivo sul Samsung provato. Se il problema persiste, usa Leggi ad alta voce manualmente e salva la diagnosi. |
| Il microfono non riparte | Attendi la chiusura del lettore. Puoi premere il pulsante **microfono (Ripristina ascolto)** durante la sessione: la richiesta aspetta che l’audio sia fermo e che il campo messaggio sia vuoto. L’ascolto riparte solo con campo vuoto, risposta completata e nessun audio rilevato. |
| La risposta tarda a partire | La 0.6 conserva le attese ridotte dell’app; generazione e caricamento dell’audio dipendono anche da ChatGPT e dalla rete. |
| La foto è tagliata male | Usa ⚙ Impostazioni → Aspetto e foto → Riposiziona la foto, poi trascina o modifica lo zoom. |

Se il problema continua, termina la chiamata, riapri My vocal voice e usa **⚙ Impostazioni → Salva diagnosi in Download**. Il nome del nuovo file inizia con `My-vocal-voice-diagnosi-`. Per l’assistenza, conserva il messaggio esatto, il modello del telefono, la versione Android/One UI e la versione dell’app.

## Condivisione

Condividi i sorgenti e queste istruzioni. Gli APK generati sono esclusi dalla repository. Un APK ricompilato ha una firma e un’impronta proprie: non confrontarlo con gli hash di altre distribuzioni e non usarlo per aggiornare una copia firmata diversamente.

Non condividere chiavi private, foto, diagnosi o schermate delle conversazioni.

Progetto originale: [Black Bubble — Sin & Sarah](https://github.com/sinxsarah/black-bubble), licenza MIT. Licenza e note dei font sono conservate.
