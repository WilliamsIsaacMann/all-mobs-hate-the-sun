package itamio.allmobshatesun;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;

/** Hostile mobs catch fire in direct sunlight. Server-side; Forge entrypoint. */
@Mod(AllMobsHateSun.MOD_ID)
public final class AllMobsHateSun {
    public static final String MOD_ID = "allmobshatesun263";

    public AllMobsHateSun() {
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> SunBurner.tickServer(event.getServer()));
    }
}
