package mc.girivardhan.epicclearlag.commands;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.ThreadMXBean;
import java.util.*;

public class TPSCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        // ✅ Correct Adventure handling
        Audience audience = sender instanceof Audience ? (Audience) sender : Audience.empty();

        List<Component> lines = new ArrayList<>();

        // ─── Header ───
        lines.add(Component.text("┌─").color(NamedTextColor.YELLOW)
                .append(Component.text("📊 EPIC TPS MONITOR").color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD))
                .append(Component.text("─┐").color(NamedTextColor.YELLOW)));
        lines.add(Component.empty());

        lines.addAll(buildTPSSection());
        lines.addAll(buildPlayersSection());
        lines.addAll(buildChunksSection());
        lines.addAll(buildMemorySection());
        lines.addAll(buildCPUSection());
        lines.addAll(buildEntitiesSection());
        lines.addAll(buildSystemSection());

        lines.add(Component.text("└").color(NamedTextColor.YELLOW)
                .append(Component.text(" Lag is temporary. Greatness is forever. 🐐").color(NamedTextColor.GRAY))
                .append(Component.text("┘").color(NamedTextColor.YELLOW)));

        lines.forEach(audience::sendMessage);
        return true;
    }

    // ───────────────── TPS ─────────────────

    private List<Component> buildTPSSection() {
        List<Component> lines = new ArrayList<>();

        double[] tps = getTPS();
        double tps1 = Math.min(20.0, tps[0]);
        double tps5 = Math.min(20.0, tps[1]);
        double tps15 = Math.min(20.0, tps[2]);

        lines.add(Component.text("⚡ TPS").color(NamedTextColor.AQUA).decorate(TextDecoration.BOLD));
        lines.add(Component.text("  • 1m: ").color(NamedTextColor.GRAY)
                .append(coloredTPS(tps1))
                .append(Component.text("  • 5m: ").color(NamedTextColor.GRAY))
                .append(coloredTPS(tps5))
                .append(Component.text("  • 15m: ").color(NamedTextColor.GRAY))
                .append(coloredTPS(tps15)));

        double mspt = getMSPT();
        TextColor msptColor = mspt <= 50 ? NamedTextColor.GREEN :
                mspt <= 60 ? NamedTextColor.YELLOW : NamedTextColor.RED;

        lines.add(Component.text("  • MSPT: ").color(NamedTextColor.GRAY)
                .append(Component.text(String.format("%.1f ms", mspt)).color(msptColor)));
        lines.add(Component.empty());

        return lines;
    }

    private Component coloredTPS(double value) {
        TextColor color = value >= 18 ? NamedTextColor.GREEN :
                value >= 15 ? NamedTextColor.YELLOW : NamedTextColor.RED;
        return Component.text(String.format("%.1f", value)).color(color);
    }

    // ───────────────── Players ─────────────────

    private List<Component> buildPlayersSection() {
        List<Component> lines = new ArrayList<>();
        Collection<? extends Player> players = Bukkit.getOnlinePlayers();

        lines.add(Component.text("👥 Players").color(NamedTextColor.AQUA).decorate(TextDecoration.BOLD));
        lines.add(Component.text("  • Online: ").color(NamedTextColor.GRAY)
                .append(Component.text(players.size()).color(NamedTextColor.GREEN))
                .append(Component.text(" / ").color(NamedTextColor.DARK_GRAY))
                .append(Component.text(Bukkit.getMaxPlayers()).color(NamedTextColor.DARK_GRAY)));
        lines.add(Component.empty());

        return lines;
    }

    // ───────────────── Chunks ─────────────────

    private List<Component> buildChunksSection() {
        List<Component> lines = new ArrayList<>();
        long total = 0;

        lines.add(Component.text("🧱 Loaded Chunks").color(NamedTextColor.AQUA).decorate(TextDecoration.BOLD));
        for (World world : Bukkit.getWorlds()) {
            int chunks = world.getLoadedChunks().length;
            total += chunks;
            lines.add(Component.text("  • ").color(NamedTextColor.GRAY)
                    .append(Component.text(world.getName()).color(NamedTextColor.YELLOW))
                    .append(Component.text(": ").color(NamedTextColor.GRAY))
                    .append(Component.text(chunks).color(NamedTextColor.WHITE)));
        }
        lines.add(Component.text("  • Total: ").color(NamedTextColor.GRAY)
                .append(Component.text(total).color(NamedTextColor.WHITE)));
        lines.add(Component.empty());
        return lines;
    }

    // ───────────────── Memory ─────────────────

    private List<Component> buildMemorySection() {
        List<Component> lines = new ArrayList<>();
        MemoryMXBean mem = ManagementFactory.getMemoryMXBean();

        MemoryUsage heap = mem.getHeapMemoryUsage();

        long used = heap.getUsed() / 1024 / 1024;
        long max = heap.getMax() / 1024 / 1024;

        TextColor color = used > max * 0.8 ? NamedTextColor.RED :
                used > max * 0.6 ? NamedTextColor.YELLOW : NamedTextColor.GREEN;

        lines.add(Component.text("🧠 Memory").color(NamedTextColor.AQUA).decorate(TextDecoration.BOLD));
        lines.add(Component.text("  • Used: ").color(NamedTextColor.GRAY)
                .append(Component.text(used + " MB").color(color)));
        lines.add(Component.text("  • Max: ").color(NamedTextColor.GRAY)
                .append(Component.text(max + " MB").color(NamedTextColor.WHITE)));
        lines.add(Component.empty());
        return lines;
    }

    // ───────────────── CPU ─────────────────

    private List<Component> buildCPUSection() {
        List<Component> lines = new ArrayList<>();

        double cpu = -1;
        try {
            com.sun.management.OperatingSystemMXBean bean =
                    (com.sun.management.OperatingSystemMXBean)
                            ManagementFactory.getOperatingSystemMXBean();
            cpu = bean.getSystemCpuLoad();
        } catch (Exception ignored) {}

        lines.add(Component.text("⚙️ CPU").color(NamedTextColor.AQUA).decorate(TextDecoration.BOLD));
        lines.add(Component.text("  • Usage: ").color(NamedTextColor.GRAY)
                .append(Component.text(cpu < 0 ? "N/A" : String.format("%.1f%%", cpu * 100))
                        .color(cpu < 0 ? NamedTextColor.DARK_GRAY :
                                cpu < 0.7 ? NamedTextColor.GREEN :
                                        cpu < 0.9 ? NamedTextColor.YELLOW : NamedTextColor.RED)));
        lines.add(Component.empty());

        return lines;
    }

    // ───────────────── Entities ─────────────────

    private List<Component> buildEntitiesSection() {
        List<Component> lines = new ArrayList<>();
        Map<EntityType, Integer> counts = new HashMap<>();

        for (World world : Bukkit.getWorlds()) {
            for (Entity e : world.getEntities()) {
                if (e.getType() != EntityType.PLAYER) {
                    counts.merge(e.getType(), 1, Integer::sum);
                }
            }
        }

        lines.add(Component.text("🐷 Entities").color(NamedTextColor.AQUA).decorate(TextDecoration.BOLD));

        counts.entrySet().stream()
                .sorted(Map.Entry.<EntityType, Integer>comparingByValue().reversed())
                .limit(6)
                .forEach(e ->
                        lines.add(Component.text("  • ").color(NamedTextColor.GRAY)
                                .append(Component.text(e.getKey().name().toLowerCase()).color(NamedTextColor.YELLOW))
                                .append(Component.text(": ").color(NamedTextColor.GRAY))
                                .append(Component.text(e.getValue()).color(NamedTextColor.WHITE)))
                );

        lines.add(Component.empty());
        return lines;
    }

    // ───────────────── Threads & GC ─────────────────

    private List<Component> buildSystemSection() {
        List<Component> lines = new ArrayList<>();
        ThreadMXBean threads = ManagementFactory.getThreadMXBean();

        long gcCount = 0;
        long gcTime = 0;
        for (var gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            gcCount += gc.getCollectionCount();
            gcTime += gc.getCollectionTime();
        }

        lines.add(Component.text("🧵 Threads & GC").color(NamedTextColor.AQUA).decorate(TextDecoration.BOLD));
        lines.add(Component.text("  • Threads: ").color(NamedTextColor.GRAY)
                .append(Component.text(threads.getThreadCount()).color(NamedTextColor.WHITE)));
        lines.add(Component.text("  • GC: ").color(NamedTextColor.GRAY)
                .append(Component.text(gcCount + " runs, " + gcTime + " ms").color(NamedTextColor.WHITE)));
        lines.add(Component.empty());

        return lines;
    }

    // ───────────────── Utilities ─────────────────

    private static double[] getTPS() {
        try {
            return Bukkit.getServer().getTPS(); // Paper
        } catch (Throwable ignored) {}

        try {
            Object server = Bukkit.getServer().getClass()
                    .getMethod("getServer")
                    .invoke(Bukkit.getServer());
            return (double[]) server.getClass().getField("recentTps").get(server);
        } catch (Exception ignored) {}

        return new double[]{20.0, 20.0, 20.0};
    }

    private static double getMSPT() {
        try {
            return Bukkit.getServer().getAverageTickTime(); // Paper real MSPT
        } catch (Throwable ignored) {
            return 50.0;
        }
    }
}
