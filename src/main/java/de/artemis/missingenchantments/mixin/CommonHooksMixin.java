package de.artemis.missingenchantments.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import de.artemis.missingenchantments.event.MagnetHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(CommonHooks.class)
public abstract class CommonHooksMixin {
    @ModifyArg(method = "handleBlockDrops", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;popExperience(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;I)V"),
            index = 1)
    private static BlockPos missingenchantments$moveMagnetBlockExperience(BlockPos pos,
            @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) Entity breaker,
            @Local(argsOnly = true) ItemStack tool) {
        if (breaker instanceof ServerPlayer player && player.level() == level && player.isAlive()
                && !player.isSpectator() && MagnetHandler.hasMagnet(player, tool)) {
            return player.blockPosition();
        }
        return pos;
    }
}
