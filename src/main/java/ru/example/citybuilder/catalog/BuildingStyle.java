package ru.example.citybuilder.catalog;

public enum BuildingStyle {
    MODERN_MINIMALISM("Современный минимализм"),
    BELARUSIAN_PANEL("Белорусская панельная застройка"),
    BELARUSIAN_BRICK("Белорусский кирпичный дом"),
    RUSSIAN_PANEL("Российская панельная застройка"),
    RUSSIAN_BRICK("Российский кирпичный дом"),
    CONTEMPORARY_COTTAGE("Современный коттедж"),
    STREET_SHOP("Магазин городской улицы"),
    SHOPPING_MALL("Современный торговый центр");

    private final String title;

    BuildingStyle(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}
