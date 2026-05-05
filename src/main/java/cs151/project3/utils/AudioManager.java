package cs151.project3.utils;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class AudioManager {

    private static MediaPlayer currentPlayer;

    public static void playLoop(String resourcePath) {
        try {
            stop();

            var resource = AudioManager.class.getResource(resourcePath);

            if (resource == null) {
                System.err.println("Audio file not found: " + resourcePath);
                return;
            }

            Media media = new Media(resource.toExternalForm());
            currentPlayer = new MediaPlayer(media);
            currentPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            currentPlayer.play();

        } catch (Exception e) {
            System.err.println("Could not play audio: " + e.getMessage());
        }
    }

    public static void stop() {
        if (currentPlayer != null) {
            currentPlayer.stop();
            currentPlayer.dispose();
            currentPlayer = null;
        }
    }
}