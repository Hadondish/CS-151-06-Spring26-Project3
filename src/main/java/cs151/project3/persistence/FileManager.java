package cs151.project3.persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import cs151.project3.utils.EncryptionUtils;

public class FileManager {

    private static final String FILE = "high_scores.txt";

    // save score, which is encrypted
    public static void saveScore(String username, int score) {

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE, true))) {

            String raw = username + ":" + score;
            String encrypted = EncryptionUtils.encrypt(raw);

            writer.write(encrypted);
            writer.newLine();

        } catch (IOException e) {
            System.out.println("Save failed");
        }
    }

    // load then decrypt the scores
    public static List<ScoreEntry> loadScores() {

        List<ScoreEntry> scores = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE))) {

            String line;
            while ((line = reader.readLine()) != null) {

                try {
                    String decrypted = EncryptionUtils.decrypt(line);
                    String[] parts = decrypted.split(":");

                    if (parts.length == 2) {
                        scores.add(new ScoreEntry(parts[0], Integer.parseInt(parts[1])));
                    }

                } catch (Exception e) {
                    // skip bad line
                }
            }

        } catch (IOException e) {
            return scores;
        }

        return scores;
    }
}