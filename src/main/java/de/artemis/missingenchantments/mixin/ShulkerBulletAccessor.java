package de.artemis.missingenchantments.mixin;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;
import java.util.UUID;

@Mixin(ShulkerBullet.class)
public interface ShulkerBulletAccessor {
    @Accessor("finalTarget")
    void missingenchantments$setFinalTarget(@Nullable Entity target);

    @Accessor("targetId")
    void missingenchantments$setTargetId(@Nullable UUID id);

    @Invoker("selectNextMoveDirection")
    void missingenchantments$chooseDirection(@Nullable Direction.Axis axis);
}
