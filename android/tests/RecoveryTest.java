package app.blackbubble.reader;

public final class RecoveryTest {
    static int checks;
    static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        check(PlayerProgress.fromTimes("03:11 / 03:11")==100000);
        check(PlayerProgress.fromTimes("00:55 / 03:11")==28795);
        check(PlayerProgress.fromTimes("1:00:00 sur 2:00:00")==50000);
        check(PlayerProgress.fromTimes("0:55")==-1);
        check(PlayerProgress.fromTimes("0:60 / 3:11")==-1);
        check(PlayerProgress.fromTimes("3:12 / 3:11")==-1);
        check(PlayerProgress.fromTimes("0:00 / 0:00")==-1);
        check(PlayerProgress.fromTimes("reply says 3:11 / 3:11")==-1);
        check(PlayerProgress.complete("Riproduzione completata"));
        check(!PlayerProgress.complete("Pausa"));
        check(!PlayerProgress.complete(null));
        check(SpeechDeadline.afterFinal(4000,3000,3500,2)==6000);
        check(SpeechDeadline.afterFinal(9000,3000,3500,2)==11000);
        check(SpeechDeadline.afterFinal(1000,0,1000,5)==6000);
        check(SpeechDeadline.afterFinal(4000,3000,3999,3)==7000);
        check(!SpeechDeadline.sendAllowed(true,false,false,9000,5000));
        check(!SpeechDeadline.sendAllowed(true,true,true,9000,5000));
        check(!SpeechDeadline.sendAllowed(true,false,true,4999,5000));
        check(SpeechDeadline.sendAllowed(true,false,true,5000,5000));
        check(SpeechDeadline.afterFinal(9000,0,1000,3)==12000);
        check(OverlayPosition.pixel(.5f,1000)==500);
        check(OverlayPosition.pixel(2,1000)==1000);
        check(OverlayPosition.pixel(-1,1000)==0);
        check(OverlayPosition.fraction(500,1000)==.5f);
        check(OverlayPosition.fraction(500,0)==0);
        check(OverlayPosition.clamp(-2,1000)==0);
        check(OverlayPosition.clamp(1200,1000)==1000);
        check(OverlayPosition.clamp(1200,-1)==0);
        System.out.println("Recovery: "+checks+" checks passed");
    }
}
