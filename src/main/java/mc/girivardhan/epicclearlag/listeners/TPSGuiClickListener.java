package mc.girivardhan.epicclearlag.listeners;

import mc.girivardhan.epicclearlag.gui.TPSGui;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

public class TPSGuiClickListener implements Listener {

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;

        // Check if this is your custom GUI
        String title = PlainTextComponentSerializer.plainText().serialize(e.getView().title());
        if (!title.contains("Epic TPS Monitor")) return;

        e.setCancelled(true); // Prevent taking any items

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        // If Barrier clicked, close inventory
        if (clicked.getType() == Material.BARRIER) {
            player.closeInventory();
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player player)) return;

        String title = PlainTextComponentSerializer.plainText().serialize(e.getView().title());
        if (title.contains("Epic TPS Monitor")) {
            TPSGui.onInventoryClose(player);
        }
    }
}
