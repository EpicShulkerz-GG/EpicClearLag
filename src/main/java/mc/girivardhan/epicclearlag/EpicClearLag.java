package mc.girivardhan.epicclearlag;

import mc.girivardhan.epicclearlag.license.LicenseManager;
import mc.girivardhan.epicclearlag.commands.TPSCommand;
import mc.girivardhan.epicclearlag.commands.TPSGuiCommand;
import mc.girivardhan.epicclearlag.listeners.GUICloseListener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 🐐 EpicClearLag — The G.O.A.T Lag-Clearing Plugin
 * v1.0.0.3-CL3-GV333 | PREMIUM EDITION (License-Protected)
 */
public final class EpicClearLag extends JavaPlugin {

    public static final String PLUGIN_VERSION = "1.0.0.3-CL3-GV333";
    public static final String COMPAT_VERSIONS = "1.17 → 1.21.x";
    public static final String AUTHOR = "Girivardhan";
    public static final boolean IS_PAID_VERSION = true; // 🔑 Enable license check only if true

    private static EpicClearLag instance;
    private LicenseManager licenseManager;

    @Override
    public void onEnable() {
        instance = this;

        // 🎉 Print G.O.A.T Banner first (before license — for visibility)
        printStartupBanner();

        // 🔐 License gate (only for Paid version)
        if (IS_PAID_VERSION) {
            licenseManager = new LicenseManager(this);
            if (!licenseManager.isLicensed()) {
                getLogger().severe("🛑 License verification failed. Plugin disabled.");
                Bukkit.getPluginManager().disablePlugin(this);
                return;
            }
            getLogger().info("✅ License verified. Activating PREMIUM features.");
        } else {
            getLogger().info("🆓 Running FREE edition — no license required.");
        }

        // 🚀 Initialize core features (commands, tasks, etc.)
        initializeFeatures();

        getLogger().info("✅ EpicClearLag fully active. Lag doesn’t stand a chance. 🐐");
    }

    @Override
    public void onDisable() {
        if (licenseManager != null) licenseManager.shutdown();
        instance = null;
        getLogger().info("🛑 EpicClearLag deactivated. Server breathes easier.");
    }

    /**
     * 🐐 G.O.A.T-Style Startup Banner — Now with REAL ANSI COLORS (via Adventure API)
     */
    private void printStartupBanner() {
        String serverVersion = Bukkit.getVersion(); // e.g., "git-Paper-385 (MC: 1.21.3)"
        String mcVersion = Bukkit.getBukkitVersion().split("-")[0]; // e.g., "1.21.3"
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // 🎨 Color scheme (easy to tweak)
        TextColor TITLE_COLOR   = NamedTextColor.GOLD;
        TextColor HIGHLIGHT     = NamedTextColor.YELLOW;
        TextColor ACCENT        = NamedTextColor.AQUA;
        TextColor INFO          = NamedTextColor.GRAY;
        TextColor VALUE         = NamedTextColor.WHITE;
        TextColor EDITION_COLOR = IS_PAID_VERSION ? NamedTextColor.GREEN : NamedTextColor.RED;

        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        logComponent(Component.text("==================================================", HIGHLIGHT));
        logComponent(Component.empty());
        logComponent(Component.text("EPIC CLEARLAG", TITLE_COLOR, TextDecoration.BOLD)
                .append(Component.space())
                .append(Component.text("[v" + PLUGIN_VERSION + "]", NamedTextColor.DARK_GRAY))
                .append(Component.space())
                .append(Component.text("🐐 G.O.A.T EDITION", HIGHLIGHT)));
        logComponent(Component.empty());
        logComponent(Component.text("│ ", INFO)
                .append(Component.text("Author: ", ACCENT))
                .append(Component.text(AUTHOR, VALUE))
                .append(Component.text(" │ ", INFO))
                .append(Component.text("Edition: ", ACCENT))
                .append(Component.text(IS_PAID_VERSION ? "PREMIUM" : "FREE", EDITION_COLOR)));
        logComponent(Component.text("│ ", INFO)
                .append(Component.text("Compat: ", ACCENT))
                .append(Component.text(COMPAT_VERSIONS, VALUE))
                .append(Component.text(" │ ", INFO))
                .append(Component.text("Running on: ", ACCENT))
                .append(Component.text(mcVersion, HIGHLIGHT)));
        logComponent(Component.text("│ ", INFO)
                .append(Component.text("Server: ", ACCENT))
                .append(Component.text(serverVersion, VALUE)));
        logComponent(Component.text("│ ", INFO)
                .append(Component.text("Loaded at: ", ACCENT))
                .append(Component.text(currentTime, VALUE)));
        logComponent(Component.empty());
        logComponent(Component.text("==================================================", HIGHLIGHT));
    }

    /**
     * Helper: Send colored Component to console (safe for Paper/Spigot 1.16+)
     */
    private void logComponent(Component component) {
        Bukkit.getConsoleSender().sendMessage(component);
    }

    private void initializeFeatures() {
        // 🔜 We’ll add /clearlag, config, etc. here soon!
        getCommand("tps").setExecutor(new TPSCommand());
        getCommand("tpsgui").setExecutor(new TPSGuiCommand());

        getServer().getPluginManager().registerEvents(new TPSGuiClickListener(), this);
        getServer().getPluginManager().registerEvents(new GUICloseListener(), this);

        getLogger().info("✅ Loaded Health Module (G.O.A.T.E.D)");
    }

    public static EpicClearLag getInstance() {
        return instance;
    }

    public boolean isPaidVersion() {
        return IS_PAID_VERSION;
    }
}