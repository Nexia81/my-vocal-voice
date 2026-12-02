package app.blackbubble.reader;

/** Numeric/semantic player signals only. Never infer completion from colour or elapsed wall time. */
final class PlayerProgress {
    static int fromTimes(CharSequence text){
        if(text==null || text.length()>48)return -1;
        java.util.regex.Matcher m=java.util.regex.Pattern.compile(
            "\\s*(\\d{1,3}:\\d{2}(?::\\d{2})?)\\s*(?:/|of|di|sur|de)\\s*(\\d{1,3}:\\d{2}(?::\\d{2})?)\\s*").matcher(text);
        if(!m.matches())return -1;
        long current=seconds(m.group(1)),total=seconds(m.group(2));
        return current<0 || total<=0 || current>total?-1:(int)(current*100000/total);
    }
    private static long seconds(String text){
        String[] parts=text.split(":");long value=0;
        for(int i=0;i<parts.length;i++){
            int n=Integer.parseInt(parts[i]);if(i>0 && n>59)return -1;value=value*60+n;
        }
        return value;
    }
    static boolean complete(CharSequence state){
        if(state==null)return false;
        for(String name:new String[]{"Playback completed","Playback finished","Audio finished","Riproduzione completata","Riproduzione terminata","Lecture terminée","Lecture terminée.","Reproducción finalizada"})
            if(name.contentEquals(state))return true;
        return false;
    }
}
