package app.blackbubble.reader;

import app.blackbubble.reader.R;
import android.Manifest;
import android.net.Uri;
import android.provider.MediaStore;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.*;

public final class Home extends Activity {
    private LinearLayout page;
    private android.app.AlertDialog photoDialog;
    private String tr(String text){return I18n.text(this,text);}
    private void saveListing() {
        if (Reader.verifiedListing == null || Reader.saved != null) return;
        String name = "My-vocal-voice-diagnosi-" + new SimpleDateFormat("yyyyMMdd-HHmmss-SSS", Locale.ROOT).format(new Date()) + ".txt";
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri file = null;
        try {
            file = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (file == null) throw new IOException();
            try (OutputStream out = getContentResolver().openOutputStream(file)) {
                if (out == null) throw new IOException();
                out.write(Reader.verifiedListing.getBytes(StandardCharsets.UTF_8));
            }
            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            if (getContentResolver().update(file, values, null, null) != 1) throw new IOException();
            Reader.saved = file;
            Reader.descriptionStatus = tr("Saved in Downloads as ") + name;
        } catch (IOException | RuntimeException e) {
            if (file != null) {
                try { getContentResolver().delete(file, null, null); } catch (RuntimeException ignored) {}
            }
            Reader.descriptionStatus = tr("Could not save the text file. You can try again.");
        }
        render();
    }
    private int dp(int value){return Whisper.dp(this,value);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        setRecentsScreenshotEnabled(false);
        getWindow().setNavigationBarContrastEnforced(false);
        page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(android.view.Gravity.CENTER_HORIZONTAL);page.setBackgroundColor(Appearance.background(this));
        page.setOnApplyWindowInsetsListener((v,insets)->{
            android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars()|
                    android.view.WindowInsets.Type.displayCutout());
            v.setPadding(bars.left+dp(18),bars.top+dp(8),bars.right+dp(18),bars.bottom+dp(12));return insets;
        });
        setContentView(page);
    }
    @Override protected void onResume(){
        super.onResume();render();
        if(getIntent().getBooleanExtra("settings",false)){getIntent().removeExtra("settings");settings();}
    }
    @Override protected void onNewIntent(Intent intent){
        super.onNewIntent(intent);setIntent(intent);
        if(intent.getBooleanExtra("settings",false)){intent.removeExtra("settings");settings();}
    }
    static boolean acknowledged(SharedPreferences prefs){
        return prefs.getBoolean("accessNoteUnderstood",false);
    }
    private void accessNote(){
        page.addView(Whisper.button(this,tr("Lingue"),false,this::languages));
        TextView title=Whisper.text(this,tr("Prima della prima chiamata"),24,false);
        title.setPadding(0,dp(14),0,dp(12));page.addView(title);
        ScrollView scroll=new ScrollView(this);
        TextView text=Whisper.text(this,getString(R.string.permission_text,SpeechText.get(this,R.array.speech_privacy))+"\n\n"+getString(R.string.terms_text),16,false);
        text.setGravity(android.view.Gravity.START);
        text.setPadding(dp(4),0,dp(4),dp(12));scroll.addView(text);
        page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        page.addView(Whisper.button(this,tr("Apri Accessibilità"),false,this::openAccessibilitySettings));
        Button accept=Whisper.button(this,tr("Ho capito"),false,()->{
            getSharedPreferences("controls",MODE_PRIVATE).edit().putBoolean("accessNoteUnderstood",true).apply();
            render();
        });
        accept.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff4c1d95));
        page.addView(accept);
    }
    private void openAccessibilitySettings(){
        Intent settings=new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS).setPackage("com.android.settings");
        try{
            android.content.pm.ResolveInfo page=getPackageManager().resolveActivity(settings,PackageManager.MATCH_SYSTEM_ONLY);
            if(page==null || page.activityInfo==null || !settings.getPackage().equals(page.activityInfo.packageName))
                throw new ActivityNotFoundException();
            settings.setClassName(page.activityInfo.packageName,page.activityInfo.name);
            startActivity(settings);
        }catch(ActivityNotFoundException | SecurityException e){
            Toast.makeText(this,tr("Go to Android Settings, then Accessibility."),Toast.LENGTH_LONG).show();
        }
    }
    private void render(){
        page.removeAllViews();
        page.setBackgroundColor(Appearance.background(this));
        if(!acknowledged(getSharedPreferences("controls",MODE_PRIVATE))){accessNote();return;}
        LinearLayout header=new LinearLayout(this);header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView brand=Whisper.text(this,"My vocal voice",26,true);
        header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        header.addView(CallIcons.button(this,CallIcons.Kind.SETTINGS,"Impostazioni",this::settings),new LinearLayout.LayoutParams(dp(48),dp(48)));
        page.addView(header,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout center=new LinearLayout(this);center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(android.view.Gravity.CENTER);
        page.addView(center,new LinearLayout.LayoutParams(-1,0,1));
        BubbleView orb=new BubbleView(this);orb.setState(BubbleView.State.DOOR);
        center.addView(orb,new LinearLayout.LayoutParams(-1,Math.min(getResources().getDisplayMetrics().heightPixels/2,dp(360))));
        boolean running=Reader.current!=null && Reader.current.active();
        center.addView(Whisper.text(this,running?"Chiamata in corso":"Pronta per parlare",24,true));
        LinearLayout calls=new LinearLayout(this);calls.setGravity(android.view.Gravity.CENTER);page.addView(calls);
        ImageButton start=CallIcons.button(this,CallIcons.Kind.START,"Inizia a parlare",this::startCall);
        start.setEnabled(!running);start.setAlpha(running?.35f:1f);
        calls.addView(start,new LinearLayout.LayoutParams(dp(72),dp(72)));
        Space gap=new Space(this);calls.addView(gap,new LinearLayout.LayoutParams(dp(40),1));
        ImageButton end=CallIcons.button(this,CallIcons.Kind.END,"Termina",()->{
            if(Reader.current!=null)Reader.current.end(Reader.ENDED);render();
        });
        end.setEnabled(running);end.setAlpha(running?1f:.35f);
        calls.addView(end,new LinearLayout.LayoutParams(dp(72),dp(72)));
    }
    private void languages(){
        if(Reader.current!=null && Reader.current.active()){
            Toast.makeText(this,tr("Termina la chiamata prima di cambiare lingua."),Toast.LENGTH_LONG).show();return;
        }
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(20),dp(12),dp(20),dp(12));
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle(tr("Lingue")).setPositiveButton(tr("Fatto"),null).create();
        body.addView(Whisper.button(this,tr("Lingua dell’app"),false,()->{
            String[] names=I18n.LANGUAGES.clone();names[0]=tr("Segui il telefono");
            new android.app.AlertDialog.Builder(this).setTitle(tr("Lingua dell’app")).setSingleChoiceItems(names,I18n.uiSelection(this),(d,which)->{
                d.dismiss();dialog.dismiss();
                getSystemService(android.app.LocaleManager.class).setApplicationLocales(android.os.LocaleList.forLanguageTags(I18n.UI_TAGS[which]));
            }).setNegativeButton(tr("Chiudi"),null).show();
        }));
        body.addView(Whisper.button(this,tr("Lingua della dettatura"),false,()->{
            String[] names=I18n.LANGUAGES.clone();names[0]=tr("Segui il telefono");
            new android.app.AlertDialog.Builder(this).setTitle(tr("Lingua della dettatura")).setSingleChoiceItems(names,I18n.speechSelection(this),(d,which)->{
                Appearance.prefs(this).edit().putString("speechLanguage",I18n.SPEECH_TAGS[which]).apply();d.dismiss();
            }).setNegativeButton(tr("Chiudi"),null).show();
        }));
        body.addView(Whisper.text(this,tr("Le etichette di ChatGPT sono riconosciute automaticamente in italiano, inglese, francese e spagnolo."),15,false));
        body.addView(Whisper.text(this,tr("La lingua della dettatura è indipendente dai menu. Richiede il supporto del servizio vocale del telefono."),15,false));
        dialog.setView(body);dialog.show();
    }
    private void appearance(){
        if(Reader.current!=null && Reader.current.active()){
            Toast.makeText(this,tr("Termina la chiamata prima di cambiare aspetto."),Toast.LENGTH_LONG).show();return;
        }
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(20),dp(12),dp(20),dp(12));
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle(tr("Aspetto di My vocal voice")).setPositiveButton(tr("Fatto"),null).create();
        SharedPreferences prefs=Appearance.prefs(this);
        body.addView(Whisper.button(this,tr("Anteprima animazioni"),false,this::preview));
        for(int i=0;i<Appearance.THEMES.length;i++){
            final int theme=i;
            body.addView(Whisper.button(this,Appearance.THEMES[i],false,()->{
                prefs.edit().putInt("theme",theme).remove("accentColor").remove("sphereColor").remove("backgroundColor").apply();dialog.dismiss();render();
            }));
        }
        body.addView(Whisper.button(this,tr("Scegli una foto"),false,()->{
            Intent picker=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
            dialog.dismiss();startActivityForResult(picker,20);
        }));
        if(new java.io.File(getFilesDir(),"portrait.png").isFile()){
            body.addView(Whisper.button(this,"Usa la foto",false,()->{
                prefs.edit().putBoolean("useSphere",false).apply();dialog.dismiss();render();
            }));
            body.addView(Whisper.button(this,"Riposiziona la foto",false,()->{
                java.io.File original=new java.io.File(getFilesDir(),"portrait-source.png");
                if(!original.isFile())original=new java.io.File(getFilesDir(),"portrait.png");
                android.graphics.Bitmap image=android.graphics.BitmapFactory.decodeFile(original.getAbsolutePath());
                dialog.dismiss();
                if(image!=null)editPhoto(image,true);
                else Toast.makeText(this,tr("Impossibile aprire questa immagine."),Toast.LENGTH_LONG).show();
            }));
        }
        body.addView(Whisper.button(this,tr("Usa la sfera"),false,()->{
            prefs.edit().putBoolean("useSphere",true).apply();dialog.dismiss();render();
        }));
        body.addView(Whisper.text(this,tr("Sfondo"),14,false));
        EditText background=new EditText(this);background.setSingleLine(true);background.setHint("#111214");
        background.setText(String.format(Locale.ROOT,"#%06X",Appearance.background(this)&0xffffff));body.addView(background);
        body.addView(Whisper.text(this,tr("Pulsanti e accenti"),14,false));
        EditText accent=new EditText(this);accent.setSingleLine(true);accent.setHint("#DDD8D0");
        accent.setText(String.format(Locale.ROOT,"#%06X",Appearance.accent(this)&0xffffff));body.addView(accent);
        background.setContentDescription(tr("Colore dello sfondo"));accent.setContentDescription(tr("Colore dei pulsanti"));
        TextView error=new TextView(this);body.addView(error);
        body.addView(Whisper.button(this,tr("Applica i miei colori"),false,()->{
            String bg=background.getText().toString(),fg=accent.getText().toString();
            if(!bg.matches("#[0-9a-fA-F]{6}") || !fg.matches("#[0-9a-fA-F]{6}")){error.setText(tr("Inserisci colori nel formato #RRGGBB."));return;}
            prefs.edit().putString("backgroundColor",bg).putString("accentColor",fg).apply();dialog.dismiss();render();
        }));
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        dialog.setView(scroll);dialog.show();
    }
    private void preview(){
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setGravity(android.view.Gravity.CENTER);
        body.setPadding(dp(16),dp(16),dp(16),dp(16));body.setBackgroundColor(Appearance.background(this));
        BubbleView orb=new BubbleView(this);body.addView(orb,new LinearLayout.LayoutParams(-1,dp(260)));
        TextView state=Whisper.text(this,tr("Sto parlando"),30,true);body.addView(state);
        body.addView(Whisper.text(this,tr("Anteprima visiva · nessuna registrazione"),14,false));
        orb.setState(BubbleView.State.READING);
        body.addView(Whisper.button(this,tr("Mostra ascolto"),false,()->{orb.setState(BubbleView.State.HEARING);state.setText(tr("Ti ascolto (demo)"));}));
        body.addView(Whisper.button(this,tr("Mostra riproduzione"),false,()->{orb.setState(BubbleView.State.READING);state.setText(tr("Sto parlando (demo)"));}));
        android.os.Handler animation=new android.os.Handler(getMainLooper());
        Runnable meter=new Runnable(){public void run(){orb.microphoneLevel(4+5*(float)Math.sin(android.os.SystemClock.uptimeMillis()/230.0));animation.postDelayed(this,80);}};
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle(tr("My vocal voice · anteprima")).setView(body).setPositiveButton(tr("Chiudi"),null).create();
        dialog.setOnDismissListener(d->animation.removeCallbacksAndMessages(null));dialog.show();animation.post(meter);
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=20 || result!=RESULT_OK || data==null || data.getData()==null)return;
        try{
            // Decode to a bounded size; store only a local, normalized copy.
            android.graphics.ImageDecoder.Source source=android.graphics.ImageDecoder.createSource(getContentResolver(),data.getData());
            android.graphics.Bitmap image=android.graphics.ImageDecoder.decodeBitmap(source,(decoder,info,src)->{
                int longest=Math.max(info.getSize().getWidth(),info.getSize().getHeight());
                float ratio=Math.min(1f,1536f/longest);
                decoder.setTargetSize(Math.max(1,Math.round(info.getSize().getWidth()*ratio)),Math.max(1,Math.round(info.getSize().getHeight()*ratio)));
                decoder.setAllocator(android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE);
            });
            editPhoto(image,false);
        }catch(IOException | RuntimeException e){Toast.makeText(this,tr("Impossibile aprire questa immagine."),Toast.LENGTH_LONG).show();}
    }
    private void writePortrait(String name,android.graphics.Bitmap bitmap) throws IOException {
        android.util.AtomicFile file=new android.util.AtomicFile(new java.io.File(getFilesDir(),name));
        java.io.FileOutputStream output=null;
        try{
            output=file.startWrite();
            if(!bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,output))throw new IOException();
            file.finishWrite(output);
        }catch(IOException | RuntimeException e){if(output!=null)file.failWrite(output);throw e;}
    }
    private void editPhoto(android.graphics.Bitmap image,boolean restore){
        if(photoDialog!=null)photoDialog.dismiss();
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(12),dp(8),dp(12),dp(8));body.setBackgroundColor(Appearance.background(this));
        body.addView(Whisper.text(this,"Trascina la foto e regola lo zoom. Il cerchio mostra il risultato.",15,false));
        PhotoCropView crop=new PhotoCropView(this,image);
        SharedPreferences prefs=Appearance.prefs(this);
        if(restore)crop.frame.restore(prefs.getFloat("photoX",.5f),prefs.getFloat("photoY",.5f),prefs.getFloat("photoZoom",1));
        int side=Math.min(dp(300),getResources().getDisplayMetrics().heightPixels*40/100);
        body.addView(crop,new LinearLayout.LayoutParams(-1,side));
        body.addView(Whisper.text(this,"Zoom",14,false));
        SeekBar zoom=new SeekBar(this);zoom.setMax(300);zoom.setProgress(crop.frame.progress());
        zoom.setContentDescription(tr("Zoom della foto"));body.addView(zoom,new LinearLayout.LayoutParams(-1,dp(48)));
        zoom.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar bar,int progress,boolean user){if(user)crop.zoomProgress(progress);}
            public void onStartTrackingTouch(SeekBar bar){}
            public void onStopTrackingTouch(SeekBar bar){}
        });
        crop.changed=()->zoom.setProgress(crop.frame.progress());
        LinearLayout actions=new LinearLayout(this);body.addView(actions);
        actions.addView(Whisper.button(this,"Centra",false,()->{crop.frame.reset();crop.update();}),new LinearLayout.LayoutParams(0,-2,1));
        actions.addView(Whisper.button(this,"Adatta",false,()->{crop.frame.fit();crop.update();}),new LinearLayout.LayoutParams(0,-2,1));
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle(tr("Inquadra la foto")).setView(scroll)
                .setPositiveButton(tr("Salva inquadratura"),null).setNegativeButton(tr("Annulla"),null).create();
        photoDialog=dialog;
        dialog.setOnDismissListener(d->{image.recycle();if(photoDialog==dialog)photoDialog=null;});
        dialog.show();
        dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            android.graphics.Bitmap result=null;
            try{
                result=crop.export();
                writePortrait("portrait-source.png",image);writePortrait("portrait.png",result);
                prefs.edit().putBoolean("useSphere",false).putFloat("photoX",crop.frame.x/crop.frame.width).putFloat("photoY",crop.frame.y/crop.frame.height).putFloat("photoZoom",crop.frame.zoom).apply();
                dialog.dismiss();render();
            }catch(IOException | RuntimeException e){Toast.makeText(this,tr("Impossibile salvare la foto. Riprova."),Toast.LENGTH_LONG).show();}
            finally{if(result!=null)result.recycle();}
        });
    }
    @Override protected void onDestroy(){
        if(photoDialog!=null)photoDialog.dismiss();super.onDestroy();
    }
    private void settings(){
        SettingsPanel menu=new SettingsPanel(this);
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle(tr("Impostazioni"))
            .setView(menu.scroll()).setPositiveButton(tr("Fatto"),null).create();
        String check=Reader.current==null?tr("Accessibilità da attivare"):checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED?tr("Microfono da autorizzare"):tr("Accessibilità attiva · microfono autorizzato");
        menu.note(check);
        menu.heading("Personalizzazione");
        menu.row("Aspetto e foto","Tema, avatar e colori",()->{dialog.dismiss();appearance();});
        menu.row("Lingue","Menu e riconoscimento vocale",()->{dialog.dismiss();languages();});
        menu.heading("Conversazione");
        menu.row("Pausa prima dell’invio","Scegli quanto aspettare quando smetti di parlare",()->{dialog.dismiss();pauseSettings();});
        menu.row("Come si usa","Avvio, cuffie e navigazione",()->{dialog.dismiss();instructions();});
        menu.heading("Assistenza");
        menu.row("Apri Accessibilità",null,()->{dialog.dismiss();openAccessibilitySettings();});
        if(Reader.verifiedListing!=null)menu.row("Salva diagnosi in Download",null,()->{
            saveListing();dialog.dismiss();settings();
        });
        if(Reader.saved!=null)menu.note(Reader.descriptionStatus);
        if(Reader.pendingWords!=null)menu.row("Copia testo recuperato",null,()->{
            getSystemService(android.content.ClipboardManager.class).setPrimaryClip(android.content.ClipData.newPlainText("My vocal voice",Reader.pendingWords));
            Toast.makeText(this,tr("Testo copiato"),Toast.LENGTH_SHORT).show();
        });
        if(Reader.stopLine!=null)menu.row("Ultima sessione",null,()->message("Ultima sessione",Reader.stopLine));
        menu.row("Privacy e licenze",null,()->message("Privacy e licenze",getString(R.string.permission_text,SpeechText.get(this,R.array.speech_privacy))+"\n\n"+getString(R.string.terms_text)+"\n\n"+tr("Derivata da Black Bubble · Sin & Sarah · licenza MIT")));
        dialog.show();menu.style(dialog);
    }
    private void message(String title,String text){
        SettingsPanel menu=new SettingsPanel(this);menu.note(text);
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle(tr(title)).setView(menu.scroll()).setPositiveButton(tr("Chiudi"),null).create();
        dialog.show();menu.style(dialog);
    }
    private void instructions(){
        message("Come si usa",tr("Apri ChatGPT con il campo vuoto, poi tocca il collegamento Accessibilità di My vocal voice. Per terminare usa la cornetta rossa.")+"\n\n"+
            tr("Ti ascolto: microfono aperto. Sto parlando: lettura in corso e microfono spento. Il microfono di recupero aspetta che l’audio sia fermo. Naviga in ChatGPT riduce la finestra per scegliere progetti e chat.")+"\n\n"+
            tr("Collega le cuffie prima di iniziare. Per Bluetooth abilita anche le chiamate nelle impostazioni delle cuffie. La lettura usa l’uscita multimediale scelta in Android."));
    }
    private void pauseSettings(){
        SettingsPanel menu=new SettingsPanel(this);menu.note("Send after this much quiet");pauseControl(menu.body);
        menu.note("Scegli da 2 a 15 secondi, un secondo alla volta. Il valore viene salvato sul telefono. Le scelte già salvate restano invariate; per le nuove installazioni il valore iniziale è 5 secondi.");
        menu.note("Puoi provare 5–10 secondi. Attualmente l’attesa parte dal risultato del riconoscitore: non è ancora una misura verificata del silenzio reale.");
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle(tr("Pausa prima dell’invio")).setView(menu.scroll()).setPositiveButton(tr("Fatto"),null).create();
        dialog.show();menu.style(dialog);
    }
    static int pauseSeconds(SharedPreferences prefs){
        try{return SendPause.valid(prefs.getInt("pauseSeconds",SendPause.INITIAL));}
        catch(ClassCastException invalid){return SendPause.INITIAL;}
    }
    private void pauseControl(LinearLayout options){
        SharedPreferences prefs=getSharedPreferences("controls",MODE_PRIVATE);
        TextView value=new TextView(this);value.setTextSize(24);value.setTextColor(Appearance.accent(this));
        value.setGravity(android.view.Gravity.CENTER);options.addView(value);
        SeekBar choices=new SeekBar(this);choices.setMin(SendPause.MIN);choices.setMax(SendPause.MAX);
        choices.setKeyProgressIncrement(1);choices.setProgress(pauseSeconds(prefs));
        choices.setProgressTintList(android.content.res.ColorStateList.valueOf(Appearance.accent(this)));
        choices.setThumbTintList(android.content.res.ColorStateList.valueOf(Appearance.accent(this)));
        choices.setContentDescription(tr("Pausa prima dell’invio"));choices.setMinHeight(dp(48));
        java.util.function.IntConsumer display=seconds->{
            String text=String.format(Locale.getDefault(),tr("%1$d secondi"),seconds);
            value.setText(text);choices.setStateDescription(text);
        };
        display.accept(choices.getProgress());
        choices.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar bar,int seconds,boolean fromUser){
                display.accept(seconds);if(fromUser)prefs.edit().putInt("pauseSeconds",seconds).apply();
            }
            public void onStartTrackingTouch(SeekBar bar){}
            public void onStopTrackingTouch(SeekBar bar){}
        });
        options.addView(choices,new LinearLayout.LayoutParams(-1,dp(56)));
    }
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] grants){
        super.onRequestPermissionsResult(request,permissions,grants);
        if(request!=1 || grants.length==0)return;
        if(grants[0]==PackageManager.PERMISSION_GRANTED){startCall();return;}
        new android.app.AlertDialog.Builder(this).setMessage(tr("Allow microphone access to start a call."))
            .setPositiveButton(tr("done"),null).show();
    }
    private void startCall(){
        if(isFinishing() || (Reader.current!=null && Reader.current.active()))return;
        if(Reader.current==null){
            android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle(tr("Turn on My vocal voice"))
                .setMessage(tr("Go to Settings → Accessibility → Installed apps → My vocal voice. Turn it on, then come back and tap start.")+"\n\n"+getString(R.string.permission_text,SpeechText.get(this,R.array.speech_privacy))+"\n\n"+getString(R.string.terms_text))
                .setNegativeButton(tr("done"),null)
                .setPositiveButton(tr("open Accessibility settings"),(d,which)->openAccessibilitySettings()).show();
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setAllCaps(false);
            return;
        }
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},1);return;
        }
        if(!Target.installed(this)){
            new android.app.AlertDialog.Builder(this).setMessage(tr("The official ChatGPT app is unavailable."))
                .setPositiveButton(tr("done"),null).show();return;
        }
        try{
            Reader.current.arm(true);
            startForegroundService(Reader.current.microphoneIntent());
            finish();
        }catch(RuntimeException e){Reader.current.end(SpeechText.get(this,R.array.speech_call_start));render();}
    }
}
