# Missing Enchantments Config

Missing Enchantments has a single server config controlling which effects are enabled and how they're tuned.

The server config is registered as a NeoForge server config, so multiplayer clients receive the server's values when they connect. A normal player connected to someone else's server cannot change these values; see [In-game Config Screen](#in-game-config-screen) below.

```text
serverconfig/missingenchantments-server.toml
```

On a dedicated server this is under the world's `serverconfig` directory, normally:

```text
world/serverconfig/missingenchantments-server.toml
```

For an integrated singleplayer world, it is under that world's save folder:

```text
saves/<world_name>/serverconfig/missingenchantments-server.toml
```

## In-game Config Screen

Open **Mods → Missing Enchantments → Config** to view and edit these values. While connected to a remote server you don't operate (including most multiplayer sessions), the screen is read-only; it only allows editing when you are hosting the world or server yourself. This prevents a connecting player from tampering with another server's gameplay balance.

## Server Config

| Key | Default | Meaning |
| --- | --- | --- |
| `autoSmeltEnabled` | `true` | Auto Smelt automatically smelts eligible block drops. Disabling keeps the enchantment obtainable but inert. |
| `anvilIgnoreCostCap` | `true` | Anvils ignore the vanilla "Too Expensive!" cutoff (cost ≥ 40 levels). |
| `anvilIgnoreRepairPenalty` | `true` | Anvils skip the vanilla "prior work penalty" that doubles an item's base anvil cost every time it's combined. |
| `restorationEnabled` | `true` | Restoration repairs every eligible item in the inventory on xp pickup, consuming all of that xp instead of only repairing one equipped/held item. |
| `restorationManualRepairEnabled` | `true` | Shift-right-clicking a damaged Restoration item spends banked xp to repair it on demand, independent of the automatic xp-pickup repair above. |
| `voidWalkerEnabled` | `true` | Void Walker forms temporary crust over genuine void (no ground anywhere below, not just open air above real ground). |
| `voidWalkerScanDepth` | `384` (16–4096) | How many blocks straight down Void Walker scans before concluding there's genuinely no ground. Higher is stricter but costs more per check; lower is cheaper but more lenient. |
| `soulboundEnabled` | `true` | Soulbound keeps enchanted items with the player on death instead of dropping them. |
| `soulboundDurabilityCostPercent` | `25` (1–100) | Percentage of an item's maximum durability Soulbound consumes to keep it on death. If the item lacks enough durability, it's lost anyway. |
| `soulboundLootEnabled` | `true` | Soulbound-enchanted books can drop from the data-driven loot modifier instances (by default: the Wither, the Ender Dragon, Ancient City chests, and End City treasure chests). |
| `soulboundBossDropChance` | `0.15` (0.0–1.0) | Chance that a boss loot modifier instance tagged "boss" (by default: Wither, Ender Dragon) drops a Soulbound book. |
| `soulboundRareLootChance` | `0.02` (0.0–1.0) | Chance that a rare-loot modifier instance tagged "rare" (by default: Ancient City/End City chests) drops a Soulbound book. |
| `velocityEnabled` | `true` | Velocity speeds up arrows fired from an enchanted bow or crossbow. |
| `velocitySpeedBonusPerLevel` | `0.2` (0.0–2.0) | Extra arrow speed per level of Velocity, as a fraction of the arrow's normal speed. Scaling speed and range together keeps flight time roughly the same. |
| `accuracyEnabled` | `true` | Accuracy removes an arrow's random vanilla spread when fired from an enchanted bow or crossbow. |
| `veinMinerEnabled` | `true` | Vein Miner chain-mines connected matching blocks when breaking one by hand. |
| `veinMinerMaxBlocksLevel1`–`veinMinerMaxBlocksLevel5` | `4` / `8` / `16` / `32` / `64` (1–512 each) | Maximum total blocks (including the one directly broken) Vein Miner can destroy in one chain, per enchantment level. |
| `veinMinerXpCostPerBlock` | `1` (0–100) | Experience charged per extra block chain-mined beyond the one directly broken. The chain mines only as many extra blocks as the player can afford; `0` makes chains free. |
| `magnetEnabled` | `true` | Mining and killing with Magnet pulls item drops toward the player. |
| `lumberjackEnabled` | `true` | Lumberjack axes can fell and strip naturally generated trees in batches. |
| `beheadingEnabled` | `true` | Beheading adds a bonus head drop chance to eligible mob kills. |
| `potionProtectionEnabled` | `true` | Potion Protection shortens harmful status effects and reduces their damage. |
| `reflectionEnabled` | `true` | A raised Reflection shield redirects projectiles that hit it from the front. |
| `wideGuardEnabled` | `true` | Wide Guard increases the horizontal blocking angle of an enchanted shield. |
| `deathWardEnabled` | `true` | A Death Ward-enchanted totem can activate from anywhere in the inventory, not just the hands. |
| `pickpocketEnabled` | `true` | Reeling in an entity hooked with a Pickpocket-enchanted fishing rod steals its held main-hand or off-hand item. |
| `foolsGoldEnabled` | `true` | Wearing armor enchanted with Fool's Gold makes piglins treat the player as neutral, the same way gold armor does. |
| `heartboundEnabled` | `true` | A Heartbound item left unclaimed in the world teleports back to whoever dropped it. |
| `heartboundReturnDelayTicks` | `600` (0–72000) | How many ticks (20 per second) a Heartbound item waits on the ground, unclaimed, before teleporting back. It won't despawn while waiting for its owner to come online. |
| `silentStepEnabled` | `true` | Silent Step boots prevent trampling farmland, suppress movement vibrations (and Warden detection from them), and shrink how far mobs can notice the wearer. |
| `silentStepVisibilityMultiplier` | `0.5` (0.0–1.0) | Multiplies the wearer's visibility to mobs, the same way sneaking (0.8x) and invisibility (0.7x) already do. Lower is stealthier; `1.0` means no change. |
| `farmerEnabled` | `true` | A Farmer-enchanted hoe lets right-clicking a fully grown crop harvest and immediately replant it, applying the hoe's other enchantments (e.g. Fortune) to the drops. |

Each `*Enabled` toggle disables only the enchantment's effect; the enchantment itself remains obtainable and can still be applied to items unless removed elsewhere (e.g. from loot tables or the enchanting/anvil tag groups).

No options require a restart; changes take effect the next time the relevant action occurs.
