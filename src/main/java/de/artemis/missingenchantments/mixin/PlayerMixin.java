package de.artemis.missingenchantments.mixin;

import de.artemis.missingenchantments.event.SilentStep;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getMovementEmission", at = @At("RETURN"), cancellable = true)
    private void missingenchantments$silentStepQuietMovement(CallbackInfoReturnable<Entity.MovementEmission> cir) {
        // NONE is required, not just emitsEvents()==false: vanilla's own STEP vibration call site
        // ignores emitsEvents() for the common case and only the NONE short-circuit (same one
        // sneaking uses) actually prevents it from firing.
        if (cir.getReturnValue() != Entity.MovementEmission.NONE && SilentStep.isActive((Player) (Object) this)) {
            cir.setReturnValue(Entity.MovementEmission.NONE);
        }
    }
}
