package ru.auracode.aurapassport;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import ru.auracode.aurapassport.commands.PassportCommand;
import ru.auracode.aurapassport.document.DocumentRegistry;
import ru.auracode.aurapassport.gui.PassportGui;
import ru.auracode.aurapassport.gui.PassportGuiListener;
import ru.auracode.aurapassport.item.PassportItems;
import ru.auracode.aurapassport.listeners.ChatWizardListener;
import ru.auracode.aurapassport.listeners.PassportItemListener;
import ru.auracode.aurapassport.listeners.PlayerJoinListener;
import ru.auracode.aurapassport.listeners.ScannerListener;
import ru.auracode.aurapassport.manager.DemandService;
import ru.auracode.aurapassport.resourcepack.ResourcePackService;
import ru.auracode.aurapassport.scanner.ScanGui;
import ru.auracode.aurapassport.scanner.ScannerItems;
import ru.auracode.aurapassport.scanner.ScannerRegistry;
import ru.auracode.aurapassport.storage.PassportManager;
import ru.auracode.aurapassport.util.MessageStore;
import ru.auracode.aurapassport.wizard.PassportWizard;

public final class AuraPassport extends JavaPlugin {
    private MessageStore messages;
    private DocumentRegistry documents;
    private ScannerRegistry scanners;
    private PassportManager passportManager;
    private PassportItems passportItems;
    private ScannerItems scannerItems;
    private PassportGui passportGui;
    private ScanGui scanGui;
    private PassportWizard wizard;
    private DemandService demands;
    private ResourcePackService resourcePack;

    @Override
    public void onEnable() {
        this.saveDefaultConfig();
        this.messages = new MessageStore(this);
        this.documents = new DocumentRegistry(this);
        this.scanners = new ScannerRegistry(this);
        this.passportManager = new PassportManager(this);
        this.passportItems = new PassportItems(this);
        this.scannerItems = new ScannerItems(this);
        this.passportGui = new PassportGui(this);
        this.scanGui = new ScanGui(this);
        this.wizard = new PassportWizard(this);
        this.demands = new DemandService(this);
        this.resourcePack = new ResourcePackService(this);
        this.registerCommand();
        this.registerListeners();
        this.resourcePack.enable();
        this.getLogger().info("AuraPassport включён.");
    }

    @Override
    public void onDisable() {
        if (this.passportGui != null) {
            this.passportGui.closeAll();
        }
        if (this.scanGui != null) {
            this.scanGui.closeAll();
        }
        if (this.resourcePack != null) {
            this.resourcePack.disable();
        }
        if (this.passportManager != null) {
            this.passportManager.save();
        }
        this.getLogger().info("AuraPassport выключен.");
    }

    private void registerCommand() {
        PassportCommand command = new PassportCommand(this);
        PluginCommand pluginCommand = this.getCommand("passport");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }
    }

    private void registerListeners() {
        this.getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        this.getServer().getPluginManager().registerEvents(new ChatWizardListener(this), this);
        this.getServer().getPluginManager().registerEvents(new PassportItemListener(this), this);
        this.getServer().getPluginManager().registerEvents(new PassportGuiListener(this), this);
        this.getServer().getPluginManager().registerEvents(new ScannerListener(this), this);
        this.getServer().getPluginManager().registerEvents(this.scanGui, this);
        this.getServer().getPluginManager().registerEvents(this.resourcePack, this);
    }

    public void reloadPlugin() {
        this.reloadConfig();
        this.messages.reload();
        this.documents.load();
        this.scanners.load();
        this.passportManager.reload();
        this.resourcePack.reload();
    }

    public MessageStore getMessages() {
        return this.messages;
    }

    public DocumentRegistry getDocuments() {
        return this.documents;
    }

    public ScannerRegistry getScanners() {
        return this.scanners;
    }

    public ScannerItems getScannerItems() {
        return this.scannerItems;
    }

    public ScanGui getScanGui() {
        return this.scanGui;
    }

    public PassportManager getPassportManager() {
        return this.passportManager;
    }

    public PassportItems getPassportItems() {
        return this.passportItems;
    }

    public PassportGui getPassportGui() {
        return this.passportGui;
    }

    public PassportWizard getWizard() {
        return this.wizard;
    }

    public DemandService getDemands() {
        return this.demands;
    }

    public ResourcePackService getResourcePack() {
        return this.resourcePack;
    }
}
