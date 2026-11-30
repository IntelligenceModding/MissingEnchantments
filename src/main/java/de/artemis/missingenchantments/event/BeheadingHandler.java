package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

import java.util.Map;

@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class BeheadingHandler {
    private static final Map<EntityType<?>, Item> HEADS = Map.of(
            EntityType.SKELETON, Items.SKELETON_SKULL,
            EntityType.WITHER_SKELETON, Items.WITHER_SKELETON_SKULL,
            EntityType.ZOMBIE, Items.ZOMBIE_HEAD,
            EntityType.CREEPER, Items.CREEPER_HEAD,
            EntityType.PIGLIN, Items.PIGLIN_HEAD);

    private BeheadingHandler() {
    }

    // Run before Magnet marks the final drops so bonus heads are pulled in as well.
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDrops(LivingDropsEvent event) {
        var victim = event.getEntity();
        Item head = HEADS.get(victim.getType());
        if (head == null || !(victim.level() instanceof ServerLevel level)
                || !(event.getSource().getEntity() instanceof ServerPlayer)
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)
                || !Config.SPEC.isLoaded() || !Config.BEHEADING_ENABLED.get()) {
            return;
        }

        ItemStack weapon = event.getSource().getWeaponItem();
        if (weapon == null || weapon.isEmpty()) {
            return;
        }
        var enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var beheading = enchantments.getHolderOrThrow(ModEnchantments.BEHEADING);
        int rank = weapon.getEnchantmentLevel(beheading);
        if (rank <= 0 || !beheading.value().isSupportedItem(weapon)
                || event.getDrops().stream().anyMatch(drop -> drop.getItem().is(head))) {
            return;
        }

        int looting = weapon.getEnchantmentLevel(enchantments.getHolderOrThrow(Enchantments.LOOTING));
        int chancePercent = 6 * Math.min(rank, beheading.value().getMaxLevel())
                + 2 * Math.min(looting, 3);
        if (victim.getRandom().nextInt(100) < chancePercent) {
            ItemEntity drop = new ItemEntity(level, victim.getX(), victim.getY(), victim.getZ(), new ItemStack(head));
            drop.setDefaultPickUpDelay();
            event.getDrops().add(drop);
        }
    }
}
