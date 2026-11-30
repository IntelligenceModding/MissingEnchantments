package de.artemis.missingenchantments.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.artemis.missingenchantments.registry.ModEnchantments;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER))
    private void missingenchantments$lowerRaisedShield(AbstractClientPlayer player, float partialTicks,
            float pitch, InteractionHand hand, float swingProgress, ItemStack stack, float equippedProgress,
            PoseStack poseStack, MultiBufferSource buffer, int combinedLight, CallbackInfo ci) {
        if (!player.isUsingItem() || player.getUsedItemHand() != hand
                || !stack.canPerformAction(ItemAbilities.SHIELD_BLOCK)) {
            return;
        }

        var enchantment = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(ModEnchantments.LOW_GUARD).orElse(null);
        if (enchantment == null || !enchantment.value().isSupportedItem(stack)) {
            return;
        }

        double drop = switch (stack.getEnchantmentLevel(enchantment)) {
            case 0 -> 0;
            case 1 -> 0.18;
            default -> 0.32;
        };
        // Apply in camera space before the shield's own model transforms.
        poseStack.translate(0, -drop, 0);
    }
}
