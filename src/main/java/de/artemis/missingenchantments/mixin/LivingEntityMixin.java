package de.artemis.missingenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.event.MagnetHandler;
import de.artemis.missingenchantments.event.PotionProtection;
import de.artemis.missingenchantments.event.SilentStep;
import de.artemis.missingenchantments.event.WideGuard;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.world.level.gameevent.GameEvent;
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

    @WrapMethod(method = "checkTotemDeathProtection")
    private boolean missingenchantments$tryInventoryTotem(DamageSource source, Operation<Boolean> original) {
        if (original.call(source)) {
            return true;
        }
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !Config.DEATH_WARD_ENABLED.get()
                || !((Object) this instanceof ServerPlayer player)) {
            return false;
        }

        var enchantment = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.DEATH_WARD);
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
            if (slot == inventory.getSelectedSlot()) {
                continue;
            }
            ItemStack stack = inventory.getItem(slot);
            DeathProtection protection = stack.get(DataComponents.DEATH_PROTECTION);
            if (protection == null || !stack.is(Items.TOTEM_OF_UNDYING) || stack.getEnchantmentLevel(enchantment) <= 0) {
                continue;
            }
            // NeoForge's totem hook requires a hand, so supply a fallback and the actual inventory stack.
            if (CommonHooks.onLivingUseTotem(player, source, stack, InteractionHand.MAIN_HAND)
                    && inventory.getItem(slot) == stack && !stack.isEmpty()) {
                ItemStack usedTotem = inventory.removeItem(slot, 1);
                player.awardStat(Stats.ITEM_USED.get(usedTotem.getItem()));
                CriteriaTriggers.USED_TOTEM.trigger(player, usedTotem);
                usedTotem.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
                player.setHealth(1.0F);
                protection.applyEffects(usedTotem, player);
                player.level().broadcastEntityEvent(player, (byte) 35);
                return true;
            }
        }
        return false;
    }

    @WrapOperation(method = "applyItemBlocking", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/BlocksAttacks;resolveBlockedDamage(Lnet/minecraft/world/damagesource/DamageSource;FD)F"))
    private float missingenchantments$widenShieldAngle(BlocksAttacks blocking, DamageSource source, float damage,
            double angle, Operation<Float> original) {
        LivingEntity defender = (LivingEntity) (Object) this;
        Vec3 sourcePos = source.getSourcePosition();
        if (angle >= Math.PI / 2 && sourcePos != null
                && WideGuard.coversOutsideVanillaArc(defender, sourcePos.subtract(defender.position()))) {
            angle = 0;
        }
        return original.call(blocking, source, damage, angle);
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
