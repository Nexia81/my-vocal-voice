package app.blackbubble.reader;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

/** Shared, theme-aware settings rows for Home and the call overlay. */
final class SettingsPanel {
    final Context context;
    final LinearLayout body;
    SettingsPanel(Context context){
        this.context=context;body=new LinearLayout(context);body.setOrientation(1);
        body.setPadding(dp(18),dp(8),dp(18),dp(18));
    }
    private int dp(int value){return Whisper.dp(context,value);}
    void heading(String text){
        TextView view=label(text,12,Appearance.accent(context));
        view.setTypeface(null,Typeface.BOLD);view.setLetterSpacing(.08f);
        view.setPadding(dp(4),dp(20),0,dp(9));view.setAccessibilityHeading(true);body.addView(view);
    }
    TextView label(String text,int size,int color){
        TextView view=new TextView(context);view.setText(I18n.text(context,text));view.setTextSize(size);view.setTextColor(color);return view;
    }
    void note(String text){
        TextView view=label(text,14,0xffbbbfc5);view.setPadding(dp(4),dp(10),dp(4),dp(8));body.addView(view);
    }
    void row(String title,String subtitle,Runnable action){
        LinearLayout row=new LinearLayout(context);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(16),dp(14),dp(14),dp(14));
        LinearLayout words=new LinearLayout(context);words.setOrientation(1);
        TextView name=label(title,17,0xfff1f0ed);name.setTypeface(null,Typeface.BOLD);words.addView(name);
        if(subtitle!=null && !subtitle.isEmpty()){
            TextView detail=label(subtitle,13,0xffb7bec7);detail.setPadding(0,dp(5),dp(8),0);words.addView(detail);
        }
        row.addView(words,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=label("›",26,Appearance.accent(context));row.addView(arrow);
        GradientDrawable background=new GradientDrawable();background.setColor(0xff1d242c);background.setCornerRadius(dp(18));
        background.setStroke(dp(1),Appearance.alpha(Appearance.accent(context),45));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(Appearance.alpha(Appearance.accent(context),45)),background,null));
        row.setMinimumHeight(dp(60));row.setFocusable(true);row.setClickable(true);
        row.setContentDescription(I18n.text(context,title)+(subtitle==null?"":". "+I18n.text(context,subtitle)));
        row.setAccessibilityDelegate(new View.AccessibilityDelegate(){
            @Override public void onInitializeAccessibilityNodeInfo(View view,android.view.accessibility.AccessibilityNodeInfo info){
                super.onInitializeAccessibilityNodeInfo(view,info);info.setClassName("android.widget.Button");
            }
        });
        words.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams size=new LinearLayout.LayoutParams(-1,-2);size.bottomMargin=dp(8);body.addView(row,size);
    }
    ScrollView scroll(){ScrollView scroll=new ScrollView(context);scroll.setFillViewport(false);scroll.addView(body);return scroll;}
    void style(AlertDialog dialog){
        GradientDrawable background=new GradientDrawable();background.setColor(0xff10171f);background.setCornerRadius(dp(24));
        dialog.getWindow().setBackgroundDrawable(background);
        int id=context.getResources().getIdentifier("alertTitle","id","android");
        TextView title=dialog.findViewById(id);if(title!=null){title.setTextColor(0xfff1f0ed);title.setTextSize(22);}
        Button close=dialog.getButton(AlertDialog.BUTTON_POSITIVE);if(close!=null){close.setTextColor(Appearance.accent(context));close.setAllCaps(false);}
        close=dialog.getButton(AlertDialog.BUTTON_NEGATIVE);if(close!=null){close.setTextColor(Appearance.accent(context));close.setAllCaps(false);}
    }
}
