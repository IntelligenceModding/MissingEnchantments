package de.artemis.missingenchantments.registry;

import de.artemis.missingenchantments.MissingEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class ModBlockTags {
    /**
     * Blocks in this tag are never affected by the Auto Smelt enchantment, even if a smelting
     * recipe exists for their drop. Modpack developers and server owners add/remove entries here.
     */
    public static final TagKey<Block> AUTO_SMELT_BLACKLIST = tag("auto_smelt_blacklist");

    /**
     * Blocks in this tag are skipped (treated as if they weren't there) while the Void Walker
     * enchantment scans downward for real ground. Useful for invisible/marker blocks like
     * structure void that shouldn't count as something to stand on.
     */
    public static final TagKey<Block> VOID_WALKER_GROUND_IGNORE = tag("void_walker_ground_ignore");

    /**
     * Blocks the Vein Miner enchantment is allowed to chain-mine through. Only blocks of the same
     * type as the one the player directly broke, and present in this tag, are included in a chain.
     * Modpack developers and server owners add/remove entries here (defaults to vanilla/modded ores
     * via {@code #c:ores}).
     */
    public static final TagKey<Block> VEIN_MINER_COMPATIBLE = tag("vein_miner_compatible");

    private ModBlockTags() {
    }

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(MissingEnchantments.MOD_ID, name));
    }
}
