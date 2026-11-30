package de.artemis.missingenchantments.registry;

import com.mojang.serialization.MapCodec;
import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.loot.EnchantedBookLootModifier;
import de.artemis.missingenchantments.loot.SoulboundLootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModLootModifiers {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MissingEnchantments.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<SoulboundLootModifier>> SOULBOUND_DROP =
            LOOT_MODIFIER_SERIALIZERS.register("soulbound_drop", () -> SoulboundLootModifier.CODEC);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<EnchantedBookLootModifier>> ENCHANTED_BOOK =
            LOOT_MODIFIER_SERIALIZERS.register("enchanted_book", () -> EnchantedBookLootModifier.CODEC);

    private ModLootModifiers() {
    }

    public static void register(IEventBus modEventBus) {
        LOOT_MODIFIER_SERIALIZERS.register(modEventBus);
    }
}
