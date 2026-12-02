package app.blackbubble.reader;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

final class Appearance {
    static final String[] THEMES={"Grafite e argento", "Nero e viola", "Nero e rosa", "Blu notte e acquamarina", "Ambra e oro"};
    static final int[] ACCENTS={0xffddd8d0,0xffa78bfa,0xfff472b6,0xff5eead4,0xffffd45b};
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("controls",Context.MODE_PRIVATE);}
    static int theme(Context c){int n=prefs(c).getInt("theme",0);return n>=0 && n<THEMES.length?n:0;}
    static int accent(Context c){return color(c,"accentColor",ACCENTS[theme(c)]);}
    static int sphere(Context c){return accent(c);}
    static int background(Context c){return color(c,"backgroundColor",theme(c)==3?0xff08131d:theme(c)==4?0xff171207:0xff111214);}
    static int color(Context c,String key,int fallback){
        try{return Color.parseColor(prefs(c).getString(key,String.format("#%06X",fallback&0xffffff)));}
        catch(IllegalArgumentException e){return fallback;}
    }
    static int alpha(int color,int alpha){return (color&0xffffff)|(alpha<<24);}
    static int darken(int color,float amount){return Color.rgb((int)(Color.red(color)*amount),(int)(Color.green(color)*amount),(int)(Color.blue(color)*amount));}
}
