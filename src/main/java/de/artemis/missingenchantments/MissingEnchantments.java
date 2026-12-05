package de.artemis.missingenchantments;

import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModAttachments;
import de.artemis.missingenchantments.registry.ModBlocks;
import de.artemis.missingenchantments.registry.ModCreativeTabs;
import de.artemis.missingenchantments.registry.ModItems;
import de.artemis.missingenchantments.registry.ModLootModifiers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(MissingEnchantments.MOD_ID)
public final class MissingEnchantments {
    public static final String MOD_ID = "missingenchantments";

    public MissingEnchantments(ModContainer container, IEventBus modEventBus) {
        container.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        ModAttachments.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModLootModifiers.register(modEventBus);
    }

    @Mod(value = MissingEnchantments.MOD_ID, dist = Dist.CLIENT)
    public static final class Client {
        public Client(ModContainer container) {
            container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }
    }
}
