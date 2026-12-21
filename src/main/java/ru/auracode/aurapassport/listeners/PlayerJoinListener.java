package ru.auracode.aurapassport.listeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.auracode.aurapassport.AuraPassport;

import java.util.UUID;

public class PlayerJoinListener implements Listener {
    private final AuraPassport plugin;

    public PlayerJoinListener(AuraPassport plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!this.plugin.getConfig().getBoolean("join.enabled", true)) {
            return;
        }
        Player player = event.getPlayer();
        int delaySeconds = Math.max(0, this.plugin.getConfig().getInt("join.delay-seconds", 2));
        Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            if (this.plugin.getWizard().isFilling(player.getUniqueId())) {
                return;
            }
            boolean onlyWithout = this.plugin.getConfig().getBoolean("join.only-without-passport", true);
            if (onlyWithout && this.plugin.getPassportManager().get(player.getUniqueId()) != null) {
                return;
            }
            if (this.plugin.getConfig().getBoolean("join.auto-start", true)) {
                this.plugin.getWizard().start(player);
            } else {
                this.plugin.getWizard().sendJoinPrompt(player);
            }
        }, delaySeconds * 20L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        this.plugin.getWizard().handleQuit(uuid);
        this.plugin.getDemands().handleQuit(uuid);
        this.plugin.getPassportGui().close(uuid);
    }
}
