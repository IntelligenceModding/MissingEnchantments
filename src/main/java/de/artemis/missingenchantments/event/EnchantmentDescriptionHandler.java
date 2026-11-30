package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Inserts a short italic description line under any of this mod's enchantments shown in an item
 * tooltip, so every enchantment added to this mod gets a tooltip description "for free" by
 * following the {@code enchantment.missingenchantments.<id>} / {@code ...<id>.desc} key convention.
 */
@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class EnchantmentDescriptionHandler {

    private EnchantmentDescriptionHandler() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments storedEnchantments = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (enchantments.isEmpty() && storedEnchantments.isEmpty()) {
            return;
        }

        Map<Holder<Enchantment>, Integer> levels = new LinkedHashMap<>();
        enchantments.entrySet().forEach(e -> levels.put(e.getKey(), e.getIntValue()));
        storedEnchantments.entrySet().forEach(e -> levels.put(e.getKey(), e.getIntValue()));

        List<Component> tooltip = event.getToolTip();
        for (Map.Entry<Holder<Enchantment>, Integer> entry : levels.entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            Component description = holder.value().description();
            if (!(description.getContents() instanceof TranslatableContents contents)) {
                continue;
            }
            if (!contents.getKey().startsWith("enchantment." + MissingEnchantments.MOD_ID + ".")) {
                continue;
            }

            Component fullName = Enchantment.getFullname(holder, entry.getValue());
            int index = tooltip.indexOf(fullName);
            if (index < 0) {
                continue;
            }

            MutableComponent descriptionLine = Component.translatable(contents.getKey() + ".desc")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);
            tooltip.add(index + 1, descriptionLine);
        }
    }
}
