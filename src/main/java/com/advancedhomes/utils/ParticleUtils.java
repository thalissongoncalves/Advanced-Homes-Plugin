package com.advancedhomes.utils;

import com.advancedhomes.AdvancedHomesPlugin;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/**
 * Utility class for visuals and sounds.
 */
public class ParticleUtils {

    private final AdvancedHomesPlugin plugin;

    public ParticleUtils(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Spawns teleport particles and plays the teleport sound.
     */
    public void spawnTeleportEffects(Location loc) {
        if (loc.getWorld() == null) return;

        // Particle configuration
        if (plugin.getConfig().getBoolean("effects.particles.enabled", true)) {
            String typeStr = plugin.getConfig().getString("effects.particles.type", "PORTAL");
            try {
                Particle particle = Particle.valueOf(typeStr.toUpperCase());
                int count = plugin.getConfig().getInt("effects.particles.count", 20);
                loc.getWorld().spawnParticle(particle, loc.clone().add(0, 1, 0), count, 0.5, 0.5, 0.5, 0.1);
            } catch (IllegalArgumentException ignored) {}
        }

        // Sound configuration
        if (plugin.getConfig().getBoolean("effects.sound.enabled", true)) {
            String soundStr = plugin.getConfig().getString("effects.sound.type", "ENTITY_ENDERMAN_TELEPORT");
            try {
                Sound sound = Sound.valueOf(soundStr.toUpperCase());
                float volume = (float) plugin.getConfig().getDouble("effects.sound.volume", 1.0);
                float pitch = (float) plugin.getConfig().getDouble("effects.sound.pitch", 1.0);
                loc.getWorld().playSound(loc, sound, volume, pitch);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    /**
     * Helper to spawn effects for a specific player.
     */
    public void spawnTeleportEffects(Player player) {
        spawnTeleportEffects(player.getLocation());
    }
}
