package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.mixin.ItemEntityAccessor;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.UUID;

/**
 * Implements the Heartbound enchantment: an item voluntarily dropped (or otherwise left behind)
 * in the world slowly finds its way back to whoever dropped it if nobody else picks it up first.
 * Unlike Soulbound, Heartbound does not touch death drops (vanilla only tracks a "thrower" on
 * player-initiated drops) and costs no durability, but the return is delayed and can be beaten
 * by another player grabbing the item first.
 */
@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class HeartboundHandler {
    private HeartboundHandler() {
    }

    @SubscribeEvent
    public static void onItemTick(EntityTickEvent.Post event) {
        if (!Config.HEARTBOUND_ENABLED.get() || !(event.getEntity() instanceof ItemEntity item)
                || !item.isAlive() || !(item.level() instanceof ServerLevel level)) {
            return;
        }

        ItemStack stack = item.getItem();
        if (stack.isEmpty()) {
            return;
        }

        var enchantment = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.HEARTBOUND);
        if (stack.getEnchantmentLevel(enchantment) <= 0) {
            return;
        }

        var thrower = ((ItemEntityAccessor) item).missingenchantments$getThrower();
        UUID owner = thrower == null ? null : thrower.getUUID();
        if (owner == null || item.getAge() < Config.HEARTBOUND_RETURN_DELAY_TICKS.get()) {
            return;
        }

        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
        if (player == null) {
            // Nobody to return it to yet; keep it alive instead of letting it despawn.
            item.setUnlimitedLifetime();
            return;
        }

        ItemStack returned = stack.copy();
        if (!player.getInventory().add(returned)) {
            player.drop(returned, false);
        }
        player.level().playSound(null, player.getOnPos(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.3F, 1.4F);
        item.discard();
    }
}
