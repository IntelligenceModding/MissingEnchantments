package de.artemis.missingenchantments.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModEnchantments;
import de.artemis.missingenchantments.registry.ModLootModifiers;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Adds a Soulbound-enchanted book to the loot of whichever table a data-driven instance of this
 * modifier targets (see {@code data/missingenchantments/loot_modifiers}), at a per-{@link Category}
 * chance from {@link Config}. Which loot tables actually get an instance is entirely data-driven,
 * so modpacks can add/remove targets without touching code.
 */
public class SoulboundLootModifier extends LootModifier {
    public static final MapCodec<SoulboundLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(Category.CODEC.fieldOf("category").forGetter(modifier -> modifier.category))
            .apply(instance, SoulboundLootModifier::new));

    private final Category category;

    public SoulboundLootModifier(LootItemCondition[] conditions, Category category) {
        super(conditions);
        this.category = category;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!Config.SOULBOUND_LOOT_ENABLED.get()) {
            return generatedLoot;
        }

        double chance = this.category == Category.BOSS ? Config.SOULBOUND_BOSS_DROP_CHANCE.get() : Config.SOULBOUND_RARE_LOOT_CHANCE.get();
        if (context.getRandom().nextDouble() >= chance) {
            return generatedLoot;
        }

        context.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(ModEnchantments.SOULBOUND).ifPresent(soulbound -> {
            ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
            book.enchant(soulbound, 1);
            generatedLoot.add(book);
        });

        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return ModLootModifiers.SOULBOUND_DROP.get();
    }

    public enum Category implements StringRepresentable {
        BOSS("boss"),
        RARE("rare");

        public static final Codec<Category> CODEC = StringRepresentable.fromEnum(Category::values);

        private final String id;

        Category(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return this.id;
        }
    }
}
