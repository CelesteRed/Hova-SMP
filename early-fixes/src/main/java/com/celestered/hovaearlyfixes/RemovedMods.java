package com.celestered.hovaearlyfixes;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

/**
 * Deletes mods that were removed from the pack. unsup only deletes files it installed itself, so jars that
 * came from an .mrpack import (or an older pack version) would otherwise stay in players' mods folders.
 * Runs before any mod is loaded, so the jars are not locked yet.
 */
final class RemovedMods {
    /** Lowercase filename prefixes of mods that are no longer part of Hova SMP. Add a prefix here when a mod is removed from the pack. */
    private static final String[] PREFIXES = {
            // 1.0.2: replaced by Sable: Ragdoll Corpse (they all grabbed death drops)
            "corpse-neoforge-", "gravestone-neoforge-", "gravestone_sable_compat-",
            // Old file names of our own jars (only the current names are in the pack)
            "hova-early-fixes-1.0.1", "hova-taskbar-fix-1.0.0", "hova-taskbar-fix-1.0.1",
            // (hova-early-fixes-1.0.0.jar from old .mrpacks is left alone: it is already loaded when this runs)
    };

    private RemovedMods() {}

    static void clean() {
        Path mods = Paths.get("mods");
        if (!Files.isDirectory(mods)) return;
        try (DirectoryStream<Path> files = Files.newDirectoryStream(mods, "*.jar")) {
            for (Path f : files) {
                String name = f.getFileName().toString().toLowerCase(Locale.ROOT);
                for (String p : PREFIXES) {
                    if (name.startsWith(p)) {
                        try {
                            Files.delete(f);
                            Log.info("Removed mod that is no longer in the pack: " + f.getFileName());
                        } catch (IOException e) {
                            Log.warn("Could not remove old mod " + f.getFileName() + ": " + e);
                        }
                        break;
                    }
                }
            }
        } catch (IOException e) {
            Log.warn("Could not scan mods folder: " + e);
        }
    }
}
