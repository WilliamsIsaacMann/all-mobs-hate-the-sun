package itamio.allmobshatesun_test;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.block.Blocks;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * CI-only in-game probe (never shipped in the product jar).
 *
 * <p>Builds a deterministic arena high above the player and verifies the product contract:
 * a creeper (a hostile mob that does NOT burn in vanilla sunlight) ignites in direct sun,
 * and does not ignite under a roof, in water, in powder snow, in rain or at night.</p>
 *
 * <p>The launcher test window is short (about 120 ticks after the player joins), so every
 * phase is trimmed to one polling interval plus a small margin.</p>
 */
public final class SunProbe {
    private SunProbe() {
    }

    private static final String MARKER = "ALLMOBSHATESUN_TEST_RESULT:";
    private static final String VARIANT = "1.21.11-neoforge";
    private static final int WINDOW = 12;

    private static final List<Creeper> GROUP = new ArrayList<>();
    private static final List<Boolean> EVER_BURNED = new ArrayList<>();

    private static BlockPos origin;
    private static int baseY;
    private static int phase;
    private static int wait;
    private static int retries;
    private static boolean positive;
    private static boolean roofOk;
    private static boolean waterOk;
    private static boolean snowOk;
    private static boolean nightOk;
    private static boolean rainOk;

    public static void onTick(MinecraftServer server, int ticks) {
        if (server == null || phase < 0 || ticks % 2 != 0) {
            return;
        }
        ServerPlayer player = firstPlayer(server);
        if (player == null) {
            return;
        }
        ServerLevel level = (ServerLevel) player.level();
        switch (phase) {
            case 0:
                origin = player.blockPosition();
                baseY = origin.getY() + 8;
                arena(level);
                command(server, "time set 1000");
                command(server, "weather clear");
                retries = 0;
                wait = 2;
                phase = 1;
                break;
            case 1:
                if (!isDay(level)) {
                    if (retries++ < 3) {
                        command(server, "time set 1000");
                        return;
                    }
                } else if (level.isRaining()) {
                    if (retries++ < 3) {
                        command(server, "weather clear");
                        return;
                    }
                } else if (--wait > 0) {
                    return;
                }
                spawnGroup(level);
                diag("spawn", level);
                wait = WINDOW;
                phase = 2;
                break;
            case 2:
                observeGroup();
                if (--wait > 0) {
                    return;
                }
                positive = EVER_BURNED.get(0);
                roofOk = !EVER_BURNED.get(1);
                waterOk = !EVER_BURNED.get(2);
                snowOk = !EVER_BURNED.get(3);
                diag("eval", level);
                discardGroup();
                command(server, "time set 18000");
                retries = 0;
                wait = 2;
                phase = 3;
                break;
            case 3:
                if (isDay(level)) {
                    if (retries++ < 3) {
                        command(server, "time set 18000");
                        return;
                    }
                } else if (--wait > 0) {
                    return;
                }
                spawnGroup(level);
                diag("spawn", level);
                wait = WINDOW;
                phase = 4;
                break;
            case 4:
                observeGroup();
                if (--wait > 0) {
                    return;
                }
                nightOk = !EVER_BURNED.get(0);
                diag("eval", level);
                discardGroup();
                command(server, "time set 1000");
                command(server, "weather rain");
                retries = 0;
                wait = 2;
                phase = 5;
                break;
            case 5:
                if (!level.isRaining()) {
                    if (retries++ < 3) {
                        command(server, "weather rain");
                        return;
                    }
                } else if (--wait > 0) {
                    return;
                }
                spawnGroup(level);
                diag("spawn", level);
                wait = WINDOW;
                phase = 6;
                break;
            case 6:
                observeGroup();
                if (--wait > 0) {
                    return;
                }
                rainOk = !EVER_BURNED.get(0);
                diag("eval", level);
                discardGroup();
                command(server, "weather clear");
                emit();
                phase = -1;
                break;
            default:
                break;
        }
    }

    private static boolean isDay(ServerLevel level) {
        return level.isBrightOutside();
    }

    private static ServerPlayer firstPlayer(MinecraftServer server) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        return players.isEmpty() ? null : players.get(0);
    }

    private static void command(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    private static void arena(ServerLevel level) {
        int x = origin.getX();
        int z = origin.getZ();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                level.setBlockAndUpdate(new BlockPos(x + dx, baseY - 1, z + dz), Blocks.STONE.defaultBlockState());
                for (int dy = 0; dy <= 40; dy++) {
                    level.setBlockAndUpdate(new BlockPos(x + dx, baseY + dy, z + dz), Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlockAndUpdate(new BlockPos(x - 2 + dx, baseY + 3, z + dz), Blocks.STONE.defaultBlockState());
            }
        }
        waterColumn(level, x, z + 2);
        level.setBlockAndUpdate(new BlockPos(x, baseY, z - 2), Blocks.POWDER_SNOW.defaultBlockState());
        level.setBlockAndUpdate(new BlockPos(x, baseY + 1, z - 2), Blocks.POWDER_SNOW.defaultBlockState());
    }


    /** A 1x1 water column walled in by stone so the water cannot flow onto the other test spots. */
    private static void waterColumn(ServerLevel level, int x, int z) {
        level.setBlockAndUpdate(new BlockPos(x, baseY, z), Blocks.WATER.defaultBlockState());
        level.setBlockAndUpdate(new BlockPos(x, baseY + 1, z), Blocks.WATER.defaultBlockState());
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                level.setBlockAndUpdate(new BlockPos(x + dx, baseY, z + dz), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(new BlockPos(x + dx, baseY + 1, z + dz), Blocks.STONE.defaultBlockState());
            }
        }
    }


    /** Diagnostic line (never part of the asserted marker) so a failed leg explains itself. */
    private static void diag(String phaseName, ServerLevel level) {
        StringBuilder sb = new StringBuilder("[AMS_PROBE] diag ").append(phaseName);
        sb.append(" day=").append(isDay(level));
        sb.append(" raining=").append(level.isRaining());
        if (!GROUP.isEmpty()) {
            Creeper c = GROUP.get(0);
            BlockPos p = c.blockPosition();
            sb.append(" pos=").append(p.getX()).append(",").append(p.getY()).append(",").append(p.getZ());
            sb.append(" removed=").append(c.isRemoved());
            sb.append(" burning=").append(c.isOnFire());
            sb.append(" sky=").append(c.level().canSeeSky(p));
            sb.append(" wet=").append(c.isInWaterOrRain());
            sb.append(" snow=").append(c.isInPowderSnow);
        }
        System.out.println(sb.toString());
    }

    private static void spawnGroup(ServerLevel level) {
        GROUP.clear();
        EVER_BURNED.clear();
        int x = origin.getX();
        int z = origin.getZ();
        add(level, x + 3, baseY, z);
        add(level, x - 2, baseY, z);
        add(level, x, baseY, z + 2);
        add(level, x, baseY, z - 2);
    }

    private static void add(ServerLevel level, int x, int y, int z) {
        Creeper creeper = new Creeper(EntityType.CREEPER, level);
        creeper.setPos(x + 0.5D, y, z + 0.5D);
        creeper.setNoAi(true);
        creeper.setPersistenceRequired();
        level.addFreshEntity(creeper);
        GROUP.add(creeper);
        EVER_BURNED.add(false);
    }

    private static void observeGroup() {
        for (int i = 0; i < GROUP.size(); i++) {
            if (GROUP.get(i).isOnFire()) {
                EVER_BURNED.set(i, true);
            }
        }
    }

    private static void discardGroup() {
        for (Creeper creeper : GROUP) {
            creeper.discard();
        }
        GROUP.clear();
        EVER_BURNED.clear();
    }

    private static void emit() {
        boolean pass = positive && roofOk && waterOk && snowOk && nightOk && rainOk;
        String reason = pass ? "none"
                : !positive ? "sun_creeper_not_ignited"
                : !roofOk ? "roof_creeper_ignited"
                : !waterOk ? "water_creeper_ignited"
                : !snowOk ? "powder_snow_creeper_ignited"
                : !nightOk ? "night_creeper_ignited"
                : "rain_creeper_ignited";
        String line = MARKER + " " + (pass ? "PASS" : "FAIL")
                + " product=" + positive
                + " variant=" + VARIANT
                + " positive=" + positive
                + " roof=" + roofOk
                + " water=" + waterOk
                + " snow=" + snowOk
                + " night=" + nightOk
                + " rain=" + rainOk
                + " reason=" + reason;
        System.out.println("[AMS_PROBE] " + line);
        for (String name : new String[] {"ams-result.txt", "run/ams-result.txt"}) {
            try {
                Path path = Paths.get(name);
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                Files.write(path, (line + "\n").getBytes(StandardCharsets.UTF_8));
            } catch (Exception e) {
                System.out.println("[AMS_PROBE] could not write " + name + ": " + e);
            }
        }
    }
}
