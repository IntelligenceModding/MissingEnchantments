package de.artemis.missingenchantments.mixin;

import de.artemis.missingenchantments.config.Config;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {

    @ModifyConstant(method = "createResultInternal", constant = {@Constant(intValue = 40, ordinal = 1), @Constant(intValue = 40, ordinal = 2)})
    private int missingenchantments$removeCostCap(int original) {
        return Config.ANVIL_IGNORE_COST_CAP.get() ? Integer.MAX_VALUE : original;
    }

    @Inject(method = "calculateIncreasedRepairCost", at = @At("HEAD"), cancellable = true)
    private static void missingenchantments$removeRepairPenalty(int oldRepairCost, CallbackInfoReturnable<Integer> cir) {
        if (Config.ANVIL_IGNORE_REPAIR_PENALTY.get()) {
            cir.setReturnValue(oldRepairCost);
        }
    }
}
