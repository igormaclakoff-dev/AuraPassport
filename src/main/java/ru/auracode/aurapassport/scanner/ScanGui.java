package ru.auracode.aurapassport.scanner;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import ru.auracode.aurapassport.AuraPassport;
import ru.auracode.aurapassport.document.DocumentType;
import ru.auracode.aurapassport.model.Passport;
import ru.auracode.aurapassport.util.Text;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ScanGui implements Listener {
    public static final int SIZE = 27;
    public static final int CLOSE_SLOT = 18;
    public static final int RESULT_SLOT = 22;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy").withZone(ZoneId.systemDefault());

    private final AuraPassport plugin;
    private final Map<UUID, ScanMenu> open = new HashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public ScanGui(AuraPassport plugin) {
        this.plugin = plugin;
    }

    public void closeAll() {
        for (UUID id : new ArrayList<>(this.open.keySet())) {
            Player p = Bukkit.getPlayer(id);
            if (p != null) {
                p.closeInventory();
            }
        }
        this.open.clear();
    }

    public void scan(Player viewer, Player target, ScannerType type) {
        if (viewer == null || target == null || type == null) {
            return;
        }
        if (!viewer.hasPermission(type.getPermission()) && !viewer.hasPermission("aurapassport.admin")) {
            viewer.sendMessage(this.plugin.getMessages().component("messages.no-permission",
                    "<#F87171>› <#CBD5E1>Недостаточно прав."));
            return;
        }
        int cd = type.getCooldownSeconds();
        if (cd > 0) {
            long now = System.currentTimeMillis();
            long last = this.cooldowns.getOrDefault(viewer.getUniqueId(), 0L);
            long remain = cd * 1000L - (now - last);
            if (remain > 0) {
                viewer.sendMessage(this.plugin.getMessages().component("messages.scanner.cooldown",
                        "<#FBBF24>› <#CBD5E1>Подождите <#38BDF8>{seconds} <#CBD5E1>сек. перед следующим сканированием.",
                        "seconds", String.valueOf((remain + 999) / 1000)));
                return;
            }
            this.cooldowns.put(viewer.getUniqueId(), now);
        }

        Passport passport = this.plugin.getPassportManager().get(target.getUniqueId());
        long nowMs = System.currentTimeMillis();
        List<DocumentType> found = new ArrayList<>();
        List<Boolean> valid = new ArrayList<>();
        boolean anyValid = false;
        boolean anyExpired = false;
        String orgName = type.getOrganizationName();
        if (passport != null) {
            for (DocumentType d : this.plugin.getDocuments().all()) {
                if (!d.isEnabled()) {
                    continue;
                }
                if (!d.getOrganization().equalsIgnoreCase(type.getOrganization())) {
                    continue;
                }
                String num = "passport".equals(d.getId()) ? passport.getNumber() : passport.getDocNumber(d.getId());
                if (num == null) {
                    continue;
                }
                long issued = passport.getDocIssuedAt(d.getId());
                boolean expired = d.getValidDays() > 0 && issued + d.getValidDays() * 86400000L < nowMs;
                found.add(d);
                valid.add(!expired);
                if (expired) {
                    anyExpired = true;
                } else {
                    anyValid = true;
                }
                if (d.getOrganizationName() != null && !d.getOrganizationName().isBlank()) {
                    orgName = d.getOrganizationName();
                }
            }
        }

        ScanMenu menu = new ScanMenu(viewer.getUniqueId(), target.getUniqueId(), type);
        String rawTitle = this.plugin.getConfig().getString("scanner-gui.title",
                "{scanner} <#64748B>· <#CBD5E1>{player}");
        Component title = Text.parse(Text.apply(rawTitle, "scanner", type.getTitle(), "player", target.getName(), "org", orgName));
        Inventory inv = Bukkit.createInventory(menu, SIZE, title);
        menu.inventory = inv;

        String fillerModel = this.plugin.getConfig().getString("gui.models.filler", "aurapassport:filler");
        for (int i = 0; i < SIZE; i++) {
            inv.setItem(i, this.simple(fillerModel, null, null));
        }
        inv.setItem(4, this.head(target, orgName));
        int slot = 10;
        for (int i = 0; i < found.size() && slot <= 16; i++, slot++) {
            inv.setItem(slot, this.docItem(passport, found.get(i), valid.get(i)));
        }
        String verdict = anyValid
                ? this.plugin.getConfig().getString("messages.scanner.valid", "<#4ADE80>Проверка пройдена: документ действителен")
                : anyExpired
                ? this.plugin.getConfig().getString("messages.scanner.expired", "<#FBBF24>Документ просрочен")
                : this.plugin.getConfig().getString("messages.scanner.missing", "<#F87171>Документы ведомства не найдены");
        inv.setItem(RESULT_SLOT, this.resultItem(anyValid, verdict, type, orgName, target, found.size()));
        inv.setItem(CLOSE_SLOT, this.simple("aurapassport:icon_close", "<#F87171>Закрыть",
                List.of(Text.parse("<#64748B>Нажмите, чтобы закрыть сканер."))));

        this.open.put(viewer.getUniqueId(), menu);
        viewer.openInventory(inv);
        viewer.playSound(viewer.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.7f, anyValid ? 1.4f : 0.8f);

        target.sendMessage(this.plugin.getMessages().component("messages.scanner.scanned-target",
                "<#FBBF24>› <#CBD5E1>Сотрудник <#38BDF8>{player} <#CBD5E1>отсканировал ваши документы.",
                "player", viewer.getName()));
    }

    private ItemStack head(Player target, String orgName) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof SkullMeta skull) {
            skull.setOwningPlayer(target);
            skull.displayName(Text.parse("<#FBBF24>" + target.getName()));
            List<Component> lore = new ArrayList<>();
            lore.add(Text.parse("<#64748B>Проверка документов: <#CBD5E1>" + orgName));
            skull.lore(lore);
            item.setItemMeta(skull);
        }
        return item;
    }

    private ItemStack docItem(Passport p, DocumentType d, boolean valid) {
        ItemStack item = this.plugin.getPassportItems().create(p, d);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        boolean main = "passport".equals(d.getId());
        String number = main ? p.getNumber() : p.getDocNumber(d.getId());
        if (number == null) {
            number = p.getNumber();
        }
        String issued = main ? p.getIssuedDate() : p.getDocDate(d.getId());
        List<Component> lore = new ArrayList<>();
        lore.add(Text.parse("<#64748B>Номер: <#CBD5E1>" + number));
        lore.add(Text.parse("<#64748B>Выдан: <#CBD5E1>" + issued));
        if (d.getValidDays() > 0) {
            String exp = DATE.format(Instant.ofEpochMilli(p.getDocIssuedAt(d.getId()) + d.getValidDays() * 86400000L));
            lore.add(Text.parse("<#64748B>Действителен до: <#CBD5E1>" + exp));
        } else {
            lore.add(Text.parse("<#64748B>Срок действия: <#CBD5E1>бессрочно"));
        }
        String rank = d.resolveRank(p.getDocRank(d.getId()));
        if (rank != null && !rank.isBlank()) {
            lore.add(Text.parse("<#64748B>Звание: <#CBD5E1>" + rank));
        }
        String position = d.resolvePosition(p.getDocPosition(d.getId()));
        if (position != null && !position.isBlank()) {
            lore.add(Text.parse("<#64748B>Должность: <#CBD5E1>" + position));
        }
        lore.add(Text.parse(valid ? "<#4ADE80>Действителен" : "<#F87171>Просрочен"));
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack resultItem(boolean ok, String verdict, ScannerType type, String orgName, Player target, int count) {
        ItemStack item = this.simple(ok ? "aurapassport:icon_status" : "aurapassport:icon_close", verdict, null);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        List<Component> lore = new ArrayList<>();
        lore.add(Text.parse("<#64748B>Сканер: <#CBD5E1>" + type.getTitle()));
        lore.add(Text.parse("<#64748B>Ведомство: <#CBD5E1>" + orgName));
        lore.add(Text.parse("<#64748B>Проверен: <#38BDF8>" + target.getName()));
        lore.add(Text.parse("<#64748B>Найдено документов: <#CBD5E1>" + count));
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack simple(String model, String name, List<Component> lore) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        if (model != null && !model.isBlank()) {
            String value = model.trim().toLowerCase();
            int split = value.indexOf(':');
            try {
                NamespacedKey key = split >= 0
                        ? new NamespacedKey(value.substring(0, split), value.substring(split + 1))
                        : new NamespacedKey("aurapassport", value);
                meta.setItemModel(key);
            } catch (Exception ignored) {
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

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof ScanMenu menu)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (event.getClickedInventory() != top) {
            return;
        }
        if (event.getRawSlot() == CLOSE_SLOT) {
            player.closeInventory();
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
        }
        if (menu != null) {
            // nothing else interactive
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof ScanMenu) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof ScanMenu menu) {
            this.open.remove(menu.getViewer(), menu);
        }
    }

    public static class ScanMenu implements InventoryHolder {
        private final UUID viewer;
        private final UUID target;
        private final ScannerType type;
        private Inventory inventory;

        ScanMenu(UUID viewer, UUID target, ScannerType type) {
            this.viewer = viewer;
            this.target = target;
            this.type = type;
        }

        public UUID getViewer() { return this.viewer; }
        public UUID getTarget() { return this.target; }
        public ScannerType getType() { return this.type; }

        @Override
        public Inventory getInventory() {
            return this.inventory;
        }
    }
}
