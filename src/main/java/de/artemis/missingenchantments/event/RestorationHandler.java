package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Implements the Restoration enchantment: repairs every eligible damaged item in the player's
 * inventory on xp pickup (consuming all of that xp, none reaching the xp bar), and allows
 * shift-right-clicking a held item to spend banked xp for an on-demand repair.
 */
@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class RestorationHandler {
    private static final Map<ServerPlayer, Integer> LAST_MANUAL_REPAIR_TICK = new WeakHashMap<>();

    private RestorationHandler() {
    }

    /**
     * Called from {@code ExperienceOrbMixin} in place of vanilla's single-item repair. Returns
     * {@code true} if it handled the repair (meaning none of {@code value} should reach the xp bar).
     */
    public static boolean tryRepairAll(ServerPlayer player, int value) {
        if (!Config.RESTORATION_ENABLED.get()) {
            return false;
        }

        Holder<Enchantment> restoration = holder(player);
        List<ItemStack> damaged = collectDamaged(player, restoration);
        if (damaged.isEmpty()) {
            return false;
        }

        distributeRepair(player.serverLevel(), damaged, value);
        return true;
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!Config.RESTORATION_ENABLED.get() || !Config.RESTORATION_MANUAL_REPAIR_ENABLED.get()) {
            return;
        }

        Player player = event.getEntity();
        if (!player.isShiftKeyDown() || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !stack.isDamaged() || stack.getEnchantmentLevel(holder(serverPlayer)) <= 0) {
            return;
        }

        // Both hands can send a use event for one click. Allow one repair per player tick.
        if (LAST_MANUAL_REPAIR_TICK.getOrDefault(serverPlayer, -1) == serverPlayer.tickCount) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }

        int available = serverPlayer.totalExperience;
        if (available <= 0) {
            return;
        }

        int consumed = repairStack(serverPlayer.serverLevel(), stack, available);
        if (consumed > 0) {
            takeExperiencePoints(serverPlayer, consumed);
            LAST_MANUAL_REPAIR_TICK.put(serverPlayer, serverPlayer.tickCount);
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /**
     * Subtracts {@code points} of banked xp. {@code Player.giveExperiencePoints(-points)} is not
     * used here because vanilla's level-borrow logic zeroes out {@code totalExperience} entirely
     * when it has to borrow from level 0 (see {@code Player#giveExperiencePoints}), so a small
     * deduction while near/at level 0 would wipe all of the player's xp.
     */
    private static void takeExperiencePoints(ServerPlayer player, int points) {
        int newTotal = Math.max(0, player.totalExperience - points);
        player.totalExperience = 0;
        player.experienceLevel = 0;
        player.experienceProgress = 0f;
        player.giveExperiencePoints(newTotal);
    }

    private static Holder<Enchantment> holder(ServerPlayer player) {
        return player.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(ModEnchantments.RESTORATION);
    }

    private static List<ItemStack> collectDamaged(ServerPlayer player, Holder<Enchantment> restoration) {
        List<ItemStack> list = new ArrayList<>();
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && stack.isDamaged() && stack.getEnchantmentLevel(restoration) > 0) {
                list.add(stack);
            }
        }
        return list;
    }

    private static void distributeRepair(ServerLevel level, List<ItemStack> candidates, int value) {
        int remaining = value;
        boolean progress = true;
        while (remaining > 0 && progress) {
            progress = false;
            for (ItemStack stack : candidates) {
                if (remaining <= 0) {
                    break;
                }
                if (!stack.isDamaged()) {
                    continue;
                }
                int consumed = repairStack(level, stack, remaining);
                if (consumed > 0) {
                    remaining -= consumed;
                    progress = true;
                }
            }
        }
    }

    /**
     * Repairs as much of {@code stack}'s damage as {@code value} xp allows, mirroring vanilla
     * Mending's own xp-to-durability ratio. Returns how much of {@code value} was actually spent.
     */
    private static int repairStack(ServerLevel level, ItemStack stack, int value) {
        int input = (int) (value * stack.getXpRepairRatio());
        if (input <= 0) {
            return 0;
        }
        int repaired = EnchantmentHelper.modifyDurabilityToRepairFromXp(level, stack, input);
        int applied = Math.min(repaired, stack.getDamageValue());
        if (applied <= 0) {
            return 0;
        }
        stack.setDamageValue(stack.getDamageValue() - applied);
        return (int) Math.ceil((double) applied * value / repaired);
    }
}
