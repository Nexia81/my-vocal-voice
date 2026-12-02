package app.blackbubble.reader;

import android.content.Context;
import android.graphics.*;
import android.view.*;

/** The circle is a preview mask; the renderer applies the same mask to the saved square. */
final class PhotoCropView extends View {
    private final Bitmap image;
    final PhotoFrame frame;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final ScaleGestureDetector pinch;
    private float lastX,lastY;
    private int pointer=-1;
    Runnable changed=()->{};
    PhotoCropView(Context context,Bitmap image){
        super(context);this.image=image;frame=new PhotoFrame(image.getWidth(),image.getHeight());
        setContentDescription(I18n.text(context,"Inquadratura della foto"));setFocusable(true);
        pinch=new ScaleGestureDetector(context,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
            @Override public boolean onScale(ScaleGestureDetector d){
                frame.zoom(frame.zoom*d.getScaleFactor(),d.getFocusX()-getWidth()/2f,d.getFocusY()-getHeight()/2f,diameter());
                update();return true;
            }
        });
    }
    private float diameter(){return Math.max(1,Math.min(getWidth(),getHeight())*.90f);}
    void update(){invalidate();changed.run();}
    void zoomProgress(int value){frame.zoom(frame.zoomAt(value),0,0,diameter());update();}
    private void drawPhoto(Canvas canvas,float centerX,float centerY,float size){
        canvas.save();canvas.translate(centerX,centerY);
        float scale=frame.scale(size);canvas.scale(scale,scale);canvas.translate(-frame.x,-frame.y);
        paint.setStyle(Paint.Style.FILL);paint.setColor(Color.WHITE);
        canvas.drawBitmap(image,0,0,paint);canvas.restore();
    }
    @Override protected void onDraw(Canvas canvas){
        canvas.drawColor(Appearance.background(getContext()));
        drawPhoto(canvas,getWidth()/2f,getHeight()/2f,diameter());
        Path shade=new Path();shade.setFillType(Path.FillType.EVEN_ODD);
        shade.addRect(0,0,getWidth(),getHeight(),Path.Direction.CW);
        shade.addCircle(getWidth()/2f,getHeight()/2f,diameter()/2,Path.Direction.CW);
        paint.setStyle(Paint.Style.FILL);paint.setColor(0xbb000000);canvas.drawPath(shade,paint);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Whisper.dp(getContext(),2));
        paint.setColor(Appearance.accent(getContext()));
        canvas.drawCircle(getWidth()/2f,getHeight()/2f,diameter()/2,paint);
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        getParent().requestDisallowInterceptTouchEvent(true);pinch.onTouchEvent(event);
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){
            pointer=event.getPointerId(0);lastX=event.getX();lastY=event.getY();return true;
        }
        if(action==MotionEvent.ACTION_POINTER_UP){
            int active=event.getActionIndex()==0?1:0;
            pointer=event.getPointerId(active);lastX=event.getX(active);lastY=event.getY(active);return true;
        }
        if(action==MotionEvent.ACTION_MOVE){
            int index=event.findPointerIndex(pointer);
            if(index>=0){
                float x=event.getX(index),y=event.getY(index);
                if(!pinch.isInProgress() && event.getPointerCount()==1){frame.pan(x-lastX,y-lastY,diameter());update();}
                lastX=x;lastY=y;
            }
            return true;
        }
        if(action==MotionEvent.ACTION_UP){pointer=-1;performClick();return true;}
        if(action==MotionEvent.ACTION_CANCEL){pointer=-1;return true;}
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
    Bitmap export(){
        Bitmap result=Bitmap.createBitmap(768,768,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(result);canvas.drawColor(Appearance.background(getContext()));
        drawPhoto(canvas,384,384,768);return result;
    }
}
