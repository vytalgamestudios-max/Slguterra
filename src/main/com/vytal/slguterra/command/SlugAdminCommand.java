package com.vytal.slugterra.command;

import com.vytal.slugterra.VytalSlugterra;
import com.vytal.slugterra.admin.AdminGui;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class SlugAdminCommand implements CommandExecutor {
    private final VytalSlugterra plugin; private final AdminGui gui;
    public SlugAdminCommand(VytalSlugterra plugin, AdminGui gui) { this.plugin = plugin; this.gui = gui; }
    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("vytalslugterra.admin")) { sender.sendMessage("No tienes permiso."); return true; }
        if (!(sender instanceof Player player)) { sender.sendMessage("Usa este comando dentro del juego."); return true; }
        if (args.length == 0) { gui.open(player); return true; }
        if (args[0].equalsIgnoreCase("create") && args.length > 1) {
            boolean ok = plugin.getSlugRegistry().create(args[1]);
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', ok ? "&aEspecie creada: &f" + args[1] : "&cID inválido o ya existente."));
            gui.open(player); return true;
        }
        if (args[0].equalsIgnoreCase("reload")) { plugin.reloadPlugin(); player.sendMessage("Configuración recargada."); return true; }
        player.sendMessage("/slugadmin [create <id>|reload]"); return true;
    }
}
