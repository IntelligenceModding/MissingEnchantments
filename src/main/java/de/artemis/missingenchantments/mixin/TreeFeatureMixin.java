package de.artemis.missingenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.artemis.missingenchantments.world.NaturalTrees;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;

@Mixin(TreeFeature.class)
public abstract class TreeFeatureMixin {
    @WrapOperation(method = "place", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/level/levelgen/feature/TreeFeature;doPlace(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Lnet/minecraft/world/level/levelgen/feature/foliageplacers/FoliagePlacer$FoliageSetter;Lnet/minecraft/world/level/levelgen/feature/configurations/TreeConfiguration;)Z"))
    private boolean missingenchantments$recordGeneratedTree(TreeFeature feature, WorldGenLevel level,
            RandomSource random, BlockPos origin, BiConsumer<BlockPos, BlockState> roots,
            BiConsumer<BlockPos, BlockState> trunk, FoliagePlacer.FoliageSetter leaves,
            TreeConfiguration config, Operation<Boolean> original) {
        if (!(level instanceof WorldGenRegion region)) {
            return original.call(feature, level, random, origin, roots, trunk, leaves, config);
        }

        Set<BlockPos> placed = new HashSet<>();
        FoliagePlacer.FoliageSetter trackedLeaves = new FoliagePlacer.FoliageSetter() {
            @Override
            public void set(BlockPos pos, BlockState state) {
                trackPlacement(level, placed, leaves::set, pos, state);
            }

            @Override
            public boolean isSet(BlockPos pos) {
                return leaves.isSet(pos);
            }
        };
        boolean generated = original.call(feature, level, random, origin,
                (BiConsumer<BlockPos, BlockState>) (pos, state) -> trackPlacement(level, placed, roots, pos, state),
                (BiConsumer<BlockPos, BlockState>) (pos, state) -> trackPlacement(level, placed, trunk, pos, state),
                trackedLeaves, config);
        if (generated && !placed.isEmpty()) {
            UUID tree = UUID.randomUUID();
            for (BlockPos pos : placed) {
                NaturalTrees.record(region.getChunk(pos), pos, tree);
            }
        }
        return generated;
    }

    private static void trackPlacement(WorldGenLevel level, Set<BlockPos> placed,
            BiConsumer<BlockPos, BlockState> setter, BlockPos pos, BlockState state) {
        BlockState before = level.getBlockState(pos);
        setter.accept(pos, state);
        if (before != state && NaturalTrees.isTreeBlock(state) && level.getBlockState(pos) == state) {
            placed.add(pos.immutable());
        }
    }
}
