package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModBlockTags;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

import javax.annotation.Nullable;

/**
 * Implements the Auto Smelt enchantment: replaces block drops with their smelted result when a
 * furnace smelting recipe exists for them. Works with any block, vanilla or modded, because the
 * applicable recipe is looked up dynamically via the recipe manager rather than a hardcoded list.
 */
@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class AutoSmeltHandler {

    private AutoSmeltHandler() {
    }

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!Config.AUTO_SMELT_ENABLED.get()) {
            return;
        }

        ItemStack tool = event.getTool();
        if (tool.isEmpty() || event.getState().is(ModBlockTags.AUTO_SMELT_BLACKLIST)) {
            return;
        }

        ServerLevel level = event.getLevel();
        Holder<Enchantment> autoSmelt = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.AUTO_SMELT);
        if (tool.getEnchantmentLevel(autoSmelt) <= 0) {
            return;
        }

        boolean smeltedAny = false;
        for (ItemEntity itemEntity : event.getDrops()) {
            ItemStack smelted = smelt(level, itemEntity.getItem());
            if (smelted != null) {
                itemEntity.setItem(smelted);
                smeltedAny = true;
            }
        }

        if (smeltedAny) {
            boolean playSound = event.getState().is(Tags.Blocks.ORES)
                    && VeinMinerHandler.claimAutoSmeltSound(level, event.getBreaker(), event.getPos());
            playSmeltEffects(level, event.getPos(), playSound);
        }
    }

    private static void playSmeltEffects(ServerLevel level, BlockPos pos, boolean playSound) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        level.sendParticles(ParticleTypes.SMOKE, x, y, z, 3, 0.2, 0.2, 0.2, 0.01);
        if (playSound) {
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.3F, 1.8F);
        }
    }

    @Nullable
    private static ItemStack smelt(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        SingleRecipeInput input = new SingleRecipeInput(stack);
        return level.recipeAccess()
                .getRecipeFor(RecipeType.SMELTING, input, level)
                .map(recipe -> recipe.value().assemble(input, level.registryAccess()))
                .filter(result -> !result.isEmpty())
                .map(result -> result.copyWithCount(stack.getCount() * result.getCount()))
                .orElse(null);
    }
}
