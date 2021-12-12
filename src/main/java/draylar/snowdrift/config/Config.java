package draylar.snowdrift.config;

import com.google.common.collect.ImmutableSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.lang.ref.WeakReference;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class Config {
    public static ComposedConfig CONFIG;
    public static final Logger L = LogManager.getLogger("snowdrift");

    //forge's cfg refuses to function at this point, so I'll just use a better format
    private static void handleConfig(Map<String, String> cfg) {
        CONFIG = new ComposedConfig(cfg);
    }

    public static void init() {
        Map<String, String> cfg = new HashMap<>();
        ImmutableSet<? extends Entry<? extends Serializable>> entries = ImmutableSet.of(
                Entry.of("increaseChancePerChunk", 200,
                        "The chance for a snow layer to attempt to appear at a random position in a chunk every tick. 200 is 1/200 chance, or about once every 10 seconds. 20 is about every second."),
                Entry.of("decreaseChancePerChunk", 400,
                        "The chance for a snow layer to attempt to disappear at a random position in a chunk every tick. 400 is 1/400 chance, or about once every 20 seconds. 20 is about every second."),
                Entry.of("layersToKeep", 1,
                        "Number of snow layers to keep during snow decay. 8 prevents any kind of decay."),
                Entry.of("maxLayers", 8,
                        "Maximum amount of snow layers that is allowed to accumulate at one spot. 8 is the same as a single block."),
                Entry.of("layersToKeep", 1,
                        "Number of snow layers to keep during snow decay. 8 prevents any kind of decay."),
                Entry.of("smoothingRequirement", 2,
                        "Amount of snow blocks around a position that must be at least the same level of snow in order for snow to pile up."),
                Entry.of("enableBlizzard", false,
                        "Enables the Blizzard functionality - the entire Overworld (and any similar dimension) is going to be cold and snowy."),
                Entry.of("constantSnow", false,
                        "Tired of seeing the sun? Enable this for eternal snowfall.")
        );
        Path configPath;
        try {
            configPath = Paths.get("config", "snowdrift-common.toml");
        } catch (Exception e) {
            configPath = new File(".", "config/snowdrift-common.toml").toPath();
        }
        try {
            boolean changed = false;
            File configurationFile = configPath.toFile();
            if (Files.notExists(configPath) && !configPath.toFile().createNewFile()) {
                L.error("Error creating config file \"" + configurationFile + "\".");
            }
            Properties config = new Properties();
            StringBuilder content = new StringBuilder().append("#Snowdrift Configuration.\n");
            content.append("#Last generated at: ").append(new Date()).append("\n\n");
            FileInputStream input = new FileInputStream(configurationFile);
            config.load(input);
            for (Entry<?> entry : entries) {
                String key = entry.key;
                Object value = entry.value;
                Class<?> cls = entry.cls;
                if (config.containsKey(key)) {
                    Object obj = config.getProperty(key);
                    String s = String.valueOf(obj);
                    if (s.equals("")) {
                        L.error("Error processing configuration file \"" + configurationFile + "\".");
                        L.error("Expected configuration value for " + key + " to be present, found nothing. Using default value \"" + value + "\" instead.");
                        cfg.put(key, value.toString());
                    } else if (cls.equals(Integer.class)) {
                        try {
                            Integer.parseInt(s);
                            cfg.put(key, s);
                        } catch (NumberFormatException e) {
                            L.error("Error processing configuration file \"" + configurationFile + "\".");
                            L.error("Expected configuration value for " + key + " to be an integer, found \"" + s + "\". Using default value \"" + value + "\" instead.");
                            cfg.put(key, value.toString());
                        }
                    } else if (cls.equals(Short.class)) {
                        try {
                            Short.parseShort(s);
                            cfg.put(key, s);
                        } catch (NumberFormatException e) {
                            L.error("Error processing configuration file \"" + configurationFile + "\".");
                            L.error("Expected configuration value for " + key + " to be a short, found \"" + s + "\". Using default value \"" + value + "\" instead.");
                            cfg.put(key, value.toString());
                        }
                    } else if (cls.equals(Float.class)) {
                        try {
                            Float.parseFloat(s);
                            cfg.put(key, s);
                        } catch (NumberFormatException e) {
                            L.error("Error processing configuration file \"" + configurationFile + "\".");
                            L.error("Expected configuration value for " + key + " to be a float, found \"" + s + "\". Using default value \"" + value + "\" instead.");
                            cfg.put(key, value.toString());
                        }
                    } else if (cls.equals(Boolean.class)) {
                        if (!"true".equalsIgnoreCase(s) && !"false".equalsIgnoreCase(s)) {
                            L.error("Error processing configuration file \"" + configurationFile + "\".");
                            L.error("Expected configuration value for " + key + " to be a boolean, found \"" + s + "\". Using default value \"" + value + "\" instead.");
                            cfg.put(key, value.toString());
                        } else cfg.put(key, s);
                    }
                } else {
                    changed = true;
                    config.setProperty(key, value.toString());
                    cfg.put(key, value.toString());
                }
                content.append("#").append(entry.comment.get()).append("\n");
                content.append(key).append("=").append(cfg.get(key)).append("\n");
            }
            if (changed) {
                FileWriter fw = new FileWriter(configurationFile, false);
                fw.write(content.toString());
                fw.close();
            }
            handleConfig(cfg);
        } catch (IOException e) {
            L.error("Could not read/write config! Stacktrace: " + e);
        }
    }

    private static short getShort(String s, Map<String, String> cfg) {
        return Short.parseShort(cfg.get(s));
    }

    private static boolean getBool(String s, Map<String, String> cfg) {
        return Boolean.parseBoolean(cfg.get(s));
    }

    public static class ComposedConfig {
        public final short increaseChancePerChunk, decreaseChancePerChunk, layersToKeep, maxLayers, smoothingRequirement;
        public final boolean enableBlizzard, constantSnow;

        public ComposedConfig(Map<String, String> cfg) {
            increaseChancePerChunk = getShort("increaseChancePerChunk", cfg);
            decreaseChancePerChunk = getShort("decreaseChancePerChunk", cfg);
            layersToKeep = getShort("layersToKeep", cfg);
            maxLayers = getShort("maxLayers", cfg);
            smoothingRequirement = getShort("smoothingRequirement", cfg);
            enableBlizzard = getBool("enableBlizzard", cfg);
            constantSnow = getBool("constantSnow", cfg);
        }
    }

    private static class Entry<T> {
        private final String key;
        private final T value;
        private final WeakReference<String> comment;
        private final Class<T> cls;

        private Entry(String key, T value, String comment, Class<T> cls) {
            this.key = key;
            this.value = value;
            this.comment = new WeakReference<>(comment);
            this.cls = cls;
        }

        public static Entry<Integer> of(String key, int value, String comment) {
            return new Entry<>(key, value, comment, Integer.class);
        }

        public static Entry<Short> of(String key, short value, String comment) {
            return new Entry<>(key, value, comment, Short.class);
        }

        public static Entry<Float> of(String key, float value, String comment) {
            return new Entry<>(key, value, comment, Float.class);
        }

        public static Entry<Boolean> of(String key, boolean value, String comment) {
            return new Entry<>(key, value, comment, Boolean.class);
        }
    }
}
