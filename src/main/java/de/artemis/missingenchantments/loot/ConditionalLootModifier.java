package de.artemis.missingenchantments.loot;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;

abstract class ConditionalLootModifier implements IGlobalLootModifier {
    private final LootItemCondition[] conditions;
    private final int priority;

    protected ConditionalLootModifier(LootItemCondition[] conditions, int priority) {
        this.conditions = conditions;
        this.priority = priority;
    }

    protected static <T extends ConditionalLootModifier> Products.P2<RecordCodecBuilder.Mu<T>, LootItemCondition[], Integer>
            codecStart(RecordCodecBuilder.Instance<T> instance) {
        return instance.group(
                LOOT_CONDITIONS_CODEC.fieldOf("conditions").forGetter(ConditionalLootModifier::conditions),
                Codec.INT.optionalFieldOf("priority", 1000).forGetter(ConditionalLootModifier::priority));
    }

    private LootItemCondition[] conditions() {
        return conditions;
    }

    public final int priority() {
        return priority;
    }

    @Override
    public final ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> loot, LootContext context) {
        for (LootItemCondition condition : conditions) {
            if (!condition.test(context)) {
                return loot;
            }
        }
        return doApply(loot, context);
    }

    protected abstract ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context);
}
