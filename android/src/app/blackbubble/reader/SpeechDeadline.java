package app.blackbubble.reader;

final class SpeechDeadline {
    static boolean sendAllowed(boolean words,boolean waitingResult,boolean microphoneReady,long now,long deadline){
        return words && !waitingResult && microphoneReady && now>=deadline;
    }
    static long afterFinal(long now,long ended,long activity,int pauseSeconds){
        // A final result is a recognizer segment, not proof the user finished.
        return Math.max(now,Math.max(ended,activity))+pauseSeconds*1000L;
    }
}
