package de.artemis.missingenchantments.mixin;

import de.artemis.missingenchantments.world.NaturalTrees;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {
    @Inject(method = "setBlockState", at = @At("RETURN"))
    private void missingenchantments$forgetReplacedTreeBlock(BlockPos pos, BlockState state, boolean moving,
            CallbackInfoReturnable<BlockState> cir) {
        BlockState previous = cir.getReturnValue();
        if (previous != null && previous.getBlock() != state.getBlock() && NaturalTrees.isTreeBlock(previous)) {
            NaturalTrees.remove((LevelChunk) (Object) this, pos);
        }
    }
}
