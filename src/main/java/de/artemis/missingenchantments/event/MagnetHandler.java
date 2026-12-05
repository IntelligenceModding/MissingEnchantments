package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.UUID;

@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class MagnetHandler {
    private static final String OWNER = "missingenchantments:magnet_owner";
    private static final String RESERVED_PICKUP = "missingenchantments:magnet_reserved_pickup";
    private static final String MAGNET_FIREWORK = "missingenchantments:magnet_firework";

    private MagnetHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        if (event.getBreaker() instanceof ServerPlayer player && hasMagnet(player, event.getTool())) {
            attractDrops(player, event.getDrops());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDrops(LivingDropsEvent event) {
        ServerPlayer player = getMagnetKiller(event.getSource());
        if (player != null) {
            attractDrops(player, event.getDrops());
        }
    }

    @Nullable
    public static ServerPlayer getMagnetKiller(DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer player) || !isEnabled()) {
            return null;
        }
        // Projectile attribution uses the firing weapon even if the shooter switches items.
        if (hasMagnet(player, source.getWeaponItem())
                || (source.getDirectEntity() instanceof FireworkRocketEntity firework
                        && firework.getPersistentData().getBooleanOr(MAGNET_FIREWORK, false))) {
            return player;
        }
        return null;
    }

    public static void markCrossbowFirework(ServerPlayer player, ItemStack crossbow, FireworkRocketEntity firework) {
        if (hasMagnet(player, crossbow)) {
            firework.getPersistentData().putBoolean(MAGNET_FIREWORK, true);
        }
    }

    public static boolean hasMagnet(ServerPlayer player, @Nullable ItemStack tool) {
        if (tool == null || tool.isEmpty() || !isEnabled()) {
            return false;
        }
        var magnet = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.MAGNET);
        return tool.getEnchantmentLevel(magnet) > 0;
    }

    private static void attractDrops(ServerPlayer player, Collection<ItemEntity> drops) {
        if (!isEnabled()) {
            return;
        }

        UUID owner = player.getUUID();
        for (ItemEntity item : drops) {
            CompoundTag data = item.getPersistentData();
            UUID pickupTarget = item.getTarget();
            if (data.read(OWNER, UUIDUtil.CODEC).isPresent() || (pickupTarget != null && !pickupTarget.equals(owner))) {
                continue;
            }

            data.store(OWNER, UUIDUtil.CODEC, owner);
            if (pickupTarget == null) {
                // Keep the drop from merging into an unrelated stack or being picked up in transit.
                item.setTarget(owner);
                data.putBoolean(RESERVED_PICKUP, true);
            }
        }
    }

    @SubscribeEvent
    public static void onItemTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity item) || !(item.level() instanceof ServerLevel level)
                || !item.isAlive()) {
            return;
        }

        CompoundTag data = item.getPersistentData();
        UUID owner = data.read(OWNER, UUIDUtil.CODEC).orElse(null);
        if (owner == null) {
            return;
        }

        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
        if (!isEnabled() || player == null || player.level() != level || !player.isAlive() || player.isSpectator()
                || !owner.equals(item.getTarget())) {
            release(item, data, owner);
            return;
        }

        if (player.getBoundingBox().inflate(0.45).intersects(item.getBoundingBox())) {
            Inventory inventory = player.getInventory();
            if (inventory.getFreeSlot() < 0 && inventory.getSlotWithRemainingSpace(item.getItem()) < 0) {
                release(item, data, owner);
                return;
            }
            if (!item.hasPickUpDelay()) {
                item.playerTouch(player);
                if (item.isAlive()) {
                    release(item, data, owner);
                }
                return;
            }
        }

        Vec3 offset = player.position().add(0.0, 0.45, 0.0).subtract(item.position());
        double speed = Math.min(2.4, offset.length() * 0.4);
        item.setDeltaMovement(offset.normalize().scale(speed));
        item.needsSync = true;
    }

    private static boolean isEnabled() {
        return Config.SPEC.isLoaded() && Config.MAGNET_ENABLED.get();
    }

    private static void release(ItemEntity item, CompoundTag data, UUID owner) {
        if (data.getBooleanOr(RESERVED_PICKUP, false) && owner.equals(item.getTarget())) {
            item.setTarget(null);
        }
        data.remove(OWNER);
        data.remove(RESERVED_PICKUP);
        item.setDeltaMovement(Vec3.ZERO);
        item.needsSync = true;
    }
}
