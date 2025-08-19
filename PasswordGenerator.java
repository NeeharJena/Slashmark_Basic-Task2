import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Scanner;
public class PasswordGenerator {
	private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{};:,.<>?";
    private static final String ALL_CHARACTERS = LOWERCASE + UPPERCASE + DIGITS + SYMBOLS;

    private static final String ENCRYPTION_ALGO = "AES";
    private static SecretKey secretKey;

    static {
        try {
            // Generate a random AES key (for demo; in real use, store it securely)
            KeyGenerator keyGen = KeyGenerator.getInstance(ENCRYPTION_ALGO);
            keyGen.init(128);
            secretKey = keyGen.generateKey();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Password Generator =====");
            System.out.println("1. Generate & Save Password");
            System.out.println("2. View Saved Passwords (Decrypted)");
            System.out.println("3. Quit");
            System.out.print("Select an option: ");
            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter password length: ");
                    int length = scanner.nextInt();
                    String password = generatePassword(length);
                    System.out.println("Generated Password: " + password);

                    String encrypted = encrypt(password);
                    saveToFile(encrypted);
                    System.out.println("Password saved (encrypted) to passwords.txt");
                    break;

                case 2:
                    viewDecryptedPasswords();
                    break;

                case 3:
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    public static String generatePassword(int length) {
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int index = random.nextInt(ALL_CHARACTERS.length());
            password.append(ALL_CHARACTERS.charAt(index));
        }
        return password.toString();
    }

    public static String encrypt(String data) throws Exception {
        Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGO);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedBytes = cipher.doFinal(data.getBytes());
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    public static String decrypt(String encryptedData) throws Exception {
        Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGO);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decodedBytes = Base64.getDecoder().decode(encryptedData);
        return new String(cipher.doFinal(decodedBytes));
    }

    private static void saveToFile(String encryptedPassword) {
        try (FileWriter fw = new FileWriter("passwords.txt", true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(encryptedPassword);
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void viewDecryptedPasswords() {
        try (BufferedReader br = new BufferedReader(new FileReader("passwords.txt"))) {
            String line;
            System.out.println("\n--- Saved Passwords (Decrypted) ---");
            while ((line = br.readLine()) != null) {
                System.out.println(decrypt(line));
            }
        } catch (FileNotFoundException e) {
            System.out.println("No saved passwords found.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}