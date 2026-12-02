package app.blackbubble.reader;
import android.content.*;
import android.view.*;
import android.widget.TextView;

/** Test-only receiver: inspect the fixture's own View tree without suppressing accessibility. */
public final class FixtureProbe extends BroadcastReceiver {
    static void append(StringBuilder xml,View v){
        if(v.getVisibility()!=View.VISIBLE)return;
        int[] xy=new int[2];v.getLocationOnScreen(xy);
        String label=v.getContentDescription()==null?"":v.getContentDescription().toString();
        String text=v instanceof TextView?((TextView)v).getText().toString():"";
        xml.append("<node label=\"").append(android.text.TextUtils.htmlEncode(label)).append("\" text=\"")
            .append(android.text.TextUtils.htmlEncode(text)).append("\" x=\"").append(xy[0]).append("\" y=\"").append(xy[1])
            .append("\" w=\"").append(v.getWidth()).append("\" h=\"").append(v.getHeight()).append("\" enabled=\"").append(v.isEnabled()).append("\">");
        if(v instanceof ViewGroup){ViewGroup group=(ViewGroup)v;for(int i=0;i<group.getChildCount();i++)append(xml,group.getChildAt(i));}
        xml.append("</node>");
    }
    @Override public void onReceive(Context c,Intent intent){
        try{
            if(Reader.current==null){setResultData("unbound");return;}
            String action=intent.getStringExtra("action");
            if("show".equals(action))Reader.current.arm(true);
            if("end".equals(action))Reader.current.end(Reader.ENDED);
            java.lang.reflect.Field field=Reader.class.getDeclaredField("overlay");field.setAccessible(true);
            View overlay=(View)field.get(Reader.current);
            StringBuilder xml=new StringBuilder("<snapshot position=\"").append(Reader.current.prefs().getFloat("floatY",-1)).append("\">");
            xml.append("<overlay>");if(overlay!=null)append(xml,overlay);xml.append("</overlay><app clicks=\"");
            FixtureActivity a=FixtureActivity.current;xml.append(a==null?-1:a.navigationClicks).append("\">");
            if(a!=null)append(xml,a.root);xml.append("</app></snapshot>");
            setResultData(android.util.Base64.encodeToString(xml.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8),android.util.Base64.NO_WRAP));
        }catch(Exception e){setResultData("error:"+e);}
    }
}
