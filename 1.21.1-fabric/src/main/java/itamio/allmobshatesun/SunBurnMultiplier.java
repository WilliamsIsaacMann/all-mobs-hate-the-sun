package itamio.allmobshatesun;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Burn damage multiplier: a hostile mob that is on fire takes this many times the vanilla fire
 * damage. Read once from config/allmobshatesun.properties (key burnMultiplier); any positive
 * value is accepted - there is no upper bound.
 */
public final class SunBurnMultiplier {
    public static final double DEFAULT = 4.0D;

    private static volatile double multiplier = DEFAULT;
    private static boolean loaded;

    private SunBurnMultiplier() {
    }

    public static double get() {
        if (!loaded) {
            synchronized (SunBurnMultiplier.class) {
                if (!loaded) {
                    multiplier = load();
                    loaded = true;
                }
            }
        }
        return multiplier;
    }

    private static double load() {
        File file = new File("config", "allmobshatesun.properties");
        if (!file.isFile()) {
            writeDefault(file);
            return DEFAULT;
        }
        Properties properties = new Properties();
        try (InputStream in = new FileInputStream(file)) {
            properties.load(in);
        } catch (Exception e) {
            return DEFAULT;
        }
        try {
            double value = Double.parseDouble(properties.getProperty("burnMultiplier", "4.0").trim());
            return value > 0.0D ? value : DEFAULT;
        } catch (NumberFormatException e) {
            return DEFAULT;
        }
    }

    private static void writeDefault(File file) {
        try {
            File parent = file.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                w.write("# All Mobs Hate The SUN\n"
                        + "# Multiplier on vanilla fire damage for hostile mobs that are on fire.\n"
                        + "# Any positive number is accepted - there is no upper bound.\n"
                        + "burnMultiplier=4.0\n");
            }
        } catch (Exception ignored) {
        }
    }
}
