package mc.girivardhan.epicclearlag.listeners;

import mc.girivardhan.epicclearlag.gui.TPSGui;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.entity.Player;

public class GUICloseListener implements Listener {

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player) {
            // ✅ Safe: only closes if this player actually has a tracked GUI
            TPSGui.close(player);
        }
    }
}
