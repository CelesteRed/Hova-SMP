package com.celestered.hovaserverfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * FTB Chunks binds "Open Map" to M by default, the same key as Xaero's World Map, so one press opened both.
 * Make it unbound by default (-1). Players open the claim map from the FTB button in their inventory, or bind a key.
 * Client-only class: on the server this mixin never applies.
 */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbchunks.client.FTBChunksClient", remap = false)
public abstract class FtbChunksKeyMixin {
    @ModifyConstant(method = "registerKeys", constant = @Constant(intValue = 77), require = 0, remap = false)
    private int hova$unbindMapKey(int original) {
        return -1;
    }
}
