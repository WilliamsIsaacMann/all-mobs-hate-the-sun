package itamio.allmobshatesun;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Hostile mobs catch fire in direct sunlight. Server-side; NeoForge entrypoint. */
@Mod(AllMobsHateSun.MOD_ID)
public final class AllMobsHateSun {
    public static final String MOD_ID = "allmobshatesun263";

    public AllMobsHateSun(IEventBus eventBus) {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> SunBurner.tickServer(event.getServer()));
    }
}
