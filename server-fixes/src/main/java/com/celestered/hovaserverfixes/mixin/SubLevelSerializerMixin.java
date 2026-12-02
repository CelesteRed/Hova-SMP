package com.celestered.hovaserverfixes.mixin;

import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.storage.serialization.SubLevelSerializer;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Sable 2.0.6 crashes the whole server ("Body has been removed") when an autosave serializes a sub-level whose
 * physics body was already removed. Sable Ragdolls creates and removes a ragdoll sub-level every time a player is
 * ragdolled, so on Hova this can happen at any autosave. Reading the velocity of a removed body is the only thing
 * that throws; a removed body isn't moving, so save it with zero velocity instead.
 * Upstream: https://github.com/ryanhcode/sable/issues/1438
 */
@Mixin(value = SubLevelSerializer.class, remap = false)
public abstract class SubLevelSerializerMixin {
    @Redirect(method = "serialize", require = 0, remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Ldev/ryanhcode/sable/api/physics/handle/RigidBodyHandle;getLinearVelocity(Lorg/joml/Vector3d;)Lorg/joml/Vector3d;"))
    private static Vector3d hova$safeLinearVelocity(RigidBodyHandle handle, Vector3d dest) {
        return handle.isValid() ? handle.getLinearVelocity(dest) : dest.zero();
    }

    @Redirect(method = "serialize", require = 0, remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Ldev/ryanhcode/sable/api/physics/handle/RigidBodyHandle;getAngularVelocity(Lorg/joml/Vector3d;)Lorg/joml/Vector3d;"))
    private static Vector3d hova$safeAngularVelocity(RigidBodyHandle handle, Vector3d dest) {
        return handle.isValid() ? handle.getAngularVelocity(dest) : dest.zero();
    }
}
