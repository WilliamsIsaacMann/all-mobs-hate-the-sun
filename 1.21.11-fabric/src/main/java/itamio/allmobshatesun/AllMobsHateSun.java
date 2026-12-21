package itamio.allmobshatesun;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/** Hostile mobs catch fire in direct sunlight. Server-side; Fabric entrypoint. */
public final class AllMobsHateSun implements ModInitializer {
    public static final String MOD_ID = "allmobshatesun263";

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(SunBurner::tickServer);
    }
}
