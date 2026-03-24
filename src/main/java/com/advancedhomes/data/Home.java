package com.advancedhomes.data;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.UUID;

/**
 * @author thalissondev
 * Data class representing a player's saved home.
 */
public record Home(UUID ownerId, String name, String worldName, double x, double y, double z, float yaw, float pitch) {

    /**
     * Converts properties into a Bukkit Location.
     * @return The Location if world exists, null otherwise.
     */
    public Location toLocation() {
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        return new Location(world, x, y, z, yaw, pitch);
    }

    /**
     * Creates a Home object from a Bukkit Location.
     */
    public static Home fromLocation(UUID ownerId, String name, Location loc) {
        return new Home(
                ownerId,
                name,
                loc.getWorld().getName(),
                loc.getX(),
                loc.getY(),
                loc.getZ(),
                loc.getYaw(),
                loc.getPitch()
        );
    }
}
