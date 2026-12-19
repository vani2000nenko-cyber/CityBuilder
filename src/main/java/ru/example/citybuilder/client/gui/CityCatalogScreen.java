package ru.example.citybuilder.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.example.citybuilder.catalog.StructureCategory;
import ru.example.citybuilder.client.preview.PlacementPreview;

import java.util.List;

public final class CityCatalogScreen extends Screen {
    private static final int PANEL_WIDTH = 470;
    private static final int PANEL_HEIGHT = 250;

    private StructureCategory selectedCategory = StructureCategory.ROADS;
    private String selectedPreset = "Прямая городская улица";

    public CityCatalogScreen() {
        super(Component.literal("Каталог городского строительства"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int categoryY = top + 34;

        for (StructureCategory category : StructureCategory.values()) {
            StructureCategory captured = category;
            this.addRenderableWidget(Button.builder(
                    Component.literal(category.title()),
                    button -> {
                        this.selectedCategory = captured;
                        this.selectedPreset = presetsFor(captured).get(0);
                        this.rebuildWidgets();
                    }
            ).bounds(left + 10, categoryY, 174, 23).build());
            categoryY += 26;
        }

        int contentX = left + 198;
        int contentWidth = PANEL_WIDTH - 210;
        int presetY = top + 60;
        for (String preset : presetsFor(this.selectedCategory)) {
            String captured = preset;
            this.addRenderableWidget(Button.builder(
                    Component.literal(preset),
                    button -> this.selectedPreset = captured
            ).bounds(contentX, presetY, contentWidth, 22).build());
            presetY += 25;
        }

        this.addRenderableWidget(Button.builder(
                Component.literal("Показать предпросмотр"),
                button -> {
                    PlacementPreview.start(this.selectedPreset);
                    net.minecraft.client.Minecraft.getInstance().gui.setScreen(new PlacementControlScreen());
                }
        ).bounds(contentX, top + 185, contentWidth, 22).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Закрыть"),
                button -> this.onClose()
        ).bounds(left + PANEL_WIDTH - 84, top + PANEL_HEIGHT - 27, 74, 20).build());
    }

    private static List<String> presetsFor(StructureCategory category) {
        return switch (category) {
            case ROADS -> List.of("Прямая городская улица", "Перекрёсток", "Поворот", "Пешеходный переход");
            case PARKS -> List.of("Сквер с дорожками", "Парк с аллеей", "Площадь с фонтаном", "Детская площадка");
            case APARTMENT_BUILDINGS -> List.of("Белорусская панельная девятиэтажка", "Российская панельная многоэтажка", "Кирпичный жилой дом", "Современный многоквартирный дом");
            case PRIVATE_HOUSES -> List.of("Современный одноэтажный коттедж", "Двухэтажный коттедж", "Дом с гаражом и террасой");
            case SHOPS -> List.of("Магазин уличного формата", "Продуктовый магазин", "Магазин с витринами");
            case SHOPPING_CENTERS -> List.of("Небольшой торговый центр", "Торговый центр с парковкой", "Крупный торговый центр");
        };
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE820242B);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 25, 0xFF303943);
        graphics.centeredText(this.font, this.title, this.width / 2, top + 8, 0xFFFFFFFF);
        graphics.text(this.font, "Разделы", left + 12, top + 27, 0xFFD8DEE9, false);
        graphics.text(this.font, this.selectedCategory.title(), left + 198, top + 37, 0xFFFFFFFF, false);
        graphics.text(this.font, "Стрелки — сдвиг; R — поворот", left + 198, top + 204, 0xFFAAB4C0, false);
        graphics.text(this.font, "Page Up / Down — высота; Esc — отмена", left + 10, top + PANEL_HEIGHT - 17, 0xFFAAB4C0, false);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
