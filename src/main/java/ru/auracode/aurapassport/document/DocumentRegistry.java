package ru.auracode.aurapassport.document;

import org.bukkit.configuration.ConfigurationSection;
import ru.auracode.aurapassport.AuraPassport;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DocumentRegistry {
    private final AuraPassport plugin;
    private final Map<String, DocumentType> docs = new LinkedHashMap<>();
    private final Map<String, String> aliasIndex = new HashMap<>();

    public DocumentRegistry(AuraPassport plugin) {
        this.plugin = plugin;
        this.load();
    }

    public void load() {
        this.docs.clear();
        this.aliasIndex.clear();
        ConfigurationSection root = this.plugin.getConfig().getConfigurationSection("documents");
        if (root != null) {
            for (String key : root.getKeys(false)) {
                ConfigurationSection sec = root.getConfigurationSection(key);
                if (sec == null) {
                    continue;
                }
                this.register(this.parse(key, sec));
            }
        }
        if (!this.docs.containsKey("passport")) {
            this.register(this.legacyPassport());
        }
    }

    private DocumentType legacyPassport() {
        String model = this.plugin.getConfig().getString("passport.item.item-model", "aurapassport:passport");
        String name = this.plugin.getConfig().getString("passport.item.name",
                "<gradient:#FBBF24:#F97316>Паспорт гражданина</gradient>");
        List<String> lore = this.plugin.getConfig().getStringList("passport.item.lore");
        Map<String, String> strings = new HashMap<>();
        Map<String, List<String>> lists = new HashMap<>();
        lists.put("photo-lore", this.plugin.getConfig().getStringList("gui.photo-lore"));
        return new DocumentType("passport", "Паспорт", name, model, "",
                this.plugin.getConfig().getString("passport.number-format", "AP-%06d"),
                lore, new ArrayList<>(), new ArrayList<>(), 0, "classic", true, strings, lists);
    }

    private DocumentType parse(String key, ConfigurationSection sec) {
        String id = key.toLowerCase(Locale.ROOT);
        String prefix = sec.getString("model-prefix", "");
        String title = sec.getString("title", id);
        String name = sec.getString("name", "<#FBBF24>" + title + "</#FBBF24>");
        String defaultModel = "passport".equals(id)
                ? "aurapassport:passport"
                : "aurapassport:" + prefix + "cover";
        String itemModel = sec.getString("item-model", defaultModel);
        String numberFormat = sec.getString("number-format", "AP-%06d");
        List<String> lore = sec.getStringList("lore");
        List<String> aliases = sec.getStringList("aliases");
        Map<String, String> strings = new HashMap<>();
        Map<String, List<String>> lists = new HashMap<>();
        ConfigurationSection gui = sec.getConfigurationSection("gui");
        if (gui != null) {
            for (String gk : gui.getKeys(false)) {
                if (gui.isConfigurationSection(gk)) {
                    ConfigurationSection sub = gui.getConfigurationSection(gk);
                    if (sub != null) {
                        for (String sk : sub.getKeys(false)) {
                            String v = sub.getString(sk);
                            if (v != null) {
                                strings.put(gk + "." + sk, v);
                            }
                        }
                    }
                } else if (gui.isList(gk)) {
                    lists.put(gk, gui.getStringList(gk));
                } else {
                    String v = gui.getString(gk);
                    if (v != null) {
                        strings.put(gk, v);
                    }
                }
            }
        }
        List<DocumentField> fields = new ArrayList<>();
        for (Map<?, ?> map : sec.getMapList("fields")) {
            String icon = text(map.get("icon"), "name").toLowerCase(Locale.ROOT);
            String titleText = text(map.get("title"), "");
            String value = text(map.get("value"), "");
            List<String> fieldLore = new ArrayList<>();
            Object rawLore = map.get("lore");
            if (rawLore instanceof List) {
                for (Object line : (List<?>) rawLore) {
                    if (line != null) {
                        fieldLore.add(String.valueOf(line));
                    }
                }
            }
            if (fieldLore.isEmpty()) {
                fieldLore.add("<#CBD5E1>{value}");
            }
            fields.add(new DocumentField(icon, titleText, value, fieldLore));
        }
        int validDays = sec.getInt("valid-days", 0);
        String layout = sec.getString("layout", "classic");
        boolean enabled = sec.getBoolean("enabled", true);
        DocumentType type = new DocumentType(id, title, name, itemModel, prefix, numberFormat, lore, aliases,
                fields, validDays, layout, enabled, strings, lists);
        type.setOrganization(sec.getString("organization", id), sec.getString("organization-name", title));
        ConfigurationSection ranks = sec.getConfigurationSection("ranks");
        if (ranks != null) {
            for (String rk : ranks.getKeys(false)) {
                type.putRank(rk, ranks.getString(rk, rk));
            }
        }
        ConfigurationSection positions = sec.getConfigurationSection("positions");
        if (positions != null) {
            for (String pk : positions.getKeys(false)) {
                type.putPosition(pk, positions.getString(pk, pk));
            }
        }
        type.setDefaultRank(sec.getString("default-rank", ""));
        type.setDefaultPosition(sec.getString("default-position", ""));
        return type;
    }

    private static String text(Object raw, String fallback) {
        return raw == null ? fallback : String.valueOf(raw);
    }

    private void register(DocumentType type) {
        this.docs.put(type.getId(), type);
        for (String alias : type.getAliases()) {
            if (alias != null && !alias.isBlank()) {
                this.aliasIndex.put(alias.toLowerCase(Locale.ROOT), type.getId());
            }
        }
    }

    public DocumentType get(String id) {
        if (id == null) {
            return null;
        }
        return this.docs.get(id.toLowerCase(Locale.ROOT));
    }

    public DocumentType resolve(String raw) {
        if (raw == null) {
            return null;
        }
        String key = raw.toLowerCase(Locale.ROOT);
        DocumentType direct = this.docs.get(key);
        if (direct != null) {
            return direct;
        }
        String alias = this.aliasIndex.get(key);
        return alias == null ? null : this.docs.get(alias);
    }

    public DocumentType passport() {
        DocumentType type = this.docs.get("passport");
        if (type != null) {
            return type;
        }
        return this.docs.isEmpty() ? null : this.docs.values().iterator().next();
    }

    public Collection<DocumentType> all() {
        return this.docs.values();
    }

    public List<String> ids() {
        return new ArrayList<>(this.docs.keySet());
    }
}
