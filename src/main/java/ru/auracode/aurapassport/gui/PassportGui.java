package ru.auracode.aurapassport.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import ru.auracode.aurapassport.AuraPassport;
import ru.auracode.aurapassport.document.DocumentField;
import ru.auracode.aurapassport.document.DocumentType;
import ru.auracode.aurapassport.model.Passport;
import ru.auracode.aurapassport.util.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PassportGui {
    public static final int SIZE = 45;
    public static final int SIZE_VERTICAL = 54;
    public static final int PHOTO_SLOT = 20;
    public static final int CLOSE_SLOT = 16;
    private static final int SLOT_NAME = 23;
    private static final int SLOT_AGE = 24;
    private static final int SLOT_GENDER = 25;
    private static final int SLOT_NUMBER = 32;
    private static final int SLOT_ISSUED = 33;
    private static final int SLOT_STATUS = 34;

    private final AuraPassport plugin;
    private final Map<UUID, PassportMenu> open = new HashMap<>();

    public PassportGui(AuraPassport plugin) {
        this.plugin = plugin;
    }

    public boolean hasOpen(UUID viewer) {
        return this.open.containsKey(viewer);
    }

    public void open(Player viewer, Passport passport) {
        this.open(viewer, passport, this.plugin.getDocuments().passport());
    }

    public void open(Player viewer, Passport passport, DocumentType doc) {
        if (doc == null) {
            doc = this.plugin.getDocuments().passport();
        }
        if (viewer.getOpenInventory().getTopInventory().getHolder() instanceof PassportMenu) {
            viewer.closeInventory();
        }
        boolean vertical = doc.isVertical();
        boolean mirror = doc.isMirror();
        int size = vertical ? SIZE_VERTICAL : SIZE;
        int photoSlot;
        int closeSlot;
        int[] fieldSlots;
        if (vertical) {
            photoSlot = 12;
            closeSlot = 41;
            fieldSlots = new int[] { 21, 22, 23, 30, 31, 32, 13, 14, 39, 40 };
        } else if (mirror) {
            photoSlot = 24;
            closeSlot = 10;
            fieldSlots = new int[] { 19, 20, 21, 28, 29, 30 };
        } else {
            photoSlot = PHOTO_SLOT;
            closeSlot = CLOSE_SLOT;
            fieldSlots = new int[] { SLOT_NAME, SLOT_AGE, SLOT_GENDER, SLOT_NUMBER, SLOT_ISSUED, SLOT_STATUS };
        }
        PassportMenu menu = new PassportMenu(this, viewer.getUniqueId(), passport, doc, photoSlot, closeSlot);
        String rawTitle = this.guiText(doc, "title", "gui.title",
                "<#FBBF24>{doc} <#64748B>· <#CBD5E1>{player}",
                "player", passport.getOwnerName(), "doc", doc.getTitle());
        Component title = Text.parse(rawTitle);
        Inventory inventory = Bukkit.createInventory(menu, size, title);
        menu.inventory = inventory;

        String background = this.model(doc, "background");
        if (vertical) {
            String filler = doc.guiString("models.filler");
            if (filler == null || filler.isBlank()) {
                filler = this.plugin.getConfig().getString("gui.models.filler", "aurapassport:filler");
            }
            for (int slot = 0; slot < size; slot++) {
                int col = slot % 9;
                int row = slot / 9;
                if (col >= 2 && col <= 6) {
                    int local = row * 5 + (col - 2);
                    inventory.setItem(slot, this.icon(null, background.replace("{index}", String.format("%02d", local)), null, null));
                } else {
                    inventory.setItem(slot, this.icon(filler, null, null, null));
                }
            }
        } else {
            for (int index = 0; index < size; index++) {
                inventory.setItem(index, this.icon(null, background.replace("{index}", String.format("%02d", index)), null, null));
            }
        }

        inventory.setItem(photoSlot, this.photoItem(passport, doc));

        String fullName = passport.getFullName() == null ? "" : passport.getFullName();
        String gender = passport.getGender() == null ? "" : passport.getGender();
        String ageText = formatAge(passport.getAge());
        boolean main = "passport".equals(doc.getId());
        String number = main ? passport.getNumber() : passport.getDocNumber(doc.getId());
        if (number == null) {
            number = passport.getNumber() == null ? "" : passport.getNumber();
        }
        String issued = main ? passport.getIssuedDate() : passport.getDocDate(doc.getId());
        if (issued == null) {
            issued = "";
        }
        List<DocumentField> fields = doc.getFields();
        if (fields != null && !fields.isEmpty()) {
            String expires = this.expiresText(doc, passport);
            for (int i = 0; i < fields.size() && i < fieldSlots.length; i++) {
                DocumentField f = fields.get(i);
                String iconKey = f.getIcon();
                if ("gender".equals(iconKey)) {
                    iconKey = isFemale(gender) ? "gender-female" : "gender-male";
                }
                String value = this.expand(f.getValue(), doc, passport, number, issued, expires, gender, ageText);
                String fieldTitle = this.expand(f.getTitle(), doc, passport, number, issued, expires, gender, ageText);
                fieldTitle = Text.apply(fieldTitle, "value", value);
                List<Component> lines = new ArrayList<>();
                for (String raw : f.getLore()) {
                    lines.add(Text.parse(Text.apply(
                            this.expand(raw, doc, passport, number, issued, expires, gender, ageText),
                            "value", value)));
                }
                if (lines.isEmpty()) {
                    lines.add(Text.parse(value));
                }
                inventory.setItem(fieldSlots[i], this.icon(this.model(doc, iconKey), null,
                        fieldTitle.isBlank() ? value : fieldTitle, lines));
            }
        } else {
            inventory.setItem(fieldSlots[0], this.field(doc, "name",
                    "full-name-title", "<#FBBF24>ФИО",
                    "full-name-lore", "<#CBD5E1>{value}",
                    "value", fullName, "player", passport.getOwnerName(), "number", number, "issued", issued, "doc", doc.getTitle()));
            inventory.setItem(fieldSlots[1], this.field(doc, "age",
                    "age-title", "<#FBBF24>Возраст",
                    "age-lore", "<#CBD5E1>{value}",
                    "value", ageText, "player", passport.getOwnerName(), "number", number, "issued", issued, "doc", doc.getTitle()));
            inventory.setItem(fieldSlots[2], this.field(doc, isFemale(gender) ? "gender-female" : "gender-male",
                    "gender-title", "<#FBBF24>Пол",
                    "gender-lore", "<#CBD5E1>{value}",
                    "value", gender, "player", passport.getOwnerName(), "number", number, "issued", issued, "doc", doc.getTitle()));
            inventory.setItem(fieldSlots[3], this.field(doc, "number",
                    "number-title", "<#FBBF24>Номер паспорта",
                    "number-lore", "<#CBD5E1>{value}",
                    "value", number, "player", passport.getOwnerName(), "issued", issued, "doc", doc.getTitle()));
            inventory.setItem(fieldSlots[4], this.field(doc, "issued",
                    "issued-title", "<#FBBF24>Дата выдачи",
                    "issued-lore", "<#CBD5E1>{value}",
                    "value", issued, "player", passport.getOwnerName(), "number", number, "doc", doc.getTitle()));
            inventory.setItem(fieldSlots[5], this.field(doc, "status",
                    "status-title", "<#FBBF24>Статус",
                    "status-lore", "<#4ADE80>Действителен",
                    "value", "", "player", passport.getOwnerName(), "number", number, "issued", issued, "doc", doc.getTitle()));
        }
        inventory.setItem(closeSlot, this.field(doc, "close",
                "close-name", "<#F87171>Закрыть",
                "close-lore", "<#64748B>Нажмите, чтобы закрыть документ.",
                "value", "", "player", passport.getOwnerName(), "number", number, "issued", issued, "doc", doc.getTitle()));

        this.open.put(viewer.getUniqueId(), menu);
        viewer.openInventory(inventory);
    }

    public void handleClosed(PassportMenu menu) {
        this.open.remove(menu.getViewer(), menu);
    }

    public void close(UUID viewer) {
        PassportMenu menu = this.open.get(viewer);
        if (menu == null) {
            return;
        }
        Player player = Bukkit.getPlayer(viewer);
        if (player != null && player.getOpenInventory().getTopInventory().getHolder() == menu) {
            player.closeInventory();
        } else {
            this.open.remove(viewer);
        }
    }

    public void closeAll() {
        for (UUID viewer : new ArrayList<>(this.open.keySet())) {
            this.close(viewer);
        }
        this.open.clear();
    }

    private String expiresText(DocumentType doc, Passport passport) {
        if (doc.getValidDays() <= 0) {
            return this.plugin.getConfig().getString("gui.valid-none", "бессрочно");
        }
        long exp = passport.getDocIssuedAt(doc.getId()) + doc.getValidDays() * 86400000L;
        return java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")
                .withZone(java.time.ZoneId.systemDefault())
                .format(java.time.Instant.ofEpochMilli(exp));
    }

    private String expand(String raw, DocumentType doc, Passport passport, String number, String issued,
                          String expires, String gender, String ageText) {
        if (raw == null) {
            return "";
        }
        return Text.apply(raw,
                "full_name", passport.getFullName() == null ? "" : passport.getFullName(),
                "player", passport.getOwnerName() == null ? "" : passport.getOwnerName(),
                "age", ageText,
                "age_number", String.valueOf(passport.getAge()),
                "gender", gender,
                "number", number,
                "issued", issued,
                "expires", expires,
                "rank", doc.resolveRank(passport.getDocRank(doc.getId())),
                "position", doc.resolvePosition(passport.getDocPosition(doc.getId())),
                "doc", doc.getTitle(),
                "passport", passport.getNumber() == null ? "" : passport.getNumber());
    }

    private ItemStack photoItem(Passport passport, DocumentType doc) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof SkullMeta skull) {
            Player online = Bukkit.getPlayer(passport.getUuid());
            OfflinePlayer owner = online != null ? online : Bukkit.getOfflinePlayer(passport.getUuid());
            skull.setOwningPlayer(owner);
            String name = this.guiText(doc, "photo-name", "gui.photo-name", "<#FBBF24>Фотография",
                    "player", passport.getOwnerName(), "doc", doc.getTitle());
            skull.displayName(Text.parse(name));
            List<Component> lore = this.guiLines(doc, "photo-lore", "gui.photo-lore",
                    "player", passport.getOwnerName(), "value", passport.getOwnerName(), "doc", doc.getTitle());
            if (!lore.isEmpty()) {
                skull.lore(lore);
            }
            item.setItemMeta(skull);
        }
        return item;
    }

    private ItemStack field(DocumentType doc, String modelKey, String titleKey, String titleFallback,
                            String loreKey, String loreFallback, String... pairs) {
        String model = this.model(doc, modelKey);
        String title = this.guiText(doc, titleKey, "gui." + titleKey, titleFallback, pairs);
        List<Component> lines = this.guiLines(doc, loreKey, "gui." + loreKey, pairs);
        if (lines.isEmpty()) {
            lines.add(Text.parse(Text.apply(loreFallback, pairs)));
        }
        return this.icon(model, null, title, lines);
    }

    private String model(DocumentType doc, String key) {
        String override = doc.guiString("models." + key);
        if (override != null && !override.isBlank()) {
            return override;
        }
        if ("passport".equals(doc.getId())) {
            String legacy = this.plugin.getConfig().getString("gui.models." + key, null);
            if (legacy != null && !legacy.isBlank()) {
                return legacy;
            }
        }
        return doc.defaultModel(key);
    }

    private String guiText(DocumentType doc, String key, String legacyPath, String fallback, String... pairs) {
        String raw = doc.guiString(key);
        if (raw == null) {
            raw = this.plugin.getConfig().getString(legacyPath, fallback);
        }
        return Text.apply(raw, pairs);
    }

    private List<Component> guiLines(DocumentType doc, String key, String legacyPath, String... pairs) {
        List<String> raw = doc.guiList(key);
        if (raw == null || raw.isEmpty()) {
            if (this.plugin.getMessages().hasList(legacyPath)) {
                raw = this.plugin.getConfig().getStringList(legacyPath);
            }
        }
        List<Component> lines = new ArrayList<>();
        if (raw == null) {
            return lines;
        }
        for (String line : raw) {
            lines.add(Text.parse(Text.apply(line, pairs)));
        }
        return lines;
    }

    private ItemStack icon(String model, String text, String name, List<Component> lore) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        String key = text != null ? text : model;
        if (key != null && !key.isBlank()) {
            NamespacedKey namespaced = parseKey(key);
            if (namespaced != null) {
                meta.setItemModel(namespaced);
            }
        }
        if (name != null) {
            meta.displayName(Text.parse(name));
        }
        if (lore != null && !lore.isEmpty()) {
            meta.lore(lore);
        }
        item.setItemMeta(meta);
        return item;
    }

    private static boolean isFemale(String gender) {
        String value = gender == null ? "" : gender.trim().toLowerCase();
        return value.startsWith("жен") || value.startsWith("ж") || value.startsWith("f");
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

    private static String formatAge(int age) {
        int mod100 = age % 100;
        int mod10 = age % 10;
        String word;
        if (mod100 >= 11 && mod100 <= 14) {
            word = "лет";
        } else if (mod10 == 1) {
            word = "год";
        } else if (mod10 >= 2 && mod10 <= 4) {
            word = "года";
        } else {
            word = "лет";
        }
        return age + " " + word;
    }

    public static class PassportMenu implements InventoryHolder {
        private final PassportGui gui;
        private final UUID viewer;
        private final Passport passport;
        private final DocumentType document;
        private final int photoSlot;
        private final int closeSlot;
        private Inventory inventory;

        PassportMenu(PassportGui gui, UUID viewer, Passport passport, DocumentType document, int photoSlot, int closeSlot) {
            this.gui = gui;
            this.viewer = viewer;
            this.passport = passport;
            this.document = document;
            this.photoSlot = photoSlot;
            this.closeSlot = closeSlot;
        }

        public PassportGui getGui() {
            return this.gui;
        }

        public UUID getViewer() {
            return this.viewer;
        }

        public Passport getPassport() {
            return this.passport;
        }

        public DocumentType getDocument() {
            return this.document;
        }

        public int getPhotoSlot() {
            return this.photoSlot;
        }

        public int getCloseSlot() {
            return this.closeSlot;
        }

        @Override
        public Inventory getInventory() {
            return this.inventory;
        }
    }
}
