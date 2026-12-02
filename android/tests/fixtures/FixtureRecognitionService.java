package app.blackbubble.reader;
import android.content.Intent;
import android.os.*;
import android.speech.RecognitionService;

/** Deterministic no-audio provider, selected only in the isolated fixture build. */
public final class FixtureRecognitionService extends RecognitionService {
    @Override protected void onStartListening(Intent intent,Callback callback){
        VoiceFixtureActivity.starts++;
        if(VoiceFixtureActivity.stallNextReady){VoiceFixtureActivity.stallNextReady=false;return;}
        new Handler(getMainLooper()).postDelayed(()->{
            try{callback.readyForSpeech(new Bundle());VoiceFixtureActivity.readyCallbacks++;}catch(RemoteException ignored){}
        },100);
    }
    @Override protected void onCancel(Callback callback){}
    @Override protected void onStopListening(Callback callback){}
}
