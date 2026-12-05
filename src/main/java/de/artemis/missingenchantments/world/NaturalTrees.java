package de.artemis.missingenchantments.world;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import javax.annotation.Nullable;
import java.util.UUID;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class NaturalTrees {
    private static final Map<LevelChunk, Integer> PENDING_SYNC = new WeakHashMap<>();

    private NaturalTrees() {
    }

    public static boolean isTreeBlock(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)
                || state.is(Blocks.MANGROVE_ROOTS) || state.is(Blocks.MUDDY_MANGROVE_ROOTS);
    }

    @Nullable
    public static UUID get(ChunkAccess chunk, BlockPos pos) {
        CompoundTag trees = chunk.getExistingDataOrNull(ModAttachments.NATURAL_TREES);
        String key = Long.toString(pos.asLong());
        return trees == null ? null : trees.read(key, UUIDUtil.CODEC).orElse(null);
    }

    public static void record(ChunkAccess chunk, BlockPos pos, UUID tree) {
        chunk.getData(ModAttachments.NATURAL_TREES).store(Long.toString(pos.asLong()), UUIDUtil.CODEC, tree);
        chunk.markUnsaved();
        scheduleSync(chunk);
    }

    public static void remove(ChunkAccess chunk, BlockPos pos) {
        CompoundTag trees = chunk.getExistingDataOrNull(ModAttachments.NATURAL_TREES);
        String key = Long.toString(pos.asLong());
        if (trees != null && trees.contains(key)) {
            trees.remove(key);
            scheduleSync(chunk);
        }
    }

    private static void scheduleSync(ChunkAccess chunk) {
        if (chunk instanceof LevelChunk loaded && loaded.getLevel() instanceof ServerLevel level
                && level.getServer().isSameThread()) {
            // Send provenance after the corresponding block updates, once per chunk for the batch.
            PENDING_SYNC.put(loaded, level.getServer().getTickCount() + 2);
        }
    }

    @SubscribeEvent
    public static void syncChangedTreeChunks(ServerTickEvent.Post event) {
        var server = event.getServer();
        PENDING_SYNC.entrySet().removeIf(entry -> {
            LevelChunk chunk = entry.getKey();
            if (!(chunk.getLevel() instanceof ServerLevel level) || level.getServer() != server) {
                return true;
            }
            if (server.getTickCount() < entry.getValue()) {
                return false;
            }
            if (level.getChunkSource().getChunkNow(chunk.getPos().x(), chunk.getPos().z()) == chunk) {
                chunk.syncData(ModAttachments.NATURAL_TREES.get());
            }
            return true;
        });
    }
}
