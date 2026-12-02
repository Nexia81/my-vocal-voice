package app.blackbubble.reader;

public final class ReplySpanTest {
    static int checks;
    static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        check(ReplySpan.complete(new int[]{2,1,0,2},new boolean[]{true,false,false,true},1,3,true));
        check(ReplySpan.complete(new int[]{1,2},new boolean[]{false,true},0,2,true));
        check(!ReplySpan.complete(new int[]{1,1,2},new boolean[]{false,false,true},0,3,true));
        check(!ReplySpan.complete(new int[]{1,2,2},new boolean[]{false,true,true},0,3,true));
        check(!ReplySpan.complete(new int[]{1,0,2},new boolean[]{false,false,true},-1,3,true));
        check(!ReplySpan.complete(new int[]{1,0,2},new boolean[]{false,false,true},0,2,true));
        check(!ReplySpan.complete(new int[]{1,0,2},new boolean[]{false,false,true},0,3,false));
        check(!ReplySpan.complete(new int[]{1,0,2},new boolean[]{false,false,false},0,3,true));
        check(!ReplySpan.complete(new int[]{1,0,2},new boolean[]{false,true},0,3,true));
        check(!ReplySpan.complete(new int[]{2,0,2},new boolean[]{false,false,true},0,3,true));
        System.out.println("ReplySpan: "+checks+" checks passed");
    }
}
