package com.celestered.hovaserverfixes.mixin;

import com.hypherionmc.craterlib.api.events.server.CraterCommandEvent;
import com.hypherionmc.craterlib.api.game.world.entity.player.CraterPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Simple Discord Link posts EVERY player's commands to Discord when broadcastCommands is on (/home, /tpa, /msg...).
 * Hova wants #admincraft to show only what admins run, so drop commands from players below op level 2.
 * Commands with no player (server console, panel, Discord !commands) still go through: those are admins.
 * /say, /me and /tellraw are left alone because SDLink relays them as chat, not as command logs.
 */
@Pseudo
@Mixin(targets = "com.hypherionmc.sdlink.server.ServerEvents", remap = false)
public abstract class SdlinkCommandFilterMixin {
    @Inject(method = "commandEvent", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void hova$onlyAdminCommands(CraterCommandEvent event, CallbackInfo ci) {
        CraterPlayer player = event.getPlayer();
        if (player == null) return;
        String cmd = event.getCommandString();
        if (cmd != null) {
            String name = cmd.startsWith("/") ? cmd.substring(1) : cmd;
            int space = name.indexOf(' ');
            if (space >= 0) name = name.substring(0, space);
            if (name.equalsIgnoreCase("say") || name.equalsIgnoreCase("me") || name.equalsIgnoreCase("tellraw")) return;
        }
        if (!hova$isAdmin(player)) ci.cancel();
    }

    private static boolean hova$isAdmin(CraterPlayer player) {
        try {
            Object mc = player.unwrapInternal(); // net.minecraft.server.level.ServerPlayer (Mojang names at runtime)
            return (boolean) mc.getClass().getMethod("hasPermissions", int.class).invoke(mc, 2);
        } catch (Throwable t) {
            return false; // unknown: don't leak a player's command
        }
    }
}
