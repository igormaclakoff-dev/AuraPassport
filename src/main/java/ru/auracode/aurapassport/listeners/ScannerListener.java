package ru.auracode.aurapassport.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import ru.auracode.aurapassport.AuraPassport;
import ru.auracode.aurapassport.scanner.ScannerType;

public class ScannerListener implements Listener {
    private final AuraPassport plugin;

    public ScannerListener(AuraPassport plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player target)) {
            return;
        }
        Player viewer = event.getPlayer();
        ItemStack hand = viewer.getInventory().getItem(event.getHand());
        ScannerType type = this.plugin.getScannerItems().getType(hand);
        if (type == null) {
            return;
        }
        event.setCancelled(true);
        this.plugin.getScanGui().scan(viewer, target, type);
    }
}
