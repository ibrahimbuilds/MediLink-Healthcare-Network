package Tasks;

import java.nio.file.*;
import java.security.*;

public class IntegrityChecker {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Use: baseline or verify");
            return;
        }

        String mode = args[0];
        String[] files = {"patient_note_01.txt", "patient_note_02.txt", "patient_note_03.txt"};
        Path dir = Paths.get("test_backups");
        Path baseFile = dir.resolve("baseline.txt");

        if (mode.equals("baseline")) {
            String data = "";
            for (int i = 0; i < files.length; i++) {
                data += files[i] + "=" + sha256(dir.resolve(files[i])) + "\n";
            }
            Files.writeString(baseFile, data);
            System.out.println("Baseline saved.");
        } else if (mode.equals("verify")) {
            String[] lines = Files.readString(baseFile).split("\n");
            for (int i = 0; i < lines.length; i++) {
                if (lines[i].isBlank()) continue;
                String[] parts = lines[i].split("=");
                String nowHash = sha256(dir.resolve(parts[0].trim()));
                if (!nowHash.equals(parts[1].trim())) {
                    System.out.println("[CRITICAL ALERT] Tampering/Ransomware detected! " + parts[0].trim());
                } else {
                    System.out.println("[OK] " + parts[0].trim());
                }
            }
        } else {
            System.out.println("Use: baseline or verify");
        }
    }

    static String sha256(Path p) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p));
        String hex = "";
        for (int i = 0; i < digest.length; i++) {
            int val = digest[i] & 0xff;
            if (val < 16) hex += "0";
            hex += Integer.toHexString(val);
        }
        return hex;
    }
}