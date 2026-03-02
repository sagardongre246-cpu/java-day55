import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.Base64;
import java.util.Scanner;

public class DigitalTimeCapsule {

    private static final String FILE_NAME = "capsule.dat";

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.println("1. Create Time Capsule");
        System.out.println("2. Open Time Capsule");
        System.out.print("Choose option: ");
        int choice = sc.nextInt();
        sc.nextLine();

        if (choice == 1) {
            createCapsule(sc);
        } else if (choice == 2) {
            openCapsule();
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void createCapsule(Scanner sc) throws Exception {
        System.out.print("Enter your secret message: ");
        String message = sc.nextLine();

        System.out.print("Enter unlock date (YYYY-MM-DD): ");
        String dateInput = sc.nextLine();
        LocalDate unlockDate = LocalDate.parse(dateInput);

        String encrypted = Base64.getEncoder().encodeToString(message.getBytes());
        String hash = generateHash(encrypted + unlockDate.toString());

        BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME));
        writer.write(encrypted + "\n");
        writer.write(unlockDate.toString() + "\n");
        writer.write(hash);
        writer.close();

        System.out.println("🔐 Time Capsule created successfully!");
    }

    private static void openCapsule() throws Exception {
        if (!Files.exists(Paths.get(FILE_NAME))) {
            System.out.println("No capsule found.");
            return;
        }

        BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME));
        String encrypted = reader.readLine();
        String dateLine = reader.readLine();
        String storedHash = reader.readLine();
        reader.close();

        LocalDate unlockDate = LocalDate.parse(dateLine);
        LocalDate today = LocalDate.now();

        String recalculatedHash = generateHash(encrypted + dateLine);

        if (!storedHash.equals(recalculatedHash)) {
            System.out.println("⚠ Capsule integrity compromised!");
            return;
        }

        if (today.isBefore(unlockDate)) {
            System.out.println("⏳ Capsule locked until: " + unlockDate);
            return;
        }

        String decrypted = new String(Base64.getDecoder().decode(encrypted));
        System.out.println("📜 Your Secret Message:");
        System.out.println(decrypted);
    }

    private static String generateHash(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = md.digest(input.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}