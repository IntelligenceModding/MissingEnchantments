package de.artemis.missingenchantments.mixin;

import de.artemis.missingenchantments.event.VeinMinerHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "levelEvent", at = @At("HEAD"), cancellable = true)
    private void missingenchantments$silenceExtraBreak(Player player, int type, BlockPos pos, int data, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (type != LevelEvent.PARTICLES_DESTROY_BLOCK || !VeinMinerHandler.isExtraBreak(level, player, pos)) {
            return;
        }

        // The vanilla event bundles breaking debris and sound. Only send debris for extra blocks.
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Block.stateById(data)),
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.2, 0.2, 0.2, 0.1);
        ci.cancel();
    }
}
