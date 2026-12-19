package ru.example.citybuilder.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.example.citybuilder.client.preview.PlacementPreview;

public final class PlacementControlScreen extends Screen {
    private static final int PANEL_WIDTH = 218;
    private static final int PANEL_HEIGHT = 210;

    public PlacementControlScreen() {
        super(Component.literal("Управление размещением"));
    }

    @Override
    protected void init() {
        int left = this.width - PANEL_WIDTH - 12;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int buttonSize = 34;
        int padX = left + 14;
        int padY = top + 48;

        this.addRenderableWidget(Button.builder(Component.literal("↑"), button -> PlacementPreview.move(0, -1))
                .bounds(padX + buttonSize + 4, padY, buttonSize, buttonSize).build());
        this.addRenderableWidget(Button.builder(Component.literal("←"), button -> PlacementPreview.move(-1, 0))
                .bounds(padX, padY + buttonSize + 4, buttonSize, buttonSize).build());
        this.addRenderableWidget(Button.builder(Component.literal("→"), button -> PlacementPreview.move(1, 0))
                .bounds(padX + (buttonSize + 4) * 2, padY + buttonSize + 4, buttonSize, buttonSize).build());
        this.addRenderableWidget(Button.builder(Component.literal("↓"), button -> PlacementPreview.move(0, 1))
                .bounds(padX + buttonSize + 4, padY + (buttonSize + 4) * 2, buttonSize, buttonSize).build());

        int rightColumnX = left + 132;
        this.addRenderableWidget(Button.builder(Component.literal("Выше"), button -> PlacementPreview.moveHeight(1))
                .bounds(rightColumnX, padY, 72, 24).build());
        this.addRenderableWidget(Button.builder(Component.literal("Ниже"), button -> PlacementPreview.moveHeight(-1))
                .bounds(rightColumnX, padY + 28, 72, 24).build());
        this.addRenderableWidget(Button.builder(Component.literal("Поворот"), button -> PlacementPreview.rotate())
                .bounds(rightColumnX, padY + 56, 72, 24).build());

        this.addRenderableWidget(Button.builder(Component.literal("Отменить предпросмотр"), button -> {
            PlacementPreview.stop();
            Minecraft.getInstance().gui.setScreen(null);
        }).bounds(left + 12, top + PANEL_HEIGHT - 30, PANEL_WIDTH - 24, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int left = this.width - PANEL_WIDTH - 12;
        int top = (this.height - PANEL_HEIGHT) / 2;

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE820242B);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 24, 0xFF303943);
        graphics.centeredText(this.font, this.title, left + PANEL_WIDTH / 2, top + 7, 0xFFFFFFFF);
        graphics.text(this.font, "Шаблон: " + PlacementPreview.preset(), left + 12, top + 30, 0xFFFFFFFF, false);
        graphics.text(this.font, "Координаты: " + formatAnchor(), left + 12, top + 165, 0xFFD8DEE9, false);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private static String formatAnchor() {
        var pos = PlacementPreview.anchor();
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
