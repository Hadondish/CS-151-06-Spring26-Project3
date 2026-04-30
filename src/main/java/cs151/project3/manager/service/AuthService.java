package cs151.project3.manager.service;
// Kevin Tran
// Authentication service
import java.io.*;

public class AuthService {

    private static final String FILE = "user_accounts.txt";

    public static boolean login(String user, String pass) {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    if (parts[0].equals(user) && parts[1].equals(pass)) {
                        return true;
                    }
                }
            }
        } catch (IOException ignored) {}

        return false;
    }

    public static void createAccount(String user, String pass) {
        try (FileWriter fw = new FileWriter(FILE, true)) {
            fw.write(user + "," + pass + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
