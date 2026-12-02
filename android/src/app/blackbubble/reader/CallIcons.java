package app.blackbubble.reader;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.content.res.ColorStateList;
import android.graphics.drawable.RippleDrawable;
import android.widget.ImageButton;

final class CallIcons {
    enum Kind { START, END, SETTINGS, MIC, NAVIGATE }
    static ImageButton button(Context c,Kind kind,String label,Runnable action){
        ImageButton button=new ImageButton(c);int accent=Appearance.accent(c);
        int tint=kind==Kind.END?0xffff687d:accent;
        button.setContentDescription(I18n.text(c,label));button.setImageDrawable(new Glyph(kind,tint));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(Appearance.alpha(tint,65)),
                Whisper.shape(c,Appearance.background(c),Appearance.alpha(tint,110)),null));
        button.setPadding(Whisper.dp(c,14),Whisper.dp(c,14),Whisper.dp(c,14),Whisper.dp(c,14));
        button.setOnClickListener(v->action.run());return button;
    }
    private static final class Glyph extends Drawable {
        final Kind kind;final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        Glyph(Kind kind,int color){this.kind=kind;paint.setColor(color);paint.setStrokeWidth(1.8f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
        @Override public void draw(Canvas canvas){
            canvas.save();canvas.translate(getBounds().left,getBounds().top);canvas.scale(getBounds().width()/24f,getBounds().height()/24f);
            paint.setStyle(Paint.Style.STROKE);Path p=new Path();
            if(kind==Kind.SETTINGS){
                for(int i=0;i<32;i++){
                    double angle=i*Math.PI/16-Math.PI/2;float r=(i%4==0 || i%4==3)?8:10;
                    float x=12+(float)Math.cos(angle)*r,y=12+(float)Math.sin(angle)*r;
                    if(i==0)p.moveTo(x,y);else p.lineTo(x,y);
                }
                p.close();canvas.drawPath(p,paint);canvas.drawCircle(12,12,3.2f,paint);
            }else if(kind==Kind.MIC){
                canvas.drawRoundRect(9,3,15,14,3,3,paint);p.moveTo(6,11);p.cubicTo(6,20,18,20,18,11);canvas.drawPath(p,paint);
                canvas.drawLine(12,18,12,22,paint);canvas.drawLine(9,22,15,22,paint);
            }else if(kind==Kind.NAVIGATE){
                canvas.drawRoundRect(3,4,21,20,2,2,paint);canvas.drawLine(9,4,9,20,paint);
                canvas.drawLine(12,9,18,9,paint);canvas.drawLine(12,14,17,14,paint);
            }else if(kind==Kind.START){
                p.moveTo(6,3);p.lineTo(9,7);p.lineTo(7,10);p.cubicTo(8,13,11,16,14,17);p.lineTo(17,15);p.lineTo(21,18);p.lineTo(20,21);p.cubicTo(12,23,1,12,3,5);p.close();canvas.drawPath(p,paint);
            }else{
                p.moveTo(3,12);p.quadTo(12,5,21,12);p.lineTo(20,17);p.lineTo(15,15);p.lineTo(15,12);p.quadTo(12,11,9,12);p.lineTo(9,15);p.lineTo(4,17);p.close();canvas.drawPath(p,paint);
            }
            canvas.restore();
        }
        @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
