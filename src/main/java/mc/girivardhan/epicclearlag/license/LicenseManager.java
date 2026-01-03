package mc.girivardhan.epicclearlag.license;

import mc.girivardhan.epicclearlag.EpicClearLag;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class LicenseManager {

    private static final String API_URL =
            "https://api.epicshulkerz.xyz/check_license.php";

    private static final long RECHECK_INTERVAL_MINUTES = 60;

    private final EpicClearLag plugin;
    private String licenseKey;
    private String fingerprint;
    private boolean licensed = false;
    private BukkitRunnable recheckTask = null;

    public LicenseManager(EpicClearLag plugin) {
        this.plugin = plugin;
        initialize();
    }

    private void initialize() {
        plugin.saveDefaultConfig();
        licenseKey = plugin.getConfig().getString("license-key", "").trim();

        if (licenseKey.isEmpty()) {
            plugin.getLogger().severe("❌ Missing 'license-key' in config.yml!");
            return;
        }

        String secret = LocalSecret.load(plugin.getDataFolder().getParentFile());
        fingerprint = FingerprintUtil.generate(secret);

        LicenseStatus status = verifyLicense();

        switch (status) {
            case VALID:
                licensed = true;
                GraceCache.update(plugin.getDataFolder().getParentFile());
                startPeriodicCheck();
                break;
            case SERVER_UNREACHABLE:
                if (GraceCache.isAllowed(plugin.getDataFolder().getParentFile())) {
                    plugin.getLogger().warning("⚠️ License server unreachable. Using 48h grace period.");
                    licensed = true;
                    startPeriodicCheck();
                } else {
                    plugin.getLogger().severe("❌ Server unreachable & grace period expired.");
                }
                break;
            case INVALID:
                plugin.getLogger().severe("❌ License invalid or bound to another machine.");
                break;
        }
    }

    private LicenseStatus verifyLicense() {
        HttpURLConnection con = null;
        try {
            String urlStr = API_URL + "?key=" + licenseKey + "&fp=" + fingerprint;
            con = (HttpURLConnection) new URL(urlStr).openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(5000);
            con.setReadTimeout(5000);
            con.setRequestProperty("User-Agent", "EpicPlugin/1.0");
            con.setRequestProperty("Accept", "application/json");

            int code = con.getResponseCode();
            InputStream is = (code < 400) ? con.getInputStream() : con.getErrorStream();

            BufferedReader in = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) response.append(line);
            in.close();

            String raw = response.toString().trim();
            if (!raw.startsWith("{")) {
                return LicenseStatus.SERVER_UNREACHABLE;
            }

            JSONObject json = new JSONObject(raw);
            // Inside verifyLicense(), after: JSONObject json = new JSONObject(raw);
            plugin.getLogger().info("[DEBUG] License API response: " + raw);   
            String status = json.optString("status", "invalid").toLowerCase();

            return switch (status) {
                case "valid" -> LicenseStatus.VALID;
                case "bound", "invalid" -> LicenseStatus.INVALID;
                default -> LicenseStatus.SERVER_UNREACHABLE;
            };

        } catch (Exception e) {
            plugin.getLogger().warning("License check error: " + e.getMessage());
            return LicenseStatus.SERVER_UNREACHABLE;
        } finally {
            if (con != null) con.disconnect();
        }
    }

    private void startPeriodicCheck() {
        recheckTask = new BukkitRunnable() {
            @Override
            public void run() {
                LicenseStatus status = verifyLicense();
                if (status == LicenseStatus.VALID) {
                    GraceCache.update(plugin.getDataFolder().getParentFile());
                } else if (status == LicenseStatus.SERVER_UNREACHABLE &&
                           GraceCache.isAllowed(plugin.getDataFolder().getParentFile())) {
                    plugin.getLogger().warning("⚠️ Still offline — grace period active.");
                } else {
                    plugin.getLogger().severe("❌ License revoked or expired. Disabling plugin...");
                    Bukkit.getScheduler().runTask(plugin, () ->
                        Bukkit.getPluginManager().disablePlugin(plugin)
                    );
                    cancel();
                }
            }
        };
        recheckTask.runTaskTimerAsynchronously(
            plugin,
            RECHECK_INTERVAL_MINUTES * 60 * 20L,
            RECHECK_INTERVAL_MINUTES * 60 * 20L
        );
    }

    public boolean isLicensed() {
        return licensed;
    }

    public void shutdown() {
        if (recheckTask != null) {
            recheckTask.cancel();
            recheckTask = null;
        }
    }

    private enum LicenseStatus {
        VALID, INVALID, SERVER_UNREACHABLE
    }
}