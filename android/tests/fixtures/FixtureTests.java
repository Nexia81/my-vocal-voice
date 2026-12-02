package app.blackbubble.reader;

import android.app.*;
import android.content.*;
import android.os.Bundle;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.HashSet;

public final class FixtureTests extends Instrumentation {
    FixtureActivity activity;int checks;
    void check(boolean value,String label){checks++;if(!value)throw new AssertionError(label);}
    Object field(Object o,String name) throws Exception {java.lang.reflect.Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    void state(NativeCall call,NativeCall.Step step) throws Exception {java.lang.reflect.Field f=NativeCall.class.getDeclaredField("step");f.setAccessible(true);f.set(call,step);}
    void speechBuffer() throws Exception {
        Reader reader=new Reader();
        java.lang.reflect.Method attach=android.content.ContextWrapper.class.getDeclaredMethod("attachBaseContext",Context.class);
        attach.setAccessible(true);attach.invoke(reader,getTargetContext());
        NativeCall call=new NativeCall(reader,false);state(call,NativeCall.Step.LISTEN);
        call.began();call.partial("first partial");
        check(Boolean.TRUE.equals(field(call,"awaitingResult")),"partial blocks automatic send");
        call.heard("first final");
        check("first final".equals(field(call,"confirmed").toString()),"final replaces its partial");
        check("".equals(field(call,"provisional")),"final clears only its partial");
        state(call,NativeCall.Step.LISTEN);call.began();call.partial("second partial");
        Reader.pendingWords=null;call.rememberWords();
        check("first final second partial".equals(Reader.pendingWords),"recovery retains confirmed and partial text");
        call.rememberWords();check("first final second partial".equals(Reader.pendingWords),"recovery does not duplicate same text");
        call.heard("second final");
        check("first final second final".equals(field(call,"confirmed").toString()),"continuous segments retained");
        state(call,NativeCall.Step.LISTEN);call.missed();
        check("first final second final".equals(field(call,"confirmed").toString()),"no-match retains confirmed text");
        check(field(call,"step")==NativeCall.Step.RETRY,"no-match retries");
        java.lang.reflect.Field request=NativeCall.class.getDeclaredField("resumeRequested");request.setAccessible(true);request.set(call,false);
        state(call,NativeCall.Step.PLAYER);call.requestResume();
        check(Boolean.TRUE.equals(field(call,"resumeRequested")),"emergency mic available during player");
        request.set(call,false);state(call,NativeCall.Step.REPLY);call.requestResume();
        check(Boolean.TRUE.equals(field(call,"resumeRequested")),"emergency mic available during reply wait");
        request.set(call,false);state(call,NativeCall.Step.LISTEN);call.requestResume();
        check(Boolean.TRUE.equals(field(call,"resumeRequested")),"emergency mic restarts an internal LISTEN state too");
        Reader.pendingWords=null;
    }
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    NativeScreen screen(String format,int percent,boolean pause,boolean composer) throws Exception {
        runOnMainSync(()->activity.screen(format,percent,pause,composer));waitForIdleSync();
        getUiAutomation().waitForIdle(150,3000);
        AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();
        if(root==null || !Target.APP.contentEquals(root.getPackageName()))throw new AssertionError("Fixture not focused");
        return new NativeScreen(root,root.getWindowId());
    }
    @Override public void onStart(){
        Bundle result=new Bundle();
        try{
            activity=(FixtureActivity)startActivitySync(new Intent(getTargetContext(),FixtureActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            for(String format:new String[]{"text","writing","code","table","image"}){
                NativeScreen s=screen(format,-1,false,true);
                check(s.hasComposer(),format+" composer");check(s.writable(),format+" writable");
                check(s.newest(new HashSet<>(),false)!=null,format+" Read aloud");
                check(s.isReply(s.lastRow()),format+" classified reply");
            }
            NativeScreen end=screen("text",100,false,true);
            check(end.bar!=null && end.close!=null,"finished player present");
            check(end.percent==100000 && end.playControl,"finished range + Play");
            check("range".equals(end.progressSource),"unnamed range supported");
            NativeScreen replay=screen("replayPlayer",92,false,true);
            check(replay.bar!=null && replay.playControl,"Replay transport recognized at stale progress");
            check(PlaybackEnd.finished(replay.percent,true,true,replay.playControl,true,false),"stale range with Replay completes after observed audio");
            NativeScreen unidentified=screen("namedUnknown",100,false,true);
            check(unidentified.bar!=null && !unidentified.incompletePlayer,"named slider verifies player with unfamiliar transport");
            check(!unidentified.playControl && !unidentified.pausedControl,"unknown transport not guessed");
            check(unidentified.percent==100000,"range exposed without known transport");
            check(PlaybackEnd.finished(unidentified.percent,false,false,false,true,false),"end range closes unknown idle transport");
            NativeScreen active=screen("text",25,true,true);
            check(active.bar!=null && active.pausedControl,"active Pause transport");
            check(active.percent==25000,"active range");
            check(!PlaybackClock.finished(active.percent,true,false,1000000),"active never completed by timer");
            NativeScreen paused=screen("text",50,false,true);
            check(!PlaybackClock.finished(paused.percent,true,true,1000000),"middle pause not completion");
            NativeScreen unknown=screen("unknownPlayer",-1,false,true);
            check(unknown.bar!=null && unknown.playControl && unknown.percent==-1,"player without slider preserved");
            NativeScreen menu=screen("menu",-1,false,false);
            check(!menu.hasComposer() && !menu.writable(),"menu does not throw or permit dictation");
            NativeScreen block=screen("noRead",-1,false,true);
            check(block.newest(new HashSet<>(),false)==null,"unreadable format has no forged Read");
            NativeScreen duplicate=screen("twoPlayers",-1,false,true);
            check(duplicate.incompletePlayer,"ambiguous player rejected");
            check(activity.playerClicks==0,"snapshot tests never click player");
            speechBuffer();
            result.putString("stream","PASS: "+checks+" production NativeScreen checks on Android fixture UI\n");finish(Activity.RESULT_OK,result);
        }catch(Throwable failure){result.putString("stream","FAIL: "+failure+"\n"+android.util.Log.getStackTraceString(failure));finish(Activity.RESULT_CANCELED,result);}
    }
}
