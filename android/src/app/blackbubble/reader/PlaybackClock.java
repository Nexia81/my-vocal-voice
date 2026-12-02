package app.blackbubble.reader;

/** Passive playback interlock: no recordings, audio capture, or added permissions. */
final class PlaybackClock {
    static final long QUIET=500;
    boolean active,seen;
    private long quietSince=-1;
    void reset(){active=seen=false;quietSince=-1;}
    void observe(long now,boolean playing){
        active=playing;
        if(playing){seen=true;quietSince=-1;}
        else if(quietSince<0)quietSince=now;
    }
    boolean quiet(long now){return !active && (!seen || quietSince>=0 && now-quietSince>=QUIET);}
    static boolean finished(int position,boolean sawPause,boolean play,long unchangedMs){
        return position==100_000;
    }
    static int percent(float min,float max,float current){
        if(!Float.isFinite(min) || !Float.isFinite(max) || !Float.isFinite(current) || max<=min || current<min || current>max)return -1;
        return Math.round((current-min)/(max-min)*100_000);
    }
}
