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
    }
}
