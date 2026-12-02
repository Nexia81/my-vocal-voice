package app.blackbubble.reader;

import android.app.LocaleManager;
import android.content.Context;
import android.os.LocaleList;
import java.util.Locale;

final class I18n {
    static final String[] LANGUAGES={"Automatico / Automatic", "Italiano", "English", "Français", "Español"};
    static final String[] UI_TAGS={"", "it", "en", "fr", "es"};
    static final String[] SPEECH_TAGS={"", "it-IT", "en-US", "fr-FR", "es-ES"};
    static String text(Context c,String words){
        if(words==null)return "";
        String[] lines=words.split("\n",-1);
        for(int i=0;i<lines.length;i++)lines[i]=UiStrings.text(c,lines[i]);
        return String.join("\n",lines);
    }
    static String speechTag(Context c){
        String chosen=Appearance.prefs(c).getString("speechLanguage","");
        for(String tag:SPEECH_TAGS)if(!tag.isEmpty() && tag.equals(chosen))return tag;
        LocaleManager manager=c.getSystemService(LocaleManager.class);
        LocaleList system=manager==null?LocaleList.getDefault():manager.getSystemLocales();
        return system.isEmpty()?"en-US":system.get(0).toLanguageTag();
    }
    static int speechSelection(Context c){
        String value=Appearance.prefs(c).getString("speechLanguage","");
        for(int i=0;i<SPEECH_TAGS.length;i++)if(SPEECH_TAGS[i].equals(value))return i;
        return 0;
    }
    static int uiSelection(Context c){
        LocaleList selected=c.getSystemService(LocaleManager.class).getApplicationLocales();
        if(selected.isEmpty())return 0;
        for(int i=1;i<UI_TAGS.length;i++)if(UI_TAGS[i].equals(selected.get(0).getLanguage()))return i;
        return 0;
    }
}
