package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModBlockTags;
import de.artemis.missingenchantments.registry.ModBlocks;
import de.artemis.missingenchantments.block.VoidPlankBlock;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Implements the Void Walker enchantment: like vanilla Frost Walker, but forms a temporary
 * crust under the player's feet while they walk over actual void instead of water. Unlike Frost
 * Walker, it cannot rely on the vanilla "is_on_ground" requirement, since there is never solid
 * ground to stand on over the void - instead it scans straight down from the player before
 * forming the crust, to confirm there really is no ground anywhere below (not just empty air
 * above real terrain, e.g. while jumping).
 */
@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class VoidWalkerHandler {
    private static final Map<ServerPlayer, Vec3> LAST_POSITIONS = new WeakHashMap<>();

    private VoidWalkerHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!Config.VOID_WALKER_ENABLED.get() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        Vec3 pos = player.position();
        if (pos.equals(LAST_POSITIONS.put(player, pos))) {
            return;
        }

        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        if (boots.isEmpty()) {
            return;
        }

        ServerLevel level = player.serverLevel();
        Holder<Enchantment> voidWalker = level.registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(ModEnchantments.VOID_WALKER);
        int enchantLevel = boots.getEnchantmentLevel(voidWalker);
        if (enchantLevel <= 0) {
            return;
        }

        BlockPos center = BlockPos.containing(pos.x, pos.y, pos.z).below();
        if (!isEmpty(level, center) || !isActualVoid(level, center)) {
            return;
        }

        int radius = Math.min(16, 2 + enchantLevel);
        int radiusSq = radius * radius;
        BlockState crust = ModBlocks.VOID_PLANK.get().defaultBlockState().setValue(VoidPlankBlock.INTENSE, enchantLevel >= 2);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radiusSq) {
                    continue;
                }

                BlockPos target = center.offset(dx, 0, dz);
                if (isEmpty(level, target) && isEmpty(level, target.above())) {
                    level.setBlockAndUpdate(target, crust);
                }
            }
        }
    }

    private static boolean isEmpty(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        FluidState fluid = level.getFluidState(pos);
        return state.isAir() && fluid.isEmpty();
    }

    private static boolean isActualVoid(ServerLevel level, BlockPos start) {
        int limit = Math.max(1, Config.VOID_WALKER_SCAN_DEPTH.get());
        int minY = Math.max(level.getMinBuildHeight(), start.getY() - limit);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(start.getX(), start.getY(), start.getZ());

        for (int y = start.getY(); y >= minY; y--) {
            cursor.setY(y);
            if (level.getBlockState(cursor).is(ModBlockTags.VOID_WALKER_GROUND_IGNORE)) {
                continue;
            }
            if (!isEmpty(level, cursor)) {
                return false;
            }
        }

        return true;
    }
}
