package itamio.allmobshatesun_test;

import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.Loader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * CI-only in-game probe for 1.12.2 (never shipped in the product jar).
 *
 * <p>Builds a deterministic arena a few blocks above the bot player and verifies the product
 * contract: a creeper ignites in direct sun and does not ignite under a roof, in water,
 * in rain or at night. Powder snow does not exist on 1.12.2.</p>
 */
public final class SunProbe {
    private SunProbe() {
    }

    private static final String MARKER = "ALLMOBSHATESUN_TEST_RESULT:";
    private static final String VARIANT = "1.12.2-forge";
    private static final int WINDOW = 60;

    private static final List<EntityCreeper> GROUP = new ArrayList<EntityCreeper>();
    private static final List<Boolean> EVER_BURNED = new ArrayList<Boolean>();
    private static EntitySlime SLIME;
    private static boolean SLIME_BURNED;

    private static WorldServer level;
    private static BlockPos origin;
    private static int baseY;
    private static int phase;
    private static int wait;
    private static boolean positive;
    private static boolean roofOk;
    private static boolean waterOk;
    private static boolean nightOk;
    private static boolean rainOk;
    private static boolean rainSkipped;
    private static boolean slimeOk;

    public static void onTick(MinecraftServer server, int ticks) {
        if (server == null || phase < 0 || ticks % 2 != 0) {
            return;
        }
        EntityPlayerMP player = firstPlayer(server);
        if (player == null) {
            return;
        }
        level = (WorldServer) player.world;
        switch (phase) {
            case 0:
                origin = player.getPosition();
                baseY = origin.getY() + 8;
                arena();
                level.getWorldInfo().setWorldTime(1000L);
                level.getWorldInfo().setRaining(false);
                wait = 10;
                phase = 1;
                break;
            case 1:
                if (!level.isDaytime()) {
                    level.getWorldInfo().setWorldTime(1000L);
                    return;
                }
                if (level.isRaining()) {
                    level.getWorldInfo().setRaining(false);
                    return;
                }
                if (--wait > 0) {
                    return;
                }
                spawnGroup();
                diag("spawn");
                wait = WINDOW;
                phase = 2;
                break;
            case 2:
                observeGroup();
                if (--wait > 0) {
                    return;
                }
                diag("eval-day");
                positive = EVER_BURNED.get(0).booleanValue();
                roofOk = !EVER_BURNED.get(1).booleanValue();
                waterOk = !EVER_BURNED.get(2).booleanValue();
                slimeOk = SLIME_BURNED;
                discardGroup();
                level.getWorldInfo().setWorldTime(18000L);
                wait = 10;
                phase = 3;
                break;
            case 3:
                if (level.isDaytime()) {
                    level.getWorldInfo().setWorldTime(18000L);
                    return;
                }
                if (--wait > 0) {
                    return;
                }
                spawnGroup();
                diag("spawn-night");
                wait = WINDOW;
                phase = 4;
                break;
            case 4:
                observeGroup();
                if (--wait > 0) {
                    return;
                }
                diag("eval-night");
                nightOk = !EVER_BURNED.get(0).booleanValue();
                discardGroup();
                level.getWorldInfo().setWorldTime(1000L);
                level.getWorldInfo().setRaining(true);
                level.getWorldInfo().setRainTime(6000);
                wait = 10;
                phase = 5;
                break;
            case 5:
                if (!level.isRaining()) {
                    level.getWorldInfo().setRaining(true);
                    return;
                }
                if (--wait > 0) {
                    return;
                }
                spawnGroup();
                diag("spawn-rain");
                if (!GROUP.get(0).isWet()) {
                    // Rain never wets mobs in this world (e.g. a snow-enabled biome): the leg is
                    // untestable, so it is skipped instead of asserting on a dry "rainy" world.
                    rainOk = true;
                    rainSkipped = true;
                    discardGroup();
                    level.getWorldInfo().setRaining(false);
                    emit();
                    phase = -1;
                    return;
                }
                wait = WINDOW;
                phase = 6;
                break;
            case 6:
                observeGroup();
                if (--wait > 0) {
                    return;
                }
                diag("eval-rain");
                rainOk = !EVER_BURNED.get(0).booleanValue();
                discardGroup();
                level.getWorldInfo().setRaining(false);
                emit();
                phase = -1;
                break;
            default:
                break;
        }
    }

    private static EntityPlayerMP firstPlayer(MinecraftServer server) {
        List<EntityPlayerMP> players = server.getPlayerList().getPlayers();
        return players.isEmpty() ? null : players.get(0);
    }

    private static void arena() {
        int x = origin.getX();
        int z = origin.getZ();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                level.setBlockState(new BlockPos(x + dx, baseY - 1, z + dz), Blocks.STONE.getDefaultState(), 3);
                for (int dy = 0; dy <= 40; dy++) {
                    level.setBlockState(new BlockPos(x + dx, baseY + dy, z + dz), Blocks.AIR.getDefaultState(), 3);
                }
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlockState(new BlockPos(x - 2 + dx, baseY + 3, z + dz), Blocks.STONE.getDefaultState(), 3);
            }
        }
        waterColumn(x, z + 2);
    }


    /** A 1x1 water column walled in by stone so the water cannot flow onto the other test spots. */
    private static void waterColumn(int x, int z) {
        level.setBlockState(new BlockPos(x, baseY, z), Blocks.WATER.getDefaultState(), 3);
        level.setBlockState(new BlockPos(x, baseY + 1, z), Blocks.WATER.getDefaultState(), 3);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                level.setBlockState(new BlockPos(x + dx, baseY, z + dz), Blocks.STONE.getDefaultState(), 3);
                level.setBlockState(new BlockPos(x + dx, baseY + 1, z + dz), Blocks.STONE.getDefaultState(), 3);
            }
        }
    }

    private static void spawnGroup() {
        GROUP.clear();
        EVER_BURNED.clear();
        SLIME_BURNED = false;
        int x = origin.getX();
        int z = origin.getZ();
        add(x + 3, baseY, z);
        add(x - 2, baseY, z);
        add(x, baseY, z + 2);
        SLIME = new EntitySlime(level);
        SLIME.setLocationAndAngles(x + 3.5D, baseY, z + 3.5D, 0.0F, 0.0F);
        SLIME.setNoAI(true);
        level.spawnEntity(SLIME);
    }

    private static void add(int x, int y, int z) {
        EntityCreeper creeper = new EntityCreeper(level);
        creeper.setLocationAndAngles(x + 0.5D, y, z + 0.5D, 0.0F, 0.0F);
        creeper.setNoAI(true);
        level.spawnEntity(creeper);
        GROUP.add(creeper);
        EVER_BURNED.add(Boolean.FALSE);
    }

    private static void observeGroup() {
        for (int i = 0; i < GROUP.size(); i++) {
            if (GROUP.get(i).isBurning()) {
                EVER_BURNED.set(i, Boolean.TRUE);
            }
        }
        if (SLIME != null && SLIME.isBurning()) {
            SLIME_BURNED = true;
        }
    }

    private static void discardGroup() {
        for (EntityCreeper creeper : GROUP) {
            creeper.setDead();
        }
        GROUP.clear();
        EVER_BURNED.clear();
        if (SLIME != null) {
            SLIME.setDead();
            SLIME = null;
        }
    }

    /** Diagnostic line (never part of the asserted marker) so a failed leg explains itself. */
    private static void diag(String phaseName) {
        StringBuilder sb = new StringBuilder("[AMS_PROBE] diag ").append(phaseName);
        sb.append(" day=").append(level.isDaytime());
        sb.append(" raining=").append(level.isRaining());
        sb.append(" product_loaded=").append(Loader.isModLoaded("allmobshatesun263"));
        if (!GROUP.isEmpty()) {
            EntityCreeper c = GROUP.get(0);
            BlockPos p = c.getPosition();
            sb.append(" pos=").append(p.getX()).append(",").append(p.getY()).append(",").append(p.getZ());
            sb.append(" dead=").append(c.isDead);
            sb.append(" burning=").append(c.isBurning());
            sb.append(" sky=").append(level.canSeeSky(p));
            sb.append(" wet=").append(c.isWet());
        }
        System.out.println(sb.toString());
    }

    private static void emit() {
        boolean pass = positive && roofOk && waterOk && nightOk && rainOk && slimeOk;
        String reason = pass ? "none"
                : !positive ? "sun_creeper_not_ignited"
                : !roofOk ? "roof_creeper_ignited"
                : !waterOk ? "water_creeper_ignited"
                : !nightOk ? "night_creeper_ignited"
                : "rain_creeper_ignited";
        String line = MARKER + " " + (pass ? "PASS" : "FAIL")
                + " product=" + positive
                + " variant=" + VARIANT
                + " positive=" + positive
                + " roof=" + roofOk
                + " water=" + waterOk
                + " snow=true"
                + " night=" + nightOk
                + " rain=" + (rainSkipped ? "skipped" : String.valueOf(rainOk))
                + " slime=" + slimeOk
                + " reason=" + reason;
        System.out.println("[AMS_PROBE] " + line);
        try {
            Files.write(Paths.get("ams-result.txt"), (line + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            System.out.println("[AMS_PROBE] could not write result file: " + e);
        }
    }
}
