package ru.example.citybuilder.client.gui;

import net.minecraft.client.gui.GuiGraphics;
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
    private String status = "Выберите раздел, шаблон и нажмите «Подготовить»";

    public CityCatalogScreen() {
        super(Component.literal("Каталог городского строительства"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int categoryX = left + 10;
        int categoryWidth = 174;
        int y = top + 34;

        for (StructureCategory category : StructureCategory.values()) {
            StructureCategory captured = category;
            this.addRenderableWidget(Button.builder(
                    Component.literal(category.title()),
                    button -> {
                        this.selectedCategory = captured;
                        List<String> presets = presetsFor(captured);
                        this.selectedPreset = presets.get(0);
                        this.status = "Раздел выбран: " + captured.title();
                        this.rebuildWidgets();
                    }
            ).bounds(categoryX, y, categoryWidth, 23).build());
            y += 26;
        }

        int contentX = left + 198;
        int contentWidth = PANEL_WIDTH - 210;
        List<String> presets = presetsFor(this.selectedCategory);
        int presetY = top + 60;
        for (String preset : presets) {
            String captured = preset;
            this.addRenderableWidget(Button.builder(
                    Component.literal(preset),
                    button -> {
                        this.selectedPreset = captured;
                        this.status = "Шаблон выбран: " + captured;
                    }
            ).bounds(contentX, presetY, contentWidth, 22).build());
            presetY += 25;
        }

        this.addRenderableWidget(Button.builder(
                Component.literal("Показать голограмму"),
                button -> {
                    PlacementPreview.start(this.selectedPreset);
                    this.onClose();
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
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE820242B);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 25, 0xFF303943);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, top + 8, 0xFFFFFF);
        graphics.drawString(this.font, "Разделы", left + 12, top + 27, 0xD8DEE9, false);
        graphics.drawString(this.font, this.selectedCategory.title(), left + 198, top + 37, 0xFFFFFF, false);
        graphics.drawString(this.font, "Стиль оформления: " + this.styleLabel(), left + 198, top + 165, 0xC8D0DA, false);
        graphics.drawString(this.font, "Стрелки: сдвиг   R: поворот", left + 198, top + 204, 0xAAB4C0, false);
        graphics.drawString(this.font, "Page Up / Down: высота   Esc: отмена", left + 10, top + PANEL_HEIGHT - 17, 0xAAB4C0, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private String styleLabel() {
        return switch (this.selectedCategory) {
            case APARTMENT_BUILDINGS -> this.selectedPreset.contains("Белорусская") ? "Белорусская застройка"
                    : this.selectedPreset.contains("Российская") ? "Российская застройка" : "Современный";
            case PRIVATE_HOUSES -> "Современный минимализм";
            case SHOPS, SHOPPING_CENTERS -> "Современная коммерческая архитектура";
            case PARKS -> "Городское озеленение";
            case ROADS -> "Городская инфраструктура";
        };
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
