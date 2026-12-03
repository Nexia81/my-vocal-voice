package app.blackbubble.reader;

public final class AudioInputRouteTest {
    static int checks;
    static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    static final class Fake implements AudioInputRoute.Driver {
        int[] devices={2};int selected=2,mode,sets,clears;boolean accept=true,connect=true,failMode;
        public int[] available(){return devices;}
        public int selected(){return selected;}
        public int mode(){return mode;}
        public void mode(int value){if(failMode)throw new SecurityException();mode=value;}
        public boolean select(int type){sets++;if(accept && connect)selected=type;return accept;}
        public void clear(){clears++;selected=2;}
    }
    public static void main(String[] args){
        Fake f=new Fake();AudioInputRoute r=new AudioInputRoute(f);
        check(r.prepare(100));check(f.mode==0 && f.sets==0);r.release();check(f.clears==0);
        f.devices=new int[]{2,7};check(r.prepare(100));check(f.mode==3 && f.selected==7);check(!r.lost());
        r.release();check(f.mode==0 && f.clears==1 && f.selected==2);
        f.devices=new int[]{2,26};check(r.prepare(100));check(f.selected==26);r.release();
        f.devices=new int[]{2,7,22};check(r.prepare(100));check(f.sets==2 && f.mode==0);
        f.devices=new int[]{2,7};f.connect=false;check(!r.prepare(100));check(!r.prepare(5099));
        check(r.prepare(5100));check(f.mode==0 && f.selected==2);check(r.diagnostic().contains("routeTimeoutAutomatic"));
        r.release();f.accept=false;check(r.prepare(100));check(f.mode==0);check(r.diagnostic().contains("routeRejectedAutomatic"));
        r.release();f.accept=true;f.connect=true;f.mode=3;int sets=f.sets;
        check(r.prepare(100));r.release();check(f.mode==3 && f.sets==sets);
        f.mode=0;check(r.prepare(100));f.selected=2;check(r.lost());r.release();check(f.mode==0);
        f.failMode=true;check(r.prepare(100));check(r.diagnostic().contains("routeUnavailableAutomatic"));
        System.out.println("Audio routing: "+checks+" checks passed");
    }
}
