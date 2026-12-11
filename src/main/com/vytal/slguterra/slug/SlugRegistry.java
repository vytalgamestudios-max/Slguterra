package com.vytal.slugterra.slug;

import com.vytal.slugterra.VytalSlugterra;
import org.bukkit.configuration.file.YamlConfiguration;
import java.util.*;

public final class SlugRegistry {
    private final VytalSlugterra plugin;
    private final Map<String, SlugSpecies> species = new LinkedHashMap<>();
    public SlugRegistry(VytalSlugterra plugin) { this.plugin = plugin; }

    public void reload() {
        var yaml = YamlConfiguration.loadConfiguration(plugin.getDataFolder().toPath().resolve("slugs.yml").toFile());
        species.clear();
        var section = yaml.getConfigurationSection("slugs");
        if (section == null) return;
        for (String id : section.getKeys(false)) {
            String p = "slugs." + id + ".";
            species.put(id.toLowerCase(Locale.ROOT), new SlugSpecies(id.toLowerCase(Locale.ROOT),
                yaml.getString(p+"display-name", id), yaml.getString(p+"rarity","COMMON"),
                yaml.getString(p+"element","NORMAL"), yaml.getInt(p+"max-level",50),
                yaml.getDouble(p+"base-health",20), yaml.getDouble(p+"base-power",4),
                yaml.getInt(p+"capture-weight",1), yaml.getString(p+"model-id",""),
                yaml.getStringList(p+"abilities")));
        }
    }
    public int size() { return species.size(); }
    public SlugSpecies get(String id) { return species.get(id.toLowerCase(Locale.ROOT)); }
    public boolean create(String rawId) {
        String id = rawId.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "");
        if (id.isBlank() || species.containsKey(id)) return false;
        var yaml = YamlConfiguration.loadConfiguration(plugin.getDataFolder().toPath().resolve("slugs.yml").toFile());
        String p = "slugs." + id + ".";
        yaml.set(p + "display-name", "<white>" + id);
        yaml.set(p + "rarity", "COMMON"); yaml.set(p + "element", "NORMAL");
        yaml.set(p + "max-level", 50); yaml.set(p + "base-health", 20.0);
        yaml.set(p + "base-power", 4.0); yaml.set(p + "capture-weight", 10);
        yaml.set(p + "model-id", ""); yaml.set(p + "abilities", List.of());
        try { yaml.save(plugin.getDataFolder().toPath().resolve("slugs.yml").toFile()); }
        catch (java.io.IOException ex) { plugin.getLogger().severe("Could not save slugs.yml: " + ex.getMessage()); return false; }
        reload(); return true;
    }
    public Collection<SlugSpecies> all() { return Collections.unmodifiableCollection(species.values()); }
      }
          
