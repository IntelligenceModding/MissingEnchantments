package de.artemis.missingenchantments.mixin;

import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PiglinAi.class)
public abstract class PiglinAiMixin {
    @Inject(method = "isWearingSafeArmor", at = @At("RETURN"), cancellable = true)
    private static void missingenchantments$foolsGold(LivingEntity livingEntity, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() || !Config.FOOLS_GOLD_ENABLED.get()
                || !(livingEntity.level() instanceof ServerLevel level)) {
            return;
        }

        var enchantment = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.FOOLS_GOLD);
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            if (!slot.isArmor()) {
                continue;
            }
            ItemStack stack = livingEntity.getItemBySlot(slot);
            if (stack.getEnchantmentLevel(enchantment) > 0) {
                cir.setReturnValue(true);
                return;
            }
        }
    }
}
