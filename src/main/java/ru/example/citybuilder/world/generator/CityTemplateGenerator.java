package ru.example.citybuilder.world.generator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import ru.example.citybuilder.world.placement.PlacementUndoManager;

import java.util.Locale;
import java.util.Objects;

/** Серверный генератор готовых городских композиций из блоков ванильного реестра. */
public final class CityTemplateGenerator {
    private static final int MAX_TEMPLATE_BLOCKS = 32768;

    private CityTemplateGenerator() {
    }

    /**
     * Создаёт выбранную композицию в одиночном мире (на его встроенном сервере) или на Forge-сервере.
     * anchor — нижний ближний угол участка; rotation — число поворотов по часовой стрелке на 90 градусов.
     */
    public static int place(ServerLevel level, BlockPos anchor, String presetName, int rotation) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(anchor, "anchor");
        Objects.requireNonNull(presetName, "presetName");

        String name = presetName.toLowerCase(Locale.ROOT);
        if (name.contains("дорог") || name.contains("улиц") || name.contains("проспект") || name.contains("перекрёст")
                || name.contains("переход") || name.contains("поворот")) {
            return road(level, anchor, rotation, name);
        }
        if (name.contains("парк") || name.contains("сквер") || name.contains("площад")
                || name.contains("алле") || name.contains("детск")) {
            return park(level, anchor, rotation, name);
        }
        if (name.contains("коттедж") || name.contains("частн") || name.contains("гараж")
                || name.contains("одноэтаж") || name.contains("двухэтаж") || name.contains("таунхаус")
                || name.contains("плоской крышей")) {
            return cottage(level, anchor, rotation, name);
        }
        if (name.contains("магазин") || name.contains("продукт")) {
            return shop(level, anchor, rotation, name);
        }
        if (name.contains("торгов") || name.contains("тц")) {
            return mall(level, anchor, rotation, name);
        }
        return apartment(level, anchor, rotation, name);
    }

    private static int road(ServerLevel level, BlockPos pos, int rotation, String name) {
        int width = name.contains("перекрёст") ? 17 : 11;
        int depth = name.contains("перекрёст") ? 17 : 31;
        Site s = new Site(level, pos, width, depth, rotation);
        s.fill(0, 0, 0, width - 1, 0, depth - 1, "smooth_stone");
        for (int z = 0; z < depth; z++) {
            for (int x = 2; x < width - 2; x++) {
                if (name.contains("поворот") && z >= depth / 2 && x < width / 2 + 1) continue;
                s.block(x, 0, z, "gray_concrete");
            }
            s.block(1, 0, z, "stone_bricks");
            s.block(width - 2, 0, z, "stone_bricks");
            s.block(0, 0, z, "smooth_stone_slab");
            s.block(width - 1, 0, z, "smooth_stone_slab");
        }
        if (name.contains("проспект")) {
            for (int z = 2; z < depth - 2; z++) {
                s.fill(width / 2 - 1, 0, z, width / 2, 0, z, "smooth_stone");
                if (z % 8 == 4) {
                    s.fill(width / 2 - 1, 1, z, width / 2, 1, z, "moss_block");
                    s.block(width / 2, 2, z, "oak_leaves");
                }
            }
        } else {
            for (int z = 3; z < depth - 2; z += 7) {
                s.fill(width / 2 - 1, 0, z, width / 2, 0, z, "white_concrete");
            }
        }
        if (name.contains("переход") || name.contains("перекрёст")) {
            int crossZ = depth / 2;
            for (int stripe = -3; stripe <= 3; stripe += 2) {
                for (int x = 2; x < width - 2; x++) s.block(x, 0, crossZ + stripe, "white_concrete");
            }
        }
        for (int z = 5; z < depth - 2; z += 10) {
            lamp(s, 0, 0, z);
            lamp(s, width - 1, 0, z + 4);
        }
        return s.changed;
    }

    private static int park(ServerLevel level, BlockPos pos, int rotation, String name) {
        int size = 25;
        Site s = new Site(level, pos, size, size, rotation);
        s.fill(0, 0, 0, size - 1, 0, size - 1, "grass_block");
        // Перекрёстные аллеи и диагональные связки образуют удобную планировку сквера.
        s.fill(10, 0, 0, 14, 0, 24, "gravel");
        s.fill(0, 0, 10, 24, 0, 14, "gravel");
        for (int i = 3; i <= 7; i++) {
            s.fill(i, 0, i, i + 1, 0, i + 1, "stone_bricks");
            s.fill(23 - i, 0, i, 24 - i, 0, i + 1, "stone_bricks");
            s.fill(i, 0, 23 - i, i + 1, 0, 24 - i, "stone_bricks");
            s.fill(23 - i, 0, 23 - i, 24 - i, 0, 24 - i, "stone_bricks");
        }
        // Низкий фонтан с чашей из полированного диорита и водяным центром.
        s.fill(9, 0, 9, 15, 0, 15, "polished_andesite");
        s.fill(10, 1, 10, 14, 1, 14, "quartz_block");
        s.fill(11, 2, 11, 13, 2, 13, "water");
        s.block(12, 2, 12, "sea_lantern");
        for (int x : new int[]{4, 20}) for (int z : new int[]{4, 20}) tree(s, x, z, 4);
        for (int x : new int[]{2, 22}) for (int z : new int[]{11, 13}) flowerBed(s, x, z);
        bench(s, 6, 9, true);
        bench(s, 18, 15, false);
        bench(s, 9, 18, true);
        for (int z : new int[]{3, 8, 16, 21}) lamp(s, 12, 0, z);
        for (int x : new int[]{3, 8, 16, 21}) lamp(s, x, 0, 12);
        if (name.contains("детск")) {
            s.fill(3, 0, 16, 8, 0, 21, "red_concrete");
            s.fill(4, 1, 17, 7, 1, 20, "yellow_concrete");
            for (int x : new int[]{4, 7}) {
                s.block(x, 2, 18, "iron_bars");
                s.block(x, 3, 18, "iron_bars");
                s.block(x, 4, 18, "red_concrete");
            }
            s.fill(16, 0, 17, 21, 0, 21, "light_blue_concrete");
            for (int z = 18; z <= 20; z++) s.block(18, 1, z, "oak_fence");
        }
        if (name.contains("площадь")) {
            s.fill(4, 0, 4, 8, 0, 8, "red_terracotta");
            s.fill(16, 0, 4, 20, 0, 8, "yellow_terracotta");
            s.fill(4, 0, 16, 8, 0, 20, "blue_terracotta");
            s.fill(16, 0, 16, 20, 0, 20, "white_concrete");
        }
        return s.changed;
    }

    private static int apartment(ServerLevel level, BlockPos pos, int rotation, String name) {
        int width = name.contains("башня") || name.contains("современный жк") ? 21 : name.contains("девятиэтаж") ? 19 : 17;
        int depth = name.contains("башня") ? 17 : 15;
        int floors = name.contains("пятиэтаж") ? 5 : name.contains("девятиэтаж") ? 9
                : name.contains("двенадцатиэтаж") || name.contains("башня") ? 12
                : name.contains("жк") ? 10 : name.contains("малоэтаж") ? 4 : 8;
        int height = floors * 3 + 2;
        Site s = new Site(level, pos, width, depth, rotation);
        String body = name.contains("кирпич") ? "brick_block"
                : name.contains("советская") ? "white_concrete"
                : name.contains("башня") || name.contains("жк") ? "white_concrete" : "light_gray_concrete";
        String accent = name.contains("белорус") ? "red_terracotta"
                : name.contains("советская") ? "light_gray_concrete"
                : name.contains("жк") ? "cyan_concrete" : "orange_terracotta";
        String glass = name.contains("жк") || name.contains("башня")
                ? "cyan_stained_glass" : "light_blue_stained_glass";
        s.fill(0, 0, 0, width - 1, 0, depth - 1, "smooth_stone");
        for (int y = 1; y <= height; y++) {
            for (int x = 1; x < width - 1; x++) {
                s.block(x, y, 0, body);
                s.block(x, y, depth - 1, body);
            }
            for (int z = 1; z < depth - 1; z++) {
                s.block(0, y, z, body);
                s.block(width - 1, y, z, body);
            }
        }
        for (int floor = 0; floor < floors; floor++) {
            int y = 1 + floor * 3;
            s.fill(1, y + 2, 1, width - 2, y + 2, depth - 2, "smooth_stone");
            for (int x = 3; x < width - 2; x += 3) {
                s.block(x, y, 0, accent);
                s.block(x, y + 1, 0, glass);
                s.block(x + 1, y + 1, 0, glass);
                s.block(x, y + 2, 0, "white_concrete");
                s.block(x + 1, y + 2, 0, "white_concrete");
                s.block(x, y + 1, depth - 1, glass);
                s.block(x + 1, y + 1, depth - 1, glass);
            }
            // Вертикальные лестничные клетки освещены стеклянной полосой.
            int stairX = width / 2;
            s.fill(stairX - 1, y, 0, stairX + 1, y + 2, 0, accent);
            s.block(stairX, y + 1, 0, "yellow_stained_glass");
            // Балконы через этаж — выступ, экран и цветная боковая панель.
            if (floor > 0 && floor % 2 == 0) {
                for (int x : new int[]{4, width - 6}) {
                    s.fill(x, y, -1, x + 2, y, -1, "smooth_stone_slab");
                    s.fill(x, y + 1, -1, x + 2, y + 1, -1, "iron_bars");
                    s.block(x, y + 1, 0, accent);
                }
            }
        }
        s.fill(0, height + 1, 0, width - 1, height + 1, depth - 1, "white_concrete");
        s.fill(1, height + 2, 1, width - 2, height + 2, depth - 2, "smooth_stone");
        for (int x = 0; x < width; x++) {
            s.block(x, height + 2, 0, "white_concrete");
            s.block(x, height + 2, depth - 1, "white_concrete");
        }
        for (int x : new int[]{4, width / 2, width - 5}) {
            s.block(x, 1, 0, "sea_lantern");
            s.block(x, 2, 0, "glass");
            s.block(x + 1, 2, 0, "glass");
        }
        s.fill(2, 0, -3, width - 3, 0, -1, "stone_bricks");
        for (int x : new int[]{2, width - 3}) lamp(s, x, 0, -4);
        return s.changed;
    }

    private static int cottage(ServerLevel level, BlockPos pos, int rotation, String name) {
        int w = 15, d = 15;
        Site s = new Site(level, pos, w, d, rotation);
        String wall = name.contains("белорус") ? "white_concrete" : "calcite";
        s.fill(0, 0, 0, w - 1, 0, d - 1, "smooth_stone");
        s.fill(2, 1, 2, 12, 1, 12, "polished_andesite");
        // Полый объём с несущими стенами; внутри очищаем пространство под комнаты.
        s.hollowBox(2, 1, 2, 12, 3, 12, wall);
        s.fill(2, 1, 2, 12, 1, 12, "deepslate_tiles");
        // Двухэтажный дом: тёмный цоколь, светлые стены и большие витражи гостиной.
        s.fill(4, 2, 2, 9, 3, 2, "cyan_stained_glass");
        s.block(6, 2, 2, "white_concrete");
        s.block(8, 2, 2, "white_concrete");
        s.fill(3, 2, 12, 4, 3, 12, "light_blue_stained_glass");
        s.fill(10, 2, 12, 11, 3, 12, "light_blue_stained_glass");
        s.block(7, 2, 2, "spruce_door");
        s.hollowBox(3, 4, 3, 11, 7, 11, wall);
        s.fill(4, 5, 3, 6, 6, 3, "light_blue_stained_glass");
        s.fill(8, 5, 3, 10, 6, 3, "light_blue_stained_glass");
        s.fill(4, 5, 11, 6, 6, 11, "light_blue_stained_glass");
        s.fill(8, 5, 11, 10, 6, 11, "light_blue_stained_glass");
        // Плоская современная крыша с тёплой деревянной террасой и парапетом.
        s.fill(2, 8, 2, 12, 8, 12, "dark_oak_planks");
        s.fill(2, 9, 2, 12, 9, 2, "blackstone");
        s.fill(2, 9, 12, 12, 9, 12, "blackstone");
        s.fill(2, 9, 3, 2, 9, 11, "blackstone");
        s.fill(12, 9, 3, 12, 9, 11, "blackstone");
        s.fill(3, 9, 3, 11, 9, 11, "light_blue_stained_glass");
        s.fill(0, 0, 5, 2, 0, 9, "stone_bricks");
        s.fill(12, 0, 3, 14, 0, 6, "smooth_stone");
        s.fill(13, 1, 3, 14, 2, 6, "gray_concrete");
        s.fill(13, 1, 4, 13, 2, 5, "iron_block");
        s.fill(3, 0, 13, 11, 0, 14, "grass_block");
        for (int x : new int[]{1, 13}) for (int z : new int[]{1, 13}) {
            s.block(x, 0, z, "oak_log");
            s.fill(x - 1, 1, z - 1, x + 1, 3, z + 1, "oak_leaves");
        }
        if (name.contains("таунхаус")) {
            s.fill(3, 1, 2, 6, 6, 12, "light_gray_concrete");
            s.fill(4, 2, 2, 5, 3, 2, "cyan_stained_glass");
            s.fill(3, 7, 2, 6, 7, 12, "blackstone");
            s.fill(3, 8, 3, 6, 8, 11, "light_blue_stained_glass");
            s.fill(7, 1, 2, 7, 6, 12, "blackstone");
        }
        if (name.contains("кубический")) {
            s.fill(2, 8, 2, 12, 8, 12, "white_concrete");
            s.fill(2, 4, 2, 2, 7, 2, "blackstone");
            s.fill(12, 4, 2, 12, 7, 2, "blackstone");
        }
        return s.changed;
    }

    private static int shop(ServerLevel level, BlockPos pos, int rotation, String name) {
        int w = name.contains("супермаркет") ? 25 : 19;
        int d = name.contains("супермаркет") ? 17 : 13;
        String stripe = name.contains("у остановки") ? "green_concrete"
                : name.contains("супермаркет") ? "red_concrete" : "orange_terracotta";
        Site s = new Site(level, pos, w, d, rotation);
        s.fill(0, 0, 0, w - 1, 0, d - 1, "smooth_stone");
        s.fill(2, 1, 2, 16, 1, 10, "polished_andesite");
        s.hollowBox(2, 1, 2, 16, 5, 10, "white_concrete");
        s.fill(3, 1, 3, 15, 1, 9, "polished_andesite");
        s.fill(3, 2, 2, 15, 4, 2, "light_blue_stained_glass");
        s.block(9, 2, 2, "white_concrete");
        s.block(9, 3, 2, "white_concrete");
        s.fill(3, 2, 10, 5, 4, 10, "glass");
        s.fill(13, 2, 10, 15, 4, 10, "glass");
        s.fill(7, 1, 10, 10, 3, 10, "gray_concrete");
        s.fill(1, 5, 1, 17, 5, 11, "smooth_stone");
        // Контрастный козырёк, опоры, витрина и читаемая цветовая полоса фасада.
        s.fill(1, 6, 1, 17, 6, 11, "blackstone");
        s.fill(2, 6, 1, 5, 6, 11, stripe);
        s.fill(13, 6, 1, 16, 6, 11, stripe);
        if (name.contains("угловой")) {
            s.fill(2, 2, 2, 2, 4, 8, "cyan_stained_glass");
            s.fill(3, 2, 8, 8, 4, 8, "cyan_stained_glass");
        }
        if (name.contains("у остановки")) {
            s.fill(5, 0, 12, 13, 0, 12, "yellow_concrete");
            s.fill(5, 1, 12, 13, 1, 12, "oak_slab");
            for (int x : new int[]{5, 13}) s.block(x, 1, 12, "stone_brick_wall");
        }
        for (int x : new int[]{2, 16}) s.fill(x, 1, 1, x, 6, 1, "quartz_pillar");
        s.fill(0, 0, 11, 18, 0, 12, "stone_bricks");
        for (int x : new int[]{3, 9, 15}) lamp(s, x, 0, 0);
        return s.changed;
    }

    private static int mall(ServerLevel level, BlockPos pos, int rotation, String name) {
        int w = name.contains("крупный") ? 37 : 31;
        int d = name.contains("крупный") ? 29 : 25;
        Site s = new Site(level, pos, w, d, rotation);
        s.fill(0, 0, 0, w - 1, 0, d - 1, "smooth_stone");
        // Просторный торговый зал, два уровня витражей и узнаваемый центральный атриум.
        s.hollowBox(3, 1, 3, 27, 5, 20, "white_concrete");
        s.fill(4, 1, 4, 26, 1, 19, "polished_andesite");
        s.fill(4, 2, 3, 26, 4, 3, "light_blue_stained_glass");
        s.fill(4, 2, 20, 26, 4, 20, "light_blue_stained_glass");
        s.fill(3, 2, 4, 3, 4, 19, "cyan_stained_glass");
        s.fill(27, 2, 4, 27, 4, 19, "cyan_stained_glass");
        s.fill(4, 6, 4, 26, 6, 19, "smooth_stone");
        s.hollowBox(3, 7, 3, 27, 11, 20, "white_concrete");
        s.fill(4, 7, 4, 26, 7, 19, "polished_andesite");
        s.fill(4, 8, 3, 26, 10, 3, "cyan_stained_glass");
        s.fill(4, 8, 20, 26, 10, 20, "cyan_stained_glass");
        s.fill(3, 8, 4, 3, 10, 19, "light_blue_stained_glass");
        s.fill(27, 8, 4, 27, 10, 19, "light_blue_stained_glass");
        s.fill(2, 12, 2, 28, 12, 21, "blackstone");
        s.fill(4, 12, 4, 26, 12, 19, "smooth_stone");
        // Рамка атриума — видна снаружи и формирует современную крышу.
        s.fill(11, 12, 8, 19, 12, 15, "cyan_stained_glass");
        s.fill(10, 13, 7, 20, 13, 7, "quartz_block");
        s.fill(10, 13, 16, 20, 13, 16, "quartz_block");
        s.fill(10, 13, 8, 10, 13, 15, "quartz_block");
        s.fill(20, 13, 8, 20, 13, 15, "quartz_block");
        // Главный вход, массивные светлые порталы и широкая площадь.
        s.fill(12, 1, 2, 18, 4, 2, "light_blue_stained_glass");
        for (int x : new int[]{10, 20}) s.fill(x, 1, 1, x, 7, 1, "quartz_pillar");
        s.fill(0, 0, 21, 30, 0, 24, "stone_bricks");
        for (int x = 2; x < 29; x += 4) {
            s.fill(x, 0, 22, x + 1, 0, 23, "gray_concrete");
            s.block(x, 0, 21, "white_concrete");
            lamp(s, x, 0, 24);
        }
        // Невысокие клумбы смягчают строгую геометрию парковки.
        for (int x : new int[]{1, 29}) {
            s.fill(x, 0, 4, x, 0, 19, "grass_block");
            for (int z : new int[]{6, 12, 18}) tree(s, x, z, 3);
        }
        if (name.contains("парковкой")) {
            s.fill(3, 0, 25, 27, 0, 28, "gray_concrete");
            for (int x = 4; x < 27; x += 3) s.block(x, 0, 26, "white_concrete");
            for (int x : new int[]{4, 12, 20, 27}) lamp(s, x, 0, 24);
        }
        if (name.contains("крупный")) {
            s.fill(31, 0, 4, 35, 0, 23, "gray_concrete");
            s.fill(32, 1, 4, 35, 6, 23, "light_gray_concrete");
            s.fill(32, 2, 5, 32, 5, 22, "cyan_stained_glass");
            s.fill(33, 7, 5, 34, 7, 22, "blackstone");
        }
        return s.changed;
    }

    private static void lamp(Site s, int x, int y, int z) {
        s.block(x, y + 1, z, "stone_brick_wall");
        s.block(x, y + 2, z, "iron_bars");
        s.block(x, y + 3, z, "sea_lantern");
        s.block(x, y + 4, z, "iron_bars");
        s.block(x, y + 5, z, "blackstone_wall");
    }

    private static void tree(Site s, int x, int z, int trunkHeight) {
        for (int y = 1; y <= trunkHeight; y++) s.block(x, y, z, "oak_log");
        int crown = trunkHeight;
        s.fill(x - 2, crown, z - 2, x + 2, crown + 2, z + 2, "oak_leaves");
        s.fill(x - 1, crown + 3, z - 1, x + 1, crown + 3, z + 1, "oak_leaves");
        s.block(x, crown + 4, z, "oak_leaves");
    }

    private static void flowerBed(Site s, int x, int z) {
        s.fill(x - 1, 0, z - 1, x + 1, 0, z + 1, "moss_block");
        s.block(x, 1, z, "poppy");
        s.block(x - 1, 1, z, "azure_bluet");
        s.block(x + 1, 1, z, "oxeye_daisy");
    }

    private static void bench(Site s, int x, int z, boolean alongX) {
        if (alongX) {
            s.fill(x - 1, 1, z, x + 1, 1, z, "spruce_slab");
            s.block(x - 1, 0, z, "spruce_fence");
            s.block(x + 1, 0, z, "spruce_fence");
            s.fill(x - 1, 2, z, x + 1, 2, z, "spruce_sign");
        } else {
            s.fill(x, 1, z - 1, x, 1, z + 1, "spruce_slab");
            s.block(x, 0, z - 1, "spruce_fence");
            s.block(x, 0, z + 1, "spruce_fence");
            s.fill(x, 2, z - 1, x, 2, z + 1, "spruce_sign");
        }
    }

    private static final java.util.Map<String, BlockState> STATE_CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    private static BlockState state(String path) {
        return STATE_CACHE.computeIfAbsent(path, key -> {
            Identifier id = Identifier.withDefaultNamespace(key);
            Block block = BuiltInRegistries.BLOCK.getValue(id);
            return block.defaultBlockState();
        });
    }

    private static final class Site {
        private final ServerLevel level;
        private final BlockPos origin;
        private final int width;
        private final int depth;
        private final int rotation;
        private int changed;
        private int writes;

        private Site(ServerLevel level, BlockPos origin, int width, int depth, int rotation) {
            this.level = level;
            this.origin = origin;
            this.width = width;
            this.depth = depth;
            this.rotation = Math.floorMod(rotation, 4);
        }

        private void block(int x, int y, int z, String blockId) {
            blockState(x, y, z, state(blockId));
        }

        private void blockState(int x, int y, int z, BlockState nextState) {
            if (++writes > MAX_TEMPLATE_BLOCKS) return;
            int rx;
            int rz;
            switch (rotation) {
                case 1 -> { rx = depth - 1 - z; rz = x; }
                case 2 -> { rx = width - 1 - x; rz = depth - 1 - z; }
                case 3 -> { rx = z; rz = width - 1 - x; }
                default -> { rx = x; rz = z; }
            }
            BlockPos target = origin.offset(rx, y, rz);
            if (!level.isInWorldBounds(target) || target.getY() < level.getMinY() || target.getY() >= level.getMaxY()) return;
            BlockState previousState = level.getBlockState(target);
            if (previousState.equals(nextState)) return;
            PlacementUndoManager.capture(level, target, previousState);
            if (level.setBlock(target, nextState, Block.UPDATE_CLIENTS)) changed++;
        }

        /** Возводит оболочку здания и очищает внутренний объём до воздуха. */
        private void hollowBox(int x1, int y1, int z1, int x2, int y2, int z2, String wallId) {
            BlockState wall = state(wallId);
            BlockState air = state("air");
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    for (int x = x1; x <= x2; x++) {
                        boolean shell = x == x1 || x == x2 || y == y1 || y == y2 || z == z1 || z == z2;
                        blockState(x, y, z, shell ? wall : air);
                    }
                }
            }
        }

        private void fill(int x1, int y1, int z1, int x2, int y2, int z2, String blockId) {
            int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
            int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
            int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
            BlockState fillState = state(blockId);
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (int x = minX; x <= maxX; x++) blockState(x, y, z, fillState);
                }
            }
        }
    }
}
