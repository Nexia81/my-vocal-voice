package app.blackbubble.reader;

/** Bounded metadata only: no audio, words, device names or persistent background log. */
final class SpeechTrace {
    private static final int CAPACITY=256;
    private final String[] rows=new String[CAPACITY];
    private final long origin;
    private int next,count,dropped;
    SpeechTrace(long origin){this.origin=origin;}
    void add(long now,int cycle,String event,String state){
        rows[next]="tMs="+Math.max(0,now-origin)+" cycle="+cycle+" event="+event+" "+state;
        next=(next+1)%CAPACITY;if(count<CAPACITY)count++;else dropped++;
    }
    String snapshot(){
        StringBuilder out=new StringBuilder("Speech timeline: clock=elapsedRealtime capacity=").append(CAPACITY)
            .append(" dropped=").append(dropped).append(" voiceSilence=unverified timeoutOptions=notRequested timeoutSupport=unverified segmentedSupport=unverified\n");
        for(int i=0;i<count;i++)out.append(rows[(next-count+i+CAPACITY)%CAPACITY]).append('\n');
        return out.toString();
    }
}
