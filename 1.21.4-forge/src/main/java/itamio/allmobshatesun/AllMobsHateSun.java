package itamio.allmobshatesun;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Hostile mobs catch fire in direct sunlight. Server-side; Forge entrypoint. */
@Mod(AllMobsHateSun.MOD_ID)
public final class AllMobsHateSun {
    public static final String MOD_ID = "allmobshatesun263";

    public AllMobsHateSun() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            SunBurner.tickServer(event.getServer());
        }
    }
}
