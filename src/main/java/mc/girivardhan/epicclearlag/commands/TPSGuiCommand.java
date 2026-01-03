package mc.girivardhan.epicclearlag.commands;

import mc.girivardhan.epicclearlag.gui.TPSGui;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TPSGuiCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cThis command can only be used in-game.");
            return true;
        }

        if (!player.hasPermission("epicclearlag.tpsgui")) {
            player.sendMessage("§cYou do not have permission to use this command.");
            return true;
        }

        TPSGui.open(player);
        return true;
    }
}
