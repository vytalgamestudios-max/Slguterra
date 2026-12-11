package com.vytal.slugterra;

import com.vytal.slugterra.command.SlugCommand;
import com.vytal.slugterra.command.SlugAdminCommand;
import com.vytal.slugterra.admin.AdminGui;
import com.vytal.slugterra.database.DatabaseManager;
import com.vytal.slugterra.duel.DuelManager;
import com.vytal.slugterra.profile.ProfileManager;
import com.vytal.slugterra.slug.SlugRegistry;
import org.bukkit.plugin.java.JavaPlugin;

public final class VytalSlugterra extends JavaPlugin {
    private DatabaseManager database;
    private ProfileManager profiles;
    private SlugRegistry slugs;
    private DuelManager duels;

    @Override public void onEnable() {
        saveDefaultConfig();
        for (String resource : new String[]{"slugs.yml","messages.yml","abilities.yml","quests.yml","tournaments.yml"}) {
            if (!getDataFolder().toPath().resolve(resource).toFile().exists()) saveResource(resource, false);
        }
        slugs = new SlugRegistry(this);
        slugs.reload();
        try {
            database = new DatabaseManager(this);
            database.connect();
            profiles = new ProfileManager(database);
            duels = new DuelManager(this);
            getCommand("slug").setExecutor(new SlugCommand(this, profiles, slugs, duels));
            AdminGui adminGui = new AdminGui(this, slugs);
            getServer().getPluginManager().registerEvents(adminGui, this);
            getCommand("slugadmin").setExecutor(new SlugAdminCommand(this, adminGui));
            getLogger().info("VytalSlugterra enabled. Species loaded: " + slugs.size());
        } catch (Exception ex) {
            getLogger().severe("MySQL initialization failed: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override public void onDisable() {
        if (database != null) database.close();
    }

    public void reloadPlugin() {
        reloadConfig();
        slugs.reload();
    }
}
