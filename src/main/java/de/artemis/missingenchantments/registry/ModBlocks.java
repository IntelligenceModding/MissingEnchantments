package de.artemis.missingenchantments.registry;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.block.MoltenCrustBlock;
import de.artemis.missingenchantments.block.VoidPlankBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MissingEnchantments.MOD_ID);

    public static final DeferredHolder<Block, MoltenCrustBlock> MOLTEN_CRUST = BLOCKS.register("molten_crust",
            () -> new MoltenCrustBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NETHER)
                    .sound(SoundType.BASALT)
                    .strength(0.5F)
                    .lightLevel(state -> 3)
                    .noLootTable()));

    public static final DeferredHolder<Block, VoidPlankBlock> VOID_PLANK = BLOCKS.register("void_plank",
            () -> new VoidPlankBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .sound(SoundType.GLASS)
                    .strength(0.3F)
                    .noOcclusion()
                    .isValidSpawn((state, getter, pos, type) -> false)
                    .isRedstoneConductor((state, getter, pos) -> false)
                    .isSuffocating((state, getter, pos) -> false)
                    .isViewBlocking((state, getter, pos) -> false)
                    .replaceable()
                    .noLootTable()));

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
