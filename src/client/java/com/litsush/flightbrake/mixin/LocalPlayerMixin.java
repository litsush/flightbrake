package com.litsush.flightbrake.mixin;

import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * While creative-flying, brakes hard along any axis (forward/back, left/right,
 * up/down) that has no movement key held. Axes with input are left to vanilla.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** Extra velocity multiplier per tick on an idle axis, on top of vanilla drag (0.91 horizontal, 0.6 vertical). Lower = faster stop. */
	private static final double BRAKE = 0.5;

	@Shadow public ClientInput input;

	@Inject(method = "aiStep", at = @At("TAIL"))
	private void flightbrake$brake(CallbackInfo ci) {
		LocalPlayer self = (LocalPlayer) (Object) this;
		if (!self.getAbilities().flying || self.isPassenger()) return;

		Input keys = input.keyPresses;
		boolean forwardAxis = keys.forward() != keys.backward();
		boolean strafeAxis = keys.left() != keys.right();
		boolean verticalAxis = keys.jump() != keys.shift();
		if (forwardAxis && strafeAxis && verticalAxis) return;

		Vec3 v = self.getDeltaMovement();
		double yaw = Math.toRadians(self.getYRot());
		double fx = -Math.sin(yaw), fz = Math.cos(yaw);   // facing direction
		double sx = fz, sz = -fx;                         // perpendicular (strafe) direction

		double forward = v.x * fx + v.z * fz;
		double strafe = v.x * sx + v.z * sz;
		double vertical = v.y;
		if (!forwardAxis) forward *= BRAKE;
		if (!strafeAxis) strafe *= BRAKE;
		if (!verticalAxis) vertical *= BRAKE;

		self.setDeltaMovement(forward * fx + strafe * sx, vertical, forward * fz + strafe * sz);
	}
}
