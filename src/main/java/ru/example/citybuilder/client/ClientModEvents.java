package ru.example.citybuilder.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;
import ru.example.citybuilder.CityBuilderMod;

@Mod.EventBusSubscriber(
        modid = CityBuilderMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class ClientModEvents {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(CityBuilderMod.MOD_ID, "controls")
    );

    public static final KeyMapping OPEN_CATALOG = mapping("key.citybuilder.open_catalog", GLFW.GLFW_KEY_G);
    public static final KeyMapping PLACE_PLACEMENT = mapping("key.citybuilder.place", GLFW.GLFW_KEY_P);
    public static final KeyMapping ROTATE_PLACEMENT = mapping("key.citybuilder.rotate", GLFW.GLFW_KEY_R);
    public static final KeyMapping CANCEL_PLACEMENT = mapping("key.citybuilder.cancel", GLFW.GLFW_KEY_X);

    private ClientModEvents() { }

    private static KeyMapping mapping(String translationKey, int defaultKey) {
        return new KeyMapping(translationKey, InputConstants.Type.KEYSYM, defaultKey, CATEGORY);
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_CATALOG);
        event.register(PLACE_PLACEMENT);
        event.register(ROTATE_PLACEMENT);
        event.register(CANCEL_PLACEMENT);
    }
}
