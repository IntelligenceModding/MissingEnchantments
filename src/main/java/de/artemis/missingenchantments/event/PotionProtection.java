package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.mixin.MobEffectInstanceAccessor;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForgeMod;

import java.util.function.BooleanSupplier;

public final class PotionProtection {
    private static final ThreadLocal<DamageSource> INSTANT_EFFECT_DAMAGE = new ThreadLocal<>();

    private PotionProtection() {
    }

    public static boolean applyInstantEffectDamage(DamageSource source, BooleanSupplier hurt) {
        DamageSource previous = INSTANT_EFFECT_DAMAGE.get();
        INSTANT_EFFECT_DAMAGE.set(source);
        try {
            return hurt.getAsBoolean();
        } finally {
            if (previous == null) {
                INSTANT_EFFECT_DAMAGE.remove();
            } else {
                INSTANT_EFFECT_DAMAGE.set(previous);
            }
        }
    }

    public static float damageProtection(LivingEntity entity, DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || (source != INSTANT_EFFECT_DAMAGE.get() && !source.is(DamageTypes.WITHER)
                        && !source.is(NeoForgeMod.POISON_DAMAGE))) {
            return 0;
        }
        return 2 * totalLevel(entity);
    }

    public static MobEffectInstance shorten(LivingEntity entity, MobEffectInstance effect) {
        if (effect.getEffect().value().getCategory() != MobEffectCategory.HARMFUL
                || effect.getEffect().value().isInstantenous() || effect.getDuration() <= 1) {
            return effect;
        }

        int reduction = Math.min(60, totalLevel(entity) * 5);
        return reduction == 0 ? effect : shorten(effect, 100 - reduction);
    }

    private static MobEffectInstance shorten(MobEffectInstance effect, int percentRemaining) {
        MobEffectInstance copy = new MobEffectInstance(effect);
        MobEffectInstanceAccessor original = (MobEffectInstanceAccessor) effect;
        MobEffectInstanceAccessor result = (MobEffectInstanceAccessor) copy;
        result.missingenchantments$setDuration(effect.mapDuration(
                duration -> Math.max(1, (int) ((long) duration * percentRemaining / 100))));
        MobEffectInstance hidden = original.missingenchantments$getHiddenEffect();
        if (hidden != null) {
            result.missingenchantments$setHiddenEffect(shorten(hidden, percentRemaining));
        }
        return copy;
    }

    private static int totalLevel(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level) || !Config.SPEC.isLoaded()
                || !Config.POTION_PROTECTION_ENABLED.get()) {
            return 0;
        }
        var enchantment = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(ModEnchantments.POTION_PROTECTION);
        int total = 0;
        for (ItemStack armor : enchantment.value().getSlotItems(entity).values()) {
            total += Math.min(armor.getEnchantmentLevel(enchantment), enchantment.value().getMaxLevel());
        }
        return total;
    }
}
