package itamio.allmobshatesun_test;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** CI-only probe entrypoint; never shipped in the product jar. */
@Mod(SunProbeMod.MOD_ID)
public final class SunProbeMod {
    public static final String MOD_ID = "allmobshatesun263_test";
    private int ticks;

    public SunProbeMod(IEventBus eventBus) {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> SunProbe.onTick(event.getServer(), ++ticks));
    }
}
