package mc.girivardhan.epicclearlag.gui;

import mc.girivardhan.epicclearlag.EpicClearLag;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.ThreadMXBean;
import java.util.*;

public class TPSGui {

    private static final int GUI_SIZE = 54;
    private static final String GUI_TITLE = "§6§l📊 Epic TPS Monitor";
    private static final Map<UUID, Integer> openGuis = new HashMap<>();

    public static void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, GUI_SIZE, GUI_TITLE);
        updateGUI(inv);
        player.openInventory(inv);

        UUID id = player.getUniqueId();
        if (openGuis.containsKey(id)) return;

        int taskId = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline() || player.getOpenInventory() == null
                        || !isOpen(player)) {
                    close(player);
                    cancel();
                    return;
                }
                updateGUI(inv);
            }
        }.runTaskTimer(EpicClearLag.getInstance(), 0L, 60L).getTaskId();

        openGuis.put(id, taskId);
    }

    public static void close(Player player) {
        Integer taskId = openGuis.remove(player.getUniqueId());
        if (taskId != null) Bukkit.getScheduler().cancelTask(taskId);
    }

    public static boolean isOpen(Player player) {
        return openGuis.containsKey(player.getUniqueId());
    }

    private static void updateGUI(Inventory inv) {
        inv.clear();

        for (int i = 0; i < GUI_SIZE; i++) inv.setItem(i, createPane());

        setItem(inv, 4, Material.DIAMOND_BLOCK,
                "§b§l📊 Epic TPS Monitor",
                "§7Live server health dashboard");

        setItem(inv, 10, Material.REDSTONE, "§e⚡ TPS & MSPT", getTPSLore());
        setItem(inv, 12, Material.NAME_TAG, "§e👥 Players", getPlayersLore());
        setItem(inv, 14, Material.GRASS_BLOCK, "§e🧱 Chunks", getChunksLore());

        setItem(inv, 19, Material.COMMAND_BLOCK, "§e🧠 Memory", getMemoryLore());
        setItem(inv, 21, Material.COMPARATOR, "§e⚙️ CPU", getCPULore());
        setItem(inv, 23, Material.SPAWNER, "§e🐷 Entities", getEntitiesLore());

        setItem(inv, 28, Material.CLOCK, "§e🧵 Threads & GC", getThreadsLore());
        setItem(inv, 34, Material.BARRIER, "§c❌ Close", "§7Click to close GUI");
    }

    private static ItemStack createPane() {
        ItemStack item = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) meta.setDisplayName(" ");
        item.setItemMeta(meta);
        return item;
    }

    private static void setItem(Inventory inv, int slot, Material mat, String name, String... lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(Arrays.asList(lore));
            item.setItemMeta(meta);
        }
        inv.setItem(slot, item);
    }

    // ────────────── TPS / MSPT ──────────────
    private static double[] getTPS() {
        try { return Bukkit.getServer().getTPS(); } catch (Throwable ignored) {}
        try {
            Object server = Bukkit.getServer().getClass().getMethod("getServer").invoke(Bukkit.getServer());
            return (double[]) server.getClass().getField("recentTps").get(server);
        } catch (Exception ignored) {}
        return new double[]{20.0, 20.0, 20.0};
    }

    private static double getMSPT() {
        try { return Bukkit.getServer().getAverageTickTime(); } catch (Throwable ignored) { return 50.0; }
    }

    private static String[] getTPSLore() {
        double[] tps = getTPS();
        double mspt = getMSPT();
        return new String[]{
                "§71m: " + colorTPS(tps[0]) + String.format("%.1f", tps[0]),
                "§75m: " + colorTPS(tps[1]) + String.format("%.1f", tps[1]),
                "§715m: " + colorTPS(tps[2]) + String.format("%.1f", tps[2]),
                "",
                "§7MSPT: " + colorMSPT(mspt) + String.format("%.1fms", mspt)
        };
    }

    private static String colorTPS(double v) { return v >= 18 ? "§a" : v >= 15 ? "§e" : "§c"; }
    private static String colorMSPT(double v) { return v <= 50 ? "§a" : v <= 60 ? "§e" : "§c"; }

    // ────────────── Other Sections ──────────────
    private static String[] getPlayersLore() {
        int online = Bukkit.getOnlinePlayers().size();
        return new String[]{"§7Online: " + (online > 50 ? "§c" : online > 20 ? "§e" : "§a") + online + "§8/§7" + Bukkit.getMaxPlayers()};
    }

    private static String[] getChunksLore() {
        long total = 0; List<String> lore = new ArrayList<>();
        for (World w : Bukkit.getWorlds()) {
            int chunks = w.getLoadedChunks().length;
            total += chunks; lore.add("§7• " + w.getName() + ": §f" + chunks);
        }
        lore.add(""); lore.add("§7Total: §f" + total);
        return lore.toArray(new String[0]);
    }

    private static String[] getMemoryLore() {
        MemoryMXBean mem = ManagementFactory.getMemoryMXBean();
        MemoryUsage heap = mem.getHeapMemoryUsage();
        long used = heap.getUsed() / 1024 / 1024, max = heap.getMax() / 1024 / 1024;
        double pct = max > 0 ? (double) used / max * 100 : 0;
        String color = pct > 80 ? "§c" : pct > 60 ? "§e" : "§a";
        return new String[]{"§7Used: " + color + used + " MB", "§7Max: §f" + max + " MB", "§7Usage: " + color + String.format("%.1f%%", pct)};
    }

    private static String[] getCPULore() {
        try {
            com.sun.management.OperatingSystemMXBean bean =
                    (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
            double load = bean.getSystemCpuLoad();
            if (load >= 0) return new String[]{"§7System: " + (load < 0.7 ? "§a" : load < 0.9 ? "§e" : "§c") + String.format("%.1f%%", load * 100)};
        } catch (Exception ignored) {}
        return new String[]{"§7System: §8N/A"};
    }

    private static String[] getEntitiesLore() {
        long total = 0;
        for (World w : Bukkit.getWorlds()) total += w.getEntities().stream().filter(e -> e.getType() != EntityType.PLAYER).count();
        String color = total > 2000 ? "§c" : total > 500 ? "§e" : "§a";
        return new String[]{"§7Total: " + color + total};
    }

    private static String[] getThreadsLore() {
        ThreadMXBean threads = ManagementFactory.getThreadMXBean();
        long gcTime = 0;
        for (var gc : ManagementFactory.getGarbageCollectorMXBeans()) gcTime += gc.getCollectionTime();
        return new String[]{"§7Threads: §f" + threads.getThreadCount(), "§7GC Time: §f" + gcTime + " ms"};
    }
}
