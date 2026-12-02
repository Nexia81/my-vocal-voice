package app.blackbubble.reader;

public final class PhotoFrameTest {
    static int checks;
    static void same(float expected,float actual){checks++;if(Math.abs(expected-actual)>.002f)throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        PhotoFrame portrait=new PhotoFrame(800,1200);
        same((float)(800/Math.hypot(800,1200)),portrait.minZoom);same(400,portrait.x);same(600,portrait.y);
        same(.5f,portrait.scale(400));
        portrait.pan(0,100,400);same(400,portrait.y);
        portrait.pan(0,1000,400);same(400,portrait.y);
        portrait.pan(0,-1000,400);same(800,portrait.y);
        portrait.pan(200,0,400);same(400,portrait.x);
        portrait.fit();same(portrait.minZoom,portrait.zoom);same(600,portrait.y);
        portrait.reset();same(1,portrait.zoom);same(600,portrait.y);
        PhotoFrame square=new PhotoFrame(1000,1000);
        square.zoom(2,0,0,400);same(2,square.zoom);
        square.pan(100,0,400);same(375,square.x);
        square.pan(10000,0,400);same(250,square.x);
        square.reset();square.zoom(2,50,0,400);
        same(562.5f,square.x); // Finger points to the same source pixel after zoom.
        square.zoom(1,50,0,400);same(500,square.x);
        PhotoFrame landscape=new PhotoFrame(1600,800);
        landscape.fit();same((float)(800/Math.hypot(1600,800)),landscape.zoom);same(800,landscape.x);same(400,landscape.y);
        for(int p=0;p<=300;p+=10){
            landscape.zoom(landscape.zoomAt(p),0,0,400);same(p,landscape.progress());
        }
        landscape.restore(.25f,.5f,2);same(400,landscape.x);same(400,landscape.y);same(2,landscape.zoom);
        landscape.restore(-10,10,99);same(4,landscape.zoom);same(100,landscape.x);same(700,landscape.y);
        System.out.println(checks+" framing assertions passed");
    }
}
