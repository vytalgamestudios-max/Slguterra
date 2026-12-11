package com.vytal.slugterra.admin;

import com.vytal.slugterra.VytalSlugterra;
import com.vytal.slugterra.slug.SlugRegistry;
import com.vytal.slugterra.slug.SlugSpecies;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.List;

public final class AdminGui implements Listener {
    private final SlugRegistry registry;
    private final NamespacedKey actionKey, idKey;
    public AdminGui(VytalSlugterra plugin, SlugRegistry registry) {
        this.registry = registry;
        actionKey = new NamespacedKey(plugin, "admin_action");
        idKey = new NamespacedKey(plugin, "slug_id");
    }
    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, color("&0VytalSlugterra &8| &bAdmin"));
        inv.setItem(10, item(Material.SLIME_BALL, "&b&lBabosas", List.of("&7Ver especies registradas", "&eClick para abrir"), "slugs", null));
        inv.setItem(12, item(Material.BLAZE_POWDER, "&c&lHabilidades", List.of("&7Editor de habilidades", "&8Pendiente de implementar"), "planned", null));
        inv.setItem(14, item(Material.BOOK, "&a&lMisiones", List.of("&7Editor de misiones", "&8Pendiente de implementar"), "planned", null));
        inv.setItem(16, item(Material.TARGET, "&6&lTorneos", List.of("&7Gestión de torneos", "&8Pendiente de implementar"), "planned", null));
        inv.setItem(22, item(Material.BARRIER, "&cCerrar", List.of(), "close", null));
        player.openInventory(inv);
    }
    private void openSlugs(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, color("&0Admin &8| &bBabosas"));
        int slot = 0;
        for (SlugSpecies slug : registry.all()) {
            if (slot >= 45) break;
            inv.setItem(slot++, item(Material.SLIME_BALL, slug.displayName(),
                List.of("&7ID: &f" + slug.id(), "&7Rareza: &f" + slug.rarity(), "&7Elemento: &f" + slug.element(),
                "&7Nivel máximo: &f" + slug.maxLevel(), "", "&eInformación de especie"), "info", slug.id()));
        }
        inv.setItem(45, item(Material.EMERALD, "&aCrear babosa", List.of("&7Cierra y usa /slugadmin create <id>"), "hint", null));
        inv.setItem(49, item(Material.ARROW, "&eVolver", List.of(), "back", null));
        player.openInventory(inv);
    }
    private ItemStack item(Material material, String name, List<String> lore, String action, String slugId) {
        ItemStack stack = new ItemStack(material); ItemMeta meta = stack.getItemMeta();
        meta.setDisplayName(color(name)); meta.setLore(lore.stream().map(AdminGui::color).toList());
        meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, action);
        if (slugId != null) meta.getPersistentDataContainer().set(idKey, PersistentDataType.STRING, slugId);
        stack.setItemMeta(meta); return stack;
    }
    @EventHandler public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();
        if (!title.equals(color("&0VytalSlugterra &8| &bAdmin")) && !title.equals(color("&0Admin &8| &bBabosas"))) return;
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem(); if (clicked == null || !clicked.hasItemMeta()) return;
        String action = clicked.getItemMeta().getPersistentDataContainer().get(actionKey, PersistentDataType.STRING);
        if (action == null) return;
        switch (action) {
            case "slugs" -> openSlugs(player);
            case "back" -> open(player);
            case "close" -> player.closeInventory();
            case "hint" -> { player.closeInventory(); player.sendMessage(color("&eUsa /slugadmin create <id>")); }
            case "planned" -> player.sendMessage(color("&eEste módulo se añadirá en una siguiente fase."));
            case "info" -> {
                String id = clicked.getItemMeta().getPersistentDataContainer().get(idKey, PersistentDataType.STRING);
                SlugSpecies slug = registry.get(id);
                if (slug != null) player.sendMessage(color("&b" + slug.id() + " &7| &f" + slug.rarity() + " &7| " + slug.element()));
            }
        }
    }
    private static String color(String value) { return ChatColor.translateAlternateColorCodes('&', value); }
                                     }
