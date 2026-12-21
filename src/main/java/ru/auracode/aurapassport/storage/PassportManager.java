package ru.auracode.aurapassport.storage;

import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import ru.auracode.aurapassport.AuraPassport;
import ru.auracode.aurapassport.document.DocumentType;
import ru.auracode.aurapassport.model.Passport;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class PassportManager {
    private final AuraPassport plugin;
    private final Map<UUID, Passport> passports = new HashMap<>();
    private int nextNumber = 1;
    private int nextDocNumber = 1;
    private File file;

    public PassportManager(AuraPassport plugin) {
        this.plugin = plugin;
        this.load();
    }

    public void load() {
        this.passports.clear();
        this.nextNumber = 1;
        this.file = new File(this.plugin.getDataFolder(), "passports.yml");
        if (!this.plugin.getDataFolder().exists()) {
            this.plugin.getDataFolder().mkdirs();
        }
        if (!this.file.exists()) {
            this.save();
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(this.file);
        this.nextNumber = Math.max(1, yaml.getInt("next-number", 1));
        this.nextDocNumber = Math.max(1, yaml.getInt("next-document-number", 1));
        ConfigurationSection section = yaml.getConfigurationSection("passports");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                ConfigurationSection data = section.getConfigurationSection(key);
                if (data == null) {
                    continue;
                }
                Passport passport = new Passport(
                        uuid,
                        data.getString("owner", "Unknown"),
                        data.getString("number", "AP-000000"),
                        data.getString("full-name", ""),
                        data.getInt("age", 0),
                        data.getString("gender", ""),
                        data.getLong("issued", System.currentTimeMillis()));
                ConfigurationSection docs = data.getConfigurationSection("documents");
                if (docs != null) {
                    for (String docId : docs.getKeys(false)) {
                        String num = docs.getString(docId + ".number");
                        if (num != null) {
                            passport.setDoc(docId, num, docs.getLong(docId + ".issued", passport.getIssuedAt()));
                        }
                        String rank = docs.getString(docId + ".rank");
                        if (rank != null) {
                            passport.setDocRank(docId, rank);
                        }
                        String position = docs.getString(docId + ".position");
                        if (position != null) {
                            passport.setDocPosition(docId, position);
                        }
                    }
                }
                this.passports.put(uuid, passport);
            } catch (Exception ignored) {
            }
        }
    }

    public void save() {
        if (this.file == null) {
            this.file = new File(this.plugin.getDataFolder(), "passports.yml");
        }
        try {
            if (!this.plugin.getDataFolder().exists()) {
                this.plugin.getDataFolder().mkdirs();
            }
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.set("next-number", this.nextNumber);
            yaml.set("next-document-number", this.nextDocNumber);
            for (Passport passport : this.passports.values()) {
                String base = "passports." + passport.getUuid();
                yaml.set(base + ".owner", passport.getOwnerName());
                yaml.set(base + ".number", passport.getNumber());
                yaml.set(base + ".full-name", passport.getFullName());
                yaml.set(base + ".age", passport.getAge());
                yaml.set(base + ".gender", passport.getGender());
                yaml.set(base + ".issued", passport.getIssuedAt());
                for (String docId : passport.getDocNumbers().keySet()) {
                    yaml.set(base + ".documents." + docId + ".number", passport.getDocNumber(docId));
                    yaml.set(base + ".documents." + docId + ".issued", passport.getDocIssuedAt(docId));
                    if (passport.getDocRank(docId) != null) {
                        yaml.set(base + ".documents." + docId + ".rank", passport.getDocRank(docId));
                    }
                    if (passport.getDocPosition(docId) != null) {
                        yaml.set(base + ".documents." + docId + ".position", passport.getDocPosition(docId));
                    }
                }
            }
            yaml.save(this.file);
        } catch (IOException e) {
            this.plugin.getLogger().severe("Не удалось сохранить passports.yml: " + e.getMessage());
        }
    }

    public Passport get(UUID uuid) {
        return this.passports.get(uuid);
    }

    public Collection<Passport> all() {
        return this.passports.values();
    }

    public Passport createOrUpdate(Player player, String fullName, int age, String gender) {
        UUID uuid = player.getUniqueId();
        Passport passport = this.passports.get(uuid);
        long now = System.currentTimeMillis();
        if (passport == null) {
            String format = this.plugin.getConfig().getString("passport.number-format", "AP-%06d");
            String number;
            try {
                number = String.format(Locale.ROOT, format, this.nextNumber);
            } catch (Exception e) {
                number = String.format(Locale.ROOT, "AP-%06d", this.nextNumber);
            }
            this.nextNumber++;
            passport = new Passport(uuid, player.getName(), number, fullName, age, gender, now);
            this.passports.put(uuid, passport);
        } else {
            passport.setOwnerName(player.getName());
            passport.setFullName(fullName);
            passport.setAge(age);
            passport.setGender(gender);
            passport.setIssuedAt(now);
        }
        this.save();
        return passport;
    }

    public void ensureDocument(Passport passport, DocumentType type) {
        this.ensureDocument(passport, type, null, null);
    }

    public void ensureDocument(Passport passport, DocumentType type, String rankRaw, String positionRaw) {
        if (passport == null || type == null) {
            return;
        }
        boolean changed = false;
        if (!"passport".equals(type.getId()) && passport.getDocNumber(type.getId()) == null) {
            String number;
            try {
                number = String.format(Locale.ROOT, type.getNumberFormat(), this.nextDocNumber);
            } catch (Exception e) {
                number = String.format(Locale.ROOT, "DOC-%06d", this.nextDocNumber);
            }
            this.nextDocNumber++;
            passport.setDoc(type.getId(), number, System.currentTimeMillis());
            changed = true;
        }
        String rank = (rankRaw != null && !rankRaw.isBlank()) ? type.resolveRank(rankRaw) : null;
        String position = (positionRaw != null && !positionRaw.isBlank()) ? type.resolvePosition(positionRaw) : null;
        if (rank != null && !rank.isBlank() && !rank.equals(passport.getDocRank(type.getId()))) {
            passport.setDocRank(type.getId(), rank);
            changed = true;
        }
        if (position != null && !position.isBlank() && !position.equals(passport.getDocPosition(type.getId()))) {
            passport.setDocPosition(type.getId(), position);
            changed = true;
        }
        if (passport.getDocRank(type.getId()) == null) {
            String defRank = type.resolveRank(null);
            if (defRank != null && !defRank.isBlank()) {
                passport.setDocRank(type.getId(), defRank);
                changed = true;
            }
        }
        if (passport.getDocPosition(type.getId()) == null) {
            String defPos = type.resolvePosition(null);
            if (defPos != null && !defPos.isBlank()) {
                passport.setDocPosition(type.getId(), defPos);
                changed = true;
            }
        }
        if (changed) {
            this.save();
        }
    }

    public void reload() {
        this.load();
    }
}
