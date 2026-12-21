package itamio.allmobshatesun;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;

/**
 * Applies the shared sunlight rule to hostile mobs twice per second.
 *
 * <p>The reference implementation hooks an entity tick event; this port polls every
 * loaded level every 20 game ticks instead, which is equivalent within a bounded
 * 1-second delay and keeps one implementation across all loaders and versions.</p>
 */
public final class SunBurner {
    private SunBurner() {
    }

    public static void tickServer(MinecraftServer server) {
        if (server == null) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            if (level.getGameTime() % 10L != 0L) {
                continue;
            }
            if (!level.isBrightOutside()) {
                continue;
            }
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof Monster monster)) {
                    continue;
                }
                consider(monster);
            }
        }
    }

    private static void consider(Monster monster) {
        boolean wet = monster.isInWaterOrRain();
        boolean snow = monster.isInPowderSnow || monster.wasInPowderSnow;
        boolean seesSky = monster.level().canSeeSky(monster.blockPosition());
        if (SunRules.shouldIgnite(true, wet, snow, monster.isOnFire(), seesSky)) {
            monster.setRemainingFireTicks(SunRules.IGNITE_TICKS);
        }
    }
}
