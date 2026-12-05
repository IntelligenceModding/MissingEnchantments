package de.artemis.missingenchantments.mixin;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;
import net.minecraft.world.entity.EntityReference;

@Mixin(ShulkerBullet.class)
public interface ShulkerBulletAccessor {
    @Accessor("finalTarget")
    void missingenchantments$setFinalTarget(@Nullable EntityReference<Entity> target);

    @Invoker("selectNextMoveDirection")
    void missingenchantments$chooseDirection(@Nullable Direction.Axis axis, Entity target);
}
