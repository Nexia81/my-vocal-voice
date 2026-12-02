package app.blackbubble.reader;

public final class PlaybackEndTest {
    static int checks;
    static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        check(PlaybackEnd.finished(92173,true,true,true,true,false));
        check(PlaybackEnd.finished(-1,true,true,true,true,false));
        check(!PlaybackEnd.finished(92173,true,true,false,true,false));
        check(!PlaybackEnd.finished(92173,true,true,true,false,false));
        check(!PlaybackEnd.finished(92173,true,true,true,true,true));
        check(!PlaybackEnd.finished(92173,false,true,true,true,false));
        check(!PlaybackEnd.finished(92173,true,false,true,true,false));
        check(PlaybackEnd.finished(100000,false,false,true,true,false));
        check(PlaybackEnd.finished(100000,true,true,false,true,false));
        check(PlaybackEnd.finished(100000,false,false,false,true,false));
        check(!PlaybackEnd.finished(100000,true,true,true,false,false));
        check(!PlaybackEnd.finished(0,false,false,true,true,false));
        System.out.println("PlaybackEnd: "+checks+" checks passed");
    }
}
