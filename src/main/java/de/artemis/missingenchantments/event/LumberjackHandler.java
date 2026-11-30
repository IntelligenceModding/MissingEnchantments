package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModEnchantments;
import de.artemis.missingenchantments.world.NaturalTrees;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class LumberjackHandler {
    private static final ThreadLocal<Boolean> STRIPPING_EXTRA = new ThreadLocal<>();

    private LumberjackHandler() {
    }

    public static boolean fellTree(ServerPlayer player, BlockPos origin, BooleanSupplier destroyBlock) {
        ServerLevel level = player.serverLevel();
        BlockState before = level.getBlockState(origin);
        if (!VeinMinerHandler.canStartChain(player, origin) || !NaturalTrees.isTreeBlock(before)) {
            return destroyBlock.getAsBoolean();
        }
        ItemStack axe = player.getMainHandItem();
        int limit = blockLimit(player, axe);
        UUID tree = NaturalTrees.get(level.getChunkAt(origin), origin);
        if (limit == 0 || tree == null) {
            return destroyBlock.getAsBoolean();
        }

        List<BlockPos> members = connectedTree(level, origin, tree);
        boolean destroyed = destroyBlock.getAsBoolean();
        if (!destroyed || level.getBlockState(origin).getBlock() == before.getBlock()
                || !VeinMinerHandler.canStartChain(player, origin)) {
            return destroyed;
        }

        // Fell wood before spending the remaining budget on foliage.
        members.sort((first, second) -> Boolean.compare(level.getBlockState(first).is(BlockTags.LEAVES),
                level.getBlockState(second).is(BlockTags.LEAVES)));
        int remaining = limit - 1;
        for (BlockPos pos : members) {
            if (remaining == 0 || axe.isEmpty() || player.getMainHandItem() != axe) {
                break;
            }
            if (level.mayInteract(player, pos) && tree.equals(NaturalTrees.get(level.getChunkAt(pos), pos))) {
                VeinMinerHandler.breakExtraBlock(player, pos);
                remaining--;
            }
        }
        return destroyed;
    }

    public static InteractionResult stripTree(ServerPlayer player, ServerLevel level, ItemStack axe,
            InteractionHand hand, BlockHitResult hit, Supplier<InteractionResult> useItem) {
        BlockPos origin = hit.getBlockPos();
        BlockState before = level.getBlockState(origin);
        if (!before.is(BlockTags.LOGS) || !axe.canPerformAction(ItemAbilities.AXE_STRIP)) {
            return useItem.get();
        }
        UUID tree = NaturalTrees.get(level.getChunkAt(origin), origin);
        if (tree == null) {
            return useItem.get();
        }
        BlockState stripped = before.getToolModifiedState(new UseOnContext(player, hand, hit), ItemAbilities.AXE_STRIP, true);
        if (stripped == null || stripped.getBlock() == before.getBlock()) {
            return useItem.get();
        }

        int limit = hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown() && STRIPPING_EXTRA.get() == null
                ? blockLimit(player, axe) : 0;
        List<BlockPos> members = limit > 0 ? stripTargets(level, player, hit, tree, limit) : List.of();
        InteractionResult result = useItem.get();
        if (level.getBlockState(origin).getBlock() != stripped.getBlock() || !result.consumesAction()) {
            if (level.getBlockState(origin) == before) {
                NaturalTrees.record(level.getChunkAt(origin), origin, tree);
            }
            return result;
        }
        NaturalTrees.record(level.getChunkAt(origin), origin, tree);
        if (members.size() <= 1) {
            return result;
        }

        STRIPPING_EXTRA.set(true);
        try {
            for (BlockPos pos : members.subList(1, members.size())) {
                if (axe.isEmpty() || player.getItemInHand(hand) != axe) {
                    break;
                }
                BlockState state = level.getBlockState(pos);
                if (!state.is(BlockTags.LOGS) || !level.mayInteract(player, pos)
                        || !tree.equals(NaturalTrees.get(level.getChunkAt(pos), pos))) {
                    continue;
                }
                BlockHitResult next = new BlockHitResult(Vec3.atCenterOf(pos), hit.getDirection(), pos, false);
                var context = new UseOnContext(player, hand, next);
                if (state.getToolModifiedState(context, ItemAbilities.AXE_STRIP, true) != null) {
                    player.gameMode.useItemOn(player, level, axe, hand, next);
                }
            }
        } finally {
            STRIPPING_EXTRA.remove();
        }
        return result;
    }

    public static boolean isStrippingExtra() {
        return STRIPPING_EXTRA.get() != null;
    }

    static List<BlockPos> previewStripTargets(Level level, Player player, BlockHitResult hit) {
        int limit = blockLimit(player, player.getMainHandItem());
        BlockPos origin = hit.getBlockPos();
        if (limit == 0 || !level.getBlockState(origin).is(BlockTags.LOGS)) {
            return List.of();
        }
        UUID tree = NaturalTrees.get(level.getChunkAt(origin), origin);
        if (tree == null || !canStrip(level, player, hit)) {
            return List.of();
        }
        return stripTargets(level, player, hit, tree, limit);
    }

    private static List<BlockPos> stripTargets(Level level, Player player, BlockHitResult hit, UUID tree, int limit) {
        BlockPos origin = hit.getBlockPos();
        List<BlockPos> targets = new ArrayList<>(limit);
        targets.add(origin);
        for (BlockPos pos : connectedTree(level, origin, tree)) {
            if (targets.size() == limit) {
                break;
            }
            BlockHitResult next = new BlockHitResult(Vec3.atCenterOf(pos), hit.getDirection(), pos, false);
            if (canStrip(level, player, next)) {
                targets.add(pos);
            }
        }
        return targets;
    }

    private static boolean canStrip(Level level, Player player, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(BlockTags.LOGS) || !level.mayInteract(player, pos)) {
            return false;
        }
        BlockState stripped = state.getToolModifiedState(new UseOnContext(player, InteractionHand.MAIN_HAND, hit),
                ItemAbilities.AXE_STRIP, true);
        return stripped != null && stripped.getBlock() != state.getBlock();
    }

    private static int blockLimit(Player player, ItemStack axe) {
        if (!Config.SPEC.isLoaded() || !Config.LUMBERJACK_ENABLED.get() || axe.isEmpty()
                || !axe.canPerformAction(ItemAbilities.AXE_STRIP)) {
            return 0;
        }
        var enchantment = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(ModEnchantments.LUMBERJACK);
        return switch (axe.getEnchantmentLevel(enchantment)) {
            case 0 -> 0;
            case 1 -> 16;
            case 2 -> 32;
            default -> 64;
        };
    }

    private static List<BlockPos> connectedTree(Level level, BlockPos origin, UUID tree) {
        var visited = new HashSet<BlockPos>();
        var next = new ArrayDeque<BlockPos>();
        var members = new ArrayList<BlockPos>();
        visited.add(origin);
        next.add(origin);
        while (!next.isEmpty()) {
            BlockPos current = next.removeFirst();
            for (BlockPos adjacent : BlockPos.betweenClosed(current.offset(-1, -1, -1), current.offset(1, 1, 1))) {
                BlockPos pos = adjacent.immutable();
                if (visited.add(pos) && level.hasChunkAt(pos) && NaturalTrees.isTreeBlock(level.getBlockState(pos))
                        && tree.equals(NaturalTrees.get(level.getChunkAt(pos), pos))) {
                    members.add(pos);
                    next.addLast(pos);
                }
            }
        }
        return members;
    }
}
