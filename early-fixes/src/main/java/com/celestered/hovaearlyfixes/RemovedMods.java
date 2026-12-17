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
            // 1.0.2: replaced by Sable: Ragdoll Corpse (they all grabbed death drops). GraveStone and its Sable patch came
            // back in 1.0.11; the pack saves them as gravestone-mod-neoforge-*.jar and gravestone-sable-compat-*.jar so
            // these prefixes (also in every older copy of this jar) never match them.
            "corpse-neoforge-", "gravestone-neoforge-", "gravestone_sable_compat-",
            // Old file names of our own jars (only the current names are in the pack)
            "hova-early-fixes-1.0.1", "hova-taskbar-fix-1.0.0", "hova-taskbar-fix-1.0.1",
            // hova-early-fixes-1.0.0.jar (old .mrpacks) is in config/hova/obsolete-mods.txt. It is loaded when this
            // runs, so Windows may refuse to delete it; that's fine, this jar always restarts the game before it does.
    };

    private RemovedMods() {}

    /**
     * Exact file names of every jar the pack shipped at some point and no longer does (old versions included),
     * kept up to date by tools/pack_tool.py. Catches leftovers from importing an older .mrpack, such as a second
     * copy of a mod at its old version, which would stop the game with a duplicate-mod error.
     */
    private static final String OBSOLETE_LIST = "config/hova/obsolete-mods.txt";

    static void clean() {
        Path mods = Paths.get("mods");
        if (!Files.isDirectory(mods)) return;
        java.util.Set<String> obsolete = new java.util.HashSet<>();
        try {
            for (String line : Files.readAllLines(Paths.get(OBSOLETE_LIST))) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) obsolete.add(line.toLowerCase(Locale.ROOT));
            }
        } catch (IOException e) {
            // no list yet (first launch before the updater ran): prefixes only
        }
        try (DirectoryStream<Path> files = Files.newDirectoryStream(mods, "*.jar")) {
            for (Path f : files) {
                String name = f.getFileName().toString().toLowerCase(Locale.ROOT);
                boolean listed = obsolete.contains(name);
                for (String p : PREFIXES) {
                    if (listed || name.startsWith(p)) {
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
