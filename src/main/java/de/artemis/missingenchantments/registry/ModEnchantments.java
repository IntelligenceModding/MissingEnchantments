package de.artemis.missingenchantments.registry;

import de.artemis.missingenchantments.MissingEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

public final class ModEnchantments {
    public static final ResourceKey<Enchantment> AUTO_SMELT = key("auto_smelt");
    public static final ResourceKey<Enchantment> RESTORATION = key("restoration");
    public static final ResourceKey<Enchantment> LAVA_WALKER = key("lava_walker");
    public static final ResourceKey<Enchantment> VOID_WALKER = key("void_walker");
    public static final ResourceKey<Enchantment> SOULBOUND = key("soulbound");
    public static final ResourceKey<Enchantment> VELOCITY = key("velocity");
    public static final ResourceKey<Enchantment> ACCURACY = key("accuracy");
    public static final ResourceKey<Enchantment> REACH = key("reach");
    public static final ResourceKey<Enchantment> VEIN_MINER = key("vein_miner");
    public static final ResourceKey<Enchantment> EXPERIENCE_BOOST = key("experience_boost");
    public static final ResourceKey<Enchantment> MAGNET = key("magnet");
    public static final ResourceKey<Enchantment> LUMBERJACK = key("lumberjack");
    public static final ResourceKey<Enchantment> BEHEADING = key("beheading");
    public static final ResourceKey<Enchantment> POTION_PROTECTION = key("potion_protection");
    public static final ResourceKey<Enchantment> REFLECTION = key("reflection");
    public static final ResourceKey<Enchantment> WIDE_GUARD = key("wide_guard");
    public static final ResourceKey<Enchantment> LOW_GUARD = key("low_guard");
    public static final ResourceKey<Enchantment> TREASURE_HUNTER = key("treasure_hunter");
    public static final ResourceKey<Enchantment> AUTO_REEL = key("auto_reel");
    public static final ResourceKey<Enchantment> DEATH_WARD = key("death_ward");
    public static final ResourceKey<Enchantment> PICKPOCKET = key("pickpocket");
    public static final ResourceKey<Enchantment> FOOLS_GOLD = key("fools_gold");
    public static final ResourceKey<Enchantment> HEARTBOUND = key("heartbound");
    public static final ResourceKey<Enchantment> SILENT_STEP = key("silent_step");
    public static final ResourceKey<Enchantment> FARMER = key("farmer");

    private ModEnchantments() {
    }

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MissingEnchantments.MOD_ID, name));
    }
}
