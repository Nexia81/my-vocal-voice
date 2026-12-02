package app.blackbubble.reader;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

/** A decorative surface. Its parent owns all touch handling. */
final class BubbleView extends View {
    enum State { DOOR, WAITING, HEARING, READING }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private State state = State.WAITING;
    private long since;
    private RadialGradient fill, sheen;
    private float radius;
    private android.graphics.Bitmap portrait;
    private float level;
    void microphoneLevel(float rms){level=Math.max(0,Math.min(1,(rms+2)/12f));invalidate();}

    BubbleView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        java.io.File file=new java.io.File(context.getFilesDir(),"portrait.png");
        if(file.isFile() && !Appearance.prefs(context).getBoolean("useSphere",false))portrait=android.graphics.BitmapFactory.decodeFile(file.getAbsolutePath());
    }

    void setState(State next) {
        if (state == next) return;
        state = next;
        level = 0;
        since = SystemClock.uptimeMillis();
        invalidate();
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        radius = Math.min(w, h) * .32f;
        if (radius > 0) {
            fill = new RadialGradient(-radius*.30f,-radius*.36f,radius*1.55f,
                new int[]{Appearance.sphere(getContext()),Appearance.darken(Appearance.sphere(getContext()),.65f),0xff17191c,0xff08090b},
                new float[]{0,.34f,.73f,1},Shader.TileMode.CLAMP);
            sheen = new RadialGradient(0,0,radius*1.52f,
                new int[]{Appearance.alpha(Appearance.sphere(getContext()),90),Appearance.alpha(Appearance.sphere(getContext()),40),Appearance.alpha(Appearance.sphere(getContext()),0)},
                new float[]{0,.56f,1},Shader.TileMode.CLAMP);
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        if (fill == null) return;
        canvas.save();
        canvas.translate(getWidth() * .5f, getHeight() * .5f);
        long elapsed = SystemClock.uptimeMillis() - since;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);paint.setShader(sheen);
        paint.setAlpha(state==State.WAITING?75:190);
        canvas.drawCircle(0,0,radius*1.52f,paint);paint.setShader(null);
        float scale=1;
        if(state==State.HEARING)scale+=.05f*level;
        if(state==State.READING)scale+=.055f*(.5f+.5f*(float)Math.sin(elapsed/240.0));
        int theme=Appearance.accent(getContext());
        float ring=radius*1.12f;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2*getResources().getDisplayMetrics().density);
        paint.setColor(Appearance.alpha(theme,state==State.READING?210:90));
        canvas.drawCircle(0,0,ring,paint);
        if(state==State.READING || state==State.HEARING){
            canvas.save();canvas.rotate((elapsed%5000)/5000f*360);
            paint.setStrokeWidth((state==State.READING?5:3)*getResources().getDisplayMetrics().density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setShader(new android.graphics.SweepGradient(0,0,
                new int[]{Appearance.alpha(theme,0),Appearance.alpha(theme,40),theme,Appearance.alpha(theme,0)},
                new float[]{0,.35f,.78f,1}));
            canvas.drawCircle(0,0,ring,paint);paint.setShader(null);canvas.restore();
        }
        canvas.scale(scale, scale);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        paint.setShader(fill);
        paint.setAlpha(state == State.WAITING ? 100 : 255);
        canvas.drawCircle(0, 0, radius, paint);
        paint.setShader(null);
        paint.setAlpha(255);
        if(portrait!=null){
            int saved=canvas.save();
            android.graphics.Path clip=new android.graphics.Path();clip.addCircle(0,0,radius,android.graphics.Path.Direction.CW);canvas.clipPath(clip);
            int side=Math.min(portrait.getWidth(),portrait.getHeight());
            int left=(portrait.getWidth()-side)/2,top=(portrait.getHeight()-side)/2;
            canvas.drawBitmap(portrait,new android.graphics.Rect(left,top,left+side,top+side),new android.graphics.RectF(-radius,-radius,radius,radius),paint);
            canvas.restoreToCount(saved);
        }
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(getResources().getDisplayMetrics().density);
        paint.setColor(Appearance.sphere(getContext()));canvas.drawCircle(0,0,radius,paint);
        canvas.restore();
        if ((state == State.HEARING || state == State.READING) && isAttachedToWindow() && isShown())
            postInvalidateOnAnimation();
    }
}
