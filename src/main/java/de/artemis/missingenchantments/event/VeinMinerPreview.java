package de.artemis.missingenchantments.event;

import com.mojang.blaze3d.vertex.VertexConsumer;
import de.artemis.missingenchantments.MissingEnchantments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

import java.util.List;

@EventBusSubscriber(modid = MissingEnchantments.MOD_ID, value = Dist.CLIENT)
public final class VeinMinerPreview {
    private VeinMinerPreview() {
    }

    @SubscribeEvent
    public static void onBlockHighlight(RenderHighlightEvent.Block event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        ClientLevel level = minecraft.level;
        if (player == null || level == null || player.isSpectator() || minecraft.screen != null
                || !Screen.hasShiftDown()) {
            return;
        }

        List<BlockPos> targets = LumberjackHandler.previewStripTargets(level, player, event.getTarget());
        boolean stripping = !targets.isEmpty();
        BlockPos origin = event.getTarget().getBlockPos();
        if (!stripping) {
            targets = VeinMinerHandler.findExtraBlocks(level, origin, level.getBlockState(origin), player);
            if (targets.isEmpty()) {
                return;
            }
        }

        Vec3 camera = event.getCamera().getPosition();
        VertexConsumer lines = event.getMultiBufferSource().getBuffer(RenderType.lines());
        if (!stripping) {
            drawOutline(event, lines, camera, origin);
        }
        for (BlockPos pos : targets) {
            drawOutline(event, lines, camera, pos);
        }
        event.setCanceled(true);
    }

    private static void drawOutline(RenderHighlightEvent.Block event, VertexConsumer lines, Vec3 camera, BlockPos pos) {
        AABB outline = new AABB(pos).inflate(0.002).move(-camera.x, -camera.y, -camera.z);
        LevelRenderer.renderLineBox(event.getPoseStack(), lines, outline, 0.25f, 1.0f, 0.8f, 0.9f);
    }
}
