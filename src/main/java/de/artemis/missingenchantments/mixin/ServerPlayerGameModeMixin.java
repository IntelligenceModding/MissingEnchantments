package de.artemis.missingenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import de.artemis.missingenchantments.event.VeinMinerHandler;
import de.artemis.missingenchantments.event.LumberjackHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
    @Shadow @Final protected ServerPlayer player;

    @WrapMethod(method = "destroyBlock")
    private boolean missingenchantments$scopeBreakSounds(BlockPos pos, Operation<Boolean> original) {
        return VeinMinerHandler.breakWithEnchantments(player, pos,
                () -> LumberjackHandler.fellTree(player, pos, () -> original.call(pos)));
    }

    @WrapMethod(method = "useItemOn")
    private InteractionResult missingenchantments$stripNaturalTree(ServerPlayer player, Level level, ItemStack stack,
            InteractionHand hand, BlockHitResult hit, Operation<InteractionResult> original) {
        if (level instanceof ServerLevel serverLevel) {
            return LumberjackHandler.stripTree(player, serverLevel, stack, hand, hit,
                    () -> original.call(player, level, stack, hand, hit));
        }
        return original.call(player, level, stack, hand, hit);
    }
}
