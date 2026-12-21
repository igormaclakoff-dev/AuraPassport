package ru.auracode.aurapassport.gui;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import ru.auracode.aurapassport.AuraPassport;

public class PassportGuiListener implements Listener {
    private final AuraPassport plugin;

    public PassportGuiListener(AuraPassport plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof PassportGui.PassportMenu menu)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (event.getClickedInventory() != top) {
            return;
        }
        int raw = event.getRawSlot();
        if (raw == menu.getCloseSlot()) {
            player.closeInventory();
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
            player.sendMessage(this.plugin.getMessages().component("messages.gui.closed",
                    "<#FBBF24>› <#CBD5E1>Документ закрыт."));
        } else if (raw == menu.getPhotoSlot()) {
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_FRAME_ROTATE_ITEM, 0.5f, 1.4f);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof PassportGui.PassportMenu) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof PassportGui.PassportMenu menu) {
            this.plugin.getPassportGui().handleClosed(menu);
        }
    }
}
