package app.blackbubble.reader;

public final class SendPauseTest {
    public static void main(String[] args){
        int checks=0;
        if(SendPause.INITIAL!=5)throw new AssertionError("initial");checks++;
        for(int n=2;n<=15;n++){if(SendPause.valid(n)!=n)throw new AssertionError("valid "+n);checks++;}
        for(int n:new int[]{Integer.MIN_VALUE,-1,0,1,16,99,Integer.MAX_VALUE}){
            if(SendPause.valid(n)!=5)throw new AssertionError("invalid "+n);checks++;
        }
        System.out.println("Send pause: "+checks+" checks passed");
    }
}
