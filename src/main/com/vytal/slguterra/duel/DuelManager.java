package com.vytal.slugterra.duel;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DuelManager {
    private final Plugin plugin;
    private final Map<UUID, UUID> pending = new ConcurrentHashMap<>();
    public DuelManager(Plugin plugin) { this.plugin = plugin; }

    public boolean challenge(Player from, Player to) {
        if (from.equals(to) || pending.containsKey(to.getUniqueId())) return false;
        pending.put(to.getUniqueId(), from.getUniqueId());
        to.sendMessage("§b" + from.getName() + " te ha retado. Acepta con /slug accept " + from.getName());
        from.sendMessage("§aReto enviado a " + to.getName() + ".");
        long seconds = Math.max(5, plugin.getConfig().getLong("settings.duel-invite-expiry-seconds", 30));
        Bukkit.getScheduler().runTaskLater(plugin, () -> pending.remove(to.getUniqueId(), from.getUniqueId()), seconds * 20L);
        return true;
    }

    public boolean accept(Player target, Player from) {
        if (!from.getUniqueId().equals(pending.get(target.getUniqueId()))) return false;
        pending.remove(target.getUniqueId());
        target.sendMessage("§aReto aceptado. §eLa arena y el combate se incorporarán en la siguiente fase.");
        from.sendMessage("§a" + target.getName() + " aceptó el reto.");
        return true;
    }
                       }
