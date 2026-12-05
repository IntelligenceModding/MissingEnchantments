package de.artemis.missingenchantments.event;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.artemis.missingenchantments.MissingEnchantments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

import java.util.List;

@EventBusSubscriber(modid = MissingEnchantments.MOD_ID, value = Dist.CLIENT)
public final class VeinMinerPreview {
    private static final VoxelShape OUTLINE = Shapes.box(-0.002, -0.002, -0.002, 1.002, 1.002, 1.002);
    private static final int OUTLINE_COLOR = ARGB.colorFromFloat(0.9f, 0.25f, 1.0f, 0.8f);

    private VeinMinerPreview() {
    }

    @SubscribeEvent
    public static void onBlockHighlight(ExtractBlockOutlineRenderStateEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        ClientLevel level = event.getLevel();
        if (player == null || player.isSpectator() || minecraft.screen != null
                || !minecraft.hasShiftDown()) {
            return;
        }

        List<BlockPos> targets = LumberjackHandler.previewStripTargets(level, player, event.getHitResult());
        boolean stripping = !targets.isEmpty();
        BlockPos origin = event.getBlockPos();
        if (!stripping) {
            targets = VeinMinerHandler.findExtraBlocks(level, origin, level.getBlockState(origin), player);
            if (targets.isEmpty()) {
                return;
            }
        }

        List<BlockPos> preview = List.copyOf(targets);
        event.addCustomRenderer((outline, buffers, poses, translucentPass, renderState) -> {
            if (outline.isTranslucent() != translucentPass) {
                return false;
            }
            Vec3 camera = renderState.cameraRenderState.pos;
            VertexConsumer lines = buffers.getBuffer(RenderTypes.lines());
            if (!stripping) {
                drawOutline(poses, lines, camera, origin);
            }
            for (BlockPos pos : preview) {
                drawOutline(poses, lines, camera, pos);
            }
            return true;
        });
    }

    private static void drawOutline(PoseStack poses, VertexConsumer lines, Vec3 camera, BlockPos pos) {
        ShapeRenderer.renderShape(poses, lines, OUTLINE, pos.getX() - camera.x, pos.getY() - camera.y,
                pos.getZ() - camera.z, OUTLINE_COLOR, 2.0f);
    }
}
