package itamio.allmobshatesun_test;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/** CI-only probe entrypoint; never shipped in the product jar. */
public final class SunProbeMod implements ModInitializer {
    public static final String MOD_ID = "allmobshatesun263_test";
    private int ticks;

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> SunProbe.onTick(server, ++ticks));
    }
}
