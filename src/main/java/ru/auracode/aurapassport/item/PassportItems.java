package ru.auracode.aurapassport.item;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import ru.auracode.aurapassport.AuraPassport;
import ru.auracode.aurapassport.document.DocumentType;
import ru.auracode.aurapassport.model.Passport;
import ru.auracode.aurapassport.util.Text;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PassportItems {
    private static final List<String> DEFAULT_LORE = List.of(
            "<#64748B>Номер: <#CBD5E1>{number}",
            "<#64748B>Владелец: <#38BDF8>{player}",
            "<#64748B>Нажмите, чтобы открыть.");

    private final AuraPassport plugin;
    private final NamespacedKey ownerKey;
    private final NamespacedKey typeKey;

    public PassportItems(AuraPassport plugin) {
        this.plugin = plugin;
        this.ownerKey = new NamespacedKey(plugin, "passport_owner");
        this.typeKey = new NamespacedKey(plugin, "doc_type");
    }

    public ItemStack create(Passport passport) {
        return this.create(passport, this.plugin.getDocuments().passport());
    }

    public ItemStack create(Passport passport, DocumentType type) {
        if (type == null) {
            type = this.plugin.getDocuments().passport();
        }
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta == null || type == null) {
            return item;
        }
        boolean main = "passport".equals(type.getId());
        String number = main ? passport.getNumber() : passport.getDocNumber(type.getId());
        if (number == null) {
            number = passport.getNumber();
        }
        String issued = main ? passport.getIssuedDate() : passport.getDocDate(type.getId());
        String expires;
        if (type.getValidDays() <= 0) {
            expires = this.plugin.getConfig().getString("gui.valid-none", "бессрочно");
        } else {
            long exp = passport.getDocIssuedAt(type.getId()) + type.getValidDays() * 86400000L;
            expires = DateTimeFormatter.ofPattern("dd.MM.yyyy")
                    .withZone(ZoneId.systemDefault())
                    .format(Instant.ofEpochMilli(exp));
        }
        String rank = type.resolveRank(passport.getDocRank(type.getId()));
        String position = type.resolvePosition(passport.getDocPosition(type.getId()));
        String name = Text.apply(type.getName(),
                "number", number,
                "player", passport.getOwnerName(),
                "full_name", passport.getFullName(),
                "age", String.valueOf(passport.getAge()),
                "gender", passport.getGender(),
                "issued", issued,
                "expires", expires,
                "rank", rank,
                "position", position,
                "doc", type.getTitle(),
                "passport", passport.getNumber());
        meta.displayName(Text.parse(name));
        List<String> rawLore = type.getLore();
        if (rawLore == null || rawLore.isEmpty()) {
            rawLore = DEFAULT_LORE;
        }
        List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
        for (String line : rawLore) {
            lore.add(Text.parse(Text.apply(line,
                    "number", number,
                    "player", passport.getOwnerName(),
                    "full_name", passport.getFullName(),
                    "age", String.valueOf(passport.getAge()),
                    "gender", passport.getGender(),
                    "issued", issued,
                    "expires", expires,
                    "rank", rank,
                    "position", position,
                    "doc", type.getTitle(),
                    "passport", passport.getNumber())));
        }
        meta.lore(lore);
        String itemModel = type.getItemModel();
        if (itemModel != null && !itemModel.isBlank()) {
            NamespacedKey modelKey = parseKey(itemModel);
            if (modelKey != null) {
                meta.setItemModel(modelKey);
            }
        }
        meta.getPersistentDataContainer().set(this.ownerKey, PersistentDataType.STRING, passport.getUuid().toString());
        meta.getPersistentDataContainer().set(this.typeKey, PersistentDataType.STRING, type.getId());
        item.setItemMeta(meta);
        return item;
    }

    private static NamespacedKey parseKey(String raw) {
        String value = raw.trim().toLowerCase();
        int split = value.indexOf(':');
        String namespace = split >= 0 ? value.substring(0, split) : "aurapassport";
        String key = split >= 0 ? value.substring(split + 1) : value;
        try {
            return new NamespacedKey(namespace, key);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isPassport(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(this.ownerKey, PersistentDataType.STRING);
    }

    public String getTypeId(ItemStack item) {
        if (!this.isPassport(item)) {
            return "passport";
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return "passport";
        }
        String raw = meta.getPersistentDataContainer().get(this.typeKey, PersistentDataType.STRING);
        return raw == null || raw.isBlank() ? "passport" : raw;
    }

    public UUID getOwner(ItemStack item) {
        if (!this.isPassport(item)) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        String raw = meta.getPersistentDataContainer().get(this.ownerKey, PersistentDataType.STRING);
        if (raw == null) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public boolean give(Player player, Passport passport) {
        return this.give(player, passport, this.plugin.getDocuments().passport());
    }

    public boolean give(Player player, Passport passport, DocumentType type) {
        if (type == null) {
            type = this.plugin.getDocuments().passport();
        }
        String docId = type.getId();
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack current = contents[i];
            if (current == null || !this.isPassport(current)) {
                continue;
            }
            UUID owner = this.getOwner(current);
            if (passport.getUuid().equals(owner) && docId.equals(this.getTypeId(current))) {
                player.getInventory().setItem(i, null);
            }
        }
        ItemStack item = this.create(passport, type);
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(item);
        if (!leftover.isEmpty()) {
            for (ItemStack remaining : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), remaining);
            }
            return true;
        }
        return false;
    }
}
