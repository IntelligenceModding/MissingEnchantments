package de.artemis.missingenchantments.mixin;

import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;

@Mixin(MobEffectInstance.class)
public interface MobEffectInstanceAccessor {
    @Accessor("duration")
    void missingenchantments$setDuration(int duration);

    @Accessor("hiddenEffect")
    @Nullable MobEffectInstance missingenchantments$getHiddenEffect();

    @Accessor("hiddenEffect")
    void missingenchantments$setHiddenEffect(@Nullable MobEffectInstance hiddenEffect);
}
