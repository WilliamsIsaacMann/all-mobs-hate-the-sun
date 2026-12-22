package itamio.allmobshatesun;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;

/**
 * Applies the shared sunlight rule to hostile mobs on every server tick.
 *
 * <p>The reference implementation hooks an entity tick event; this port scans every
 * loaded level on each server tick instead, which processes the same entities at the
 * same frequency and keeps one implementation across all loaders and versions.</p>
 */
public final class SunBurner {
    private SunBurner() {
    }

    public static void tickServer(MinecraftServer server) {
        if (server == null) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            boolean sunUp = level.isBrightOutside();
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof Mob monster) || !(entity instanceof Enemy)) {
                    continue;
                }
                consider(monster, sunUp);
            }
        }
    }

    private static void consider(Mob monster, boolean sunUp) {
        boolean wet = monster.isInWaterOrRain();
        boolean snow = monster.isInPowderSnow || monster.wasInPowderSnow;
        boolean seesSky = monster.level().canSeeSky(monster.blockPosition());
        if (SunRules.shouldIgnite(sunUp, wet, snow, monster.isOnFire(), seesSky)) {
            monster.setRemainingFireTicks(SunRules.IGNITE_TICKS);
        }
        applyBurnMultiplier(monster);
    }

    /** A hostile mob that is on fire loses {@link SunBurnMultiplier#get()} times the vanilla fire damage. */
    private static void applyBurnMultiplier(Mob monster) {
        double extra = SunBurnMultiplier.get() - 1.0D;
        if (monster.isOnFire() && extra > 0.0D && monster.tickCount % 20 == 0) {
            monster.hurt(monster.damageSources().onFire(), (float) extra);
        }
    }
}
