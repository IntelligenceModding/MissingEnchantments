package de.artemis.missingenchantments.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;
import java.util.UUID;

@Mixin(ItemEntity.class)
public interface ItemEntityAccessor {
    @Nullable
    @Accessor("thrower")
    UUID missingenchantments$getThrower();
}
