package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import me.kub0vvik.sgcore.managers.TeleportManager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.HeightMap;

import java.util.concurrent.ThreadLocalRandom;

public class RandomTpCmd extends CommandBase {

    private final Sgcore plugin;

    public RandomTpCmd(Sgcore plugin) {
        super(
                "rtp",
                "Teleportuje w losowe miejsce",
                "/rtp",
                "sgcore.rtp",
                true,
                0,
                0,
                "randomtp"
        );

        this.plugin = plugin;
    }

    @Override
    public void onCommand(org.bukkit.command.CommandSender sender, String[] args) {

        if (!(sender instanceof Player player)) {
            return;
        }

        String worldName = plugin.getConfig().getString("rtp.world", "");

        World world = worldName.isEmpty()
                ? player.getWorld()
                : Bukkit.getWorld(worldName);

        if (world == null) {
            player.sendMessage(plugin.getMainConfig().getMessage(
                    "commands.rtp.world-not-found"
            ));
            return;
        }

        int centerX = plugin.getConfig().getInt("rtp.center-x", 0);
        int centerZ = plugin.getConfig().getInt("rtp.center-z", 0);

        int minRadius = plugin.getConfig().getInt("rtp.min-radius", 500);
        int maxRadius = plugin.getConfig().getInt("rtp.max-radius", 5000);
        int attempts = plugin.getConfig().getInt("rtp.attempts", 30);

        if (maxRadius < minRadius) {
            maxRadius = minRadius;
        }

        Location destination = findSafeLocation(
                world,
                centerX,
                centerZ,
                minRadius,
                maxRadius,
                attempts
        );

        if (destination == null) {
            player.sendMessage(plugin.getMainConfig().getMessage(
                    "commands.rtp.not-found"
            ));
            return;
        }

        boolean success = TeleportManager.get(plugin).teleport(
                player,
                destination
        );

        if (!success) {
            player.sendMessage(plugin.getMainConfig().getMessage(
                    "commands.rtp.already-teleporting"
            ));
        }
    }

    private Location findSafeLocation(
            World world,
            int centerX,
            int centerZ,
            int minRadius,
            int maxRadius,
            int attempts
    ) {

        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int i = 0; i < attempts; i++) {

            // Losowanie równomiernie na powierzchni okręgu
            double angle = random.nextDouble() * Math.PI * 2;

            double minSquared = (double) minRadius * minRadius;
            double maxSquared = (double) maxRadius * maxRadius;

            double radius = Math.sqrt(
                    random.nextDouble(minSquared, maxSquared + 1)
            );

            int x = centerX + (int) Math.round(Math.cos(angle) * radius);
            int z = centerZ + (int) Math.round(Math.sin(angle) * radius);

            int y = world.getHighestBlockYAt(
                    x,
                    z,
                    HeightMap.MOTION_BLOCKING_NO_LEAVES
            );

            if (y <= world.getMinHeight() || y + 2 >= world.getMaxHeight()) {
                continue;
            }

            Block ground = world.getBlockAt(x, y, z);
            Block feet = world.getBlockAt(x, y + 1, z);
            Block head = world.getBlockAt(x, y + 2, z);

            if (!isSafeGround(ground)) {
                continue;
            }

            if (!feet.isPassable() || !head.isPassable()) {
                continue;
            }

            Location location = new Location(
                    world,
                    x + 0.5,
                    y + 1,
                    z + 0.5
            );

            // Nie wychodź poza WorldBorder
            if (!world.getWorldBorder().isInside(location)) {
                continue;
            }

            return location;
        }

        return null;
    }

    private boolean isSafeGround(Block block) {

        Material type = block.getType();

        if (!type.isSolid()) {
            return false;
        }

        return switch (type) {
            case LAVA,
                 MAGMA_BLOCK,
                 CACTUS,
                 FIRE,
                 SOUL_FIRE,
                 CAMPFIRE,
                 SOUL_CAMPFIRE,
                 POWDER_SNOW,
                 SWEET_BERRY_BUSH,
                 WITHER_ROSE,
                 POINTED_DRIPSTONE -> false;

            default -> !block.isLiquid();
        };
    }
}
