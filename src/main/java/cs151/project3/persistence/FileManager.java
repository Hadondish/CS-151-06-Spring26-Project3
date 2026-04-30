package cs151.project3.persistence;

import java.io.*;

// Kevin Tran
// File Manager to keep track of high scores
public class FileManager {


   private static final String FILE = "highscore.txt";


   public static void saveHighScore(int score) {
       try (BufferedWriter w = new BufferedWriter(new FileWriter(FILE))) {
           w.write(String.valueOf(score));
       } catch (IOException e) {
           System.out.println("Save failed");
       }
   }


   public static int loadHighScore() {
       try (BufferedReader r = new BufferedReader(new FileReader(FILE))) {
           String line = r.readLine();
           return line == null ? 0 : Integer.parseInt(line);
       } catch (IOException e) {
           return 0;
       }
   }
}
