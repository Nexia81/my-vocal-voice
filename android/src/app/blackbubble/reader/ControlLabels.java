package app.blackbubble.reader;

/** Exact external control labels only; never infer an action from message text. */
final class ControlLabels {
    private static final String[][] LABELS = {
        {"Send Message", "Invia messaggio", "Invia"},
        {"Start a voice conversation", "Avvia una conversazione vocale", "Inizia una conversazione vocale"},
        {"Read aloud", "Leggi ad alta voce", "Leggi a voce alta"},
        {"Attachment", "Allegato", "Allegati", "Aggiungi allegati"},
        {"Dictation", "Dettatura"}, {"Copy", "Copia"}, {"Share", "Condividi"},
        {"More actions", "Altre azioni"}, {"Close", "Chiudi"},
        {"Stop", "Interrompi", "Arresta"},
        {"Stop generating", "Interrompi generazione", "Interrompi la generazione"},
        {"Stop streaming", "Interrompi streaming"}, {"Stop response", "Interrompi risposta", "Interrompi la risposta"},
        {"Pause", "Pausa", "Metti in pausa"}, {"Pause audio", "Metti in pausa l'audio", "Metti in pausa l’audio"},
        {"Pause playback", "Metti in pausa la riproduzione"},
        {"Pause reading aloud", "Metti in pausa la lettura ad alta voce"},
        {"Play", "Riproduci", "Replay", "Replay audio", "Play again", "Play from beginning", "Restart playback", "Riproduci di nuovo", "Riascolta", "Riproduci dall'inizio", "Riproduci dall’inizio", "Rejouer", "Relire", "Recommencer la lecture", "Reproducir de nuevo", "Volver a reproducir", "Reproducir desde el principio"}, {"Play audio", "Riproduci audio", "Riproduci l'audio", "Riproduci l’audio"},
        {"Resume", "Riprendi"}, {"Resume audio", "Riprendi audio"},
        {"Resume playback", "Riprendi riproduzione", "Riprendi la riproduzione"},
        {"Resume reading aloud", "Riprendi la lettura ad alta voce"},
        {"Audio playback position", "Posizione di riproduzione audio", "Posizione della riproduzione audio"},
        {"Scroll to the bottom", "Scorri fino in fondo", "Scorri verso il basso"},
        {"Send Message", "Envoyer le message", "Envoyer un message", "Envoyer", "Enviar mensaje", "Enviar"},
        {"Start a voice conversation", "Démarrer une conversation vocale", "Commencer une conversation vocale", "Iniciar una conversación de voz", "Iniciar una conversación por voz"},
        {"Read aloud", "Lire à voix haute", "Lire à haute voix", "Leer en voz alta"},
        {"Attachment", "Pièce jointe", "Pièces jointes", "Ajouter une pièce jointe", "Archivo adjunto", "Archivos adjuntos", "Adjunto", "Adjuntos", "Añadir archivos adjuntos"},
        {"Dictation", "Dictée", "Dictado"}, {"Copy", "Copier", "Copiar"},
        {"Share", "Partager", "Compartir"}, {"More actions", "Plus d’actions", "Plus d'actions", "Autres actions", "Más acciones"},
        {"Close", "Fermer", "Cerrar"}, {"Stop", "Arrêter", "Detener", "Parar"},
        {"Stop generating", "Arrêter la génération", "Detener generación", "Detener la generación"},
        {"Stop streaming", "Arrêter la diffusion", "Detener transmisión", "Detener la transmisión"},
        {"Stop response", "Arrêter la réponse", "Detener respuesta", "Detener la respuesta"},
        {"Pause", "Mettre en pause"}, {"Pause audio", "Mettre l’audio en pause", "Mettre l'audio en pause", "Pausar audio"},
        {"Pause playback", "Mettre la lecture en pause", "Pausar reproducción", "Pausar la reproducción"},
        {"Pause reading aloud", "Mettre la lecture à voix haute en pause", "Pausar lectura en voz alta"},
        {"Play", "Lire", "Reproducir"}, {"Play audio", "Lire l’audio", "Lire l'audio", "Reproducir audio"},
        {"Resume", "Reprendre", "Reanudar"}, {"Resume audio", "Reprendre l’audio", "Reprendre l'audio", "Reanudar audio"},
        {"Resume playback", "Reprendre la lecture", "Reanudar reproducción", "Reanudar la reproducción"},
        {"Resume reading aloud", "Reprendre la lecture à voix haute", "Reanudar lectura en voz alta"},
        {"Audio playback position", "Position de lecture audio", "Position de lecture de l’audio", "Position de lecture de l'audio", "Posición de reproducción de audio", "Posición de reproducción del audio"},
        {"Scroll to the bottom", "Faire défiler vers le bas", "Desplazarse hasta abajo", "Desplazarse al final"}
    };

    static String canonical(CharSequence label) {
        if (label == null) return "";
        for (String[] row : LABELS) for (String name : row)
            if (name.contentEquals(label)) return row[0];
        return label.toString();
    }

    static boolean known(CharSequence label) {
        if (label == null) return false;
        for (String[] row : LABELS) for (String name : row)
            if (name.contentEquals(label)) return true;
        return false;
    }

    // Android/Compose may format Italian percentages with a decimal comma and NBSP.
    static int percent(CharSequence value) {
        if (value == null || value.length() > 24) return -1;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
            "(100(?:[.,]0+)?|[1-9]?[0-9](?:[.,][0-9]+)?)[ \\u00a0\\u202f]*(?:percent|per cento|pour cent|por ciento|%)[.]?").matcher(value);
        if (!m.matches()) return -1;
        return new java.math.BigDecimal(m.group(1).replace(',', '.')).movePointRight(3).intValue();
    }
}
