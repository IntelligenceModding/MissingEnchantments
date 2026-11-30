package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModBlockTags;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;

/**
 * Implements the Vein Miner enchantment: breaking one block of a chainable type (by default, any
 * ore via {@code #c:ores}) also breaks nearby connected blocks of that same type, up to a
 * per-level limit. Every extra block goes through {@link ServerPlayer#gameMode}'s normal
 * {@code destroyBlock}, so drops, XP, durability loss, and other enchantments (Fortune, Silk
 * Touch, this mod's Auto Smelt, etc.) all behave exactly as if each block were mined by hand.
 */
@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class VeinMinerHandler {

    private static final List<BlockPos> NEIGHBOR_OFFSETS = createNeighborOffsets();
    private static final ThreadLocal<BreakSounds> BREAK_SOUNDS = new ThreadLocal<>();

    private VeinMinerHandler() {
    }

    public static boolean withBreakSounds(ServerPlayer player, BlockPos origin, BooleanSupplier destroyBlock) {
        if (BREAK_SOUNDS.get() != null) {
            return destroyBlock.getAsBoolean();
        }

        BREAK_SOUNDS.set(new BreakSounds(player, origin));
        try {
            return destroyBlock.getAsBoolean();
        } finally {
            BREAK_SOUNDS.remove();
        }
    }

    public static boolean isExtraBreak(ServerLevel level, @Nullable Entity breaker, BlockPos pos) {
        BreakSounds sounds = BREAK_SOUNDS.get();
        return sounds != null && sounds.matches(level, breaker) && pos.equals(sounds.extra);
    }

    static boolean canStartChain(ServerPlayer player, BlockPos origin) {
        BreakSounds sounds = BREAK_SOUNDS.get();
        return sounds != null && sounds.extra == null && !sounds.chained
                && sounds.player == player && sounds.origin.equals(origin);
    }

    static void breakExtraBlock(ServerPlayer player, BlockPos pos) {
        BreakSounds sounds = BREAK_SOUNDS.get();
        sounds.chained = true;
        sounds.extra = pos;
        try {
            player.gameMode.destroyBlock(pos);
        } finally {
            sounds.extra = null;
        }
    }

    static boolean claimAutoSmeltSound(ServerLevel level, @Nullable Entity breaker, BlockPos pos) {
        BreakSounds sounds = BREAK_SOUNDS.get();
        if (sounds == null || !sounds.matches(level, breaker)
                || (!pos.equals(sounds.origin) && !pos.equals(sounds.extra))) {
            return true;
        }
        if (sounds.playedAutoSmelt) {
            return false;
        }
        sounds.playedAutoSmelt = true;
        return true;
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        BreakSounds sounds = BREAK_SOUNDS.get();
        if (sounds == null || sounds.extra != null || sounds.chained) {
            return;
        }
        if (!(event.getPlayer() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!sounds.matches(level, player) || !event.getPos().equals(sounds.origin)) {
            return;
        }

        List<BlockPos> extra = findExtraBlocks(level, event.getPos(), event.getState(), player);
        if (extra.isEmpty()) {
            return;
        }

        sounds.chained = true;
        int costPerBlock = Config.VEIN_MINER_XP_COST_PER_BLOCK.get();
        int mined = 0;

        try {
            for (BlockPos pos : extra) {
                if (player.getMainHandItem().isEmpty()) {
                    break;
                }
                sounds.extra = pos;
                if (level.getBlockState(pos).is(event.getState().getBlock())
                        && player.gameMode.destroyBlock(pos)
                        && !level.getBlockState(pos).is(event.getState().getBlock())) {
                    mined++;
                }
            }
        } finally {
            sounds.extra = null;
            chargeExperience(player, mined * costPerBlock);
        }
    }

    static List<BlockPos> findExtraBlocks(Level level, BlockPos origin, BlockState state, Player player) {
        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty() || !state.is(ModBlockTags.VEIN_MINER_COMPATIBLE)
                || !Config.SPEC.isLoaded() || !Config.VEIN_MINER_ENABLED.get()) {
            return List.of();
        }

        Holder<Enchantment> veinMiner = level.registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(ModEnchantments.VEIN_MINER);
        int enchantLevel = tool.getEnchantmentLevel(veinMiner);
        if (enchantLevel <= 0) {
            return List.of();
        }

        int limit = maxBlocksForLevel(enchantLevel) - 1;
        int costPerBlock = Config.VEIN_MINER_XP_COST_PER_BLOCK.get();
        if (!player.isCreative() && costPerBlock > 0) {
            limit = Math.min(limit, bankedExperience(player) / costPerBlock);
        }
        return findConnected(level, origin, state.getBlock(), limit);
    }

    private static List<BlockPos> findConnected(Level level, BlockPos origin, Block targetBlock, int limit) {
        if (limit <= 0) {
            return List.of();
        }

        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        visited.add(origin);
        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(origin);

        while (!queue.isEmpty() && found.size() < limit) {
            BlockPos current = queue.poll();
            for (BlockPos offset : NEIGHBOR_OFFSETS) {
                if (found.size() >= limit) {
                    break;
                }
                BlockPos next = current.offset(offset);
                if (!visited.add(next)) {
                    continue;
                }
                BlockState state = level.getBlockState(next);
                if (state.is(targetBlock) && state.is(ModBlockTags.VEIN_MINER_COMPATIBLE)) {
                    found.add(next);
                    queue.add(next);
                }
            }
        }

        return found;
    }

    private static List<BlockPos> createNeighborOffsets() {
        List<BlockPos> offsets = new ArrayList<>(26);
        for (Direction direction : Direction.values()) {
            offsets.add(BlockPos.ZERO.relative(direction));
        }
        for (BlockPos offset : BlockPos.betweenClosed(-1, -1, -1, 1, 1, 1)) {
            if (offset.distManhattan(BlockPos.ZERO) > 1) {
                offsets.add(offset.immutable());
            }
        }
        return List.copyOf(offsets);
    }

    private static int bankedExperience(Player player) {
        // Vanilla's totalExperience can diverge from the XP bar after enchanting or XP commands.
        int level = player.experienceLevel;
        double belowCurrentLevel;
        if (level < 15) {
            belowCurrentLevel = level * (level + 6.0);
        } else if (level < 30) {
            int levelsAbove15 = level - 15;
            belowCurrentLevel = 315 + levelsAbove15 * (74 + 5 * (levelsAbove15 - 1)) / 2;
        } else {
            int levelsAbove30 = level - 30;
            belowCurrentLevel = 1395 + levelsAbove30 * (224 + 9.0 * (levelsAbove30 - 1)) / 2;
        }
        return (int) (belowCurrentLevel + pointsIntoLevel(player));
    }

    private static int pointsIntoLevel(Player player) {
        return Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
    }

    private static void chargeExperience(ServerPlayer player, int points) {
        if (points <= 0 || player.isCreative()) {
            return;
        }
        int banked = bankedExperience(player);
        int remaining = pointsIntoLevel(player) - Math.min(points, banked);
        while (remaining < 0 && player.experienceLevel > 0) {
            player.setExperienceLevels(player.experienceLevel - 1);
            remaining += player.getXpNeededForNextLevel();
        }
        player.setExperiencePoints(remaining);
        player.totalExperience = Math.max(0, banked - points);
    }

    private static int maxBlocksForLevel(int level) {
        return switch (level) {
            case 1 -> Config.VEIN_MINER_MAX_BLOCKS_LEVEL_1.get();
            case 2 -> Config.VEIN_MINER_MAX_BLOCKS_LEVEL_2.get();
            case 3 -> Config.VEIN_MINER_MAX_BLOCKS_LEVEL_3.get();
            case 4 -> Config.VEIN_MINER_MAX_BLOCKS_LEVEL_4.get();
            default -> Config.VEIN_MINER_MAX_BLOCKS_LEVEL_5.get();
        };
    }

    private static final class BreakSounds {
        private final ServerPlayer player;
        private final BlockPos origin;
        private BlockPos extra;
        private boolean chained;
        private boolean playedAutoSmelt;

        private BreakSounds(ServerPlayer player, BlockPos origin) {
            this.player = player;
            this.origin = origin;
        }

        private boolean matches(ServerLevel level, @Nullable Entity breaker) {
            return breaker == player && level == player.serverLevel();
        }
    }
}
