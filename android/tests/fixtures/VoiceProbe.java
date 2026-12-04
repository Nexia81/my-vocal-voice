package app.blackbubble.reader;
import android.content.*;
import android.view.*;

public final class VoiceProbe extends BroadcastReceiver {
    static Object field(Object o,String name) throws Exception {java.lang.reflect.Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    static View find(View view,String label){
        if(view==null)return null;
        if(label.contentEquals(view.getContentDescription()==null?"":view.getContentDescription()))return view;
        if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++){View n=find(group.getChildAt(i),label);if(n!=null)return n;}}
        return null;
    }
    @Override public void onReceive(Context c,Intent intent){
        try{
            Reader r=Reader.current;VoiceFixtureActivity a=VoiceFixtureActivity.current;
            if(r==null || a==null){setResultData("unbound");return;}
            String action=intent.getStringExtra("action");
            if("start".equals(action)){
                if(r.active())r.end(Reader.ENDED);
                FixtureRecognitionService.silenceCycles=intent.getBooleanExtra("silenceCycles",false);
                FixtureRecognitionService.emptyActivityCycles=intent.getBooleanExtra("emptyActivityCycles",false);
                a.configure(intent.getIntExtra("progress",100),intent.getBooleanExtra("audio",false),intent.getBooleanExtra("stall",false),intent.getBooleanExtra("compact",false));
                r.prefs().edit().putBoolean("accessNoteUnderstood",true).apply();
                // Stabilize the emulator's window subscription before the simulated system tap.
                android.accessibilityservice.AccessibilityServiceInfo info=r.getServiceInfo();
                info.flags|=android.accessibilityservice.AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;r.setServiceInfo(info);
                java.lang.reflect.Method method=Reader.class.getDeclaredMethod("startFromChat");method.setAccessible(true);
                new android.os.Handler(r.getMainLooper()).postDelayed(()->{
                    try{method.invoke(r);}catch(ReflectiveOperationException failure){r.end("Fixture start failed");}
                },300);
            }
            if("pause".equals(action))r.prefs().edit().putInt("pauseSeconds",intent.getIntExtra("seconds",5)).apply();
            if("speech".equals(action)){
                String event=intent.getStringExtra("event");
                android.speech.RecognitionService.Callback callback=FixtureRecognitionService.current;
                if(callback==null)throw new IllegalStateException("No recognition callback");
                if("begin".equals(event))callback.beginningOfSpeech();
                if("end".equals(event))callback.endOfSpeech();
                if("final".equals(event)){
                    android.os.Bundle result=new android.os.Bundle();
                    result.putStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION,new java.util.ArrayList<>(java.util.Arrays.asList("fixture dictated segment")));
                    callback.results(result);
                }
            }
            if("finishAudio".equals(action)){VoiceFixtureActivity.audioActive=false;a.progress=100;a.root.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);}
            if("end".equals(action) && r.active())r.end(Reader.ENDED);
            View overlay=(View)field(r,"overlay");
            if("mic".equals(action)){
                View mic=find(overlay,I18n.text(c,"Ripristina ascolto"));if(mic==null)throw new IllegalStateException("No recovery control");mic.performClick();
            }
            if("gear".equals(action)){
                View gear=find(overlay,I18n.text(c,"Impostazioni"));if(gear==null)throw new IllegalStateException("No settings control");gear.performClick();
            }
            android.app.AlertDialog settings=(android.app.AlertDialog)field(r,"callSettings");
            Object call=field(r,"nativeCall");
            StringBuilder xml=new StringBuilder("<voice active=\"").append(r.active()).append("\" step=\"").append(call==null?"NONE":field(call,"step"))
                .append("\" starts=\"").append(VoiceFixtureActivity.starts).append("\" callbacks=\"").append(VoiceFixtureActivity.readyCallbacks)
                .append("\" closes=\"").append(VoiceFixtureActivity.closes).append("\" ready=\"").append(r.speech!=null && r.speech.readyForInput())
                .append("\" pauseSeconds=\"").append(Home.pauseSeconds(r.prefs())).append("\" settingsVisible=\"").append(settings!=null && settings.isShowing())
                .append("\" traceFinal=\"").append(Reader.verifiedListing!=null && Reader.verifiedListing.contains("event=finalResult"))
                .append("\" traceDraft=\"").append(Reader.verifiedListing!=null && Reader.verifiedListing.contains("event=autoDraft"))
                .append("\" traceLeakedWords=\"").append(Reader.verifiedListing!=null && Reader.verifiedListing.contains("fixture dictated segment"))
                .append("\" status=\"").append(android.text.TextUtils.htmlEncode(Reader.last)).append("\">");
            if(overlay!=null)FixtureProbe.append(xml,overlay);
            xml.append("<settings>");if(settings!=null && settings.isShowing())FixtureProbe.append(xml,settings.getWindow().getDecorView());xml.append("</settings></voice>");
            setResultData(android.util.Base64.encodeToString(xml.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8),android.util.Base64.NO_WRAP));
        }catch(Exception e){setResultData("error:"+e);}
    }
}
