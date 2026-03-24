package com.advancedhomes;

import com.advancedhomes.commands.DelHomeCommand;
import com.advancedhomes.commands.HomeCommand;
import com.advancedhomes.commands.HomesCommand;
import com.advancedhomes.commands.HomeTabCompleter;
import com.advancedhomes.commands.SetHomeCommand;
import com.advancedhomes.listeners.TeleportListener;
import com.advancedhomes.managers.EconomyManager;
import com.advancedhomes.managers.HomeManager;
import com.advancedhomes.utils.Messages;
import com.advancedhomes.utils.ParticleUtils;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * @author thalissondev
 * Main class of the AdvancedHomesPlugin plugin.
 */
public class AdvancedHomesPlugin extends JavaPlugin {

    private static AdvancedHomesPlugin instance;

    // Controllers & Managers
    private HomeManager homeManager;
    private EconomyManager economyManager;
    private Messages messages;
    private FileConfiguration langConfig;
    private ParticleUtils particleUtils;
    private com.advancedhomes.listeners.ChatInputListener chatInputListener;

    @Override
    public void onEnable() {
        instance = this;

        // Initialize configs
        saveDefaultConfig();
        
        // Export all resources once
        saveResourceIfNotExists("lang_en.yml");
        saveResourceIfNotExists("lang_br.yml");
        saveResourceIfNotExists("lang.yml");

        loadLangFile();

        // Initialize Managers and Utils
        this.homeManager = new HomeManager(this);
        this.economyManager = new EconomyManager(this);
        this.messages = new Messages(this);
        this.particleUtils = new ParticleUtils(this);
        this.chatInputListener = new com.advancedhomes.listeners.ChatInputListener(this);

        // Register Commands
        HomeTabCompleter tabCompleter = new HomeTabCompleter(this);

        getCommand("home").setExecutor(new HomeCommand(this));
        getCommand("home").setTabCompleter(tabCompleter);

        getCommand("sethome").setExecutor(new SetHomeCommand(this));
        getCommand("sethome").setTabCompleter(tabCompleter);

        getCommand("delhome").setExecutor(new DelHomeCommand(this));
        getCommand("delhome").setTabCompleter(tabCompleter);

        getCommand("homes").setExecutor(new HomesCommand(this));
        getCommand("homes").setTabCompleter(tabCompleter);

        // Register Listeners
        getServer().getPluginManager().registerEvents(new TeleportListener(this), this);
        getServer().getPluginManager().registerEvents(new com.advancedhomes.listeners.GUIListener(this), this);
        getServer().getPluginManager().registerEvents(this.chatInputListener, this);

        getLogger().info("AdvancedHomes Enabled (Minecraft 1.21+ Support)");
    }

    private void saveResourceIfNotExists(String name) {
        if (!new File(getDataFolder(), name).exists()) {
            try {
                saveResource(name, false);
            } catch (Exception ignored) {}
        }
    }

    public com.advancedhomes.listeners.ChatInputListener getChatInputListener() {
        return chatInputListener;
    }

    @Override
    public void onDisable() {
        getLogger().info("AdvancedHomes Disabled.");
    }

    /**
     * Loads the language configuration file from disk and attaches 
     * internal JAR resources as default fallbacks.
     */
    public void loadLangFile() {
        String langCode = getConfig().getString("language", "en").toLowerCase();
        File langFile = new File(getDataFolder(), "lang_" + langCode + ".yml");

        if (!langFile.exists()) {
            langFile = new File(getDataFolder(), "lang.yml");
        }
        
        langConfig = YamlConfiguration.loadConfiguration(langFile);

        // Attach internal JAR resources as fallbacks
        InputStream isDefault = getResource(langCode.equals("br") ? "lang_br.yml" : "lang_en.yml");
        if (isDefault != null) {
            YamlConfiguration internalConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(isDefault, StandardCharsets.UTF_8));
            langConfig.setDefaults(internalConfig);
        }
    }

    /**
     * Reloads all plugin configurations.
     */
    public void reloadPlugin() {
        reloadConfig();
        loadLangFile();
        homeManager.clearCache();
    }

    public static AdvancedHomesPlugin getInstance() {
        return instance;
    }

    public HomeManager getHomeManager() {
        return homeManager;
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }

    public Messages getMessages() {
        return messages;
    }

    public FileConfiguration getLang() {
        return langConfig;
    }

    public ParticleUtils getParticleUtils() {
        return particleUtils;
    }
}
