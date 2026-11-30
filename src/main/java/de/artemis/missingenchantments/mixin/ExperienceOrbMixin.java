package de.artemis.missingenchantments.mixin;

import de.artemis.missingenchantments.event.RestorationHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {

    @Inject(method = "repairPlayerItems", at = @At("HEAD"), cancellable = true)
    private void missingenchantments$repairAllWithRestoration(ServerPlayer player, int value, CallbackInfoReturnable<Integer> cir) {
        if (RestorationHandler.tryRepairAll(player, value)) {
            cir.setReturnValue(0);
        }
    }
}
