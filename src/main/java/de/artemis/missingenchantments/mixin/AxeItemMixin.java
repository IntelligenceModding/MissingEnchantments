package de.artemis.missingenchantments.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import de.artemis.missingenchantments.event.LumberjackHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AxeItem.class)
public abstract class AxeItemMixin {
    @WrapWithCondition(method = "evaluateNewBlockState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private boolean missingenchantments$playOnlyFirstStripSound(Level level, Player player, BlockPos pos,
            SoundEvent sound, SoundSource source, float volume, float pitch) {
        return sound != SoundEvents.AXE_STRIP || !LumberjackHandler.isStrippingExtra();
    }
}
