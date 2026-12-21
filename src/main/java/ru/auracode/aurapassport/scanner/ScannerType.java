package ru.auracode.aurapassport.scanner;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class ScannerType {
    private final String id;
    private final String title;
    private final String name;
    private final String itemModel;
    private final String organization;
    private final String organizationName;
    private final String permission;
    private final int cooldownSeconds;
    private final List<String> lore;
    private final List<String> aliases;

    public ScannerType(String id, String title, String name, String itemModel, String organization,
                       String organizationName, String permission, int cooldownSeconds,
                       List<String> lore, List<String> aliases) {
        this.id = id;
        this.title = title;
        this.name = name;
        this.itemModel = itemModel;
        this.organization = organization == null ? id : organization.toLowerCase(Locale.ROOT);
        this.organizationName = organizationName == null || organizationName.isBlank() ? title : organizationName;
        this.permission = permission;
        this.cooldownSeconds = Math.max(0, cooldownSeconds);
        this.lore = lore == null ? Collections.emptyList() : lore;
        this.aliases = aliases == null ? Collections.emptyList() : aliases;
    }

    public String getId() { return this.id; }
    public String getTitle() { return this.title; }
    public String getName() { return this.name; }
    public String getItemModel() { return this.itemModel; }
    public String getOrganization() { return this.organization; }
    public String getOrganizationName() { return this.organizationName; }
    public String getPermission() { return this.permission; }
    public int getCooldownSeconds() { return this.cooldownSeconds; }
    public List<String> getLore() { return this.lore; }
    public List<String> getAliases() { return this.aliases; }
}
