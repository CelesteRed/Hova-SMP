package com.celestered.hovaserverfixes;

import java.nio.file.Files;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

/**
 * The "Hova SMP v&lt;version&gt;" label for Cosmiq's title screen. Without Cosmiq the FancyMenu layout draws this label,
 * so this returns null then. The version comes from config/hova/pack-version.txt, which tools/pack_tool.py keeps equal
 * to pack.toml's version (the updater installs it with the rest of the pack).
 */
public final class PackVersion {
    private static String label;

    private PackVersion() {}

    public static String cosmiqMenuLabel() {
        if (!ModList.get().isLoaded("cosmiq")) return null;
        if (label == null) {
            String version = "?";
            try {
                version = Files.readString(FMLPaths.CONFIGDIR.get().resolve("hova").resolve("pack-version.txt")).trim();
            } catch (Exception ignored) {
                // file missing: still show the label rather than nothing
            }
            label = "Hova SMP v" + version;
        }
        return label;
    }
}
