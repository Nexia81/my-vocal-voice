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
    void pausePreferences() throws Exception {
        android.content.SharedPreferences prefs=getTargetContext().getSharedPreferences("controls",Context.MODE_PRIVATE);
        boolean existed=prefs.contains("pauseSeconds");int saved=Home.pauseSeconds(prefs);
        try{
            prefs.edit().remove("pauseSeconds").commit();check(Home.pauseSeconds(prefs)==5,"initial pause only when unset");
            for(int seconds=2;seconds<=15;seconds++){
                prefs.edit().putInt("pauseSeconds",seconds).commit();check(Home.pauseSeconds(prefs)==seconds,"every step retained "+seconds);
                Context fresh=getTargetContext().createPackageContext(getTargetContext().getPackageName(),0);
                check(Home.pauseSeconds(fresh.getSharedPreferences("controls",Context.MODE_PRIVATE))==seconds,"local persistence "+seconds);
            }
            for(int old:new int[]{2,3,5}){
                prefs.edit().putInt("pauseSeconds",old).commit();check(Home.pauseSeconds(prefs)==old,"old choice preserved "+old);
            }
            prefs.edit().putInt("pauseSeconds",99).commit();check(Home.pauseSeconds(prefs)==5,"invalid value fallback");
        }finally{if(existed)prefs.edit().putInt("pauseSeconds",saved).commit();else prefs.edit().remove("pauseSeconds").commit();}
    }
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
        long anchor=(Long)field(call,"sendAnchor"),deadline=(Long)field(call,"sendAfter");
        state(call,NativeCall.Step.LISTEN);call.began();call.voiceEnded();call.voiceEnded();call.missed();
        check((Long)field(call,"sendAnchor")==anchor,"empty activity cycle preserves message anchor");
        check((Long)field(call,"sendAfter")==deadline,"empty activity cycle does not renew configured wait");
        check(Boolean.FALSE.equals(field(call,"awaitingResult")),"completed empty cycle clears pending result");
        check("first final second final".equals(field(call,"confirmed").toString()),"empty cycle keeps all confirmed words");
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
        runOnMainSync(()->activity.screen(format,percent,pause,composer));return snapshot();
    }
    NativeScreen snapshot() throws Exception {
        waitForIdleSync();
        getUiAutomation().waitForIdle(150,3000);
        getUiAutomation().clearCache();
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
            NativeScreen compact=screen("compactIdle",-1,false,true);
            check(compact.hasComposer(),"new UI composer present");
            check(compact.voice==null,"voice is outside the compact composer");
            check(compact.finishedGenerating(),"new UI with header voice and compact composer must be ready");
            check("compact-navigation".equals(compact.composerMode),"new UI uses the navigation anchor");
            check(compact.newest(new HashSet<>(),false)!=null,"Read aloud still found with bottom navigation");
            check(compact.rows()==1,"three-column navigation is not the conversation collection");
            String listing=ScreenDescription.read(getUiAutomation().getRootInActiveWindow(),compact.window,getTargetContext().getResources(),()->true);
            check(listing.contains("control=Dictation"),"diagnostic names survive the bottom navigation collection");
            check(!listing.contains("fixture response"),"diagnostic does not include response text");
            check(!listing.contains("control=Assistant"),"diagnostic excludes navigation values");
            check(compact.put("fixture draft"),"new UI accepts dictated text");
            NativeScreen edited=snapshot();
            check(edited.send!=null && edited.send.actionable(),"Send replaces Dictation without losing composer");
            check(edited.matches(NativeScreen.fingerprint("fixture draft")),"dictated draft remains verified");
            int clicked=activity.navigationClicks;
            check(edited.send.info.performAction(AccessibilityNodeInfo.ACTION_CLICK),"new UI Send action accepted");
            NativeScreen sent=snapshot();
            check(activity.navigationClicks==clicked+1 && sent.finishedGenerating(),"send restores idle compact composer");
            NativeScreen typed=screen("compactSend",-1,false,true);
            check(typed.hasComposer() && typed.send!=null && !typed.writable(),"typed new UI has Send and cannot overwrite draft");
            NativeScreen stopped=screen("compactStop",-1,false,true);
            check(stopped.hasComposer() && stopped.streaming() && !stopped.finishedGenerating(),"new UI streaming Stop blocks listening/reading");
            NativeScreen externalStop=screen("compactExternalStop",-1,false,true);
            check(externalStop.streaming() && !externalStop.finishedGenerating(),"header Stop blocks compact idle composer");
            NativeScreen header=screen("compactHeader",-1,false,true);
            check(header.finishedGenerating() && "compact-header".equals(header.composerMode),"header voice anchors compact composer when nav is absent");
            check(!screen("compactUnknown",-1,false,true).hasComposer(),"unknown compact action is not guessed");
            check(!screen("compactUnanchored",-1,false,true).finishedGenerating(),"unanchored compact group is not ready");
            check(!screen("compactIdle",-1,false,false).hasComposer(),"navigation without editor does not become a conversation");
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
            pausePreferences();speechBuffer();
            result.putString("stream","PASS: "+checks+" production NativeScreen checks on Android fixture UI\n");finish(Activity.RESULT_OK,result);
        }catch(Throwable failure){result.putString("stream","FAIL: "+failure+"\n"+android.util.Log.getStackTraceString(failure));finish(Activity.RESULT_CANCELED,result);}
    }
}
