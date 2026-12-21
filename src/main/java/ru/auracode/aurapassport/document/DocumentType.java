package ru.auracode.aurapassport.document;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class DocumentType {
    private final String id;
    private final String title;
    private final String name;
    private final String itemModel;
    private final String modelPrefix;
    private final String numberFormat;
    private final List<String> lore;
    private final List<String> aliases;
    private final List<DocumentField> fields;
    private final int validDays;
    private final String layout;
    private final boolean enabled;
    private final Map<String, String> guiStrings;
    private final Map<String, List<String>> guiLists;
    private String organization;
    private String organizationName;
    private final Map<String, String> ranks = new java.util.LinkedHashMap<>();
    private final Map<String, String> positions = new java.util.LinkedHashMap<>();
    private String defaultRank = "";
    private String defaultPosition = "";

    public DocumentType(String id, String title, String name, String itemModel, String modelPrefix,
                        String numberFormat, List<String> lore, List<String> aliases,
                        List<DocumentField> fields, int validDays, String layout, boolean enabled,
                        Map<String, String> guiStrings, Map<String, List<String>> guiLists) {
        this.id = id;
        this.title = title;
        this.name = name;
        this.itemModel = itemModel;
        this.modelPrefix = modelPrefix;
        this.numberFormat = numberFormat;
        this.lore = lore == null ? Collections.emptyList() : lore;
        this.aliases = aliases == null ? Collections.emptyList() : aliases;
        this.fields = fields == null ? Collections.emptyList() : fields;
        this.validDays = Math.max(0, validDays);
        this.layout = layout == null || layout.isBlank() ? "classic" : layout.toLowerCase(java.util.Locale.ROOT);
        this.enabled = enabled;
        this.guiStrings = guiStrings;
        this.guiLists = guiLists;
    }

    public String getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    public String getName() {
        return this.name;
    }

    public String getItemModel() {
        return this.itemModel;
    }

    public String getModelPrefix() {
        return this.modelPrefix;
    }

    public String getNumberFormat() {
        return this.numberFormat;
    }

    public List<String> getLore() {
        return this.lore;
    }

    public List<String> getAliases() {
        return this.aliases;
    }

    public List<DocumentField> getFields() {
        return this.fields;
    }

    public int getValidDays() {
        return this.validDays;
    }

    public String getLayout() {
        return this.layout;
    }

    public boolean isMirror() {
        return "mirror".equals(this.layout);
    }

    public boolean isVertical() {
        return "vertical".equals(this.layout);
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setOrganization(String organization, String organizationName) {
        this.organization = organization;
        this.organizationName = organizationName;
    }

    public String getOrganization() {
        return this.organization == null || this.organization.isBlank() ? this.id : this.organization.toLowerCase(java.util.Locale.ROOT);
    }

    public String getOrganizationName() {
        return this.organizationName == null || this.organizationName.isBlank() ? this.title : this.organizationName;
    }

    public Map<String, String> getRanks() {
        return this.ranks;
    }

    public Map<String, String> getPositions() {
        return this.positions;
    }

    public void putRank(String key, String display) {
        if (key != null && display != null) {
            this.ranks.put(key, display);
        }
    }

    public void putPosition(String key, String display) {
        if (key != null && display != null) {
            this.positions.put(key, display);
        }
    }

    public void setDefaultRank(String key) {
        this.defaultRank = key == null ? "" : key;
    }

    public void setDefaultPosition(String key) {
        this.defaultPosition = key == null ? "" : key;
    }

    private static String resolveValue(Map<String, String> map, String raw, String fallback) {
        if (raw != null && !raw.isBlank()) {
            String v = map.get(raw);
            if (v != null) {
                return v;
            }
            for (String d : map.values()) {
                if (d.equalsIgnoreCase(raw)) {
                    return d;
                }
            }
            return raw;
        }
        if (fallback != null && !fallback.isBlank()) {
            String v = map.get(fallback);
            if (v != null) {
                return v;
            }
        }
        if (!map.isEmpty()) {
            return map.values().iterator().next();
        }
        return fallback == null ? "" : fallback;
    }

    public String resolveRank(String raw) {
        return resolveValue(this.ranks, raw, this.defaultRank);
    }

    public String resolvePosition(String raw) {
        return resolveValue(this.positions, raw, this.defaultPosition);
    }

    public String getDefaultRank() {
        return this.resolveRank(null);
    }

    public String getDefaultPosition() {
        return this.resolvePosition(null);
    }

    public String guiString(String key) {
        return this.guiStrings.get(key);
    }

    public List<String> guiList(String key) {
        return this.guiLists.get(key);
    }

    public String defaultModel(String key) {
        if ("background".equals(key)) {
            return "aurapassport:" + this.modelPrefix + "page_{index}";
        }
        String suffix;
        if ("name".equals(key)) suffix = "icon_name";
        else if ("age".equals(key)) suffix = "icon_age";
        else if ("gender-male".equals(key)) suffix = "icon_gender_m";
        else if ("gender-female".equals(key)) suffix = "icon_gender_f";
        else if ("number".equals(key)) suffix = "icon_number";
        else if ("issued".equals(key)) suffix = "icon_issued";
        else if ("status".equals(key)) suffix = "icon_status";
        else if ("close".equals(key)) suffix = "icon_close";
        else suffix = "icon_" + key;
        return "aurapassport:" + this.modelPrefix + suffix;
    }
}
