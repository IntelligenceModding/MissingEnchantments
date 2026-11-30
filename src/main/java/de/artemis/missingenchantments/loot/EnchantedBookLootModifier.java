package de.artemis.missingenchantments.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.artemis.missingenchantments.registry.ModLootModifiers;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.LootModifier;

public final class EnchantedBookLootModifier extends LootModifier {
    public static final MapCodec<EnchantedBookLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).and(instance.group(
                    ResourceKey.codec(Registries.ENCHANTMENT).fieldOf("enchantment").forGetter(modifier -> modifier.enchantment),
                    Codec.BOOL.optionalFieldOf("replace_first", false).forGetter(modifier -> modifier.replaceFirst)
            )).apply(instance, EnchantedBookLootModifier::new));

    private final ResourceKey<Enchantment> enchantment;
    private final boolean replaceFirst;

    private EnchantedBookLootModifier(LootItemCondition[] conditions, ResourceKey<Enchantment> enchantment,
            boolean replaceFirst) {
        super(conditions);
        this.enchantment = enchantment;
        this.replaceFirst = replaceFirst;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (replaceFirst && loot.isEmpty()) {
            return loot;
        }
        context.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(enchantment).ifPresent(holder -> {
            ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
            book.enchant(holder, 1);
            if (replaceFirst) {
                loot.set(0, book);
            } else {
                loot.add(book);
            }
        });
        return loot;
    }

    @Override
    public MapCodec<EnchantedBookLootModifier> codec() {
        return ModLootModifiers.ENCHANTED_BOOK.get();
    }
}
