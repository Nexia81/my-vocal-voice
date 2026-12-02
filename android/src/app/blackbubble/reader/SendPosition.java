package app.blackbubble.reader;

/** Bounded positioning before Send; this never supplies evidence for reading a reply. */
final class SendPosition {
    enum Action { READY, WAIT, SCROLL }
    static final int LIMIT=6;
    static final long SETTLE=900, TIME_LIMIT=10_000;
    private long started,after;
    int attempts;
    boolean refused;
    void reset(long now){started=now;after=0;attempts=0;refused=false;}
    Action next(long now,boolean atEnd,boolean canScroll){
        if(now-started>=TIME_LIMIT)return Action.READY;
        if(now<after)return Action.WAIT;
        if(atEnd || !canScroll || refused || attempts>=LIMIT)return Action.READY;
        return Action.SCROLL;
    }
    void scrolled(long now,boolean accepted){attempts++;refused=!accepted;after=accepted?now+SETTLE:0;}
}
