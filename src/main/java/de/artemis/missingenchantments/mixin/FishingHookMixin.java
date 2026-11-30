package de.artemis.missingenchantments.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.fishing.FishingCast;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin implements FishingCast {
    @Shadow
    private int nibble;
    @Shadow
    private Entity hookedIn;

    @Unique
    private InteractionHand missingenchantments$castHand;
    @Unique
    private ItemStack missingenchantments$castRod = ItemStack.EMPTY;
    @Unique
    private boolean missingenchantments$attemptedReel;

    @Override
    public void missingenchantments$rememberCast(InteractionHand hand, ItemStack rod) {
        missingenchantments$castHand = hand;
        missingenchantments$castRod = rod;
    }

    @Inject(method = "catchingFish", at = @At("RETURN"))
    private void missingenchantments$autoReelOnBite(CallbackInfo ci) {
        if (nibble <= 0) {
            missingenchantments$attemptedReel = false;
            return;
        }
        FishingHook hook = (FishingHook) (Object) this;
        ItemStack rod = missingenchantments$castRod;
        if (missingenchantments$attemptedReel || rod.isEmpty() || hook.getHookedIn() != null
                || !(hook.getPlayerOwner() instanceof ServerPlayer player) || player.fishing != hook
                || player.getItemInHand(missingenchantments$castHand) != rod) {
            return;
        }

        var enchantment = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(ModEnchantments.AUTO_REEL);
        if (rod.getEnchantmentLevel(enchantment) <= 0) {
            return;
        }
        missingenchantments$attemptedReel = true;
        if (player.gameMode.useItem(player, player.serverLevel(), rod, missingenchantments$castHand).consumesAction()
                && hook.isRemoved()) {
            player.swing(missingenchantments$castHand, true);
        }
    }

    @ModifyArg(method = "retrieve", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ExperienceOrb;<init>(Lnet/minecraft/world/level/Level;DDDI)V"),
            index = 4)
    private int missingenchantments$boostFishingExperience(int experience, @Local(argsOnly = true) ItemStack rod) {
        if (!(((FishingHook) (Object) this).level() instanceof ServerLevel level)) {
            return experience;
        }
        var enchantment = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(ModEnchantments.EXPERIENCE_BOOST);
        int enchantmentLevel = rod.getEnchantmentLevel(enchantment);
        if (enchantmentLevel <= 0) {
            return experience;
        }

        // Fishing spawns its own XP orbs, so apply the same multiplier used for mining.
        MutableFloat boosted = new MutableFloat(experience);
        enchantment.value().modifyBlockExperience(level, enchantmentLevel, rod, boosted);
        return boosted.intValue();
    }

    @Inject(method = "retrieve", at = @At("HEAD"))
    private void missingenchantments$pickpocketOnRetrieve(ItemStack rod, CallbackInfoReturnable<Integer> cir) {
        if (!Config.PICKPOCKET_ENABLED.get() || !(hookedIn instanceof LivingEntity target)) {
            return;
        }
        FishingHook hook = (FishingHook) (Object) this;
        if (!(hook.level() instanceof ServerLevel level) || !(hook.getPlayerOwner() instanceof ServerPlayer player)) {
            return;
        }

        var enchantment = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(ModEnchantments.PICKPOCKET);
        if (rod.getEnchantmentLevel(enchantment) <= 0) {
            return;
        }

        ItemStack stolen = missingenchantments$takeHeldItem(target);
        if (stolen.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(stolen)) {
            player.drop(stolen, false);
        }
    }

    @Unique
    private static ItemStack missingenchantments$takeHeldItem(LivingEntity target) {
        ItemStack mainHand = target.getMainHandItem();
        if (!mainHand.isEmpty()) {
            ItemStack stolen = mainHand.copy();
            target.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            return stolen;
        }
        ItemStack offHand = target.getOffhandItem();
        if (!offHand.isEmpty()) {
            ItemStack stolen = offHand.copy();
            target.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            return stolen;
        }
        return ItemStack.EMPTY;
    }
}
