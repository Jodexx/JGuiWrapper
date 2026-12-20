package com.jodexindustries.jguiwrapper.common.nms;

import com.jodexindustries.jguiwrapper.paper.api.nms.NMSWrapper;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public class NMSMatcher {

    /**
     * A map that stores NMS version names for newer Minecraft versions starting from 1.20.5.
     */
    private static final Map<String, String> VERSIONS = new HashMap<>();
    private static final Map<String, String> LEGACY_ALIASES = new HashMap<>();

    static {
        LEGACY_ALIASES.put("1_19_R1", "1_18_R2");
        LEGACY_ALIASES.put("1_19_R2", "1_18_R2");
        LEGACY_ALIASES.put("1_20_R1", "1_19_R3");
        LEGACY_ALIASES.put("1_20_R3", "1_20_R2");

        VERSIONS.put("1.20.5", "1_20_R4");
        VERSIONS.put("1.20.6", "1_20_R4");
        VERSIONS.put("1.21", "1_21_R1");
        VERSIONS.put("1.21.1", "1_21_R1");
        VERSIONS.put("1.21.2", "1_21_R1");
        VERSIONS.put("1.21.3", "1_21_R1");
        VERSIONS.put("1.21.4", "1_21_R1");
        VERSIONS.put("1.21.5", "1_21_R1");
        VERSIONS.put("1.21.6", "1_21_R1");
        VERSIONS.put("1.21.7", "1_21_R1");
        VERSIONS.put("1.21.8", "1_21_R1");
        VERSIONS.put("1.21.9", "1_21_R6");
        VERSIONS.put("1.21.10", "1_21_R6");
        VERSIONS.put("1.21.11", "1_21_R6"); // actually R7
        VERSIONS.put("26.1", "1_21_R6");
    }

    private static final String NEWEST_VERSION = "1_21_R6";

    private static boolean initialized = false;
    private static NMSWrapper wrapper;

    public static NMSWrapper getWrapper(
            Plugin plugin,
            boolean log
    ) throws JGuiWrapperVersionException {
        if (!initialized) {
            initialized = true;
            return wrapper = initWrapper(plugin, log);
        }

        if (wrapper == null) {
            throw new JGuiWrapperVersionException(
                    "The previous attempt to initialize the version wrapper failed. " +
                            "This could be because this server version is not supported or " +
                            "because an error occurred during initialization."
            );
        }

        return wrapper;
    }

    private static NMSWrapper initWrapper(
            Plugin plugin,
            boolean log
    ) throws JGuiWrapperVersionException {
        String craftBukkitPackage = Bukkit.getServer().getClass().getPackage().getName();

        String version = craftBukkitPackage.contains(".v")
                ? LEGACY_ALIASES.getOrDefault(craftBukkitPackage.split("\\.")[3].substring(1), craftBukkitPackage.split("\\.")[3].substring(1))
                : VERSIONS.getOrDefault(Bukkit.getBukkitVersion().split("-")[0], NEWEST_VERSION);

        String className = "com.jodexindustries.jguiwrapper.paper.nms.Wrapper" + version;

        if (log) {
            plugin.getLogger().info("Using " + version + " NMS");
        }

        try {
            return (NMSWrapper) Class.forName(className).getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException e) {
            throw new JGuiWrapperVersionException(
                    "JGuiWrapper does not support the server version \"" + version + "\"", e
            );
        } catch (IllegalAccessException | InstantiationException | NoSuchMethodException |
                 NoClassDefFoundError | InvocationTargetException e) {
            throw new JGuiWrapperVersionException(
                    "Failed to load support for server version " + version, e
            );
        }
    }
}
