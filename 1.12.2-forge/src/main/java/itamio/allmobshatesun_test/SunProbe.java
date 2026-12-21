package itamio.allmobshatesun_test;

import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * CI-only in-game probe for 1.12.2 (never shipped in the product jar).
 *
 * <p>Builds a deterministic arena high above the bot player and verifies the product
 * contract: a creeper ignites in direct sun and does not ignite under a roof, in water,
 * in rain or at night. Powder snow does not exist on 1.12.2.</p>
 */
public final class SunProbe {
    private SunProbe() {
    }

    private static final String MARKER = "ALLMOBSHATESUN_TEST_RESULT:";
    private static final String VARIANT = "%VARIANT%";
    private static final int WINDOW = 60;
    private static final int ARENA_Y = 200;

    private static final List<EntityCreeper> GROUP = new ArrayList<EntityCreeper>();
    private static final List<Boolean> EVER_BURNED = new ArrayList<Boolean>();

    private static BlockPos origin;
    private static int phase;
    private static int wait;
    private static boolean positive;
    private static boolean roofOk;
    private static boolean waterOk;
    private static boolean nightOk;
    private static boolean rainOk;

    public static void onTick(MinecraftServer server, int ticks) {
        if (server == null || phase < 0 || ticks % 2 != 0) {
            return;
        }
        EntityPlayerMP player = firstPlayer(server);
        if (player == null) {
            return;
        }
        WorldServer level = (WorldServer) player.world;
        switch (phase) {
            case 0:
                if (player.ticksExisted < 100) {
                    return;
                }
                origin = player.getPosition();
                arena(level);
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
                spawnGroup(level);
                wait = WINDOW;
                phase = 2;
                break;
            case 2:
                observeGroup();
                if (--wait > 0) {
                    return;
                }
                positive = EVER_BURNED.get(0).booleanValue();
                roofOk = !EVER_BURNED.get(1).booleanValue();
                waterOk = !EVER_BURNED.get(2).booleanValue();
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
                spawnGroup(level);
                wait = WINDOW;
                phase = 4;
                break;
            case 4:
                observeGroup();
                if (--wait > 0) {
                    return;
                }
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
                spawnGroup(level);
                wait = WINDOW;
                phase = 6;
                break;
            case 6:
                observeGroup();
                if (--wait > 0) {
                    return;
                }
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

    private static void arena(WorldServer level) {
        int x = origin.getX();
        int z = origin.getZ();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                level.setBlockState(new BlockPos(x + dx, ARENA_Y - 1, z + dz), Blocks.STONE.getDefaultState(), 3);
                for (int dy = 0; dy <= 9; dy++) {
                    level.setBlockState(new BlockPos(x + dx, ARENA_Y + dy, z + dz), Blocks.AIR.getDefaultState(), 3);
                }
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlockState(new BlockPos(x - 2 + dx, ARENA_Y + 3, z + dz), Blocks.STONE.getDefaultState(), 3);
                level.setBlockState(new BlockPos(x + dx, ARENA_Y, z + 2 + dz), Blocks.WATER.getDefaultState(), 3);
                level.setBlockState(new BlockPos(x + dx, ARENA_Y + 1, z + 2 + dz), Blocks.WATER.getDefaultState(), 3);
            }
        }
    }

    private static void spawnGroup(WorldServer level) {
        GROUP.clear();
        EVER_BURNED.clear();
        int x = origin.getX();
        int z = origin.getZ();
        add(level, x + 3, ARENA_Y, z);
        add(level, x - 2, ARENA_Y, z);
        add(level, x, ARENA_Y, z + 2);
    }

    private static void add(WorldServer level, int x, int y, int z) {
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
    }

    private static void discardGroup() {
        for (EntityCreeper creeper : GROUP) {
            creeper.setDead();
        }
        GROUP.clear();
        EVER_BURNED.clear();
    }

    private static void emit() {
        boolean pass = positive && roofOk && waterOk && nightOk && rainOk;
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
                + " rain=" + rainOk
                + " reason=" + reason;
        System.out.println("[AMS_PROBE] " + line);
        try {
            Files.write(Paths.get("ams-result.txt"), (line + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            System.out.println("[AMS_PROBE] could not write result file: " + e);
        }
    }
}
