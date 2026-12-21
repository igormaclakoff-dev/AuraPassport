package ru.auracode.aurapassport.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.StringUtil;
import ru.auracode.aurapassport.AuraPassport;
import ru.auracode.aurapassport.document.DocumentType;
import ru.auracode.aurapassport.model.DemandRequest;
import ru.auracode.aurapassport.model.Passport;
import ru.auracode.aurapassport.scanner.ScannerType;
import ru.auracode.aurapassport.util.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class PassportCommand implements CommandExecutor, TabCompleter {
    private static final List<String> STAFF_SUBCOMMANDS = Arrays.asList(
            "demand", "check", "scan", "scanner", "scanners", "docs");
    private static final List<String> ADMIN_SUBCOMMANDS = Arrays.asList(
            "give", "docs", "reload", "scanner", "scanners");
    private final AuraPassport plugin;
    private final Map<UUID, Long> showCooldowns = new HashMap<>();

    public PassportCommand(AuraPassport plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
                return true;
            }
            if (!this.hasPermission(player, "aurapassport.use")) {
                return true;
            }
            Passport passport = this.plugin.getPassportManager().get(player.getUniqueId());
            if (passport == null) {
                this.plugin.getWizard().start(player);
            } else {
                this.plugin.getPassportGui().open(player, passport);
            }
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "create", "fill", "заполнить" -> this.handleCreate(sender);
            case "edit", "изменить" -> this.handleEdit(sender);
            case "confirm", "верно" -> this.handleConfirm(sender);
            case "cancel", "отмена" -> this.handleCancel(sender);
            case "gender" -> this.handleGender(sender, args);
            case "show", "показать" -> this.handleShow(sender, args);
            case "demand", "require", "требовать" -> this.handleDemand(sender, args);
            case "present", "предъявить" -> this.handlePresent(sender, args);
            case "refuse", "отказаться" -> this.handleRefuse(sender, args);
            case "check", "inspect", "проверить" -> this.handleCheck(sender, args);
            case "item", "give", "doc", "выдать", "получить" -> this.handleGive(sender, args);
            case "docs", "документы" -> this.handleDocs(sender);
            case "scanner", "сканер" -> this.handleScanner(sender, args);
            case "scanners", "сканеры" -> this.handleScanners(sender);
            case "scan", "сканировать" -> this.handleScan(sender, args);
            case "pack", "resourcepack", "rp", "пак", "ресурспак" -> this.handlePack(sender, args);
            case "close", "закрыть" -> this.handleClose(sender);
            case "reload" -> this.handleReload(sender);
            default -> this.send(sender, "messages.unknown-subcommand",
                    "<#F87171>› <#CBD5E1>Неизвестная подкоманда. Используйте <#38BDF8>/passport<#CBD5E1>.");
        }
        return true;
    }

    private void handleCreate(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasPermission(player, "aurapassport.use")) {
            return;
        }
        this.plugin.getWizard().start(player);
    }

    private void handleEdit(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasPermission(player, "aurapassport.use")) {
            return;
        }
        this.plugin.getWizard().edit(player);
    }

    private void handleConfirm(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasPermission(player, "aurapassport.use")) {
            return;
        }
        this.plugin.getWizard().confirm(player);
    }

    private void handleCancel(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasPermission(player, "aurapassport.use")) {
            return;
        }
        this.plugin.getWizard().cancel(player);
    }

    private void handleGender(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            return;
        }
        if (!this.hasPermission(player, "aurapassport.use")) {
            return;
        }
        if (args.length < 2) {
            return;
        }
        this.plugin.getWizard().handleGenderButton(player, args[1]);
    }

    private void handleShow(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasPermission(player, "aurapassport.show")) {
            return;
        }
        if (args.length < 2) {
            this.send(player, "messages.usage-show", "<#64748B>Использование: <#38BDF8>/passport show <игрок>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            this.send(player, "messages.player-not-found",
                    "<#F87171>› <#CBD5E1>Игрок <#38BDF8>{target} <#CBD5E1>не найден в сети.",
                    "target", args[1]);
            return;
        }
        if (target.equals(player)) {
            this.send(player, "messages.self-action", "<#FBBF24>› <#CBD5E1>Нельзя выполнить это действие для самого себя.");
            return;
        }
        DocumentType doc = this.plugin.getDocuments().passport();
        if (args.length >= 3) {
            doc = this.plugin.getDocuments().resolve(args[2]);
            if (doc == null) {
                this.send(player, "messages.doc.unknown",
                        "<#F87171>› <#CBD5E1>Документ <#38BDF8>{doc} <#CBD5E1>не найден.",
                        "doc", args[2]);
                return;
            }
        }
        Passport passport = this.plugin.getPassportManager().get(player.getUniqueId());
        if (passport == null) {
            this.send(player, "messages.no-passport-self",
                    "<#FBBF24>› <#CBD5E1>У вас ещё нет паспорта. Введите <#38BDF8>/passport<#CBD5E1>, чтобы заполнить данные.");
            return;
        }
        this.plugin.getPassportManager().ensureDocument(passport, doc);
        int cooldown = Math.max(0, this.plugin.getConfig().getInt("show.cooldown-seconds", 2));
        if (cooldown > 0) {
            long now = System.currentTimeMillis();
            long last = this.showCooldowns.getOrDefault(player.getUniqueId(), 0L);
            long remain = cooldown * 1000L - (now - last);
            if (remain > 0) {
                this.send(player, "messages.show.cooldown",
                        "<#FBBF24>› <#CBD5E1>Подождите <#38BDF8>{seconds} <#CBD5E1>сек. перед следующим показом.",
                        "seconds", String.valueOf((remain + 999) / 1000));
                return;
            }
            this.showCooldowns.put(player.getUniqueId(), now);
        }
        this.plugin.getPassportGui().open(target, passport, doc);
        this.send(player, "messages.show.sent",
                "<#4ADE80>› <#CBD5E1>Вы показали документ <#38BDF8>{doc} <#CBD5E1>игроку <#38BDF8>{target}<#CBD5E1>.",
                "target", target.getName(), "doc", doc.getTitle());
        this.send(target, "messages.show.received",
                "<#FBBF24>› <#CBD5E1>Игрок <#38BDF8>{sender} <#CBD5E1>показывает вам документ: <#38BDF8>{doc}<#CBD5E1>.",
                "sender", player.getName(), "doc", doc.getTitle());
    }

    private void handleDemand(CommandSender sender, String[] args) {
        if (!(sender instanceof Player officer)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasStaffPermission(officer)) {
            return;
        }
        if (args.length < 2) {
            this.send(officer, "messages.usage-demand", "<#64748B>Использование: <#38BDF8>/passport demand <игрок>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            this.send(officer, "messages.player-not-found",
                    "<#F87171>› <#CBD5E1>Игрок <#38BDF8>{target} <#CBD5E1>не найден в сети.",
                    "target", args[1]);
            return;
        }
        if (target.equals(officer)) {
            this.send(officer, "messages.self-action", "<#FBBF24>› <#CBD5E1>Нельзя выполнить это действие для самого себя.");
            return;
        }
        Passport passport = this.plugin.getPassportManager().get(target.getUniqueId());
        if (passport == null) {
            this.send(officer, "messages.police.demand-no-passport-officer",
                    "<#F87171>› <#CBD5E1>У игрока <#38BDF8>{target} <#CBD5E1>нет паспорта для требования.",
                    "target", target.getName());
            return;
        }
        this.plugin.getDemands().create(officer, target);
        this.send(officer, "messages.police.demand-sent",
                "<#4ADE80>› <#CBD5E1>Запрос документов отправлен игроку <#38BDF8>{target}<#CBD5E1>.",
                "target", target.getName());
        this.send(target, "messages.police.demand-received",
                "<#FBBF24>› <#CBD5E1>Сотрудник <#38BDF8>{officer} <#CBD5E1>требует предъявить паспорт.",
                "officer", officer.getName());
        String present = this.plugin.getConfig().getString("messages.police.demand-button-present", "<#4ADE80>Предъявить");
        String presentHover = this.plugin.getConfig().getString("messages.police.demand-button-present-hover",
                "<#CBD5E1>Показать паспорт сотруднику.");
        String refuse = this.plugin.getConfig().getString("messages.police.demand-button-refuse", "<#F87171>Отказаться");
        String refuseHover = this.plugin.getConfig().getString("messages.police.demand-button-refuse-hover",
                "<#CBD5E1>Отказаться предъявлять документы.");
        Component line = Component.text()
                .append(Text.bracketed(present, "/passport present " + officer.getName(), presentHover))
                .append(Component.text("  "))
                .append(Text.bracketed(refuse, "/passport refuse " + officer.getName(), refuseHover))
                .build()
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
        target.sendMessage(line);
    }

    private void handlePresent(CommandSender sender, String[] args) {
        if (!(sender instanceof Player target)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasPermission(target, "aurapassport.use")) {
            return;
        }
        if (args.length < 2) {
            this.send(target, "messages.police.demand-none",
                    "<#F87171>› <#CBD5E1>У вас нет активного запроса документов.");
            return;
        }
        Player officer = Bukkit.getPlayerExact(args[1]);
        if (officer == null) {
            this.send(target, "messages.player-not-found",
                    "<#F87171>› <#CBD5E1>Игрок <#38BDF8>{target} <#CBD5E1>не найден в сети.",
                    "target", args[1]);
            return;
        }
        DemandRequest request = this.plugin.getDemands().get(target.getUniqueId(), officer.getUniqueId());
        if (request == null) {
            this.send(target, "messages.police.demand-none",
                    "<#F87171>› <#CBD5E1>У вас нет активного запроса документов.");
            return;
        }
        if (this.plugin.getDemands().isExpired(request)) {
            this.plugin.getDemands().remove(target.getUniqueId());
            this.send(target, "messages.police.demand-expired",
                    "<#F87171>› <#CBD5E1>Запрос документов устарел.");
            return;
        }
        Passport passport = this.plugin.getPassportManager().get(target.getUniqueId());
        this.plugin.getDemands().remove(target.getUniqueId());
        if (passport == null) {
            this.send(target, "messages.no-passport-self",
                    "<#FBBF24>› <#CBD5E1>У вас ещё нет паспорта. Введите <#38BDF8>/passport<#CBD5E1>, чтобы заполнить данные.");
            return;
        }
        this.plugin.getPassportGui().open(officer, passport);
        this.send(target, "messages.police.demand-presented-target",
                "<#4ADE80>› <#CBD5E1>Вы предъявили паспорт сотруднику <#38BDF8>{officer}<#CBD5E1>.",
                "officer", officer.getName());
        this.send(officer, "messages.police.demand-presented-officer",
                "<#4ADE80>› <#CBD5E1>Игрок <#38BDF8>{target} <#CBD5E1>предъявил паспорт.",
                "target", target.getName());
    }

    private void handleRefuse(CommandSender sender, String[] args) {
        if (!(sender instanceof Player target)) {
            return;
        }
        if (!this.hasPermission(target, "aurapassport.use")) {
            return;
        }
        if (args.length < 2) {
            return;
        }
        Player officer = Bukkit.getPlayerExact(args[1]);
        if (officer == null) {
            this.send(target, "messages.player-not-found",
                    "<#F87171>› <#CBD5E1>Игрок <#38BDF8>{target} <#CBD5E1>не найден в сети.",
                    "target", args[1]);
            return;
        }
        DemandRequest request = this.plugin.getDemands().get(target.getUniqueId(), officer.getUniqueId());
        if (request == null) {
            this.send(target, "messages.police.demand-none",
                    "<#F87171>› <#CBD5E1>У вас нет активного запроса документов.");
            return;
        }
        this.plugin.getDemands().remove(target.getUniqueId());
        this.send(target, "messages.police.demand-refused-target",
                "<#FBBF24>› <#CBD5E1>Вы отказались предъявлять паспорт.");
        this.send(officer, "messages.police.demand-refused-officer",
                "<#F87171>› <#CBD5E1>Игрок <#38BDF8>{target} <#CBD5E1>отказался предъявлять паспорт.",
                "target", target.getName());
    }

    private void handleCheck(CommandSender sender, String[] args) {
        if (!(sender instanceof Player officer)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasStaffPermission(officer)) {
            return;
        }
        if (args.length < 2) {
            this.send(officer, "messages.usage-check", "<#64748B>Использование: <#38BDF8>/passport check <игрок>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            this.send(officer, "messages.player-not-found",
                    "<#F87171>› <#CBD5E1>Игрок <#38BDF8>{target} <#CBD5E1>не найден в сети.",
                    "target", args[1]);
            return;
        }
        DocumentType doc = this.plugin.getDocuments().passport();
        if (args.length >= 3) {
            doc = this.plugin.getDocuments().resolve(args[2]);
            if (doc == null) {
                this.send(officer, "messages.doc.unknown",
                        "<#F87171>› <#CBD5E1>Документ <#38BDF8>{doc} <#CBD5E1>не найден.",
                        "doc", args[2]);
                return;
            }
        }
        Passport passport = this.plugin.getPassportManager().get(target.getUniqueId());
        if (passport == null) {
            this.send(officer, "messages.no-passport-target",
                    "<#F87171>› <#CBD5E1>У игрока <#38BDF8>{target} <#CBD5E1>нет паспорта.",
                    "target", target.getName());
            return;
        }
        this.plugin.getPassportManager().ensureDocument(passport, doc);
        this.plugin.getPassportGui().open(officer, passport, doc);
    }

    private void handleGive(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (args.length < 2) {
            if (!this.hasPermission(player, "aurapassport.use")) {
                return;
            }
        } else if (!this.hasPermission(player, "aurapassport.admin")) {
            return;
        }
        DocumentType doc;
        if (args.length < 2) {
            doc = this.plugin.getDocuments().passport();
        } else {
            doc = this.plugin.getDocuments().resolve(args[1]);
            if (doc == null) {
                this.send(player, "messages.doc.unknown",
                        "<#F87171>› <#CBD5E1>Документ <#38BDF8>{doc} <#CBD5E1>не найден. Список: <#38BDF8>/passport docs<#CBD5E1>.",
                        "doc", args[1]);
                return;
            }
        }
        if (doc != null && !doc.isEnabled()) {
            this.send(player, "messages.doc.disabled",
                    "<#F87171>› <#CBD5E1>Документ <#38BDF8>{doc} <#CBD5E1>сейчас отключён.",
                    "doc", doc.getTitle());
            return;
        }
        String rankRaw = null;
        String posRaw = null;
        String targetName = null;
        for (int i = 2; i < args.length; i++) {
            String a = args[i];
            String low = a.toLowerCase(Locale.ROOT);
            if (low.startsWith("rank=")) {
                rankRaw = a.substring(a.indexOf('=') + 1);
            } else if (low.startsWith("pos=") || low.startsWith("position=")) {
                posRaw = a.substring(a.indexOf('=') + 1);
            } else {
                targetName = a;
            }
        }
        Player target = player;
        if (targetName != null) {
            if (!player.hasPermission("aurapassport.admin")) {
                this.send(player, "messages.no-permission",
                        "<#F87171>› <#CBD5E1>Недостаточно прав.");
                return;
            }
            target = Bukkit.getPlayerExact(targetName);
            if (target == null) {
                this.send(player, "messages.player-not-found",
                        "<#F87171>› <#CBD5E1>Игрок <#38BDF8>{target} <#CBD5E1>не найден в сети.",
                        "target", targetName);
                return;
            }
        }
        Passport passport = this.plugin.getPassportManager().get(target.getUniqueId());
        if (passport == null) {
            this.send(player, "messages.item.get-missing",
                    "<#FBBF24>› <#CBD5E1>Сначала оформите паспорт командой <#38BDF8>/passport<#CBD5E1>.");
            return;
        }
        this.plugin.getPassportManager().ensureDocument(passport, doc, rankRaw, posRaw);
        boolean dropped = this.plugin.getPassportItems().give(target, passport, doc);
        String path = dropped ? "messages.item.given-drop" : "messages.item.given";
        String fallback = dropped
                ? "<#FBBF24>› <#CBD5E1>Инвентарь заполнен — документ <#38BDF8>{doc} <#CBD5E1>лежит у ваших ног."
                : "<#4ADE80>› <#CBD5E1>Документ <#38BDF8>{doc} <#CBD5E1>выдан в инвентарь.";
        this.send(player, path, fallback, "doc", doc.getTitle(), "target", target.getName());
    }

    private void handleDocs(CommandSender sender) {
        if (!this.hasStaffPermission(sender)) {
            return;
        }
        this.send(sender, "messages.docs.header",
                "<#64748B>────────── <#FBBF24>Документы <#64748B>──────────");
        for (DocumentType doc : this.plugin.getDocuments().all()) {
            this.send(sender, "messages.docs.line",
                    "<#38BDF8>› <#CBD5E1>/passport give {id} <#64748B>— <#CBD5E1>{doc} <#64748B>(<#CBD5E1>{org}<#64748B>)",
                    "id", doc.getId(), "doc", doc.getTitle(), "org", doc.getOrganizationName());
        }
    }

    private void handleScanner(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasStaffPermission(player)) {
            return;
        }
        if (args.length < 2) {
            this.send(player, "messages.scanner.usage",
                    "<#64748B>Использование: <#38BDF8>/passport scanner <id> [игрок]");
            return;
        }
        ScannerType type = this.plugin.getScanners().resolve(args[1]);
        if (type == null) {
            this.send(player, "messages.scanner.unknown",
                    "<#F87171>› <#CBD5E1>Сканер <#38BDF8>{scanner} <#CBD5E1>не найден. Список: <#38BDF8>/passport scanners<#CBD5E1>.",
                    "scanner", args[1]);
            return;
        }
        Player target = player;
        if (args.length >= 3) {
            if (!player.hasPermission("aurapassport.admin")) {
                this.send(player, "messages.no-permission", "<#F87171>› <#CBD5E1>Недостаточно прав.");
                return;
            }
            target = Bukkit.getPlayerExact(args[2]);
            if (target == null) {
                this.send(player, "messages.player-not-found",
                        "<#F87171>› <#CBD5E1>Игрок <#38BDF8>{target} <#CBD5E1>не найден в сети.",
                        "target", args[2]);
                return;
            }
        } else if (!player.hasPermission(type.getPermission()) && !player.hasPermission("aurapassport.admin")) {
            this.send(player, "messages.no-permission", "<#F87171>› <#CBD5E1>Недостаточно прав.");
            return;
        }
        boolean dropped = this.plugin.getScannerItems().give(target, type);
        String path = dropped ? "messages.scanner.given-drop" : "messages.scanner.given";
        String fallback = dropped
                ? "<#FBBF24>› <#CBD5E1>Инвентарь заполнен — сканер <#38BDF8>{scanner} <#CBD5E1>лежит у ваших ног."
                : "<#4ADE80>› <#CBD5E1>Сканер <#38BDF8>{scanner} <#CBD5E1>выдан в инвентарь.";
        this.send(player, path, fallback, "scanner", type.getTitle());
    }

    private void handleScanners(CommandSender sender) {
        if (!this.hasStaffPermission(sender)) {
            return;
        }
        this.send(sender, "messages.scanner.header",
                "<#64748B>────────── <#FBBF24>Сканеры <#64748B>──────────");
        for (ScannerType s : this.plugin.getScanners().all()) {
            this.send(sender, "messages.scanner.line",
                    "<#38BDF8>› <#CBD5E1>/passport scanner {id} <#64748B>— <#CBD5E1>{scanner} <#64748B>({org})",
                    "id", s.getId(), "scanner", s.getTitle(), "org", s.getOrganizationName());
        }
    }

    private void handleScan(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasStaffPermission(player)) {
            return;
        }
        if (args.length < 2) {
            this.send(player, "messages.scanner.usage-scan",
                    "<#64748B>Использование: <#38BDF8>/passport scan <игрок> <#64748B>(сканер в руке)");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            this.send(player, "messages.player-not-found",
                    "<#F87171>› <#CBD5E1>Игрок <#38BDF8>{target} <#CBD5E1>не найден в сети.",
                    "target", args[1]);
            return;
        }
        if (target.equals(player)) {
            this.send(player, "messages.self-action",
                    "<#FBBF24>› <#CBD5E1>Нельзя выполнить это действие для самого себя.");
            return;
        }
        ItemStack hand = player.getInventory().getItemInMainHand();
        ScannerType type = this.plugin.getScannerItems().getType(hand);
        if (type == null) {
            this.send(player, "messages.scanner.no-scanner",
                    "<#FBBF24>› <#CBD5E1>Возьмите сканер в руку.");
            return;
        }
        this.plugin.getScanGui().scan(player, target, type);
    }

    private void handleClose(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasPermission(player, "aurapassport.use")) {
            return;
        }
        if (this.plugin.getPassportGui().hasOpen(player.getUniqueId())) {
            this.plugin.getPassportGui().close(player.getUniqueId());
            this.send(player, "messages.gui.closed", "<#FBBF24>› <#CBD5E1>Паспорт закрыт.");
        } else {
            this.send(player, "messages.gui.none", "<#FBBF24>› <#CBD5E1>Открытого паспорта сейчас нет.");
        }
    }

    private void handlePack(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            this.send(sender, "messages.player-only", "<#F87171>› <#CBD5E1>Команда доступна только игрокам.");
            return;
        }
        if (!this.hasPermission(player, "aurapassport.use")) {
            return;
        }
        ru.auracode.aurapassport.resourcepack.ResourcePackService pack = this.plugin.getResourcePack();
        String usage = "<#64748B>Использование: <#38BDF8>/passport pack <вкл|выкл|загрузить|статус> <#64748B>— без аргумента переключает автозагрузку.";
        String act = args.length >= 2 ? args[1].toLowerCase(Locale.ROOT) : "";
        if (act.isEmpty()) {
            boolean on = pack.toggleAuto(player);
            if (on) {
                this.send(player, "messages.resourcepack.auto-on",
                        "<#4ADE80>› <#CBD5E1>Автозагрузка ресурспака при входе включена — ресурспак отправлен.");
                if (!pack.send(player)) {
                    this.send(player, "messages.resourcepack.not-ready",
                            "<#F87171>› <#CBD5E1>Ресурспак ещё не готов или отключён в конфигурации.");
                }
            } else {
                this.send(player, "messages.resourcepack.auto-off",
                        "<#FBBF24>› <#CBD5E1>Автозагрузка ресурспака при входе выключена.");
            }
            return;
        }
        switch (act) {
            case "on", "вкл", "включить", "true" -> {
                pack.enableAuto(player);
                this.send(player, "messages.resourcepack.auto-on",
                        "<#4ADE80>› <#CBD5E1>Автозагрузка ресурспака при входе включена — ресурспак отправлен.");
                if (!pack.send(player)) {
                    this.send(player, "messages.resourcepack.not-ready",
                            "<#F87171>› <#CBD5E1>Ресурспак ещё не готов или отключён в конфигурации.");
                }
            }
            case "off", "выкл", "выключить", "false" -> {
                pack.disableAuto(player);
                this.send(player, "messages.resourcepack.auto-off",
                        "<#FBBF24>› <#CBD5E1>Автозагрузка ресурспака при входе выключена.");
            }
            case "send", "загрузить", "сейчас" -> {
                if (pack.send(player)) {
                    this.send(player, "messages.resourcepack.sending",
                            "<#38BDF8>› <#CBD5E1>Отправляю ресурспак.");
                } else {
                    this.send(player, "messages.resourcepack.not-ready",
                            "<#F87171>› <#CBD5E1>Ресурспак ещё не готов или отключён в конфигурации.");
                }
            }
            case "status", "статус" -> {
                String path = pack.isAuto(player) ? "messages.resourcepack.status-on" : "messages.resourcepack.status-off";
                String fallback = pack.isAuto(player)
                        ? "<#64748B>Ресурспак: <#4ADE80>автозагрузка при входе включена <#64748B>· <#38BDF8>{url}"
                        : "<#64748B>Ресурспак: <#FBBF24>автозагрузка при входе выключена <#64748B>· <#38BDF8>{url}";
                this.send(player, path, fallback, "url", pack.isReady() && !pack.getUrl().isEmpty() ? pack.getUrl() : "недоступен");
            }
            default -> this.send(player, "messages.resourcepack.usage", usage);
        }
    }

    private void handleReload(CommandSender sender) {
        if (!this.hasPermission(sender, "aurapassport.admin")) {
            return;
        }
        this.plugin.reloadPlugin();
        this.send(sender, "messages.reloaded", "<#4ADE80>› <#CBD5E1>Конфигурация перезагружена.");
    }

    private void send(CommandSender sender, String path, String fallback, String... pairs) {
        sender.sendMessage(this.plugin.getMessages().component(path, fallback, pairs));
    }

    private boolean hasPermission(CommandSender sender, String permission) {
        if (sender.hasPermission(permission)) {
            return true;
        }
        this.send(sender, "messages.no-permission", "<#F87171>› <#CBD5E1>Недостаточно прав.");
        return false;
    }

    private boolean hasStaffPermission(CommandSender sender) {
        if (sender.hasPermission("aurapassport.police") || sender.hasPermission("aurapassport.admin")) {
            return true;
        }
        this.send(sender, "messages.no-permission", "<#F87171>› <#CBD5E1>Недостаточно прав.");
        return false;
    }

    private static boolean isStaff(CommandSender sender) {
        return sender.hasPermission("aurapassport.police") || sender.hasPermission("aurapassport.admin");
    }

    private static List<String> visibleSubcommands(CommandSender sender) {
        List<String> list = new ArrayList<>();
        if (sender.hasPermission("aurapassport.use")) {
            list.add("create");
            list.add("edit");
            if (sender.hasPermission("aurapassport.show")) {
                list.add("show");
            }
            list.add("item");
            list.add("pack");
            list.add("close");
        }
        if (isStaff(sender)) {
            list.addAll(STAFF_SUBCOMMANDS);
        }
        if (sender.hasPermission("aurapassport.admin")) {
            list.addAll(ADMIN_SUBCOMMANDS);
        }
        return new ArrayList<>(new java.util.LinkedHashSet<>(list));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        boolean admin = sender.hasPermission("aurapassport.admin");
        boolean staff = isStaff(sender);
        boolean showPerm = sender.hasPermission("aurapassport.show");
        boolean usePerm = sender.hasPermission("aurapassport.use");
        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            StringUtil.copyPartialMatches(args[0], visibleSubcommands(sender), completions);
            Collections.sort(completions);
            return completions;
        }
        List<String> completions = new ArrayList<>();
        String sub = args[0].toLowerCase(Locale.ROOT);
        boolean giveSub = sub.equals("give") || sub.equals("item") || sub.equals("doc")
                || sub.equals("выдать") || sub.equals("получить");
        boolean showSub = sub.equals("show") || sub.equals("показать");
        boolean checkSub = sub.equals("check") || sub.equals("inspect") || sub.equals("проверить");
        boolean demandSub = sub.equals("demand") || sub.equals("require") || sub.equals("требовать");
        boolean scannerSub = sub.equals("scanner") || sub.equals("сканер");
        boolean scanSub = sub.equals("scan") || sub.equals("сканировать");
        boolean packSub = sub.equals("pack") || sub.equals("resourcepack") || sub.equals("rp")
                || sub.equals("пак") || sub.equals("ресурспак");
        if (packSub) {
            if (usePerm && args.length == 2) {
                StringUtil.copyPartialMatches(args[1], Arrays.asList("on", "off", "send", "status"), completions);
                Collections.sort(completions);
                return completions;
            }
            return Collections.emptyList();
        }
        List<String> names = new ArrayList<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            names.add(online.getName());
        }
        if (args.length == 2) {
            if (giveSub) {
                if (admin) {
                    StringUtil.copyPartialMatches(args[1], this.plugin.getDocuments().ids(), completions);
                }
            } else if (scannerSub) {
                if (staff) {
                    StringUtil.copyPartialMatches(args[1], this.plugin.getScanners().ids(), completions);
                }
            } else if (checkSub || demandSub || scanSub) {
                if (staff) {
                    StringUtil.copyPartialMatches(args[1], names, completions);
                }
            } else if (showSub) {
                if (showPerm) {
                    StringUtil.copyPartialMatches(args[1], names, completions);
                }
            } else if (sub.equals("gender")) {
                if (usePerm) {
                    StringUtil.copyPartialMatches(args[1], Arrays.asList("male", "female"), completions);
                }
            }
            Collections.sort(completions);
            return completions;
        }
        if (args.length >= 3) {
            String last = args[args.length - 1];
            if (giveSub) {
                if (!admin) {
                    return Collections.emptyList();
                }
                DocumentType doc = this.plugin.getDocuments().resolve(args[1]);
                List<String> options = new ArrayList<>();
                if (doc != null) {
                    for (String k : doc.getRanks().keySet()) {
                        options.add("rank=" + k);
                    }
                    for (String k : doc.getPositions().keySet()) {
                        options.add("pos=" + k);
                    }
                }
                options.addAll(names);
                StringUtil.copyPartialMatches(last, options, completions);
                Collections.sort(completions);
                return completions;
            }
            if (scannerSub) {
                if (admin) {
                    StringUtil.copyPartialMatches(last, names, completions);
                }
                Collections.sort(completions);
                return completions;
            }
            if (scanSub) {
                if (staff) {
                    StringUtil.copyPartialMatches(last, names, completions);
                }
                Collections.sort(completions);
                return completions;
            }
            if (args.length == 3 && (checkSub || showSub)) {
                if ((checkSub && staff) || (showSub && showPerm)) {
                    StringUtil.copyPartialMatches(last, this.plugin.getDocuments().ids(), completions);
                }
                Collections.sort(completions);
                return completions;
            }
        }
        return Collections.emptyList();
    }
}
