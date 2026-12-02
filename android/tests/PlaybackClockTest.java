package app.blackbubble.reader;

public final class PlaybackClockTest {
    static int checks;
    static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        PlaybackClock clock=new PlaybackClock();
        clock.observe(0,false);check(clock.quiet(0));
        clock.observe(100,true);check(!clock.quiet(100));check(clock.seen);
        clock.observe(200,false);check(!clock.quiet(699));check(clock.quiet(700));
        clock.observe(701,true);check(!clock.quiet(1500));
        clock.observe(1600,false);check(!clock.quiet(2099));check(clock.quiet(2100));
        clock.reset();check(!clock.seen);check(!clock.active);
        check(PlaybackClock.percent(0,1,.5f)==50000);
        check(PlaybackClock.percent(0,240,240)==100000);
        check(PlaybackClock.percent(10,110,60)==50000);
        check(PlaybackClock.percent(0,100,99)==99000);
        check(PlaybackClock.percent(0,0,0)==-1);
        check(PlaybackClock.percent(0,1,2)==-1);
        check(PlaybackClock.percent(0,1,Float.NaN)==-1);
        check(PlaybackClock.percent(0,Float.POSITIVE_INFINITY,1)==-1);
        check(!PlaybackClock.finished(50000,true,true,5000));
        check(!PlaybackClock.finished(-1,true,true,5000));
        check(!PlaybackClock.finished(99000,true,true,599));
        check(!PlaybackClock.finished(99000,false,true,600));
        check(!PlaybackClock.finished(99000,true,true,600));
        check(PlaybackClock.finished(100000,false,false,0));
        System.out.println("PlaybackClock: "+checks+" checks passed");
    }
}
