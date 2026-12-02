package app.blackbubble.reader;

/** Observed playback signals, never a timer based on estimated response duration. */
final class PlaybackEnd {
    static boolean finished(int progress,boolean audioSeen,boolean sawPause,boolean play,boolean quiet,boolean userPaused){
        if(!quiet)return false;
        return progress==100000 || (play && audioSeen && sawPause && !userPaused);
    }
}
