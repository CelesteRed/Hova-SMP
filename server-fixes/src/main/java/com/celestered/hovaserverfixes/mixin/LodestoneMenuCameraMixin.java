package com.celestered.hovaserverfixes.mixin;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cosmiq renders the player preview on its menus (title screen, onboarding) with a camera event while no world is
 * loaded. Lodestone's screenshake handler assumes a world and threw a NullPointerException every frame, which broke
 * the preview and filled the log. There is no screenshake without a world, so skip it then.
 */
@Pseudo
@Mixin(targets = "team.lodestar.lodestone.handlers.ScreenshakeHandler", remap = false)
public abstract class LodestoneMenuCameraMixin {
    @Inject(method = "computeAngles", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void hova$noWorldNoShake(ViewportEvent.ComputeCameraAngles event, CallbackInfo ci) {
        if (Minecraft.getInstance().level == null) ci.cancel();
    }
}
