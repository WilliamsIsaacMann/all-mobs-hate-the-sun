package itamio.allmobshatesun_test;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** CI-only probe entrypoint for 1.12.2; never shipped in the product jar. */
@Mod(modid = SunProbeMod.MOD_ID, name = "All Mobs Hate The SUN probe", version = "1.0.0",
        serverSideOnly = true, acceptableRemoteVersions = "*")
public final class SunProbeMod {
    public static final String MOD_ID = "allmobshatesun263_test";
    private int ticks;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            SunProbe.onTick(FMLCommonHandler.instance().getMinecraftServerInstance(), ++ticks);
        }
    }
}
