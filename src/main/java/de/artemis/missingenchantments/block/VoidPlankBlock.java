package de.artemis.missingenchantments.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The temporary crust the Void Walker enchantment forms over the void, mirroring vanilla
 * {@code FrostedIceBlock}'s aging/melting behavior (ages while isolated, re-melts once fully
 * aged or cut off from its neighbors) but reverting to air instead of water, since there is
 * nothing underneath to revert to. Unlike Molten Crust, it renders invisible (solid collision
 * only, like a barrier block), shows no selection/hit outline when looked at, and is replaceable
 * like grass, revealing itself only through ambient particles, since standing crust over the
 * void shouldn't visually look like a block. The {@link #INTENSE} property (set by
 * {@code VoidWalkerHandler} from the enchantment level that placed it) makes level 2's crust
 * noticeably denser and more obvious than level 1's lighter particle trail.
 */
public class VoidPlankBlock extends Block {
    public static final MapCodec<VoidPlankBlock> CODEC = simpleCodec(VoidPlankBlock::new);
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final BooleanProperty INTENSE = BooleanProperty.create("intense");
    private static final int NEIGHBORS_TO_AGE = 4;
    private static final int NEIGHBORS_TO_MELT = 2;

    @Override
    public MapCodec<VoidPlankBlock> codec() {
        return CODEC;
    }

    public VoidPlankBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(INTENSE, false));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        boolean intense = state.getValue(INTENSE);
        if (!intense && random.nextInt(3) != 0) {
            return;
        }

        int particles = intense ? 1 + random.nextInt(3) : 1;
        for (int i = 0; i < particles; i++) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 0.85 + random.nextDouble() * 0.25;
            double z = pos.getZ() + random.nextDouble();
            level.addParticle(ParticleTypes.PORTAL, x, y, z, 0.0, 0.02, 0.0);
        }
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, Mth.nextInt(level.getRandom(), 60, 120));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if ((random.nextInt(3) == 0 || this.fewerNeighboursThan(level, pos, NEIGHBORS_TO_AGE)) && this.slightlyMelt(state, level, pos)) {
            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

            for (Direction direction : Direction.values()) {
                mutable.setWithOffset(pos, direction);
                BlockState neighbor = level.getBlockState(mutable);
                if (neighbor.is(this) && !this.slightlyMelt(neighbor, level, mutable)) {
                    level.scheduleTick(mutable, this, Mth.nextInt(random, 20, 40));
                }
            }
        } else {
            level.scheduleTick(pos, this, Mth.nextInt(random, 20, 40));
        }
    }

    private boolean slightlyMelt(BlockState state, Level level, BlockPos pos) {
        int age = state.getValue(AGE);
        if (age < MAX_AGE) {
            level.setBlock(pos, state.setValue(AGE, age + 1), 2);
            return false;
        } else {
            this.melt(level, pos);
            return true;
        }
    }

    private void melt(Level level, BlockPos pos) {
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.neighborChanged(pos, Blocks.AIR, null);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, Orientation orientation, boolean isMoving) {
        if (block.defaultBlockState().is(this) && this.fewerNeighboursThan(level, pos, NEIGHBORS_TO_MELT)) {
            this.melt(level, pos);
        }

        super.neighborChanged(state, level, pos, block, orientation, isMoving);
    }

    private boolean fewerNeighboursThan(BlockGetter level, BlockPos pos, int neighborsRequired) {
        int count = 0;
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

        for (Direction direction : Direction.values()) {
            mutable.setWithOffset(pos, direction);
            if (level.getBlockState(mutable).is(this) && ++count >= neighborsRequired) {
                return false;
            }
        }

        return true;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, INTENSE);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return ItemStack.EMPTY;
    }
}
