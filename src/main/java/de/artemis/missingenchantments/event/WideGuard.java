package de.artemis.missingenchantments.event;

import de.artemis.missingenchantments.config.Config;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class WideGuard {
    private static final double LEVEL_ONE_MIN_DOT = Math.cos(Math.toRadians(110));
    private static final double LEVEL_TWO_MIN_DOT = Math.cos(Math.toRadians(130));

    private WideGuard() {
    }

    public static boolean coversProjectile(LivingEntity defender, Vec3 incoming) {
        return covers(defender, incoming.scale(-1), level(defender));
    }

    public static boolean coversOutsideVanillaArc(LivingEntity defender, Vec3 towardsSource) {
        int level = level(defender);
        return level > 0 && covers(defender, towardsSource, level);
    }

    private static boolean covers(LivingEntity defender, Vec3 towardsSource, int level) {
        double horizontalDistance = towardsSource.horizontalDistance();
        if (horizontalDistance < 1.0E-6) {
            return false;
        }

        Vec3 facing = Vec3.directionFromRotation(0, defender.getYHeadRot());
        double forward = (facing.x * towardsSource.x + facing.z * towardsSource.z) / horizontalDistance;
        double minimum = switch (level) {
            case 0 -> 1.0E-6;
            case 1 -> LEVEL_ONE_MIN_DOT;
            default -> LEVEL_TWO_MIN_DOT;
        };
        return forward > minimum;
    }

    private static int level(LivingEntity defender) {
        if (!Config.SPEC.isLoaded() || !Config.WIDE_GUARD_ENABLED.get()) {
            return 0;
        }
        var enchantment = defender.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(ModEnchantments.WIDE_GUARD);
        var shield = defender.getUseItem();
        return enchantment.value().isSupportedItem(shield) ? shield.getEnchantmentLevel(enchantment) : 0;
    }
}
