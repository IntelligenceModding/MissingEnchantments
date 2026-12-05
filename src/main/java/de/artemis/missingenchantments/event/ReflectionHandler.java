package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.MissingEnchantments;
import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.mixin.FireworkRocketAccessor;
import de.artemis.missingenchantments.mixin.ProjectileAccessor;
import de.artemis.missingenchantments.mixin.ShulkerBulletAccessor;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

@EventBusSubscriber(modid = MissingEnchantments.MOD_ID)
public final class ReflectionHandler {
    private static final String LAST_SHIELD = "missingenchantments:reflection_shield";
    private static final String REFLECTED_AT = "missingenchantments:reflected_at";

    private ReflectionHandler() {
    }

    // Intercept the impact itself. Some projectiles never deal blockable damage or disappear on hit.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (!(projectile.level() instanceof ServerLevel level)
                || !(event.getRayTraceResult() instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity defender) || !defender.isAlive() || !projectile.isAlive()) {
            return;
        }

        var data = projectile.getPersistentData();
        long tick = level.getGameTime();
        if (defender.getUUID().equals(data.read(LAST_SHIELD, UUIDUtil.CODEC).orElse(null))) {
            long elapsed = tick - data.getLongOr(REFLECTED_AT, 0L);
            if (elapsed >= 0 && elapsed <= 2) {
                event.setCanceled(true);
                return;
            }
        }
        Entity shooter = projectile.getOwner();
        if (shooter == defender || !defender.isBlocking() || !Config.SPEC.isLoaded() || !Config.REFLECTION_ENABLED.get()
                || (projectile instanceof FireworkRocketEntity rocket
                        && ((FireworkRocketAccessor) rocket).missingenchantments$isAttached())) {
            return;
        }

        Vec3 incoming = projectile.getDeltaMovement();
        if (!WideGuard.coversProjectile(defender, incoming)) {
            return;
        }
        var shield = defender.getUseItem();
        var reflection = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.REFLECTION);
        if (shield.getEnchantmentLevel(reflection) == 0 || !reflection.value().isSupportedItem(shield)) {
            return;
        }

        Vec3 toShooter = shooter != null && shooter.isAlive() && shooter.level() == level
                ? shooter.getBoundingBox().getCenter().subtract(projectile.position()) : Vec3.ZERO;
        Vec3 direction = (toShooter.lengthSqr() > 1.0E-6 ? toShooter : incoming.scale(-1)).normalize();
        float speed = (float) Math.max(0.75, incoming.length());
        if (!redirect(projectile, defender, shooter, direction, speed)) {
            return;
        }

        if (projectile instanceof FireworkRocketEntity rocket) {
            FireworkRocketAccessor fuse = (FireworkRocketAccessor) rocket;
            int returnTicks = Mth.clamp(Mth.ceil(toShooter.length() / speed) + 4, 8, 80);
            fuse.missingenchantments$setLifetime(
                    Math.max(fuse.missingenchantments$getLifetime(), fuse.missingenchantments$getLife() + returnTicks));
        } else if (projectile instanceof ShulkerBullet bullet) {
            ShulkerBulletAccessor homing = (ShulkerBulletAccessor) bullet;
            homing.missingenchantments$setFinalTarget(EntityReference.of(shooter));
            if (shooter != null && shooter.isAlive() && shooter.level() == level) {
                homing.missingenchantments$chooseDirection(null, shooter);
            }
        }

        data.store(LAST_SHIELD, UUIDUtil.CODEC, defender.getUUID());
        data.putLong(REFLECTED_AT, tick);
        projectile.hurtMarked = true;
        event.setCanceled(true);
        shield.hurtAndBreak(1, defender, defender.getUsedItemHand().asEquipmentSlot());
        level.playSound(null, defender, SoundEvents.SHIELD_BLOCK.value(), defender.getSoundSource(), 1.0f, 1.0f);
    }

    private static boolean redirect(Projectile projectile, LivingEntity defender, Entity shooter, Vec3 direction, float speed) {
        // Pearls and bobbers retain the original thrower for teleportation and reeling.
        Entity owner = projectile instanceof ThrownEnderpearl || projectile instanceof FishingHook ? shooter : defender;
        AbstractArrow.Pickup pickup = projectile instanceof AbstractArrow arrow ? arrow.pickup : null;
        ProjectileDeflection aim = (shot, target, random) -> shot.shoot(direction.x, direction.y, direction.z, speed, 0);
        if (!projectile.deflect(aim, defender, EntityReference.of(owner), true)) {
            if (!(projectile instanceof AbstractWindCharge)) {
                return false;
            }
            // A freshly launched wind charge can reject normal melee deflection.
            projectile.shoot(direction.x, direction.y, direction.z, speed, 0);
            projectile.setOwner(owner);
        }
        if (owner != shooter) {
            ((ProjectileAccessor) projectile).missingenchantments$setLeftOwner(false);
        }
        if (projectile instanceof AbstractArrow arrow) {
            arrow.pickup = pickup;
        }
        return true;
    }
}
