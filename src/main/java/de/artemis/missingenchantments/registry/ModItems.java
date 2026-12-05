package de.artemis.missingenchantments.registry;

import de.artemis.artemiscore.book.GuideBookItem;
import de.artemis.missingenchantments.MissingEnchantments;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MissingEnchantments.MOD_ID);

    public static final DeferredHolder<Item, GuideBookItem> GUIDE = ITEMS.register("guide",
            () -> new GuideBookItem(ResourceLocation.fromNamespaceAndPath(MissingEnchantments.MOD_ID, "guide"),
                    new Item.Properties().stacksTo(1)));

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
