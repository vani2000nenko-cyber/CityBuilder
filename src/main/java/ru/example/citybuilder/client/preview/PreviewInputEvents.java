package ru.example.citybuilder.client.preview;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;
import ru.example.citybuilder.CityBuilderMod;

@Mod.EventBusSubscriber(modid = CityBuilderMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class PreviewInputEvents {
    private PreviewInputEvents() {
    }

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (!PlacementPreview.isActive() || event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }

        switch (event.getKey()) {
            case GLFW.GLFW_KEY_LEFT -> {
                PlacementPreview.move(-1, 0);
                event.setCanceled(true);
            }
            case GLFW.GLFW_KEY_RIGHT -> {
                PlacementPreview.move(1, 0);
                event.setCanceled(true);
            }
            case GLFW.GLFW_KEY_UP -> {
                PlacementPreview.move(0, -1);
                event.setCanceled(true);
            }
            case GLFW.GLFW_KEY_DOWN -> {
                PlacementPreview.move(0, 1);
                event.setCanceled(true);
            }
            case GLFW.GLFW_KEY_R -> {
                PlacementPreview.rotate();
                event.setCanceled(true);
            }
            case GLFW.GLFW_KEY_PAGE_UP -> {
                PlacementPreview.moveHeight(1);
                event.setCanceled(true);
            }
            case GLFW.GLFW_KEY_PAGE_DOWN -> {
                PlacementPreview.moveHeight(-1);
                event.setCanceled(true);
            }
            case GLFW.GLFW_KEY_ESCAPE -> {
                PlacementPreview.stop();
                event.setCanceled(true);
            }
            default -> {
            }
        }
    }
}
