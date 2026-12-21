package ru.auracode.aurapassport.scanner;

import org.bukkit.configuration.ConfigurationSection;
import ru.auracode.aurapassport.AuraPassport;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ScannerRegistry {
    private final AuraPassport plugin;
    private final Map<String, ScannerType> scanners = new LinkedHashMap<>();
    private final Map<String, String> aliasIndex = new HashMap<>();

    public ScannerRegistry(AuraPassport plugin) {
        this.plugin = plugin;
        this.load();
    }

    public void load() {
        this.scanners.clear();
        this.aliasIndex.clear();
        ConfigurationSection root = this.plugin.getConfig().getConfigurationSection("scanners");
        if (root == null) {
            return;
        }
        for (String key : root.getKeys(false)) {
            ConfigurationSection sec = root.getConfigurationSection(key);
            if (sec == null) {
                continue;
            }
            String id = key.toLowerCase(Locale.ROOT);
            String title = sec.getString("title", id);
            String name = sec.getString("name", "<#FBBF24>" + title + "</#FBBF24>");
            String itemModel = sec.getString("item-model", "aurapassport:scan_" + id);
            String org = sec.getString("organization", id);
            String orgName = sec.getString("organization-name", title);
            String permission = sec.getString("permission", "aurapassport.police");
            int cooldown = sec.getInt("cooldown-seconds", 3);
            List<String> lore = sec.getStringList("lore");
            List<String> aliases = new ArrayList<>(sec.getStringList("aliases"));
            aliases.add(org);
            ScannerType type = new ScannerType(id, title, name, itemModel, org, orgName, permission, cooldown, lore, aliases);
            this.scanners.put(id, type);
            for (String alias : aliases) {
                if (alias != null && !alias.isBlank()) {
                    this.aliasIndex.put(alias.toLowerCase(Locale.ROOT), id);
                }
            }
        }
    }

    public ScannerType get(String id) {
        if (id == null) {
            return null;
        }
        return this.scanners.get(id.toLowerCase(Locale.ROOT));
    }

    public ScannerType resolve(String raw) {
        if (raw == null) {
            return null;
        }
        String key = raw.toLowerCase(Locale.ROOT);
        ScannerType direct = this.scanners.get(key);
        if (direct != null) {
            return direct;
        }
        String alias = this.aliasIndex.get(key);
        return alias == null ? null : this.scanners.get(alias);
    }

    public Collection<ScannerType> all() {
        return this.scanners.values();
    }

    public List<String> ids() {
        return new ArrayList<>(this.scanners.keySet());
    }
}
