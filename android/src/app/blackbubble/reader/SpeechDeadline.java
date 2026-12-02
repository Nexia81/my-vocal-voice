package app.blackbubble.reader;

final class SpeechDeadline {
    static boolean sendAllowed(boolean words,boolean waitingResult,boolean microphoneReady,long now,long deadline){
        return words && !waitingResult && microphoneReady && now>=deadline;
    }
    static long afterFinal(long now,long ended,long activity,int pauseSeconds){
        return Math.max(now+350,Math.max(ended==0?now:ended,activity)+pauseSeconds*1000L);
    }
}
