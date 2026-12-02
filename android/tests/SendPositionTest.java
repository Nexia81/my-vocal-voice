package app.blackbubble.reader;

public final class SendPositionTest {
    static int checks;
    static void same(Object expected,Object actual){checks++;if(!expected.equals(actual))throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        SendPosition p=new SendPosition();
        p.reset(1000);
        same(SendPosition.Action.READY,p.next(1000,true,false));
        same(0,p.attempts);
        // The observed A55 failure starts off-bottom. An accepted scroll must settle
        // before taking the baseline that the existing reply-ownership rules use.
        same(SendPosition.Action.SCROLL,p.next(1000,false,true));
        p.scrolled(1000,true);
        same(SendPosition.Action.WAIT,p.next(1001,true,false));
        same(SendPosition.Action.WAIT,p.next(1899,false,true));
        same(SendPosition.Action.READY,p.next(1900,true,false));
        same(1,p.attempts);
        // A refused action or ambiguous list must not be retried indefinitely.
        p.reset(0);same(SendPosition.Action.READY,p.next(0,false,false));
        p.scrolled(0,false);same(SendPosition.Action.READY,p.next(1,false,true));same(true,p.refused);
        // Long conversations have a bounded number of positioning steps.
        p.reset(0);
        for(int i=0;i<SendPosition.LIMIT;i++){
            same(SendPosition.Action.SCROLL,p.next(i*1000,false,true));p.scrolled(i*1000,true);
        }
        same(SendPosition.Action.READY,p.next(6000,false,true));
        same(SendPosition.LIMIT,p.attempts);
        p.reset(0);p.scrolled(9500,true);
        same(SendPosition.Action.READY,p.next(10_000,false,true));
        // A new turn has no stale settling delay or refusal from the previous turn.
        p.reset(20_000);same(0,p.attempts);same(false,p.refused);
        same(SendPosition.Action.SCROLL,p.next(20_000,false,true));
        System.out.println(checks+" pre-send positioning assertions passed");
    }
}
