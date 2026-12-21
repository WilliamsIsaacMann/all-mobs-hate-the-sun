package itamio.allmobshatesun_test;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** CI-only probe entrypoint; never shipped in the product jar. */
@Mod(SunProbeMod.MOD_ID)
public final class SunProbeMod {
    public static final String MOD_ID = "allmobshatesun263_test";
    private int ticks;

    public SunProbeMod() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            SunProbe.onTick(event.getServer(), ++ticks);
        }
    }
}
