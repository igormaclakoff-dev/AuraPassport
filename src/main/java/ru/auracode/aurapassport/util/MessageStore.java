package ru.auracode.aurapassport.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import ru.auracode.aurapassport.AuraPassport;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class MessageStore {
    private final AuraPassport plugin;
    private FileConfiguration config;

    public MessageStore(AuraPassport plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    public void reload() {
        this.config = plugin.getConfig();
    }

    public Component component(String path, String fallback, String... pairs) {
        String raw = this.config == null ? fallback : this.config.getString(path, fallback);
        if (raw == null) {
            raw = fallback;
        }
        return Text.parse(Text.apply(raw, pairs));
    }

    public boolean hasList(String path) {
        return this.config != null && this.config.contains(path) && this.config.isList(path);
    }

    public List<Component> components(String path, String... pairs) {
        List<Component> result = new ArrayList<>();
        if (this.config == null) {
            return result;
        }
        List<String> lines = this.config.getStringList(path);
        if (lines == null) {
            return result;
        }
        for (String line : lines) {
            result.add(Text.parse(Text.apply(line, pairs)));
        }
        return result;
    }

    public void sendTitle(Collection<? extends Player> players,
                          String titlePath, String fallbackTitle,
                          String subtitlePath, String fallbackSubtitle,
                          String... pairs) {
        Component title = this.component(titlePath, fallbackTitle, pairs);
        Component subtitle = this.component(subtitlePath, fallbackSubtitle, pairs);
        Title.Times times = Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(3), Duration.ofMillis(600));
        Title display = Title.title(title, subtitle, times);
        for (Player player : players) {
            player.showTitle(display);
        }
    }
}
