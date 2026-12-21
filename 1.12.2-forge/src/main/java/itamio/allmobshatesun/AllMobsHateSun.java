package itamio.allmobshatesun;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Hostile mobs catch fire in direct sunlight. Server-side; 1.12.2 Forge entrypoint. */
@Mod(modid = AllMobsHateSun.MOD_ID, name = AllMobsHateSun.NAME, version = AllMobsHateSun.VERSION,
        acceptableRemoteVersions = "*")
public final class AllMobsHateSun {
    public static final String MOD_ID = "allmobshatesun263";
    public static final String NAME = "All Mobs Hate The SUN";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (!(entity instanceof EntityMob)) {
            return;
        }
        SunBurner.consider(entity);
    }
}
