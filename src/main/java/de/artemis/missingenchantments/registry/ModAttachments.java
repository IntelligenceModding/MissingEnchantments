package de.artemis.missingenchantments.registry;

import com.mojang.serialization.MapCodec;
import de.artemis.missingenchantments.MissingEnchantments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {
    private static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MissingEnchantments.MOD_ID);

    public static final Supplier<AttachmentType<CompoundTag>> NATURAL_TREES = TYPES.register("natural_trees",
            () -> AttachmentType.builder(() -> new CompoundTag())
                    // Keep the existing position-to-UUID map directly under the attachment key.
                    .serialize(MapCodec.assumeMapUnsafe(CompoundTag.CODEC), tag -> !tag.isEmpty())
                    .sync(ByteBufCodecs.COMPOUND_TAG)
                    .build());

    private ModAttachments() {
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }
}
