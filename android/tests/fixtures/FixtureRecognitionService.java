package app.blackbubble.reader;
import android.content.Intent;
import android.os.*;
import android.speech.RecognitionService;

/** Deterministic no-audio provider, selected only in the isolated fixture build. */
public final class FixtureRecognitionService extends RecognitionService {
    static Callback current;
    static boolean silenceCycles,emptyActivityCycles;
    @Override protected void onStartListening(Intent intent,Callback callback){
        current=callback;VoiceFixtureActivity.starts++;
        if(VoiceFixtureActivity.stallNextReady){VoiceFixtureActivity.stallNextReady=false;return;}
        new Handler(getMainLooper()).postDelayed(()->{
            try{
                callback.readyForSpeech(new Bundle());VoiceFixtureActivity.readyCallbacks++;
                if(emptyActivityCycles && VoiceFixtureActivity.starts>1){
                    Handler h=new Handler(getMainLooper());
                    h.postDelayed(()->{try{callback.beginningOfSpeech();}catch(RemoteException ignored){}},300);
                    h.postDelayed(()->{try{callback.endOfSpeech();}catch(RemoteException ignored){}},550);
                    h.postDelayed(()->{try{callback.endOfSpeech();}catch(RemoteException ignored){}},650);
                    h.postDelayed(()->{try{callback.error(android.speech.SpeechRecognizer.ERROR_NO_MATCH);}catch(RemoteException ignored){}},800);
                }
                if(silenceCycles && VoiceFixtureActivity.starts>1)new Handler(getMainLooper()).postDelayed(()->{
                    try{callback.error(android.speech.SpeechRecognizer.ERROR_NO_MATCH);}catch(RemoteException ignored){}
                },800);
            }catch(RemoteException ignored){}
        },100);
    }
    @Override protected void onCancel(Callback callback){}
    @Override protected void onStopListening(Callback callback){}
}
