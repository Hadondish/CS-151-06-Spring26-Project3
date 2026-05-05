package cs151.project3.manager.service;

import cs151.project3.manager.model.ScoreEntry;

import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// handles reading/writing high scores to a text file
// format: username,GAME,score
public class HighScoreService {

    private static final String FILE = "high_scores.txt";

    // load every score in the file
    public static List<ScoreEntry> loadAll() {
        List<ScoreEntry> entries = new ArrayList<>();

        File f = new File(FILE);

        // CHANGED:
        // before: this would auto-create default scores ("default,1000")
        // now: if file doesn't exist, just return empty list
        if (!f.exists()) {
            return entries;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length != 3) continue;

                try {
                    String user = parts[0];
                    String game = parts[1];
                    int score = Integer.parseInt(parts[2]);

                    entries.add(new ScoreEntry(user, game, score));
                } catch (NumberFormatException e) {
                    // skip bad line instead of crashing
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to load high scores");
        }

        return entries;
    }

    // save a score for a user
    // only keeps it if it's higher than their current best for that game
    public static void recordScore(String username, String game, int score) {

        // extra safety: ignore invalid or default users
        if (username == null || username.isBlank() || username.equals("default")) return;

        List<ScoreEntry> all = loadAll();

        int currentBest = -1;
        int existingIndex = -1;

        // check if user already has a score for this game
        for (int i = 0; i < all.size(); i++) {
            ScoreEntry e = all.get(i);

            if (e.getUsername().equals(username) && e.getGame().equals(game)) {
                currentBest = e.getScore();
                existingIndex = i;
                break;
            }
        }

        if (existingIndex == -1) {
            // first time playing → add new entry
            all.add(new ScoreEntry(username, game, score));

        } else if (score > currentBest) {
            // beat previous best → update
            all.set(existingIndex, new ScoreEntry(username, game, score));

        } else {
            // not better → do nothing
            return;
        }

        writeAll(all);
    }

    // get top N scores for a specific game
    public static List<ScoreEntry> getTopScores(String game, int limit) {
        List<ScoreEntry> all = loadAll();

        List<ScoreEntry> filtered = new ArrayList<>();

        for (ScoreEntry e : all) {
            if (e.getGame().equals(game)) {
                filtered.add(e);
            }
        }

        // sort highest → lowest
        filtered.sort(Comparator.comparingInt(ScoreEntry::getScore).reversed());

        // return only top N
        if (filtered.size() > limit) {
            return filtered.subList(0, limit);
        }

        return filtered;
    }

    // helper: overwrite file with updated list
    private static void writeAll(List<ScoreEntry> entries) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE))) {

            for (ScoreEntry e : entries) {
                bw.write(e.getUsername() + "," + e.getGame() + "," + e.getScore());
                bw.newLine();
            }

        } catch (IOException e) {
            System.out.println("Failed to save high scores");
        }
    }

    // REMOVED:
    // seedDefaults() was creating fake "default - 1000" scores
    // we no longer want that behavior
}