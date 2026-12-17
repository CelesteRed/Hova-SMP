package com.celestered.hovaserverfixes.mixin;

import java.util.ArrayList;
import java.util.List;

import com.celestered.hovaserverfixes.PackVersion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the pack version label as NeoForge's first "above copyright" line while Cosmiq is installed. FancyMenu stops
 * the title screen from drawing these lines (CosmiqTitleJoinMixin draws the label instead), but Cosmiq reserves room
 * for them when it lays out its menu, so the label's spot right above the Mojang copyright stays free.
 */
@Mixin(targets = "net.neoforged.neoforge.internal.BrandingControl", remap = false)
public abstract class PackVersionBrandingMixin {
    @Shadow private static List<String> overCopyrightBrandings;

    @Inject(method = "computeOverCopyrightBrandings", at = @At("TAIL"), require = 0, remap = false)
    private static void hova$addPackVersion(CallbackInfo ci) {
        String label = PackVersion.cosmiqMenuLabel();
        if (label == null || overCopyrightBrandings == null || overCopyrightBrandings.contains(label)) return;
        List<String> lines = new ArrayList<>(overCopyrightBrandings.size() + 1);
        lines.add(label); // index 0 sits right above the copyright line
        lines.addAll(overCopyrightBrandings);
        overCopyrightBrandings = List.copyOf(lines);
    }
}
