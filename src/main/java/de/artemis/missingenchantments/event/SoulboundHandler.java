package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implements the Soulbound enchantment: enchanted items are pulled out of the inventory before
 * vanilla's on-death drop (mirroring how vanilla itself removes Curse of Vanishing items first)
 * and handed back after respawn, each paying a durability cost. An item that doesn't have enough
 * durability left to pay that cost is lost instead of kept.
 */
@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class SoulboundHandler {
    private static final Map<UUID, List<ItemStack>> PENDING = new ConcurrentHashMap<>();

    private SoulboundHandler() {
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!Config.SOULBOUND_ENABLED.get() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
            return;
        }

        Holder<Enchantment> soulbound = holder(player);
        Inventory inventory = player.getInventory();
        List<ItemStack> kept = new ArrayList<>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && stack.getEnchantmentLevel(soulbound) > 0) {
                kept.add(stack.copy());
                inventory.removeItemNoUpdate(i);
            }
        }

        if (!kept.isEmpty()) {
            PENDING.put(player.getUUID(), kept);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) {
            return;
        }

        List<ItemStack> kept = PENDING.remove(event.getOriginal().getUUID());
        if (kept == null || kept.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        int costPercent = Config.SOULBOUND_DURABILITY_COST_PERCENT.get();
        for (ItemStack stack : kept) {
            if (!applyDurabilityCost(stack, costPercent)) {
                continue;
            }

            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
    }

    /**
     * Returns {@code false} if the item does not have enough durability remaining to pay the
     * cost, meaning it is lost instead of kept.
     */
    private static boolean applyDurabilityCost(ItemStack stack, int costPercent) {
        if (!stack.isDamageableItem()) {
            return true;
        }

        int cost = Math.max(1, (int) Math.ceil(stack.getMaxDamage() * (costPercent / 100.0F)));
        int newDamage = stack.getDamageValue() + cost;
        if (newDamage >= stack.getMaxDamage()) {
            return false;
        }

        stack.setDamageValue(newDamage);
        return true;
    }

    private static Holder<Enchantment> holder(ServerPlayer player) {
        return player.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(ModEnchantments.SOULBOUND);
    }
}
