package app.blackbubble.reader;

final class OverlayPosition {
    static int pixel(float fraction,int span){return Math.round(Math.max(0,Math.min(1,fraction))*Math.max(0,span));}
    static float fraction(int pixel,int span){return span<=0?0:Math.max(0,Math.min(1,pixel/(float)span));}
    static int clamp(int pixel,int span){return Math.max(0,Math.min(Math.max(0,span),pixel));}
}
