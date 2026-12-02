package app.blackbubble.reader;

/** A mounted, witnessed outgoing message followed by this turn's intermediate rows and final reply. */
final class ReplySpan {
    static boolean complete(int[] kinds,boolean[] readButtons,int outgoing,int added,boolean atEnd){
        if(!atEnd || kinds.length!=readButtons.length || outgoing<0 || outgoing>=kinds.length-1
                || added<2 || added>16 || kinds.length-outgoing!=added || kinds[outgoing]!=1
                || kinds[kinds.length-1]!=2 || !readButtons[kinds.length-1])return false;
        for(int i=outgoing+1;i<kinds.length-1;i++)if((kinds[i]&1)!=0 || readButtons[i])return false;
        return true;
    }
}
