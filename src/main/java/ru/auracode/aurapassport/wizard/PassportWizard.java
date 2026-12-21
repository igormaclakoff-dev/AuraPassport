package ru.auracode.aurapassport.wizard;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import ru.auracode.aurapassport.AuraPassport;
import ru.auracode.aurapassport.model.Passport;
import ru.auracode.aurapassport.model.WizardSession;
import ru.auracode.aurapassport.util.MessageStore;
import ru.auracode.aurapassport.util.Text;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class PassportWizard {
    private static final List<String> DEFAULT_NAME_PROMPT = List.of(
            "<#64748B>────────── <#FBBF24>Оформление паспорта <#64748B>──────────",
            "<#CBD5E1>Шаг 1/3. Введите ФИО в чате: <#38BDF8>Фамилия Имя Отчество",
            "<#64748B>Для отмены напишите «отмена».");
    private static final List<String> DEFAULT_AGE_PROMPT = List.of(
            "<#64748B>────────── <#FBBF24>Оформление паспорта <#64748B>──────────",
            "<#CBD5E1>Шаг 2/3. Введите возраст числом (от <#38BDF8>{min} <#CBD5E1>до <#38BDF8>{max}<#CBD5E1>).");
    private static final List<String> DEFAULT_GENDER_PROMPT = List.of(
            "<#64748B>────────── <#FBBF24>Оформление паспорта <#64748B>──────────",
            "<#CBD5E1>Шаг 3/3. Введите пол: «Мужской» или «Женский».",
            "<#64748B>Или нажмите кнопку ниже.");
    private static final List<String> DEFAULT_CANCEL_WORDS = List.of("отмена", "cancel", "стоп");
    private static final String DEFAULT_NAME_PATTERN = "^[А-Яа-яЁёA-Za-z]+(?:[-\\s][А-Яа-яЁёA-Za-z]+){1,3}$";

    private final AuraPassport plugin;
    private final Map<UUID, WizardSession> sessions = new HashMap<>();

    public PassportWizard(AuraPassport plugin) {
        this.plugin = plugin;
    }

    public boolean isFilling(UUID uuid) {
        return this.sessions.containsKey(uuid);
    }

    public WizardSession getSession(UUID uuid) {
        return this.sessions.get(uuid);
    }

    public void start(Player player) {
        this.sessions.put(player.getUniqueId(), new WizardSession());
        this.sendNamePrompt(player);
    }

    public void handleQuit(UUID uuid) {
        this.sessions.remove(uuid);
    }

    public void handleChat(Player player, String raw) {
        WizardSession session = this.sessions.get(player.getUniqueId());
        if (session == null) {
            return;
        }
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty()) {
            return;
        }
        if (this.isCancelWord(text)) {
            this.cancel(player);
            return;
        }
        switch (session.getStep()) {
            case NAME -> {
                String normalized = text.replaceAll("\\s+", " ");
                if (!this.isValidName(normalized)) {
                    this.sendLine(player, "messages.wizard.name-invalid",
                            "<#F87171>› <#CBD5E1>Некорректное ФИО. Введите от 2 до 4 слов буквами, например: Иванов Иван Иванович.");
                    return;
                }
                session.setFullName(normalized);
                session.setStep(WizardSession.Step.AGE);
                this.sendAgePrompt(player);
            }
            case AGE -> {
                int age;
                try {
                    age = Integer.parseInt(text);
                } catch (NumberFormatException e) {
                    this.sendAgeInvalid(player);
                    return;
                }
                int min = this.plugin.getConfig().getInt("validation.age-min", 14);
                int max = this.plugin.getConfig().getInt("validation.age-max", 100);
                if (age < min || age > max) {
                    this.sendAgeInvalid(player);
                    return;
                }
                session.setAge(age);
                session.setStep(WizardSession.Step.GENDER);
                this.sendGenderPrompt(player);
            }
            case GENDER -> {
                String gender = normalizeGender(text);
                if (gender == null) {
                    this.sendLine(player, "messages.wizard.gender-invalid",
                            "<#F87171>› <#CBD5E1>Укажите пол: «Мужской» или «Женский».");
                    this.sendGenderButtons(player);
                    return;
                }
                session.setGender(gender);
                session.setStep(WizardSession.Step.SUMMARY);
                this.sendSummary(player);
            }
            case SUMMARY -> {
                if (this.isConfirmWord(text)) {
                    this.confirm(player);
                } else if (this.isEditWord(text)) {
                    this.edit(player);
                } else {
                    this.sendLine(player, "messages.wizard.summary-unknown",
                            "<#FBBF24>› <#CBD5E1>Нажмите кнопку «Верно» или «Изменить».");
                }
            }
        }
    }

    public void handleGenderButton(Player player, String rawValue) {
        WizardSession session = this.sessions.get(player.getUniqueId());
        if (session == null || session.getStep() != WizardSession.Step.GENDER) {
            return;
        }
        String gender = normalizeGender(rawValue);
        if (gender == null) {
            return;
        }
        session.setGender(gender);
        session.setStep(WizardSession.Step.SUMMARY);
        this.sendSummary(player);
    }

    public void confirm(Player player) {
        WizardSession session = this.sessions.get(player.getUniqueId());
        if (session == null || session.getStep() != WizardSession.Step.SUMMARY) {
            this.sendLine(player, "messages.wizard.no-pending",
                    "<#FBBF24>› <#CBD5E1>Сейчас нет данных для подтверждения. Начните с <#38BDF8>/passport create<#CBD5E1>.");
            return;
        }
        Passport passport = this.plugin.getPassportManager().createOrUpdate(
                player, session.getFullName(), session.getAge(), session.getGender());
        boolean dropped = this.plugin.getPassportItems().give(player, passport);
        this.sessions.remove(player.getUniqueId());
        this.sendLine(player, "messages.wizard.success",
                "<#4ADE80>› <#CBD5E1>Паспорт оформлен. Номер: <#38BDF8>{number}<#CBD5E1>.",
                "number", passport.getNumber());
        if (dropped) {
            this.sendLine(player, "messages.item.given-drop",
                    "<#FBBF24>› <#CBD5E1>Инвентарь заполнен — паспорт лежит у ваших ног.");
        } else {
            this.sendLine(player, "messages.item.given",
                    "<#4ADE80>› <#CBD5E1>Паспорт выдан в инвентарь.");
        }
        this.plugin.getMessages().sendTitle(List.of(player),
                "messages.wizard.success-title", "<#4ADE80>✦ Паспорт готов ✦",
                "messages.wizard.success-subtitle", "<#CBD5E1>Номер: <#38BDF8>{number}",
                "number", passport.getNumber());
        this.plugin.getLogger().info("Игрок " + player.getName() + " оформил паспорт " + passport.getNumber());
    }

    public void edit(Player player) {
        this.sessions.remove(player.getUniqueId());
        this.start(player);
    }

    public void cancel(Player player) {
        this.sessions.remove(player.getUniqueId());
        this.sendLine(player, "messages.wizard.cancelled",
                "<#FBBF24>› <#CBD5E1>Оформление паспорта отменено.");
    }

    public void sendJoinPrompt(Player player) {
        this.sendLine(player, "messages.wizard.join-prompt",
                "<#FBBF24>› <#CBD5E1>У вас ещё нет паспорта. Нажмите кнопку ниже или введите <#38BDF8>/passport<#CBD5E1>.");
        String label = this.plugin.getConfig().getString("messages.wizard.join-button", "<#4ADE80>Заполнить паспорт");
        String hover = this.plugin.getConfig().getString("messages.wizard.join-button-hover",
                "<#CBD5E1>Открыть оформление паспорта в чате.");
        player.sendMessage(Text.bracketed(label, "/passport create", hover));
    }

    private void sendNamePrompt(Player player) {
        this.sendLines(player, "messages.wizard.name-prompt", DEFAULT_NAME_PROMPT);
    }

    private void sendAgePrompt(Player player) {
        int min = this.plugin.getConfig().getInt("validation.age-min", 14);
        int max = this.plugin.getConfig().getInt("validation.age-max", 100);
        this.sendLines(player, "messages.wizard.age-prompt", DEFAULT_AGE_PROMPT,
                "min", String.valueOf(min), "max", String.valueOf(max));
    }

    private void sendAgeInvalid(Player player) {
        int min = this.plugin.getConfig().getInt("validation.age-min", 14);
        int max = this.plugin.getConfig().getInt("validation.age-max", 100);
        this.sendLine(player, "messages.wizard.age-invalid",
                "<#F87171>› <#CBD5E1>Некорректный возраст. Введите число от <#38BDF8>{min} <#CBD5E1>до <#38BDF8>{max}<#CBD5E1>.",
                "min", String.valueOf(min), "max", String.valueOf(max));
    }

    private void sendGenderPrompt(Player player) {
        this.sendLines(player, "messages.wizard.gender-prompt", DEFAULT_GENDER_PROMPT);
        this.sendGenderButtons(player);
    }

    private void sendGenderButtons(Player player) {
        String male = this.plugin.getConfig().getString("messages.wizard.button-male", "<#38BDF8>Мужской");
        String female = this.plugin.getConfig().getString("messages.wizard.button-female", "<#FB7185>Женский");
        String hover = this.plugin.getConfig().getString("messages.wizard.button-gender-hover",
                "<#CBD5E1>Выбрать этот пол.");
        Component line = Component.text()
                .append(Text.bracketed(male, "/passport gender male", hover))
                .append(Component.text("  "))
                .append(Text.bracketed(female, "/passport gender female", hover))
                .build()
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
        player.sendMessage(line);
    }

    private void sendSummary(Player player) {
        WizardSession session = this.sessions.get(player.getUniqueId());
        if (session == null) {
            return;
        }
        this.sendLine(player, "messages.wizard.summary-header",
                "<#64748B>────────── <#FBBF24>Проверка данных <#64748B>──────────");
        this.sendLine(player, "messages.wizard.summary-name",
                "<#CBD5E1>ФИО: <#38BDF8>{name}", "name", session.getFullName());
        this.sendLine(player, "messages.wizard.summary-age",
                "<#CBD5E1>Возраст: <#38BDF8>{age}", "age", String.valueOf(session.getAge()));
        this.sendLine(player, "messages.wizard.summary-gender",
                "<#CBD5E1>Пол: <#38BDF8>{gender}", "gender", session.getGender());
        this.sendLine(player, "messages.wizard.summary-hint",
                "<#CBD5E1>Всё верно? Нажмите «Верно» или «Изменить».");
        String confirm = this.plugin.getConfig().getString("messages.wizard.button-confirm", "<#4ADE80>✔ Верно");
        String confirmHover = this.plugin.getConfig().getString("messages.wizard.button-confirm-hover",
                "<#CBD5E1>Подтвердить данные и получить паспорт.");
        String edit = this.plugin.getConfig().getString("messages.wizard.button-edit", "<#FBBF24>✎ Изменить");
        String editHover = this.plugin.getConfig().getString("messages.wizard.button-edit-hover",
                "<#CBD5E1>Заполнить данные заново.");
        Component line = Component.text()
                .append(Text.bracketed(confirm, "/passport confirm", confirmHover))
                .append(Component.text("  "))
                .append(Text.bracketed(edit, "/passport edit", editHover))
                .build()
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
        player.sendMessage(line);
    }

    private boolean isCancelWord(String text) {
        List<String> words = this.plugin.getConfig().getStringList("wizard.cancel-words");
        if (words.isEmpty()) {
            words = DEFAULT_CANCEL_WORDS;
        }
        for (String word : words) {
            if (word != null && text.equalsIgnoreCase(word.trim())) {
                return true;
            }
        }
        return false;
    }

    private boolean isConfirmWord(String text) {
        String value = text.toLowerCase(Locale.ROOT);
        return value.equals("верно") || value.equals("да") || value.equals("подтвердить")
                || value.equals("подтверждаю") || value.equals("confirm") || value.equals("yes");
    }

    private boolean isEditWord(String text) {
        String value = text.toLowerCase(Locale.ROOT);
        return value.equals("изменить") || value.equals("нет") || value.equals("редактировать")
                || value.equals("edit") || value.equals("change");
    }

    private boolean isValidName(String name) {
        if (name.length() < 3 || name.length() > 60) {
            return false;
        }
        String patternRaw = this.plugin.getConfig().getString("validation.full-name-pattern", DEFAULT_NAME_PATTERN);
        try {
            return Pattern.compile(patternRaw).matcher(name).matches();
        } catch (PatternSyntaxException e) {
            return Pattern.compile(DEFAULT_NAME_PATTERN).matcher(name).matches();
        }
    }

    private static String normalizeGender(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
        if (value.equals("м") || value.equals("муж") || value.equals("мужской")
                || value.equals("male") || value.equals("m") || value.equals("man")) {
            return "Мужской";
        }
        if (value.equals("ж") || value.equals("жен") || value.equals("женский")
                || value.equals("female") || value.equals("f") || value.equals("woman")) {
            return "Женский";
        }
        return null;
    }

    private void sendLine(Player player, String path, String fallback, String... pairs) {
        MessageStore store = this.plugin.getMessages();
        player.sendMessage(store.component(path, fallback, pairs));
    }

    private void sendLines(Player player, String path, List<String> fallback, String... pairs) {
        MessageStore store = this.plugin.getMessages();
        List<Component> lines = store.components(path, pairs);
        if (lines.isEmpty()) {
            for (String line : fallback) {
                player.sendMessage(Text.parse(Text.apply(line, pairs)));
            }
        } else {
            for (Component line : lines) {
                player.sendMessage(line);
            }
        }
    }
}
