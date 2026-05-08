package cs151.project3.manager.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import cs151.project3.manager.model.ScoreEntry;
import cs151.project3.utils.EncryptionUtils;

// this file will handle reading/writing high scores to a text file (high_scores.txt)
// encrypted format: username,GAME,score
public class HighScoreService {

    private static final String FILE = "high_scores.txt";
    private static final String DEFAULT_USER = "Telvin Zhong's Clone";
    private static final int DEFAULT_SCORE = 1000;

    private static void ensureDefaultScoresExist() {
        File f = new File(FILE);

        if (f.exists() && f.length() > 0) {
            return;
        }

        List<ScoreEntry> defaults = new ArrayList<>();
        defaults.add(new ScoreEntry(DEFAULT_USER, ScoreEntry.GAME_BLACKJACK, DEFAULT_SCORE));
        defaults.add(new ScoreEntry(DEFAULT_USER, ScoreEntry.GAME_SNAKE, DEFAULT_SCORE));

        writeAll(defaults);
    }

    // load every score in the file - then decrypt
    public static List<ScoreEntry> loadAll() {
        ensureDefaultScoresExist();

        List<ScoreEntry> entries = new ArrayList<>();

        File f = new File(FILE);

        if (!f.exists()) {
            return entries;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String decrypted;
                // try and catch bad text lines
                try {
                    decrypted = EncryptionUtils.decrypt(line);
                } catch (Exception e) { 
                    continue; 
                }

                String[] parts = decrypted.split(",");
                if (parts.length != 3) continue;

                try {
                    String user = parts[0];
                    String game = parts[1];
                    int score = Integer.parseInt(parts[2]);

                    entries.add(new ScoreEntry(user, game, score));
                } catch (NumberFormatException e) {
                    
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to load high scores");
        }

        return entries;
    }

    // Saves score per user
    public static void recordScore(String username, String game, int score) {

        if (username == null || username.isBlank() || username.equals("default")) return;

        List<ScoreEntry> all = loadAll();

        int currentBest = -1;
        int existingIndex = -1;

        for (int i = 0; i < all.size(); i++) {
            ScoreEntry e = all.get(i);

            if (e.getUsername().equals(username) && e.getGame().equals(game)) {
                currentBest = e.getScore();
                existingIndex = i;
                break;
            }
        }

        if (existingIndex == -1) {
            all.add(new ScoreEntry(username, game, score));

        } else if (score > currentBest) {
            all.set(existingIndex, new ScoreEntry(username, game, score));

        } else {
            return;
        }

        writeAll(all);
    }

    // Get top scores for the users
    public static List<ScoreEntry> getTopScores(String game, int limit) {
        List<ScoreEntry> all = loadAll();

        List<ScoreEntry> filtered = new ArrayList<>();

        for (ScoreEntry e : all) {
            if (e.getGame().equals(game)) {
                filtered.add(e);
            }
        }

        filtered.sort(Comparator.comparingInt(ScoreEntry::getScore).reversed());

        if (filtered.size() > limit) {
            return filtered.subList(0, limit);
        }

        return filtered;
    }

    // Write for encryption
    private static void writeAll(List<ScoreEntry> entries) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE))) {

            for (ScoreEntry e : entries) {

                String raw = e.getUsername() + "," + e.getGame() + "," + e.getScore();
                String encrypted = EncryptionUtils.encrypt(raw);

                bw.write(encrypted);
                bw.newLine();
            }

        } catch (IOException e) {
            System.out.println("Failed to save high scores");
        }
    }
}