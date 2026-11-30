package de.artemis.missingenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.artemis.missingenchantments.event.PotionProtection;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.world.effect.HealOrHarmMobEffect")
public abstract class HealOrHarmMobEffectMixin {
    @WrapOperation(method = {"applyEffectTick", "applyInstantenousEffect"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean missingenchantments$protectAgainstInstantDamage(LivingEntity target, DamageSource source,
            float damage, Operation<Boolean> original) {
        if (((MobEffect) (Object) this).getCategory() == MobEffectCategory.HARMFUL) {
            return PotionProtection.applyInstantEffectDamage(source, () -> original.call(target, source, damage));
        }
        return original.call(target, source, damage);
    }
}
