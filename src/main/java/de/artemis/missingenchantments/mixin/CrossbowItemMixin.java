package de.artemis.missingenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.artemis.missingenchantments.event.MagnetHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {
    @ModifyReturnValue(method = "createProjectile", at = @At("RETURN"))
    private Projectile missingenchantments$rememberMagnetCrossbow(Projectile projectile, Level level,
            LivingEntity shooter, ItemStack weapon) {
        if (shooter instanceof ServerPlayer player && projectile instanceof FireworkRocketEntity firework) {
            MagnetHandler.markCrossbowFirework(player, weapon, firework);
        }
        return projectile;
    }
}
