package cs151.project3.manager.service;
// Kevin Tran
// Authentication service
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import cs151.project3.utils.EncryptionUtils;

public class AuthService {

    private static final String FILE = "user_accounts.txt";

    public static boolean login(String user, String pass) {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                String decrypted;
                try {
                    decrypted = EncryptionUtils.decrypt(line.trim());
                } catch (Exception e) {
                    continue;
                }

                String[] parts = decrypted.split(",", -1);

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
        String raw = user + "," + pass;
        String encrypted = EncryptionUtils.encrypt(raw);

        try (FileWriter fw = new FileWriter(FILE, true)) {
            fw.write(encrypted + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
