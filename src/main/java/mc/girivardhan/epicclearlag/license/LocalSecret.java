package mc.girivardhan.epicclearlag.license;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.SecureRandom;
import java.util.Base64;

public final class LocalSecret {
    private static final int SIZE = 32;

    private LocalSecret() {}

    public static String load(File pluginsFolder) {
        try {
            File dir = new File(pluginsFolder, ".epicclearlag");
            File file = new File(dir, ".secret");

            if (!dir.exists()) dir.mkdirs();

            if (!file.exists()) {
                byte[] bytes = new byte[SIZE];
                new SecureRandom().nextBytes(bytes);
                String secret = Base64.getEncoder().encodeToString(bytes);
                Files.write(file.toPath(), secret.getBytes(StandardCharsets.UTF_8));
                return secret;
            }

            return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).trim();
        } catch (Exception e) {
            return "invalid";
        }
    }
}