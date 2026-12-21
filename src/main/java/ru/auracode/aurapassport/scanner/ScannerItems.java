package ru.auracode.aurapassport.scanner;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import ru.auracode.aurapassport.AuraPassport;
import ru.auracode.aurapassport.util.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ScannerItems {
    private static final List<String> DEFAULT_LORE = List.of(
            "<#64748B>Ведомство: <#CBD5E1>{org}",
            "<#64748B>ПКМ по игроку — проверить документы.");

    private final AuraPassport plugin;
    private final NamespacedKey key;

    public ScannerItems(AuraPassport plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "scanner_id");
    }

    public ItemStack create(ScannerType type) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta == null || type == null) {
            return item;
        }
        meta.displayName(Text.parse(Text.apply(type.getName(), "scanner", type.getTitle(), "org", type.getOrganizationName())));
        List<String> raw = type.getLore();
        if (raw == null || raw.isEmpty()) {
            raw = DEFAULT_LORE;
        }
        List<Component> lore = new ArrayList<>();
        for (String line : raw) {
            lore.add(Text.parse(Text.apply(line, "scanner", type.getTitle(), "org", type.getOrganizationName())));
        }
        meta.lore(lore);
        NamespacedKey model = parseKey(type.getItemModel());
        if (model != null) {
            meta.setItemModel(model);
        }
        meta.getPersistentDataContainer().set(this.key, PersistentDataType.STRING, type.getId());
        item.setItemMeta(meta);
        return item;
    }

    public boolean isScanner(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(this.key, PersistentDataType.STRING);
    }

    public String getTypeId(ItemStack item) {
        if (!this.isScanner(item)) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        return meta == null ? null : meta.getPersistentDataContainer().get(this.key, PersistentDataType.STRING);
    }

    public ScannerType getType(ItemStack item) {
        String id = this.getTypeId(item);
        return id == null ? null : this.plugin.getScanners().get(id);
    }

    public boolean give(Player player, ScannerType type) {
        if (type == null) {
            return false;
        }
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack cur = contents[i];
            if (cur != null && this.isScanner(cur) && type.getId().equals(this.getTypeId(cur))) {
                player.getInventory().setItem(i, null);
            }
        }
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(this.create(type));
        if (!leftover.isEmpty()) {
            for (ItemStack remaining : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), remaining);
            }
            return true;
        }
        return false;
    }

    private static NamespacedKey parseKey(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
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
}
