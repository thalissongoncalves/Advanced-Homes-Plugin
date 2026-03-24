package com.advancedhomes.managers;

import com.advancedhomes.AdvancedHomesPlugin;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.UUID;

/**
 * @author thalissondev
 * Manager for economy interactions, hooking into Vault.
 */
public class EconomyManager {

    private final AdvancedHomesPlugin plugin;
    private Economy econ = null;

    public EconomyManager(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
        setupEconomy();
    }

    /**
     * Initializes the Vault economy hook.
     */
    private void setupEconomy() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            return;
        }
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return;
        }
        econ = rsp.getProvider();
    }

    /**
     * Checks if the economy is enabled and hooked.
     */
    public boolean isEconomyEnabled() {
        return plugin.getConfig().getBoolean("economy.enabled", false) && econ != null;
    }

    /**
     * Checks if a player has enough balance.
     */
    public boolean hasEnough(UUID uuid, double amount) {
        if (!isEconomyEnabled()) return true;
        return econ.has(plugin.getServer().getOfflinePlayer(uuid), amount);
    }

    /**
     * Withdraws money from a player's balance.
     */
    public boolean withdraw(UUID uuid, double amount) {
        if (!isEconomyEnabled()) return true;
        return econ.withdrawPlayer(plugin.getServer().getOfflinePlayer(uuid), amount).transactionSuccess();
    }

    /**
     * Formats an amount using the economy's currency sign.
     */
    public String format(double amount) {
        if (econ == null) return String.valueOf(amount);
        return econ.format(amount);
    }
}
