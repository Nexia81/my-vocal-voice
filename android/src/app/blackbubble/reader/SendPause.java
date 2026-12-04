package app.blackbubble.reader;

/** Local preference bounds. Existing valid choices are never replaced by the default. */
final class SendPause {
    static final int MIN=2,MAX=15,INITIAL=5;
    static int valid(int seconds){return seconds>=MIN && seconds<=MAX?seconds:INITIAL;}
}
