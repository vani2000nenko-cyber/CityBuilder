package ru.example.citybuilder.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.example.citybuilder.catalog.StructureCategory;
import ru.example.citybuilder.client.preview.PlacementPreview;
import ru.example.citybuilder.network.CityNetwork;

import java.util.List;

public final class CityCatalogScreen extends Screen {
    private static final int PANEL_WIDTH = 470;
    private static final int PANEL_HEIGHT = 250;

    private StructureCategory selectedCategory = StructureCategory.ROADS;
    private String selectedPreset = "Городская улица с тротуарами";
    private int presetPage;

    public CityCatalogScreen() {
        super(Component.literal("MeCityBuilder — городской конструктор"));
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
                        this.presetPage = 0;
                        this.selectedPreset = presetsFor(captured).get(0);
                        this.rebuildWidgets();
                    }
            ).bounds(left + 10, categoryY, 174, 23).build());
            categoryY += 26;
        }

        int contentX = left + 198;
        int contentWidth = PANEL_WIDTH - 210;
        List<String> presets = presetsFor(this.selectedCategory);
        int pageSize = 4;
        int pageCount = (presets.size() + pageSize - 1) / pageSize;
        int start = this.presetPage * pageSize;
        int presetY = top + 60;
        for (String preset : presets.subList(start, Math.min(start + pageSize, presets.size()))) {
            String captured = preset;
            this.addRenderableWidget(Button.builder(
                    Component.literal(preset),
                    button -> this.selectedPreset = captured
            ).bounds(contentX, presetY, contentWidth, 22).build());
            presetY += 25;
        }
        this.addRenderableWidget(Button.builder(Component.literal("‹"), button -> {
            this.presetPage = Math.floorMod(this.presetPage - 1, pageCount);
            this.rebuildWidgets();
        }).bounds(contentX, top + 160, 28, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal((this.presetPage + 1) + " / " + pageCount), button -> { })
                .bounds(contentX + 32, top + 160, contentWidth - 64, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("›"), button -> {
            this.presetPage = (this.presetPage + 1) % pageCount;
            this.rebuildWidgets();
        }).bounds(contentX + contentWidth - 28, top + 160, 28, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Установить взглядом"),
                button -> {
                    CityNetwork.selectTemplate(this.selectedPreset);
                    PlacementPreview.start(this.selectedPreset);
                    net.minecraft.client.Minecraft.getInstance().gui.setScreen(null);
                    if (net.minecraft.client.Minecraft.getInstance().player != null) {
                        net.minecraft.client.Minecraft.getInstance().player.displayClientMessage(
                                Component.literal("Прицел наведите на поверхность. P — установить, R — повернуть, X — отменить."), true);
                    }
                }
        ).bounds(contentX, top + 185, contentWidth, 22).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Закрыть"),
                button -> this.onClose()
        ).bounds(left + PANEL_WIDTH - 84, top + PANEL_HEIGHT - 27, 74, 20).build());
    }

    private static List<String> presetsFor(StructureCategory category) {
        return switch (category) {
            case ROADS -> List.of("Городская улица с тротуарами", "Проспект с разделительной полосой", "Перекрёсток со светофорной зоной", "Пешеходный переход", "Поворотная улица");
            case PARKS -> List.of("Городской сквер с фонтаном", "Парк с центральной аллеей", "Площадь с клумбами", "Детская площадка с ограждением");
            case APARTMENT_BUILDINGS -> List.of("Белорусская панельная девятиэтажка", "Российская панельная башня", "Советская пятиэтажка", "Кирпичный жилой дом", "Современный ЖК с балконами", "Двенадцатиэтажный панельный дом", "Малоэтажный жилой квартал", "Кирпичная девятиэтажка с арками");
            case PRIVATE_HOUSES -> List.of("Кубический коттедж с витражами", "Дом с плоской крышей и террасой", "Двухэтажный дом с гаражом", "Современный таунхаус");
            case SHOPS -> List.of("Угловой магазин с витринами", "Продуктовый супермаркет", "Магазин у остановки");
            case SHOPPING_CENTERS -> List.of("Городской торговый центр", "ТЦ с атриумом и парковкой", "Крупный торговый комплекс");
            case RURAL -> List.of("Сельский дом с огородом", "Деревенский дом с хозяйственным двором");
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
