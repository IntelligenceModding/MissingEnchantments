package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Implements the Accuracy enchantment: undoes vanilla's random per-shot spread on arrows fired
 * from an enchanted bow or crossbow, proportionally to enchantment level (fully removed at max level).
 */
@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class AccuracyHandler {
    private static final String APPLIED = "missingenchantments:accuracy_applied";

    private AccuracyHandler() {
    }

    @SubscribeEvent
    public static void onProjectileJoin(EntityJoinLevelEvent event) {
        if (!Config.ACCURACY_ENABLED.get()) {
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

        Entity owner = arrow.getOwner();
        if (owner == null) {
            return;
        }

        Holder<Enchantment> accuracy = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.ACCURACY);
        int enchantLevel = weapon.getEnchantmentLevel(accuracy);
        if (enchantLevel <= 0) {
            return;
        }

        Enchantment accuracyEnchantment = accuracy.value();
        double fraction = (double) enchantLevel / accuracyEnchantment.getMaxLevel();

        Vec3 actual = arrow.getDeltaMovement();
        double speed = actual.length();
        if (speed < 1.0E-6) {
            return;
        }

        Vec3 ideal = owner.getLookAngle().normalize();
        Vec3 corrected = actual.normalize().scale(1.0 - fraction).add(ideal.scale(fraction));
        if (corrected.lengthSqr() < 1.0E-6) {
            return;
        }

        arrow.setDeltaMovement(corrected.normalize().scale(speed));
        arrow.getPersistentData().putBoolean(APPLIED, true);
    }
}
