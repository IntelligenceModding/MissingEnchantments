package de.artemis.missingenchantments.mixin;

import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FireworkRocketEntity.class)
public interface FireworkRocketAccessor {
    @Accessor("life")
    int missingenchantments$getLife();

    @Accessor("lifetime")
    int missingenchantments$getLifetime();

    @Accessor("lifetime")
    void missingenchantments$setLifetime(int lifetime);

    @Invoker("isAttachedToEntity")
    boolean missingenchantments$isAttached();
}
