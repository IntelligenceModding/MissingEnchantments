package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Implements the Velocity enchantment: scales up an arrow's launch speed when it was fired from
 * a bow or crossbow enchanted with it, so the arrow both flies farther and gets there faster
 * instead of just hanging in the air longer.
 */
@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class VelocityHandler {
    private static final String APPLIED = "missingenchantments:velocity_applied";

    private VelocityHandler() {
    }

    @SubscribeEvent
    public static void onProjectileJoin(EntityJoinLevelEvent event) {
        if (!Config.VELOCITY_ENABLED.get()) {
            return;
        }
        if (event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof AbstractArrow arrow) || arrow.getPersistentData().getBooleanOr(APPLIED, false)) {
            return;
        }

        ItemStack weapon = arrow.getWeaponItem();
        if (weapon == null || weapon.isEmpty()) {
            return;
        }

        Holder<Enchantment> velocity = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.VELOCITY);
        int enchantLevel = weapon.getEnchantmentLevel(velocity);
        if (enchantLevel <= 0) {
            return;
        }

        double factor = 1.0 + enchantLevel * Config.VELOCITY_SPEED_BONUS_PER_LEVEL.get();
        arrow.setDeltaMovement(arrow.getDeltaMovement().scale(factor));
        arrow.getPersistentData().putBoolean(APPLIED, true);
    }
}
