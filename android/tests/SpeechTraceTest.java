package app.blackbubble.reader;

public final class SpeechTraceTest {
    public static void main(String[] args){
        SpeechTrace trace=new SpeechTrace(1000);
        for(int i=0;i<1000;i++)trace.add(1000+i*1000L,i,"callback","chars=7");
        String out=trace.snapshot();
        if(!out.contains("dropped=744") || out.split("\n").length!=257)throw new AssertionError("bounded");
        if(!out.contains("tMs=744000 cycle=744") || !out.contains("tMs=999000 cycle=999"))throw new AssertionError("timestamps");
        if(out.contains("tMs=743000"))throw new AssertionError("old rows removed");
        if(!out.contains("voiceSilence=unverified"))throw new AssertionError("no inferred silence");
        if(!out.contains("timeoutSupport=unverified"))throw new AssertionError("no unsupported claims");
        System.out.println("Speech timeline: 5 checks passed");
    }
}
