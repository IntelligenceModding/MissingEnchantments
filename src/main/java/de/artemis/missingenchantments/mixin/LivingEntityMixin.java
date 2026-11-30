package de.artemis.missingenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.event.MagnetHandler;
import de.artemis.missingenchantments.event.PotionProtection;
import de.artemis.missingenchantments.event.SilentStep;
import de.artemis.missingenchantments.event.WideGuard;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique
    @Nullable
    private ServerPlayer missingenchantments$magnetKiller;

    @ModifyVariable(method = "checkTotemDeathProtection", at = @At(value = "LOAD", ordinal = 0), index = 2)
    private ItemStack missingenchantments$tryInventoryTotem(@Nullable ItemStack usedTotem,
            @Local(argsOnly = true) DamageSource source) {
        if (usedTotem != null || !Config.DEATH_WARD_ENABLED.get() || !((Object) this instanceof ServerPlayer player)) {
            return usedTotem;
        }

        var enchantment = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(ModEnchantments.DEATH_WARD);
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.items.size(); slot++) {
            if (slot == inventory.selected) {
                continue;
            }
            ItemStack stack = inventory.getItem(slot);
            if (!stack.is(Items.TOTEM_OF_UNDYING) || stack.getEnchantmentLevel(enchantment) <= 0) {
                continue;
            }
            // NeoForge's totem hook requires a hand, so supply a fallback and the actual inventory stack.
            if (CommonHooks.onLivingUseTotem(player, source, stack, InteractionHand.MAIN_HAND)
                    && inventory.getItem(slot) == stack && stack.is(Items.TOTEM_OF_UNDYING)) {
                return inventory.removeItem(slot, 1);
            }
        }
        return null;
    }

    @WrapOperation(method = "isDamageSourceBlocked", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/phys/Vec3;dot(Lnet/minecraft/world/phys/Vec3;)D"))
    private double missingenchantments$widenShieldAngle(Vec3 towardsDefender, Vec3 facing, Operation<Double> original) {
        double vanilla = original.call(towardsDefender, facing);
        if (vanilla >= 0 && WideGuard.coversOutsideVanillaArc((LivingEntity) (Object) this, towardsDefender.scale(-1))) {
            return -1;
        }
        return vanilla;
    }

    @ModifyVariable(method = {
            "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            "forceAddEffect"
    }, at = @At("HEAD"), argsOnly = true)
    private MobEffectInstance missingenchantments$shortenHarmfulEffect(MobEffectInstance effect) {
        return PotionProtection.shorten((LivingEntity) (Object) this, effect);
    }

    @WrapOperation(method = "getDamageAfterMagicAbsorb", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getDamageProtection(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)F"))
    private float missingenchantments$addPotionProtection(ServerLevel level, LivingEntity target, DamageSource source,
            Operation<Float> original) {
        return original.call(level, target, source) + PotionProtection.damageProtection(target, source);
    }

    @WrapMethod(method = "dropAllDeathLoot")
    private void missingenchantments$rememberMagnetKiller(ServerLevel level, DamageSource source, Operation<Void> original) {
        ServerPlayer previous = missingenchantments$magnetKiller;
        missingenchantments$magnetKiller = MagnetHandler.getMagnetKiller(source);
        try {
            original.call(level, source);
        } finally {
            missingenchantments$magnetKiller = previous;
        }
    }

    @Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
    private void missingenchantments$silentStepVisibility(@Nullable Entity lookingEntity, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(SilentStep.scaleVisibility((LivingEntity) (Object) this, cir.getReturnValue()));
    }

    @ModifyArg(method = "dropExperience", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"),
            index = 1)
    private Vec3 missingenchantments$moveMagnetMobExperience(Vec3 pos) {
        ServerPlayer player = missingenchantments$magnetKiller;
        if (player != null && player.level() == ((LivingEntity) (Object) this).level()
                && player.isAlive() && !player.isSpectator()) {
            return player.position();
        }
        return pos;
    }
}
