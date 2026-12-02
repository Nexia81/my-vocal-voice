package app.blackbubble.reader;

import android.content.Context;
import java.util.Locale;
import java.util.StringJoiner;

/** Display language follows app resources; recognition language is independent. */
final class SpeechText {
    static String get(Context c,int resource){return get(c,resource,I18n.speechTag(c));}
    static String get(Context c,int resource,String tag){return line(c,tag,resource);}
    static String stopPart(Context c,int resource,boolean localized){return line(c,null,resource);}
    static String choice(Context c,String tag,int... resources){return line(c,tag,resources);}
    private static String line(Context c,String tag,int... resources){
        Locale display=c.getResources().getConfiguration().getLocales().get(0);
        StringJoiner words=new StringJoiner("\n\n");
        for(int id:resources){
            String[] values=c.getResources().getStringArray(id);
            boolean filipino="fil".equals(display.getLanguage()) || "tl".equals(display.getLanguage());
            words.add(values[filipino && values.length>1?1:0]);
        }
        Locale requested=Locale.forLanguageTag(tag==null?I18n.speechTag(c):tag);
        return words.toString().replace("%1$s",requested.getDisplayName(display));
    }
}
