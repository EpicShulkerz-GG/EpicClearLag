package mc.girivardhan.epicclearlag.license;

import org.bukkit.Bukkit;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class FingerprintUtil {
    private FingerprintUtil() {}

    public static String generate(String secret) {
        try {
            String data =
                    System.getProperty("os.name") + "|" +
                    System.getProperty("os.arch") + "|" +
                    System.getProperty("java.vendor") + "|" +
                    Bukkit.getPort() + "|" +
                    new File(".").getAbsolutePath() + "|" +
                    secret;
            return sha256(data);
        } catch (Exception e) {
            return "invalid";
        }
    }

    private static String sha256(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}