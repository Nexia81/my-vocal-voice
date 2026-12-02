package app.blackbubble.reader;

/** Image-space framing shared by the preview and the saved square. */
final class PhotoFrame {
    final float width,height,minZoom;
    float x,y,zoom=1;
    PhotoFrame(int width,int height){
        if(width<=0 || height<=0)throw new IllegalArgumentException();
        this.width=width;this.height=height;
        // Fit includes the image corners inside the circular mask, not just its long side.
        minZoom=(float)(Math.min(width,height)/Math.hypot(width,height));
        reset();
    }
    float scale(float diameter){return diameter/Math.min(width,height)*zoom;}
    void reset(){x=width/2;y=height/2;zoom=1;}
    void fit(){x=width/2;y=height/2;zoom=minZoom;}
    void restore(float normalX,float normalY,float value){
        if(!Float.isFinite(normalX) || !Float.isFinite(normalY) || !Float.isFinite(value))return;
        x=normalX*width;y=normalY*height;zoom=Math.max(minZoom,Math.min(4,value));clamp();
    }
    void pan(float dx,float dy,float diameter){
        if(diameter<=0)return;
        float s=scale(diameter);x-=dx/s;y-=dy/s;clamp();
    }
    void zoom(float value,float focusX,float focusY,float diameter){
        if(diameter<=0)return;
        float before=scale(diameter);
        float pointX=x+focusX/before,pointY=y+focusY/before;
        zoom=Math.max(minZoom,Math.min(4,value));
        float after=scale(diameter);
        x=pointX-focusX/after;y=pointY-focusY/after;clamp();
    }
    private void clamp(){
        float half=Math.min(width,height)/(2*zoom);
        x=width<=2*half?width/2:Math.max(half,Math.min(width-half,x));
        y=height<=2*half?height/2:Math.max(half,Math.min(height-half,y));
    }
    int progress(){return Math.round((float)(Math.log(zoom/minZoom)/Math.log(4/minZoom))*300);}
    float zoomAt(int progress){return minZoom*(float)Math.pow(4/minZoom,Math.max(0,Math.min(300,progress))/300f);}
}
