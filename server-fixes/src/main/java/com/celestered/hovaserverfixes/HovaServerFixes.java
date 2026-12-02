package com.celestered.hovaserverfixes;

import net.neoforged.fml.common.Mod;

/** Small crash fixes for the Hova SMP server. The work is done by the mixins in {@code hova_server_fixes.mixins.json}. */
@Mod(HovaServerFixes.MOD_ID)
public final class HovaServerFixes {
    public static final String MOD_ID = "hova_server_fixes";

    public HovaServerFixes() {
        // -Dhova.verifyFixes=true loads the patched classes at startup so the log shows the fixes applied.
        if (Boolean.getBoolean("hova.verifyFixes")) {
            try {
                Class.forName("dev.ryanhcode.sable.sublevel.storage.serialization.SubLevelSerializer");
            } catch (Throwable ignored) {
                // Sable isn't installed.
            }
        }
    }
}
