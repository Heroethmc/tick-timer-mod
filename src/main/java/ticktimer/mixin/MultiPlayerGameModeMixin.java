package ticktimer.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;

import ticktimer.TickTimerMod;

/** Only observes: the game calls this once a spear attack passed its charge check. */
@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
	@Inject(method = "piercingAttack", at = @At("HEAD"))
	private void ticktimer$onSpearAttack(CallbackInfo info) {
		TickTimerMod.onSpearAttack();
	}
}
