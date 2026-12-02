package app.blackbubble.reader;

import android.accessibilityservice.*;
import android.app.KeyguardManager;
import android.content.*;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;

public final class Reader extends AccessibilityService {
    static Reader current;
    static String last="Ready to start.";
    private final Handler clock=new Handler(Looper.getMainLooper());
    private final Runnable tick=this::tick;
    static String listing, verifiedListing, descriptionStatus;
    static android.net.Uri saved;
    static void resetDescription(String reason) {
        listing = verifiedListing = null;
        saved = null;
        descriptionStatus = reason;
    }
    private NativeCall nativeCall;
    static final String HEARING="Hearing you.", READING="ChatGPT is reading aloud", PAUSED="Audio fermo";
    static final String ENDED="You pressed End call.";
    static final String NOTIFICATION="You tapped the call notification.";
    private static final String SHIELD="You touched the call shield.";
    static final String lastMode="ChatGPT voice";
    int callWindow(){return window;}
    void attachWindow(int id){window=id;awaitingChat=false;}
    int turnNumber(){return turn;}
    void nextTurn(){turn++;refresh();}
    void stage(String status){if(!status.equals(last)){last=status;refresh();}}
    AccessibilityWindowInfo frontForStop(int id){return front(id);}
    boolean stillInCall(){return active() && front(window)!=null && Target.installed(this);}
    private static final class WindowReplaced extends RuntimeException {}
    NativeScreen nativeScreen(int id) {
        clearCache();
        AccessibilityWindowInfo w=front(id);
        if(w==null || !Target.installed(this))throw new NativeScreen.Refusal(NativeCall.LEFT);
        AccessibilityNodeInfo root=w.getRoot(AccessibilityNodeInfo.FLAG_PREFETCH_DESCENDANTS_HYBRID);
        if(root==null)throw new NativeScreen.StaleTree();
        if(!Target.APP.contentEquals(root.getPackageName()))throw new WindowReplaced();
        return new NativeScreen(root,id);
    }
    void openNativeSpeech(){show();speech=new DeviceSpeech(this);speech.open();}
    DeviceSpeech speech;
    MicrophoneCall microphone;
    static int microphoneRequest;
    Intent microphoneIntent(){
        return new Intent(this,MicrophoneCall.class).putExtra("request",++microphoneRequest);
    }
    private int candidate=-1,window=-1,turn;
    private FrameLayout overlay;
    private LinearLayout panel;
    private TextView label,detail;
    private boolean awaitingChat,firstReady;
    private long bubbleAt,attachedBubbleAt,readyFromBubble,readyFromAttached;
    static String stopLine;
    static String pendingWords;
    void rememberWords(String words){
        if(pendingWords==null || pendingWords.isEmpty())pendingWords=words;
        else if(!pendingWords.equals(words) && !pendingWords.endsWith("\n\n"+words))pendingWords+="\n\n"+words;
    }
    private BubbleView bubble;
    void microphoneLevel(float rms){if(bubble!=null)bubble.microphoneLevel(rms);}
    private final AccessibilityButtonController.AccessibilityButtonCallback shortcut =
        new AccessibilityButtonController.AccessibilityButtonCallback() {
            @Override public void onClicked(AccessibilityButtonController controller) {
                startFromChat();
            }
        };

    private void startFromChat() {
        if (active() || !unlocked()) return;
        if(!Home.acknowledged(prefs())){
            Toast.makeText(this,I18n.text(this,"Open My vocal voice and read the first-call note."),Toast.LENGTH_LONG).show();
            return;
        }
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED || !Target.installed(this)) {
            Toast.makeText(this, I18n.text(this,"Open Reader to check microphone access and official ChatGPT."), Toast.LENGTH_SHORT).show();
            return;
        }
        // This explicit system tap starts the call. Idle code never requests a window.
        arm(false);
        try {
            AccessibilityWindowInfo focus = focusedApp();
            if (focus == null) throw new NativeScreen.Refusal(NativeCall.LEFT);
            AccessibilityNodeInfo root=focus.getRoot(0);
            NativeScreen.require(root!=null && Target.APP.contentEquals(root.getPackageName()),NativeCall.LEFT);
            candidate = focus.getId();
            shortcutWindow = candidate;
            showNavigation();
            startForegroundService(microphoneIntent());
        } catch (WindowReplaced e) {
            shortcutRefused(NativeCall.LEFT);
        } catch (NativeScreen.Refusal e) {
            shortcutRefused(e.getMessage());
        } catch (NativeScreen.StaleTree e) {
            shortcutRefused(NativeCall.BOX);
        } catch (RuntimeException e) {
            shortcutRefused(SpeechText.get(this,R.array.speech_call_start));
        }
    }
    private void shortcutRefused(String reason){
        end(reason);
    }
    private int shortcutWindow = -1;
    SharedPreferences prefs(){return getSharedPreferences("controls",MODE_PRIVATE);}
    boolean active(){return nativeCall!=null;}
    boolean mediaPlaying(){
        android.media.AudioManager audio=getSystemService(android.media.AudioManager.class);
        return audio!=null && audio.isMusicActive();
    }
    private final BroadcastReceiver screenOff=new BroadcastReceiver(){
        @Override public void onReceive(Context context,Intent intent){
            if(Intent.ACTION_LOCALE_CHANGED.equals(intent.getAction())){
                if(speech!=null)speech.languageChanged();
            }else end(NativeCall.LEFT);
        }
    };
    @Override protected void onServiceConnected(){
        current=this;
        setCacheEnabled(false);
        events(false);
        getAccessibilityButtonController().registerAccessibilityButtonCallback(shortcut);
        IntentFilter filter=new IntentFilter(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_LOCALE_CHANGED);
        registerReceiver(screenOff,filter,Context.RECEIVER_NOT_EXPORTED);
    }
    private void events(boolean on){
        clearCache();setCacheEnabled(on);
        AccessibilityServiceInfo info=getServiceInfo();if(info==null)return;
        if(on) info.flags|=AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
        else info.flags &= ~AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
        info.eventTypes=on ? AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED | AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            | AccessibilityEvent.TYPE_VIEW_CLICKED | AccessibilityEvent.TYPE_VIEW_SCROLLED : 0;
        setServiceInfo(info);
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent e){
        if(!active() || !Target.APP.contentEquals(e.getPackageName()==null?"":e.getPackageName()))return;
        // Scroll events supply only list identity and numeric item ranges during the reply wait.
        if(window<0){
            if(e.getWindowId()<0)return;
            if(shortcutWindow>=0 && e.getWindowId()!=shortcutWindow){checkFocus(shortcutWindow);return;}
            candidate=e.getWindowId();

            return;
        }
        if(!checkFocus(window))return;
        if(e.getEventType()==AccessibilityEvent.TYPE_VIEW_SCROLLED){
            if(e.getWindowId()==window && front(window)!=null)nativeCall.scrolled(e);
        }else if(e.getEventType()==AccessibilityEvent.TYPE_VIEW_CLICKED){
            nativeCall.playerClicked(e);
            if(nativeCall.handingBack()){
                nativeCall.manualClicked(e);
                return;
            }
            // Physical navigation is handled by the navigation control; provider clicks can be our own actions.
        }
    }
    static final String TOUCHED="You touched the screen.";
    void arm(boolean home){
        if(active())return;
        resetDescription(null);
        firstReady=false;bubbleAt=attachedBubbleAt=0;readyFromBubble=readyFromAttached=-1;
        shortcutWindow=-1;
        stopLine=null;awaitingChat=home;
        nativeCall=new NativeCall(this,home);
        candidate=window=-1;focusMissingSince=0;turn=0;last="Opening ChatGPT";
        events(true);clock.post(tick);
        if(home)show();
    }
    private boolean unlocked(){
        return getSystemService(PowerManager.class).isInteractive() && !getSystemService(KeyguardManager.class).isKeyguardLocked();
    }
    private AccessibilityWindowInfo front(int id){
        if(id<0)return null;
        AccessibilityWindowInfo match=focusedApp();
        return match!=null && match.getId()==id ? match : null;
    }
    private AccessibilityWindowInfo focusedApp(){
        if(!active() || !unlocked())return null;
        AccessibilityWindowInfo match=null;
        for(AccessibilityWindowInfo w:getWindows()){
            if(w.getType()==AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY || w.isInPictureInPictureMode())continue;
            if(w.getType()==AccessibilityWindowInfo.TYPE_APPLICATION && w.isActive() && w.isFocused()){
                if(match!=null)return null;
                match=w;
            }else if(w.isActive() || w.isFocused())return null;
        }
        return match;
    }
    private long focusMissingSince;
    private boolean checkFocus(int expected){
        if(!active())return false;
        if(!unlocked() || !Target.installed(this)){end(NativeCall.LEFT);return false;}
        if(front(expected)!=null){focusMissingSince=0;return true;}
        // Only window type, ID and focus flags are inspected for other apps.
        boolean systemInterruption=false;
        for(AccessibilityWindowInfo w:getWindows()){
            if((w.getType()==AccessibilityWindowInfo.TYPE_SYSTEM || w.getType()==AccessibilityWindowInfo.TYPE_INPUT_METHOD
                    || w.isInPictureInPictureMode()) && (w.isActive() || w.isFocused()))systemInterruption=true;
            if(w.getType()==AccessibilityWindowInfo.TYPE_APPLICATION && w.getId()!=expected
                    && w.isFocused() && !w.isInPictureInPictureMode()){
                AccessibilityNodeInfo root=w.getRoot(0);
                if(root!=null && Target.APP.contentEquals(root.getPackageName())){
                    window=candidate=w.getId();shortcutWindow=-1;nativeCall.beginNavigation();focusMissingSince=0;return true;
                }
                end(NativeCall.LEFT);return false;
            }
        }
        if(focusMissingSince==0)focusMissingSince=SystemClock.elapsedRealtime();
        if(speech!=null)speech.suspend();
        if(nativeCall.handingBack())coverManualReads();
        if(systemInterruption)focusMissingSince=0;
        else if(SystemClock.elapsedRealtime()-focusMissingSince>=2000)end(NativeCall.LEFT);
        return false;
    }
    void startBoundarySamples(){clock.post(this::sampleBoundary);}
    private void sampleBoundary(){
        if(!active() || !nativeCall.needsBoundarySample())return;
        clearCache();
        try{nativeCall.sampleBoundary();}
        catch(RuntimeException ignored){ /* The ordinary poll rechecks the window. A failed sample supplies no link. */ }
        if(active() && nativeCall.needsBoundarySample())clock.postDelayed(this::sampleBoundary,40);
    }
    private void tick(){
        if(!active())return;
        boolean wasCollecting=nativeCall.collecting();
        try{
            int expected=window>=0?window:shortcutWindow;
            if((expected<0 || checkFocus(expected)) && (speech==null || !speech.asking()))nativeCall.tick(candidate);
        }
        catch(WindowReplaced e){end(NativeCall.LEFT);}
        catch(NativeScreen.StaleTree e){
            try{nativeCall.incomplete(nativeCall.failure());}
            catch(NativeScreen.Refusal failure){if(!nativeCall.recover(failure.getMessage()))fail(failure.getMessage());}
        }
        catch(NativeScreen.Refusal e){
            if(NativeCall.LEFT.equals(e.getMessage()) && window>=0){checkFocus(window);}
            else if(!nativeCall.recover(e.getMessage()))fail(e.getMessage());
        }
        catch(RuntimeException e){
            String reason=nativeCall.failure();
            if(!nativeCall.recover(reason))fail(reason);
        }
        if(active())clock.postDelayed(tick,nativeCall.nextPollDelay(wasCollecting));
    }
    void resumeAfterChoice(){refresh();nativeCall.resumeAfterChoice();}
    void nativeMicrophoneReady(){if(active())nativeCall.ready();}
    void micOpen(){
        if(!active() || !nativeCall.listening())return;
        if(!firstReady){
            firstReady=true;
            long now=SystemClock.elapsedRealtime();
            readyFromBubble=now-bubbleAt;readyFromAttached=now-attachedBubbleAt;
            playCue(android.media.ToneGenerator.TONE_PROP_ACK,80);
        }
        stage(HEARING);
    }
    void nativeMicRetry(long delay){if(active())nativeCall.micRetry(delay);}
    void missed(){if(active())nativeCall.missed();}
    void voiceBegan(){if(active())nativeCall.began();}
    void partial(String words){if(active())nativeCall.partial(words);}
    void micFinished(){if(active())nativeCall.voiceEnded();}
    void heard(String words){if(active())nativeCall.heard(words);}
    private android.media.ToneGenerator cue;
    private final Runnable stopCue=()->{
        if(cue!=null){cue.release();cue=null;}
    };
    void unreadCue(){playCue(android.media.ToneGenerator.TONE_PROP_BEEP2,150);}
    private void playCue(int tone,int duration){
        clock.removeCallbacks(stopCue);
        stopCue.run();
        try{
            cue=new android.media.ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION,65);
            cue.startTone(tone,duration);
            clock.postDelayed(stopCue,duration+30);
        }catch(RuntimeException unavailable){stopCue.run();}
    }
    private int dp(int v){return Whisper.dp(this,v);}
    private LinearLayout center,controls;
    private ImageButton resumeButton;
    private LinearLayout header;
    private android.app.AlertDialog callSettings;
    private TextView notice;
    private TextView brand;
    private float dragStartX,dragStartY;
    private int dragWindowX,dragWindowY;
    private boolean dragging;
    private String prompt;
    private boolean manualPrompt,manualInputReady,sizeHeld,sizeLayoutPending;
    private boolean fullSize(){return prefs().getBoolean("full",true);}
    private boolean ordinary(){return !awaitingChat && prompt==null;}

    private void buildOverlay(){
        overlay=new FrameLayout(this){
            @Override public boolean dispatchTouchEvent(MotionEvent event){
                return (speech!=null && speech.asking()) || super.dispatchTouchEvent(event);
            }
        };
        overlay.setMotionEventSplittingEnabled(false);
        panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setMotionEventSplittingEnabled(false);
        overlay.addView(panel,new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
        header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView handle=Whisper.text(this,"⠿",24,false);handle.setContentDescription(I18n.text(this,"Trascina finestra"));
        handle.setOnTouchListener(this::dragOverlay);header.addView(handle,new LinearLayout.LayoutParams(dp(48),dp(48)));
        brand=Whisper.text(this,"My vocal voice",22,true);brand.setOnTouchListener(this::dragOverlay);header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        header.addView(CallIcons.button(this,CallIcons.Kind.SETTINGS,"Impostazioni",this::overlaySettings),new LinearLayout.LayoutParams(dp(48),dp(48)));
        panel.addView(header,new LinearLayout.LayoutParams(-1,-2));

        controls=new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(dp(12),dp(12),dp(12),dp(12));
        controls.setMotionEventSplittingEnabled(false);
        // A miss between or just outside the buttons belongs to the controls, never the shield.
        controls.setClickable(true);
        controls.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        panel.addView(controls);
        resumeButton=CallIcons.button(this,CallIcons.Kind.MIC,"Ripristina ascolto",()->{
            if(active())nativeCall.requestResume();refresh();
        });
        controls.addView(resumeButton,new LinearLayout.LayoutParams(dp(64),dp(64)));
        controls.addView(new Space(this));
        controls.addView(CallIcons.button(this,CallIcons.Kind.NAVIGATE,"Naviga in ChatGPT",()->{if(active())nativeCall.beginNavigation();}),new LinearLayout.LayoutParams(dp(64),dp(64)));
        controls.addView(new Space(this));
        controls.addView(CallIcons.button(this,CallIcons.Kind.END,"Termina",()->end(ENDED)),new LinearLayout.LayoutParams(dp(64),dp(64)));

        center=new LinearLayout(this);center.setOrientation(LinearLayout.VERTICAL);center.setGravity(Gravity.CENTER);
        panel.addView(center);
        bubble=new BubbleView(this);center.addView(bubble);
        label=Whisper.text(this,"",50,true);center.addView(label);
        detail=Whisper.text(this,"go to your ChatGPT",14,false);center.addView(detail);
        notice=Whisper.text(this,"",16,false);panel.addView(notice);
        panel.removeView(controls);panel.addView(controls);
        overlay.setOnTouchListener((view,e)->{
            int action=e.getActionMasked();
            if(action==MotionEvent.ACTION_OUTSIDE){
                if(manualPrompt && active() && nativeCall.handingBack() && manualInputReady)nativeCall.manualDown(e.getEventTime());
                else if(active() && !manualPrompt && callSettings==null)nativeCall.interacted();
                return false;
            }

            return true;
        });
        overlay.getViewTreeObserver().addOnPreDrawListener(()->{sizeLayoutPending=false;return true;});
    }
    private void overlaySettings(){
        if(!active() || callSettings!=null)return;
        callSettings=new android.app.AlertDialog.Builder(this).setTitle(I18n.text(this,"Impostazioni"))
            .setItems(new String[]{I18n.text(this,fullSize()?"Riduci":"Espandi"),I18n.text(this,"Recupera testo come bozza"),I18n.text(this,"Impostazioni complete · termina la chiamata")},(d,which)->{
                if(which==0)changeSize();
                else if(which==1)restoreWords();
                else{
                    end(ENDED);
                    startActivity(new Intent(this,Home.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("settings",true));
                }
            }).setNegativeButton(I18n.text(this,"Chiudi"),null).create();
        callSettings.getWindow().setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);
        callSettings.setOnDismissListener(d->callSettings=null);callSettings.show();
    }
    private void changeSize(){
        if(!active() || awaitingChat || (!ordinary() && !manualPrompt))return;
        sizeLayoutPending=true;
        prefs().edit().putBoolean("full",!fullSize()).apply();
        layoutOverlay();
    }
    private void layoutOverlay(){
        if(overlay==null)buildOverlay();
        boolean normal=ordinary(),full=normal && fullSize(),canResize=normal || manualPrompt;
        android.util.DisplayMetrics display=getResources().getDisplayMetrics();
        int rail=Math.min(display.widthPixels,dp(320));
        boolean narrow=rail<dp(282);
        controls.setOrientation(narrow?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
        controls.setLayoutParams(new LinearLayout.LayoutParams(rail,-2));
        controls.getChildAt(1).setLayoutParams(narrow?new LinearLayout.LayoutParams(1,dp(48)):
                new LinearLayout.LayoutParams(0,1,1));
        controls.getChildAt(3).setLayoutParams(narrow?new LinearLayout.LayoutParams(1,dp(48)):
                new LinearLayout.LayoutParams(0,1,1));
        brand.setVisibility(full?View.VISIBLE:View.INVISIBLE);
        header.setLayoutParams(new LinearLayout.LayoutParams(full?-1:rail,-2));
        panel.setPadding(full?dp(12):0,full?dp(20):0,full?dp(12):0,full?dp(24):0);
        panel.setBackground(full || prompt!=null?new android.graphics.drawable.ColorDrawable(Appearance.background(this)):
                Whisper.shape(this,Appearance.background(this),Appearance.alpha(Appearance.accent(this),100)));
        panel.setLayoutParams(new FrameLayout.LayoutParams(full?-1:-2,full?-1:-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
        center.setLayoutParams(new LinearLayout.LayoutParams(full?-1:rail,full?0:-2,full?1:0));
        center.setVisibility(prompt==null?View.VISIBLE:View.GONE);
        bubble.setLayoutParams(new LinearLayout.LayoutParams(-1,Math.min(display.heightPixels/2,(int)(display.widthPixels*.72f))));
        bubble.setVisibility(full?View.VISIBLE:View.GONE);
        label.setTextSize(full?40:24);
        detail.setTextSize(full?18:14);detail.setPadding(dp(12),dp(10),dp(12),dp(12));
        notice.setVisibility(prompt==null?View.GONE:View.VISIBLE);
        if(prompt!=null){
            notice.setText(I18n.text(this,prompt));
            notice.setTextSize(manualPrompt?26:16);
            notice.setTypeface(manualPrompt?android.graphics.Typeface.DEFAULT_BOLD:android.graphics.Typeface.DEFAULT);
            notice.setTextColor(manualPrompt?android.graphics.Color.WHITE:Whisper.INK);
            notice.setPadding(dp(10),0,dp(10),dp(manualPrompt && fullSize()?20:4));
            notice.setLayoutParams(new LinearLayout.LayoutParams(manualPrompt && !fullSize()?rail:-2,-2));
        }

        WindowManager wm=getSystemService(WindowManager.class);
        WindowManager.LayoutParams lp=(WindowManager.LayoutParams)overlay.getLayoutParams();
        boolean attach=lp==null;
        if(attach){
            lp=new WindowManager.LayoutParams();
            lp.type=WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY;
            lp.format=PixelFormat.TRANSLUCENT;
            lp.setTitle("My vocal voice · call");
        }
        int flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
        if(!full)flags|=WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;
        int gravity=Gravity.TOP|Gravity.LEFT;
        int width=full?-1:rail,height=full?-1:-2;
        boolean changed=lp.flags!=flags || lp.gravity!=gravity || lp.width!=width || lp.height!=height;
        lp.flags=flags;lp.gravity=gravity;lp.width=width;lp.height=height;
        if(full){lp.x=lp.y=0;}else{
            lp.x=OverlayPosition.pixel(prefs().getFloat("floatX",.5f),Math.max(0,display.widthPixels-rail));
            lp.y=OverlayPosition.pixel(prefs().getFloat("floatY",.12f),Math.max(0,display.heightPixels-Math.max(dp(200),overlay.getHeight())));
        }
        if(attach)wm.addView(overlay,lp);else wm.updateViewLayout(overlay,lp);
        refresh();
    }
    private boolean dragOverlay(View view,MotionEvent event){
        if(overlay==null || (ordinary() && fullSize()))return false;
        WindowManager.LayoutParams lp=(WindowManager.LayoutParams)overlay.getLayoutParams();
        android.util.DisplayMetrics display=getResources().getDisplayMetrics();
        int spanX=Math.max(0,display.widthPixels-overlay.getWidth()),spanY=Math.max(0,display.heightPixels-overlay.getHeight()-dp(24));
        switch(event.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                dragStartX=event.getRawX();dragStartY=event.getRawY();dragWindowX=lp.x;dragWindowY=lp.y;dragging=true;return true;
            case MotionEvent.ACTION_MOVE:
                if(!dragging)return false;
                lp.x=OverlayPosition.clamp(dragWindowX+Math.round(event.getRawX()-dragStartX),spanX);
                lp.y=OverlayPosition.clamp(dragWindowY+Math.round(event.getRawY()-dragStartY),spanY);
                getSystemService(WindowManager.class).updateViewLayout(overlay,lp);return true;
            case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:
                if(!dragging)return false;dragging=false;
                prefs().edit().putFloat("floatX",OverlayPosition.fraction(lp.x,spanX)).putFloat("floatY",OverlayPosition.fraction(lp.y,spanY)).apply();return true;
        }
        return false;
    }
    void showNavigation(){
        awaitingChat=true;prompt=null;manualPrompt=manualInputReady=false;layoutOverlay();
    }
    private void restoreWords(){
        if(pendingWords==null || !active() || mediaPlaying())return;
        try{
            NativeScreen s=nativeScreen(window);
            if(!s.writable() || s.bar!=null || s.incompletePlayer || s.streaming())return;
            if(s.put(pendingWords)){pendingWords=null;nativeCall.restoredDraft();}
        }catch(RuntimeException ignored){}
    }
    private void show(){
        prompt=null;manualPrompt=manualInputReady=false;
        layoutOverlay();
        long now=SystemClock.elapsedRealtime();
        if(bubbleAt==0)bubbleAt=now;
        if(!awaitingChat && attachedBubbleAt==0)attachedBubbleAt=now;
    }
    void showCallAgain(){awaitingChat=false;show();}
    void showRecovery(String message){
        manualPrompt=manualInputReady=false;prompt=message;layoutOverlay();
    }
    void showManualPrompt(){
        manualPrompt=true;manualInputReady=false;prompt="Scroll if needed. Tap Read aloud.";
        layoutOverlay();
        playCue(android.media.ToneGenerator.TONE_PROP_BEEP2,150);
    }
    void waitForManualPlayer(){
        manualInputReady=false;
        prompt="Waiting for the audio player";notice.setText(I18n.text(this,prompt));
    }
    void coverManualReads(){manualInputReady=false;}
    void offerManualTap(NativeScreen screen,java.util.HashSet<AccessibilityNodeInfo> otherButtons){
        manualInputReady=!screen.unverifiedTree && screen.finishedGenerating() && !screen.streaming();
        if(!manualInputReady)return;
        otherButtons.clear();
        android.graphics.Rect readBounds=screen.manualControls(otherButtons);
        // A dragged position is retained unless it actually obscures the available Read aloud control.
        android.graphics.Rect our=new android.graphics.Rect();overlay.getGlobalVisibleRect(our);
        if(!readBounds.isEmpty() && android.graphics.Rect.intersects(our,readBounds)){
            WindowManager.LayoutParams lp=(WindowManager.LayoutParams)overlay.getLayoutParams();
            int height=getResources().getDisplayMetrics().heightPixels;
            lp.y=readBounds.centerY()<height/2?Math.max(0,height-overlay.getHeight()-dp(32)):dp(32);
            getSystemService(WindowManager.class).updateViewLayout(overlay,lp);
        }
    }
    private void refresh(){
        if(resumeButton!=null){boolean enabled=active() && nativeCall.canResume();resumeButton.setEnabled(enabled);resumeButton.setAlpha(enabled?1f:.35f);}
        boolean hearing=HEARING.equals(last),reading=READING.equals(last),opening="Opening microphone".equals(last);
        if(label!=null){
            label.setVisibility(awaitingChat?View.GONE:View.VISIBLE);
            label.setText(I18n.text(this,awaitingChat?"":hearing?"Ti ascolto":reading?"Sto parlando":opening?"Attivo il microfono":PAUSED.equals(last)?"Audio fermo":"Sto pensando"));
        }
        if(detail!=null){
            String text=awaitingChat?"Scegli un progetto o una chat. Poi premi il microfono.":hearing?"Microfono aperto · parla con me":reading?"Lettura ad alta voce · microfono spento":opening?"Se non si attiva, premi il microfono per riprovare.":PAUSED.equals(last)?"Se la lettura è finita, premi il microfono per riprendere.":"Attendi la risposta · microfono spento";
            text=I18n.text(this,text);
            if(!awaitingChat && speech!=null && speech.usingPhone())text+="\n"+SpeechText.get(this,R.array.speech_call);
            detail.setText(text);detail.setVisibility(awaitingChat || opening || PAUSED.equals(last)?View.VISIBLE:View.GONE);
        }
        if(bubble!=null)bubble.setState(hearing?BubbleView.State.HEARING:reading?BubbleView.State.READING:BubbleView.State.WAITING);
    }
    // Android text toasts have two lines. Keep the full reason and any draft detail in Home.
    private String toastReason(String reason,boolean draftSaved){
        if(NativeCall.WAIT_OVER.equals(reason))return "Time ran out waiting for your chat.";
        if(NativeCall.BOX.equals(reason))return "No empty message box found.";
        if(NativeCall.SEND.equals(reason))return "Could not send your words.";
        if(NativeCall.REPLY.equals(reason))return "No new Read aloud button.";
        if(NativeCall.PLAYER.equals(reason))return "The audio player did not finish.";
        if(NativeCall.LEFT.equals(reason))return "ChatGPT left or the phone locked.";
        if(draftSaved)return SHIELD.equals(reason)?"Touch stopped call. Draft unsent.":"Call ended. Your draft is unsent.";
        return reason;
    }
    private boolean savingSpeechStop;
    void speechFailed(String reason){
        savingSpeechStop=true;
        try{fail(reason);}finally{savingSpeechStop=false;}
    }
    void fail(String reason){
        end(reason);
    }
    void end(String reason){end(reason,false);}
    private void end(String reason,boolean swallowedTouch){
        if(!active())return;
        final int id=window>=0?window:candidate;
        NativeCall ending=nativeCall;ending.rememberWords();
        boolean draftSaved=false;
        boolean explicitEnd=ENDED.equals(reason) || NOTIFICATION.equals(reason);
        boolean speechNote=savingSpeechStop || reason.equals(SpeechText.get(this,R.array.speech_call_start))
                || reason.equals(SpeechText.get(this,R.array.speech_call_stopped)) || reason.equals(SpeechText.get(this,R.array.speech_setup));
        boolean localized=speechNote && !NativeCall.LEFT.equals(reason);
        String resizeNote=SpeechText.stopPart(this,sizeHeld || sizeLayoutPending?R.array.stop_resizing:R.array.stop_no_resize,localized);
        if(explicitEnd || savingSpeechStop || swallowedTouch) {
            try {
                draftSaved=ending.leaveDraft(id);
            } catch(RuntimeException ignored){ /* An unverified box stays untouched. */ }
        }
        String draftNote=draftSaved?SpeechText.stopPart(this,R.array.stop_draft,localized):"";
        last=reason+" "+resizeNote+" · "+SpeechText.stopPart(this,R.array.stop_turn,localized)+" "+turn+(draftSaved?" · "+draftNote:"");
        clock.removeCallbacksAndMessages(null);stopCue.run();
        String speechLine=speech==null?"":speech.diagnostic(readyFromBubble,readyFromAttached)+"\n";
        DeviceSpeech old=speech;speech=null;if(old!=null)old.close();
        if(panel!=null){getSystemService(WindowManager.class).removeViewImmediate(overlay);overlay=null;panel=null;label=null;bubble=null;}
        controls=center=header=null;notice=null;resumeButton=null;prompt=null;
        if(callSettings!=null){callSettings.dismiss();callSettings=null;}
        manualPrompt=manualInputReady=sizeHeld=sizeLayoutPending=false;
        if(microphone!=null){microphone.stopSelf();microphone=null;}
        resetDescription(last);
        stopLine=I18n.text(this,reason)+" "+I18n.text(this,resizeNote)+(draftSaved?"\n"+draftNote:"");
        try {
            AccessibilityWindowInfo w=front(id);
            if(w!=null && Target.installed(this)){
                AccessibilityNodeInfo root=w.getRoot(0);
                if(root==null || !Target.APP.contentEquals(root.getPackageName()))
                    throw new NativeScreen.Refusal(NativeCall.LEFT);
                // Take exactly one description while the original authenticated window is still safe.
                if(explicitEnd) {
                    try{ending.endPlayback(id);}catch(RuntimeException ignored){ /* Only a verified player may be closed. */ }
                }
                listing=ScreenDescription.read(root,id,getPackageManager().getResourcesForApplication(Target.APP),
                    ()->front(id)!=null);
                descriptionStatus=last;
            }
        }catch(Exception ignored){ /* No retry and no partial tree. */ }
        if(listing==null) {
            descriptionStatus=last;
            listing="Include button names: OFF (verified names only)"
                +"\nNo screen details available. The focused ChatGPT window could not be safely described.";
        }
        int header=listing.indexOf('\n')+1;
        listing=listing.substring(0,header)+"Call stopped: "+lastMode+" · "+last+"\nFirst listen: fromFirstOverlayMs="+readyFromBubble+" fromCallBubbleMs="+readyFromAttached+"\n"+speechLine+ending.replyEvidence()+listing.substring(header);
        verifiedListing=listing;
        ending.forget();
        events(false);nativeCall=null;window=candidate=shortcutWindow=-1;
        awaitingChat=false;detail=null;
        int hint=draftSaved?R.array.speech_draft_hint:NativeCall.LEFT.equals(reason)?R.array.speech_left_hint:R.array.speech_stop_hint;
        String toast=speechNote?SpeechText.get(this,hint)
                :toastReason(reason,draftSaved)+"\nOpen My vocal voice for the stop note.";
        Toast.makeText(this,I18n.text(this,toast),Toast.LENGTH_LONG).show();
    }
    private static final String INTERRUPTED="Android interrupted the Reader accessibility service.";
    @Override public void onInterrupt(){if(active())end(INTERRUPTED);}
    @Override public boolean onUnbind(Intent i){if(active())end(INTERRUPTED);getAccessibilityButtonController().unregisterAccessibilityButtonCallback(shortcut);unregisterReceiver(screenOff);current=null;return super.onUnbind(i);}
    @Override public void onDestroy(){if(active())end(INTERRUPTED);if(current==this)current=null;super.onDestroy();}
}
