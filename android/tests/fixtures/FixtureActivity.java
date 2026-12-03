package app.blackbubble.reader;

import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;

/** Local test UI only; never included in the distributed application. */
public final class FixtureActivity extends Activity {
    static FixtureActivity current;
    LinearLayout root;
    int playerClicks;
    int navigationClicks;
    boolean replayTransport;
    boolean unknownTransport;
    @Override public void onCreate(Bundle b){
        super.onCreate(b);current=this;screen("text",-1,false,true);
        if(getIntent().getBooleanExtra("overlay",false))root.postDelayed(()->{if(Reader.current!=null)Reader.current.arm(true);},500);
    }
    Button button(LinearLayout parent,String name){
        Button b=new Button(this);b.setText(name);b.setContentDescription(name);b.setOnClickListener(v->{navigationClicks++;b.setText(name+" clicked "+navigationClicks);});parent.addView(b);return b;
    }
    LinearLayout vertical(){LinearLayout v=new LinearLayout(this);v.setOrientation(1);return v;}
    void screen(String format,int percent,boolean pause,boolean composer){
        root=vertical();setContentView(root);replayTransport=format.equals("replayPlayer");unknownTransport=format.equals("namedUnknown");
        boolean compact=format.startsWith("compact");
        if(compact && !format.equals("compactUnanchored"))button(root,"Start a voice conversation");
        if(format.equals("compactExternalStop"))button(root,"Stop generating");
        button(root,"Show overlay").setOnClickListener(v->{if(Reader.current!=null)Reader.current.arm(true);});
        if(percent>=0 || format.equals("unknownPlayer"))player(percent,pause);
        if(format.equals("twoPlayers")){player(100,false);player(50,false);}
        if(format.equals("menu")){button(root,"Project A");return;}
        LinearLayout rows=new LinearLayout(this){
            @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){
                super.onInitializeAccessibilityNodeInfo(info);info.setCollectionInfo(AccessibilityNodeInfo.CollectionInfo.obtain(1,1,false));
            }
        };
        rows.setOrientation(1);rows.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        root.addView(rows,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout row=vertical();rows.addView(row);row.setLongClickable(true);
        if(!format.equals("image")){
            LinearLayout body=vertical();row.addView(body);
            if(format.equals("writing") || format.equals("code")){body.setClickable(true);body.setLongClickable(true);}
            if(format.equals("code") || format.equals("table")){
                HorizontalScrollView inner=new HorizontalScrollView(this);body.addView(inner);
                TextView text=new TextView(this);text.setText("fixture formatted content");inner.addView(text);
            }else{
                TextView text=new TextView(this);text.setText("fixture response");body.addView(text);
            }
            if(format.equals("writing")){button(body,"Copy");button(body,"Share");}
        }else{
            ImageView image=new ImageView(this);image.setContentDescription("fixture image");row.addView(image,new LinearLayout.LayoutParams(100,100));
        }
        LinearLayout footer=vertical();row.addView(footer);
        button(footer,"Copy");
        if(!format.equals("noRead"))button(footer,"Read aloud");
        button(footer,"Share");button(footer,"More actions");
        if(composer){
            LinearLayout box=vertical();root.addView(box);
            EditText input=new EditText(this);input.setHint("Message");box.addView(input);
            button(box,"Attachment");
            if(format.equals("compactSend")){input.setText("fixture draft");button(box,"Send Message");}
            else if(format.equals("compactStop"))button(box,"Stop generating");
            else if(format.equals("compactUnknown"))button(box,"Unrecognized action");
            else {
                Button action=button(box,"Dictation");if(!compact)button(box,"Start a voice conversation");
                if(format.equals("compactIdle")){
                    input.addTextChangedListener(new android.text.TextWatcher(){
                        public void beforeTextChanged(CharSequence text,int start,int count,int after){}
                        public void onTextChanged(CharSequence text,int start,int before,int count){String name=text.length()==0?"Dictation":"Send Message";action.setContentDescription(name);action.setText(name);}
                        public void afterTextChanged(android.text.Editable text){}
                    });
                    action.setOnClickListener(v->{navigationClicks++;input.setText("");});
                }
            }
        }
        if(compact && !format.equals("compactHeader") && !format.equals("compactUnanchored")){
            LinearLayout navigation=new LinearLayout(this){
                @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){
                    super.onInitializeAccessibilityNodeInfo(info);info.setCollectionInfo(AccessibilityNodeInfo.CollectionInfo.obtain(1,3,false));
                }
            };
            navigation.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);root.addView(navigation);
            for(String label:new String[]{"Home","Assistant","More"})button(navigation,label);
        }
    }
    void player(int percent,boolean pause){
        LinearLayout player=vertical();root.addView(player);
        Button transport=button(player,unknownTransport?"Unfamiliar transport":pause?"Pause":replayTransport?"Replay":"Play");transport.setOnClickListener(v->playerClicks++);
        if(percent>=0){
            View progress=new View(this){
                @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){
                    super.onInitializeAccessibilityNodeInfo(info);info.setClassName("android.view.View");
                    info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT,0,1,percent/100f));
                }
            };
            if(unknownTransport)progress.setContentDescription("Audio playback position");
            progress.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);player.addView(progress,new LinearLayout.LayoutParams(-1,24));
        }
        button(player,"Close").setOnClickListener(v->{root.removeView(player);playerClicks++;});
    }
}
