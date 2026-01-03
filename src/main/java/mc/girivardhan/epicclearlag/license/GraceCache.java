package mc.girivardhan.epicclearlag.license;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class GraceCache {
    private static final long MAX_OFFLINE = 48L * 60 * 60 * 1000; // 48 hours

    private GraceCache() {}

    public static boolean isAllowed(File pluginsFolder) {
        try {
            File file = new File(new File(pluginsFolder, ".epicclearlag"), ".cache");
            if (!file.exists()) return false;

            long last = Long.parseLong(
                new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).trim()
            );
            return System.currentTimeMillis() - last <= MAX_OFFLINE;
        } catch (Exception e) {
            return false;
        }
    }

    public static void update(File pluginsFolder) {
        try {
            File dir = new File(pluginsFolder, ".epicclearlag");
            if (!dir.exists()) dir.mkdirs();

            File file = new File(dir, ".cache");
            Files.write(
                file.toPath(),
                String.valueOf(System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception ignored) {}
    }
}