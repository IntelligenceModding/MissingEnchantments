package de.artemis.missingenchantments.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;

@Mixin(ItemEntity.class)
public interface ItemEntityAccessor {
    @Nullable
    @Accessor("thrower")
    EntityReference<Entity> missingenchantments$getThrower();
}
