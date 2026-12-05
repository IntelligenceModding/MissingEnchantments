package de.artemis.missingenchantments.registry;

import de.artemis.missingenchantments.MissingEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MissingEnchantments.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MISSING_ENCHANTMENTS = CREATIVE_MODE_TABS.register(
            "missing_enchantments",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.missingenchantments"))
                    .icon(() -> new ItemStack(Items.ENCHANTED_BOOK))
                    .displayItems((params, output) -> {
                        var enchantments = params.holders().lookupOrThrow(Registries.ENCHANTMENT);
                        output.accept(ModItems.GUIDE.get().getDefaultInstance());
                        output.accept(enchantedBook(enchantments, ModEnchantments.AUTO_SMELT, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.RESTORATION, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.LAVA_WALKER, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.LAVA_WALKER, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.VOID_WALKER, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.VOID_WALKER, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.SOULBOUND, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.VELOCITY, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.VELOCITY, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.VELOCITY, 3));
                        output.accept(enchantedBook(enchantments, ModEnchantments.ACCURACY, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.ACCURACY, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.ACCURACY, 3));
                        output.accept(enchantedBook(enchantments, ModEnchantments.REACH, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.REACH, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.REACH, 3));
                        output.accept(enchantedBook(enchantments, ModEnchantments.REACH, 4));
                        output.accept(enchantedBook(enchantments, ModEnchantments.REACH, 5));
                        output.accept(enchantedBook(enchantments, ModEnchantments.VEIN_MINER, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.VEIN_MINER, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.VEIN_MINER, 3));
                        output.accept(enchantedBook(enchantments, ModEnchantments.VEIN_MINER, 4));
                        output.accept(enchantedBook(enchantments, ModEnchantments.VEIN_MINER, 5));
                        output.accept(enchantedBook(enchantments, ModEnchantments.EXPERIENCE_BOOST, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.EXPERIENCE_BOOST, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.EXPERIENCE_BOOST, 3));
                        output.accept(enchantedBook(enchantments, ModEnchantments.MAGNET, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.LUMBERJACK, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.LUMBERJACK, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.LUMBERJACK, 3));
                        output.accept(enchantedBook(enchantments, ModEnchantments.BEHEADING, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.BEHEADING, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.BEHEADING, 3));
                        output.accept(enchantedBook(enchantments, ModEnchantments.POTION_PROTECTION, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.POTION_PROTECTION, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.POTION_PROTECTION, 3));
                        output.accept(enchantedBook(enchantments, ModEnchantments.POTION_PROTECTION, 4));
                        output.accept(enchantedBook(enchantments, ModEnchantments.REFLECTION, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.WIDE_GUARD, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.WIDE_GUARD, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.LOW_GUARD, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.LOW_GUARD, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.TREASURE_HUNTER, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.TREASURE_HUNTER, 2));
                        output.accept(enchantedBook(enchantments, ModEnchantments.TREASURE_HUNTER, 3));
                        output.accept(enchantedBook(enchantments, ModEnchantments.AUTO_REEL, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.DEATH_WARD, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.PICKPOCKET, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.FOOLS_GOLD, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.HEARTBOUND, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.SILENT_STEP, 1));
                        output.accept(enchantedBook(enchantments, ModEnchantments.FARMER, 1));
                    })
                    .build());

    private ModCreativeTabs() {
    }

    private static ItemStack enchantedBook(HolderLookup.RegistryLookup<Enchantment> enchantments, ResourceKey<Enchantment> key, int level) {
        Holder<Enchantment> enchantment = enchantments.getOrThrow(key);
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        book.enchant(enchantment, level);
        return book;
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
