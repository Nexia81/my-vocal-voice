package app.blackbubble.reader;
import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;

/** Player + composer fixture for the actual Reader/NativeCall/recognition callback pipeline. */
public final class VoiceFixtureActivity extends Activity {
    static VoiceFixtureActivity current;
    static boolean audioActive,stallNextReady;
    static int starts,readyCallbacks,closes;
    LinearLayout root,player;
    float progress;
    @Override public void onCreate(Bundle b){super.onCreate(b);current=this;configure(100,false,false);}
    Button button(LinearLayout parent,String name,Runnable action){Button b=new Button(this);b.setText(name);b.setContentDescription(name);b.setOnClickListener(v->action.run());parent.addView(b);return b;}
    LinearLayout vertical(){LinearLayout v=new LinearLayout(this);v.setOrientation(1);return v;}
    void configure(int value,boolean active,boolean stall){configure(value,active,stall,false);}
    void configure(int value,boolean active,boolean stall,boolean compact){
        progress=value;audioActive=active;stallNextReady=stall;starts=readyCallbacks=closes=0;
        root=vertical();setContentView(root);
        if(compact)button(root,"Start a voice conversation",()->{});
        player=null;
        if(value>=0){player=vertical();root.addView(player);
        button(player,"Unfamiliar transport",()->{});
        View slider=new View(this){@Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){
            super.onInitializeAccessibilityNodeInfo(info);info.setClassName("android.widget.SeekBar");info.setContentDescription("Audio playback position");
            info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT,0,100,progress));
        }};
        slider.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);player.addView(slider,new LinearLayout.LayoutParams(-1,40));
        button(player,"Close",()->{root.removeView(player);closes++;});}
        LinearLayout rows=new LinearLayout(this){@Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(info);info.setCollectionInfo(AccessibilityNodeInfo.CollectionInfo.obtain(1,1,false));}};
        rows.setOrientation(1);rows.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);root.addView(rows,new LinearLayout.LayoutParams(-1,0,1));
        TextView response=new TextView(this);response.setText("fixture completed response");rows.addView(response);
        LinearLayout composer=vertical();root.addView(composer);
        EditText box=new EditText(this);box.setShowSoftInputOnFocus(false);box.setHint("Message");composer.addView(box);
        button(composer,"Attachment",()->{});button(composer,"Dictation",()->{});if(!compact)button(composer,"Start a voice conversation",()->{});
        if(compact){
            LinearLayout navigation=new LinearLayout(this){@Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(info);info.setCollectionInfo(AccessibilityNodeInfo.CollectionInfo.obtain(1,3,false));}};
            navigation.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);root.addView(navigation);
            for(String label:new String[]{"Home","Assistant","More"})button(navigation,label,()->{});
        }
        root.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
    }
}
