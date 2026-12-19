package ru.example.citybuilder.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.example.citybuilder.CityBuilderMod;
import ru.example.citybuilder.client.gui.CityCatalogScreen;
import ru.example.citybuilder.client.preview.PlacementPreview;
import ru.example.citybuilder.network.CityNetwork;

@Mod.EventBusSubscriber(modid = CityBuilderMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientGameEvents {
    private static int statusTicks;

    private ClientGameEvents() { }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        if (PlacementPreview.isActive()) {
            PlacementPreview.updateFromLook();
            if (++statusTicks % 8 == 0) {
                var target = PlacementPreview.anchor();
                minecraft.player.displayClientMessage(Component.literal("Цель: " + target.getX() + ", "
                        + target.getY() + ", " + target.getZ() + " | Поворот: "
                        + (PlacementPreview.rotation() * 90) + "° | P установить · R повернуть · X отменить"), true);
            }
            while (ClientModEvents.ROTATE_PLACEMENT.consumeClick()) PlacementPreview.rotate();
            while (ClientModEvents.PLACE_PLACEMENT.consumeClick()) {
                CityNetwork.placeTemplate(PlacementPreview.rotation());
                PlacementPreview.stop();
                minecraft.player.displayClientMessage(Component.literal("Отправлена команда установки постройки."), true);
            }
            while (ClientModEvents.CANCEL_PLACEMENT.consumeClick()) {
                CityNetwork.cancelPlacement();
                PlacementPreview.stop();
                minecraft.player.displayClientMessage(Component.literal("Установка отменена."), true);
            }
            return;
        }

        while (ClientModEvents.OPEN_CATALOG.consumeClick()) {
            if (minecraft.gui.screen() == null) minecraft.gui.setScreen(new CityCatalogScreen());
        }
    }
}
