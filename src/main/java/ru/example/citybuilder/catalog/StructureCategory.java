package ru.example.citybuilder.catalog;

public enum StructureCategory {
    ROADS("Дороги и инфраструктура"),
    PARKS("Парки и общественные пространства"),
    APARTMENT_BUILDINGS("Многоквартирные дома"),
    PRIVATE_HOUSES("Современные частные дома"),
    SHOPS("Магазины"),
    SHOPPING_CENTERS("Торговые центры"),
    RURAL("Деревенские постройки");

    private final String title;

    StructureCategory(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}
