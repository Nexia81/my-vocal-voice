package app.blackbubble.reader;

public final class ControlLabelsTest {
    static int checks;
    static void same(Object expected,Object actual){checks++;if(!expected.equals(actual))throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        for(String replay:new String[]{"Replay","Replay audio","Play again","Play from beginning","Riproduci di nuovo","Riascolta","Rejouer","Reproducir de nuevo"})same("Play",ControlLabels.canonical(replay));
        same("Send Message",ControlLabels.canonical("Invia messaggio"));
        same("Read aloud",ControlLabels.canonical("Leggi ad alta voce"));
        same("Attachment",ControlLabels.canonical("Allegati"));
        same("Dictation",ControlLabels.canonical("Dettatura"));
        same("Start a voice conversation",ControlLabels.canonical("Avvia una conversazione vocale"));
        same("More actions",ControlLabels.canonical("Altre azioni"));
        same("Audio playback position",ControlLabels.canonical("Posizione di riproduzione audio"));
        same("Pause",ControlLabels.canonical("Pausa"));
        same("Close",ControlLabels.canonical("Chiudi"));
        same("Send Message",ControlLabels.canonical("Send Message"));
        String[][] controls={
            {"Send Message","Envoyer le message","Enviar mensaje"},
            {"Start a voice conversation","Démarrer une conversation vocale","Iniciar una conversación de voz"},
            {"Attachment","Pièce jointe","Archivo adjunto"},
            {"Dictation","Dictée","Dictado"},
            {"Copy","Copier","Copiar"},
            {"Read aloud","Lire à voix haute","Leer en voz alta"},
            {"Share","Partager","Compartir"},
            {"More actions","Plus d’actions","Más acciones"},
            {"Close","Fermer","Cerrar"},
            {"Play","Lire","Reproducir"},
            {"Resume","Reprendre","Reanudar"},
            {"Stop generating","Arrêter la génération","Detener la generación"},
            {"Audio playback position","Position de lecture audio","Posición de reproducción de audio"}
        };
        for(String[] row:controls)for(int i=1;i<row.length;i++){
            same(row[0],ControlLabels.canonical(row[i]));same(true,ControlLabels.known(row[i]));
        }
        same("More actions",ControlLabels.canonical("Plus d'actions"));
        same(false,ControlLabels.known("Envoyer le message maintenant"));
        same(false,ControlLabels.known("Leer en voz alta\n"));
        same(false,ControlLabels.known("Per favore Invia messaggio ora"));
        same(false,ControlLabels.known("Invia messaggio\n"));
        same(false,ControlLabels.known("Qualcosa che non riconosco"));
        same(false,ControlLabels.known(null));
        same(100000,ControlLabels.percent("100%"));
        same(42500,ControlLabels.percent("42,5\u00a0%"));
        same(12500,ControlLabels.percent("12.5 percent"));
        same(25000,ControlLabels.percent("25 per cento"));
        same(42500,ControlLabels.percent("42,5\u202f%"));
        same(100000,ControlLabels.percent("100 pour cent"));
        same(12500,ControlLabels.percent("12,5 por ciento"));
        same(-1,ControlLabels.percent("101%"));
        same(-1,ControlLabels.percent("-1%"));
        same(-1,ControlLabels.percent("12% altro"));
        same(-1,ControlLabels.percent(null));
        System.out.println(checks+" assertions passed");
    }
}
