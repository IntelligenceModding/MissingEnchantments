package de.artemis.missingenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.Consumer;

@Mixin(LootPoolSingletonContainer.class)
public abstract class LootPoolSingletonContainerMixin {
    @WrapMethod(method = "expand")
    private boolean missingenchantments$boostNonFishCatches(LootContext context, Consumer<LootPoolEntry> consumer,
            Operation<Boolean> original) {
        if (!(this instanceof NestedLootTableAccessor nested)
                || !(context.getOptionalParameter(LootContextParams.THIS_ENTITY) instanceof FishingHook)) {
            return original.call(context, consumer);
        }
        var table = nested.missingenchantments$getContents().left().orElse(null);
        if (!BuiltInLootTables.FISHING_JUNK.equals(table) && !BuiltInLootTables.FISHING_TREASURE.equals(table)) {
            return original.call(context, consumer);
        }
        ItemInstance rod = context.getOptionalParameter(LootContextParams.TOOL);
        if (rod == null || rod.count() <= 0) {
            return original.call(context, consumer);
        }
        var enchantment = context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.TREASURE_HUNTER);
        int level = Math.min(rod.getEnchantmentLevel(enchantment), enchantment.value().getMaxLevel());
        if (level <= 0 || !rod.is(enchantment.value().definition().supportedItems())) {
            return original.call(context, consumer);
        }

        // Keep the entry's conditions and loot functions, then scale its luck-adjusted weight.
        Consumer<LootPoolEntry> weighted = entry -> consumer.accept(new LootPoolEntry() {
            @Override
            public int getWeight(float luck) {
                return (int) Math.round(entry.getWeight(luck) * (1.0 + 0.5 * level));
            }

            @Override
            public void createItemStack(Consumer<ItemStack> output, LootContext lootContext) {
                entry.createItemStack(output, lootContext);
            }
        });
        return original.call(context, weighted);
    }
}
