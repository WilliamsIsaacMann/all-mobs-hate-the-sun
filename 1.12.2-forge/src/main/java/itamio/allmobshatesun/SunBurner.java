package itamio.allmobshatesun;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;

/** 1.12.2 implementation of the shared sunlight rule (per-entity living update). */
public final class SunBurner {
    private SunBurner() {
    }

    public static void consider(EntityLivingBase mob) {
        if (mob.world.isRemote) {
            return;
        }
        BlockPos pos = mob.getPosition();
        boolean seesSky = mob.world.canSeeSky(pos);
        boolean wet = mob.isInWater() || (mob.world.isRaining() && seesSky);
        if (SunRules.shouldIgnite(mob.world.isDaytime(), wet, false, mob.isBurning(), seesSky)) {
            mob.setFire(8);
        }
    }
}
