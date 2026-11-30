package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Shared lookup for the Silent Step enchantment, used by the mixins that suppress farmland
 * trampling, movement vibrations (and therefore Warden detection), and mob visibility range.
 */
public final class SilentStep {
    private SilentStep() {
    }

    public static boolean isActive(LivingEntity entity) {
        return level(entity) > 0;
    }

    public static double scaleVisibility(LivingEntity entity, double visibility) {
        if (!isActive(entity)) {
            return visibility;
        }
        return visibility * Config.SILENT_STEP_VISIBILITY_MULTIPLIER.get();
    }

    private static int level(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level) || !Config.SPEC.isLoaded()
                || !Config.SILENT_STEP_ENABLED.get()) {
            return 0;
        }
        var enchantment = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(ModEnchantments.SILENT_STEP);
        int total = 0;
        for (ItemStack boots : enchantment.value().getSlotItems(entity).values()) {
            total = Math.max(total, boots.getEnchantmentLevel(enchantment));
        }
        return total;
    }
}
