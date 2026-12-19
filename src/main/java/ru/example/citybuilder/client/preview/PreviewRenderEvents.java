package ru.example.citybuilder.client.preview;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.phys.Vec3;
import ru.example.citybuilder.CityBuilderMod;

@Mod.EventBusSubscriber(modid = CityBuilderMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class PreviewRenderEvents {
    private PreviewRenderEvents() {
    }

    @SubscribeEvent
    public static void renderPreview(RenderLevelStageEvent event) {
        if (!PlacementPreview.isActive() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }

        BlockPos origin = PlacementPreview.anchor();
        int width = PlacementPreview.width();
        int length = PlacementPreview.length();
        int rotation = PlacementPreview.rotation();
        Camera camera = event.getCamera();
        Vec3 cameraPosition = camera.getPosition();
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        VertexConsumer lines = minecraft.renderBuffers().bufferSource().getBuffer(RenderType.lines());
        int floors = previewFloors(PlacementPreview.preset());
        float maxY = origin.getY() + floors;
        float maxX = origin.getX() + (rotation % 2 == 0 ? width : length);
        float maxZ = origin.getZ() + (rotation % 2 == 0 ? length : width);

        // Контур основания и высоты отмечен ярко-зелёным цветом.
        LevelRenderer.renderLineBox(
                poseStack,
                lines,
                origin.getX(), origin.getY(), origin.getZ(),
                maxX, maxY, maxZ,
                0.25F, 1.0F, 0.35F, 0.9F
        );

        // Шаговая сетка показывает границы предполагаемой постройки.
        for (int x = 1; x < (int) (maxX - origin.getX()); x++) {
            LevelRenderer.renderLineBox(
                    poseStack,
                    lines,
                    origin.getX() + x, origin.getY(), origin.getZ(),
                    origin.getX() + x + 0.002, maxY, maxZ,
                    0.25F, 0.8F, 0.3F, 0.25F
            );
        }
        for (int z = 1; z < (int) (maxZ - origin.getZ()); z++) {
            LevelRenderer.renderLineBox(
                    poseStack,
                    lines,
                    origin.getX(), origin.getY(), origin.getZ() + z,
                    maxX, maxY, origin.getZ() + z + 0.002,
                    0.25F, 0.8F, 0.3F, 0.25F
            );
        }

        poseStack.popPose();
        minecraft.renderBuffers().bufferSource().endBatch(RenderType.lines());
    }

    private static int previewFloors(String preset) {
        String lower = preset.toLowerCase(java.util.Locale.ROOT);
        if (lower.contains("девятиэтаж")) {
            return 27;
        }
        if (lower.contains("многоэтаж") || lower.contains("панельная")) {
            return 36;
        }
        if (lower.contains("торговый центр")) {
            return 9;
        }
        if (lower.contains("коттедж") || lower.contains("дом")) {
            return 7;
        }
        return 1;
    }
}
