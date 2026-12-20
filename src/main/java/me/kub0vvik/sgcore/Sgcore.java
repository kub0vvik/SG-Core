
package me.kub0vvik.sgcore;

import me.kub0vvik.sgcore.listeners.*;
import me.kub0vvik.sgcore.managers.*;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.kits.KitManager;
import me.kub0vvik.sgcore.kits.KitGUI;
import me.kub0vvik.sgcore.shop.ShopManager;
import me.kub0vvik.sgcore.shop.ShopGUI;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandHandler;
import org.bukkit.plugin.java.JavaPlugin;

public final class Sgcore extends JavaPlugin {

    private ConfigManager mainConfig;
    public static CooldownManager cooldownManager;
    private EventManager eventManager;
    private CombatLogManager combatLogManager;
    private KitManager kitManager;
    private KitGUI kitGUI;
    private ShopManager shopManager;
    private ShopGUI shopGUI;

    @Override
    public void onEnable() {

        // ConfigManager
        mainConfig = new ConfigManager(this, "config.yml");

        // Utils
        Utils.init(this);

        // Logger
        Logger.init(this);

        // Cooldown manager
        cooldownManager = new CooldownManager();

        // Home manager
        HomeManager.get(this);

        // Kits
        kitManager = new KitManager(this);
        kitGUI = new KitGUI(this, kitManager);

        // Economy / Shop
        shopManager = new ShopManager(this);
        shopGUI = new ShopGUI(this, shopManager);

        // Commands
        CommandHandler commandHandler = new CommandHandler(this);
        commandHandler.registerCommands();

        // AntiLogout Manager
        combatLogManager = new CombatLogManager(this);

        // Dodatkowy manager :P

        UtilityManager.get(this);
        TeleportManager.get(this);
        VanishManager.get(this);

        // Events
        eventManager = new EventManager(this);
        eventManager.register(
                new GodListener(this),
                new CombatLogListener(this),
                new PlayerJoinListener(this),
                new PlayerQuitListener(this),
                new ChatListener(this),
                new TeleportListener(this),
                new VanishListener(this),
                kitGUI,
                shopGUI
        );

        getLogger().info("SGCore zostal wlaczony!");
    }

    @Override
    public void onDisable() {
        if (combatLogManager != null) {
            combatLogManager.shutdown();
        }
        UtilityManager.get(this).cleanup();
        TeleportManager.get(this).cleanup();
        VanishManager.get(this).cleanup();
        getLogger().info("SGCore zostal wylaczony!");
    }

    public ConfigManager getMainConfig() {
        return mainConfig;
    }

    public EventManager getEventManager() {
        return eventManager;
    }

    public CombatLogManager getCombatLogManager() {
        return combatLogManager;
    }

    public KitManager getKitManager() { return kitManager; }

    public KitGUI getKitGUI() { return kitGUI; }

    public ShopManager getShopManager() { return shopManager; }

    public ShopGUI getShopGUI() { return shopGUI; }
}
