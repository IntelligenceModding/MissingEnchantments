package de.artemis.missingenchantments.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue AUTO_SMELT_ENABLED = BUILDER
            .comment("Whether the Auto Smelt enchantment automatically smelts eligible block drops.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("autoSmeltEnabled", true);

    public static final ModConfigSpec.BooleanValue ANVIL_IGNORE_COST_CAP = BUILDER
            .comment("Whether anvils ignore the vanilla \"Too Expensive!\" cutoff (cost >= 40 levels).",
                    "Set to false to restore the vanilla cutoff.")
            .define("anvilIgnoreCostCap", true);

    public static final ModConfigSpec.BooleanValue ANVIL_IGNORE_REPAIR_PENALTY = BUILDER
            .comment("Whether anvils skip the vanilla \"prior work penalty\" that doubles an item's base anvil cost every time it is combined.",
                    "Set to false to restore the vanilla escalating penalty.")
            .define("anvilIgnoreRepairPenalty", true);

    public static final ModConfigSpec.BooleanValue RESTORATION_ENABLED = BUILDER
            .comment("Whether the Restoration enchantment repairs every eligible item in the player's inventory on xp pickup, consuming all of that xp instead of only repairing one equipped/held item.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("restorationEnabled", true);

    public static final ModConfigSpec.BooleanValue RESTORATION_MANUAL_REPAIR_ENABLED = BUILDER
            .comment("Whether shift-right-clicking a damaged item enchanted with Restoration spends banked experience to repair it on demand.",
                    "Set to false to disable manual on-demand repair while keeping the automatic xp-pickup repair above.")
            .define("restorationManualRepairEnabled", true);

    public static final ModConfigSpec.BooleanValue VOID_WALKER_ENABLED = BUILDER
            .comment("Whether the Void Walker enchantment forms temporary crust over genuine void (no ground anywhere below, not just open air above real ground).",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("voidWalkerEnabled", true);

    public static final ModConfigSpec.IntValue VOID_WALKER_SCAN_DEPTH = BUILDER
            .comment("How many blocks straight down Void Walker scans beneath a player before concluding there is genuinely no ground there.",
                    "Higher is stricter (less likely to mistake a deep cave/ravine for void) but costs more per check. Lower is more lenient and cheaper.")
            .defineInRange("voidWalkerScanDepth", 384, 16, 4096);

    public static final ModConfigSpec.BooleanValue SOULBOUND_ENABLED = BUILDER
            .comment("Whether the Soulbound enchantment keeps enchanted items with the player on death instead of dropping them.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("soulboundEnabled", true);

    public static final ModConfigSpec.IntValue SOULBOUND_DURABILITY_COST_PERCENT = BUILDER
            .comment("Percentage of an item's maximum durability that Soulbound consumes to keep it on death.",
                    "If the item does not have enough durability remaining to pay this cost, it is lost anyway.")
            .defineInRange("soulboundDurabilityCostPercent", 25, 1, 100);

    public static final ModConfigSpec.BooleanValue SOULBOUND_LOOT_ENABLED = BUILDER
            .comment("Whether Soulbound-enchanted books can drop from the loot tables listed in the data-driven loot modifier instances",
                    "(by default: the Wither, the Ender Dragon, Ancient City chests, and End City treasure chests).",
                    "Set to false to make Soulbound obtainable only through other means (e.g. crafting/trading, if configured elsewhere).")
            .define("soulboundLootEnabled", true);

    public static final ModConfigSpec.DoubleValue SOULBOUND_BOSS_DROP_CHANCE = BUILDER
            .comment("Chance (0.0-1.0) that a boss loot modifier instance tagged \"boss\" (by default: Wither, Ender Dragon) drops a Soulbound book.")
            .defineInRange("soulboundBossDropChance", 0.15, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue SOULBOUND_RARE_LOOT_CHANCE = BUILDER
            .comment("Chance (0.0-1.0) that a rare-loot modifier instance tagged \"rare\" (by default: Ancient City/End City chests) drops a Soulbound book.")
            .defineInRange("soulboundRareLootChance", 0.02, 0.0, 1.0);

    public static final ModConfigSpec.BooleanValue VELOCITY_ENABLED = BUILDER
            .comment("Whether the Velocity enchantment speeds up arrows fired from an enchanted bow or crossbow.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("velocityEnabled", true);

    public static final ModConfigSpec.DoubleValue VELOCITY_SPEED_BONUS_PER_LEVEL = BUILDER
            .comment("Extra arrow speed per level of Velocity, as a fraction of the arrow's normal speed (0.2 = +20% per level).",
                    "Scaling both speed and range together keeps arrow flight time roughly the same instead of making arrows hang in the air longer.")
            .defineInRange("velocitySpeedBonusPerLevel", 0.2, 0.0, 2.0);

    public static final ModConfigSpec.BooleanValue ACCURACY_ENABLED = BUILDER
            .comment("Whether the Accuracy enchantment removes an arrow's random vanilla spread when fired from an enchanted bow or crossbow.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("accuracyEnabled", true);

    public static final ModConfigSpec.BooleanValue VEIN_MINER_ENABLED = BUILDER
            .comment("Whether the Vein Miner enchantment chain-mines connected matching blocks when breaking one by hand.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("veinMinerEnabled", true);

    public static final ModConfigSpec.IntValue VEIN_MINER_MAX_BLOCKS_LEVEL_1 = BUILDER
            .comment("Maximum total blocks (including the one directly broken) Vein Miner level 1 can destroy in one chain.")
            .defineInRange("veinMinerMaxBlocksLevel1", 4, 1, 512);

    public static final ModConfigSpec.IntValue VEIN_MINER_MAX_BLOCKS_LEVEL_2 = BUILDER
            .comment("Maximum total blocks (including the one directly broken) Vein Miner level 2 can destroy in one chain.")
            .defineInRange("veinMinerMaxBlocksLevel2", 8, 1, 512);

    public static final ModConfigSpec.IntValue VEIN_MINER_MAX_BLOCKS_LEVEL_3 = BUILDER
            .comment("Maximum total blocks (including the one directly broken) Vein Miner level 3 can destroy in one chain.")
            .defineInRange("veinMinerMaxBlocksLevel3", 16, 1, 512);

    public static final ModConfigSpec.IntValue VEIN_MINER_MAX_BLOCKS_LEVEL_4 = BUILDER
            .comment("Maximum total blocks (including the one directly broken) Vein Miner level 4 can destroy in one chain.")
            .defineInRange("veinMinerMaxBlocksLevel4", 32, 1, 512);

    public static final ModConfigSpec.IntValue VEIN_MINER_MAX_BLOCKS_LEVEL_5 = BUILDER
            .comment("Maximum total blocks (including the one directly broken) Vein Miner level 5 can destroy in one chain.")
            .defineInRange("veinMinerMaxBlocksLevel5", 64, 1, 512);

    public static final ModConfigSpec.IntValue VEIN_MINER_XP_COST_PER_BLOCK = BUILDER
            .comment("Experience points charged to the player for each extra block Vein Miner chain-mines beyond the one directly broken.",
                    "The chain mines only as many extra blocks as the player can afford. A cost of 0 makes chains free.")
            .defineInRange("veinMinerXpCostPerBlock", 1, 0, 100);

    public static final ModConfigSpec.BooleanValue MAGNET_ENABLED = BUILDER
            .comment("Whether mining and killing with Magnet pulls item drops toward the player.")
            .define("magnetEnabled", true);

    public static final ModConfigSpec.BooleanValue LUMBERJACK_ENABLED = BUILDER
            .comment("Whether Lumberjack axes can fell and strip naturally generated trees in batches.")
            .define("lumberjackEnabled", true);

    public static final ModConfigSpec.BooleanValue BEHEADING_ENABLED = BUILDER
            .comment("Whether Beheading adds a bonus head drop chance to eligible mob kills.")
            .define("beheadingEnabled", true);

    public static final ModConfigSpec.BooleanValue POTION_PROTECTION_ENABLED = BUILDER
            .comment("Whether Potion Protection shortens harmful status effects and reduces their damage.")
            .define("potionProtectionEnabled", true);

    public static final ModConfigSpec.BooleanValue REFLECTION_ENABLED = BUILDER
            .comment("Whether a raised Reflection shield redirects projectiles that hit it from the front.")
            .define("reflectionEnabled", true);

    public static final ModConfigSpec.BooleanValue WIDE_GUARD_ENABLED = BUILDER
            .comment("Whether Wide Guard increases the horizontal blocking angle of an enchanted shield.")
            .define("wideGuardEnabled", true);

    public static final ModConfigSpec.BooleanValue DEATH_WARD_ENABLED = BUILDER
            .comment("Whether a Death Ward-enchanted totem can activate from anywhere in the player's inventory, not just the hands.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("deathWardEnabled", true);

    public static final ModConfigSpec.BooleanValue PICKPOCKET_ENABLED = BUILDER
            .comment("Whether reeling in an entity hooked with a Pickpocket-enchanted fishing rod steals its held main-hand or off-hand item.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("pickpocketEnabled", true);

    public static final ModConfigSpec.BooleanValue FOOLS_GOLD_ENABLED = BUILDER
            .comment("Whether wearing a piece of armor enchanted with Fool's Gold makes piglins treat the player as neutral, the same way wearing gold armor does.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("foolsGoldEnabled", true);

    public static final ModConfigSpec.BooleanValue HEARTBOUND_ENABLED = BUILDER
            .comment("Whether a Heartbound item left unclaimed in the world teleports back to whoever dropped it.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("heartboundEnabled", true);

    public static final ModConfigSpec.IntValue HEARTBOUND_RETURN_DELAY_TICKS = BUILDER
            .comment("How many ticks (20 per second) a Heartbound item waits on the ground, unclaimed, before teleporting back to its owner.",
                    "The item will not despawn while waiting for its owner to come online.")
            .defineInRange("heartboundReturnDelayTicks", 600, 0, 72000);

    public static final ModConfigSpec.BooleanValue SILENT_STEP_ENABLED = BUILDER
            .comment("Whether Silent Step boots prevent trampling farmland, suppress movement vibrations (and Warden detection from them), and shrink how far mobs can notice the wearer.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("silentStepEnabled", true);

    public static final ModConfigSpec.DoubleValue SILENT_STEP_VISIBILITY_MULTIPLIER = BUILDER
            .comment("Multiplies the wearer's visibility to mobs, the same way sneaking (0.8x) and invisibility (0.7x) already do, shrinking their effective detection/aggro range.",
                    "Lower is stealthier. 1.0 means no change.")
            .defineInRange("silentStepVisibilityMultiplier", 0.5, 0.0, 1.0);

    public static final ModConfigSpec.BooleanValue FARMER_ENABLED = BUILDER
            .comment("Whether a Farmer-enchanted hoe lets right-clicking a fully grown crop harvest it and immediately replant it, applying the hoe's other enchantments (e.g. Fortune) to the drops.",
                    "Set to false to disable the effect while still allowing the enchantment to be obtained/applied.")
            .define("farmerEnabled", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
    }
}
