package ru.auracode.aurapassport.listeners;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import ru.auracode.aurapassport.AuraPassport;
import ru.auracode.aurapassport.document.DocumentType;
import ru.auracode.aurapassport.model.Passport;

import java.util.UUID;

public class PassportItemListener implements Listener {
    private final AuraPassport plugin;

    public PassportItemListener(AuraPassport plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        ItemStack item = event.getItem();
        if (item == null || item.getType() == Material.AIR || !this.plugin.getPassportItems().isPassport(item)) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        UUID owner = this.plugin.getPassportItems().getOwner(item);
        if (owner == null) {
            return;
        }
        Passport passport = this.plugin.getPassportManager().get(owner);
        if (passport == null) {
            player.sendMessage(this.plugin.getMessages().component("messages.item.stale",
                    "<#F87171>› <#CBD5E1>Документ устарел: паспорт не найден."));
            return;
        }
        DocumentType doc = this.plugin.getDocuments().get(this.plugin.getPassportItems().getTypeId(item));
        if (doc == null) {
            doc = this.plugin.getDocuments().passport();
        }
        this.plugin.getPassportGui().open(player, passport, doc);
    }
}
