package itamio.allmobshatesun;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** 1.12.2 implementation of the shared sunlight rule (per-entity living update). */
public final class SunBurner {
    private static final Logger LOG = LogManager.getLogger("AllMobsHateSun");

    private SunBurner() {
    }

    public static void consider(EntityLivingBase mob) {
        if (mob.world.isRemote || mob.isImmuneToFire()) {
            return;
        }
        BlockPos pos = mob.getPosition();
        boolean seesSky = mob.world.canSeeSky(pos);
        boolean wet = mob.isWet();
        boolean burning = mob.isBurning();
        boolean sunUp = mob.world.isDaytime();
        if (SunRules.shouldIgnite(sunUp, wet, false, burning, seesSky)) {
            mob.setFire(8);
            LOG.debug("Sun ignition: {} at {} (day={} wet={} sky={})",
                    mob.getClass().getSimpleName(), pos, sunUp, wet, seesSky);
        }
        applyBurnMultiplier(mob);
    }

    /** A hostile mob that is on fire loses {@link SunBurnMultiplier#get()} times the vanilla fire damage. */
    private static void applyBurnMultiplier(EntityLivingBase mob) {
        double extra = SunBurnMultiplier.get() - 1.0D;
        if (mob.isBurning() && extra > 0.0D && mob.ticksExisted % 20 == 0) {
            mob.attackEntityFrom(net.minecraft.util.DamageSource.IN_FIRE, (float) extra);
        }
    }
}
