package itamio.allmobshatesun_test;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;

/** CI-only probe entrypoint; never shipped in the product jar. */
@Mod(SunProbeMod.MOD_ID)
public final class SunProbeMod {
    public static final String MOD_ID = "allmobshatesun263_test";
    private int ticks;

    public SunProbeMod() {
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> SunProbe.onTick(event.getServer(), ++ticks));
    }
}
