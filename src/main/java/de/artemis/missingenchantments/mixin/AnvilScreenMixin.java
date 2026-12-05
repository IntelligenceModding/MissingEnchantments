package de.artemis.missingenchantments.mixin;

import de.artemis.missingenchantments.config.Config;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin {
    @ModifyConstant(method = "extractLabels", constant = @Constant(intValue = 40))
    private int missingenchantments$showUncappedCost(int original) {
        return Config.SPEC.isLoaded() && Config.ANVIL_IGNORE_COST_CAP.get() ? Integer.MAX_VALUE : original;
    }
}
