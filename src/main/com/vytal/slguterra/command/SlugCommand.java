package com.vytal.slugterra.command;

import com.vytal.slugterra.VytalSlugterra;
import com.vytal.slugterra.duel.DuelManager;
import com.vytal.slugterra.profile.ProfileManager;
import com.vytal.slugterra.slug.SlugRegistry;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public final class SlugCommand implements CommandExecutor {
    private final VytalSlugterra plugin;
    private final ProfileManager profiles;
    private final SlugRegistry slugs;
    private final DuelManager duels;
    public SlugCommand(VytalSlugterra plugin, ProfileManager profiles, SlugRegistry slugs, DuelManager duels) {
        this.plugin=plugin; this.profiles=profiles; this.slugs=slugs; this.duels=duels;
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§bVytalSlugterra §7| /slug profile, collection, bestiary, duel, accept");
            return true;
        }
        if (args[0].equalsIgnoreCase("admin") && args.length > 1 && args[1].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("vytalslugterra.admin")) { sender.sendMessage("§cSin permiso."); return true; }
            plugin.reloadPlugin(); sender.sendMessage("§aConfiguración recargada."); return true;
        }
        if (!(sender instanceof Player player)) { sender.sendMessage("Comando solo para jugadores."); return true; }
        switch (args[0].toLowerCase()) {
            case "profile" -> profiles.loadOrCreate(player.getUniqueId(), player.getName()).thenAccept(p ->
                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (player.isOnline()) player.sendMessage("§bLanzador: §f"+p.name()+" §7| Nivel: §f"+p.level()+" §7| Babosas: §f"+p.slugCount());
                }));
            case "collection" -> profiles.countSlugs(player.getUniqueId()).thenAccept(n ->
                Bukkit.getScheduler().runTask(plugin, () -> { if (player.isOnline()) player.sendMessage("§bBabosas en colección: §f"+n); }));
            case "capture" -> player.sendMessage("§eEl módulo de captura salvaje está planificado para la siguiente fase.");
            case "bestiary" -> {
                player.sendMessage("§bEspecies registradas: §f"+slugs.size());
                slugs.all().forEach(s -> player.sendMessage("§7- §f"+s.id()+" §8("+s.rarity()+")"));
            }
            case "duel" -> {
                if (args.length < 2) { player.sendMessage("§cUso: /slug duel <jugador>"); break; }
                Player target=Bukkit.getPlayerExact(args[1]);
                if (target==null) { player.sendMessage("§cJugador no conectado."); break; }
                if (!duels.challenge(player,target)) player.sendMessage("§cNo se pudo enviar el reto.");
            }
            case "accept" -> {
                if (args.length < 2) { player.sendMessage("§cUso: /slug accept <jugador>"); break; }
                Player challenger=Bukkit.getPlayerExact(args[1]);
                if (challenger==null || !duels.accept(player,challenger)) player.sendMessage("§cNo tienes ese reto pendiente.");
            }
            default -> player.sendMessage("§bComandos: profile, collection, capture, bestiary, duel, accept");
        }
        return true;
    }
                  }
