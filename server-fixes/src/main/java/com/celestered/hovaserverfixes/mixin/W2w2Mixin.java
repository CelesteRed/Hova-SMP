package com.celestered.hovaserverfixes.mixin;

import net.blay09.mods.waystones.api.event.WaystoneActivatedEvent;
import net.blay09.mods.waystones.api.event.WaystoneUpdatedEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Turns off "Xaero's Minimap & World Map - Waystones Compatibility" (w2w2) on the server.
 * It sends a Xaero waypoint for a waystone to EVERY online player whenever any waystone is placed or renamed
 * (onWaystoneUpdated), so everyone's map shows everyone's waystones. It also makes waypoints when a player
 * activates a waystone (onWaystoneActivated), which Hova doesn't want either.
 * The mod stays installed because its network channel is required: removing it would kick every player who
 * still has it until they relaunch. With both handlers cancelled the server never sends its packet.
 */
@Pseudo
@Mixin(targets = "fr.shoqapik.w2w2.W2w2Mod", remap = false)
public abstract class W2w2Mixin {
    @Inject(method = "onWaystoneUpdated", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void hova$noBroadcast(WaystoneUpdatedEvent event, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "onWaystoneActivated", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void hova$noActivationWaypoint(WaystoneActivatedEvent event, CallbackInfo ci) {
        ci.cancel();
    }
}
