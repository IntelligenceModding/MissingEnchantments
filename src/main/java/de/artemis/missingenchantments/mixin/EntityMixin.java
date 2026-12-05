package de.artemis.missingenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.artemis.missingenchantments.event.SilentStep;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "canTrample", at = @At("HEAD"), cancellable = true)
    private void missingenchantments$silentStepNoTrample(ServerLevel level, BlockState state, BlockPos pos, double fallDistance,
            CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LivingEntity living && SilentStep.isActive(living)) {
            cir.setReturnValue(false);
        }
    }

    // Vanilla fires this landing vibration unconditionally, even while sneaking, so it needs its
    // own suppression separate from the STEP vibration handled via Player#getMovementEmission.
    @WrapOperation(method = "checkFallDamage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V"))
    private void missingenchantments$silentStepNoLandingVibration(Level level, Holder<GameEvent> event, Vec3 pos,
            GameEvent.Context context, Operation<Void> original) {
        if ((Object) this instanceof LivingEntity living && SilentStep.isActive(living)) {
            return;
        }
        original.call(level, event, pos, context);
    }
}
