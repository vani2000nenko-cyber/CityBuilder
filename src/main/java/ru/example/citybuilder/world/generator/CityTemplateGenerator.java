package ru.example.citybuilder.world.generator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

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
        if (name.contains("дорог") || name.contains("улиц") || name.contains("перекрёст")
                || name.contains("переход") || name.contains("поворот")) {
            return road(level, anchor, rotation, name);
        }
        if (name.contains("парк") || name.contains("сквер") || name.contains("площад")
                || name.contains("алле") || name.contains("детск")) {
            return park(level, anchor, rotation);
        }
        if (name.contains("коттедж") || name.contains("частн") || name.contains("гараж")
                || name.contains("одноэтаж") || name.contains("двухэтаж")) {
            return cottage(level, anchor, rotation, name);
        }
        if (name.contains("магазин") || name.contains("продукт")) {
            return shop(level, anchor, rotation);
        }
        if (name.contains("торгов") || name.contains("тц")) {
            return mall(level, anchor, rotation);
        }
        return apartment(level, anchor, rotation, name);
    }

    private static int road(ServerLevel level, BlockPos pos, int rotation, String name) {
        int width = name.contains("перекрёст") ? 17 : 11;
        int depth = name.contains("перекрёст") ? 17 : 31;
        Site s = new Site(level, pos, width, depth, rotation);
        s.fill(0, 0, 0, width - 1, 0, depth - 1, "smooth_stone");
        for (int z = 0; z < depth; z++) {
            for (int x = 2; x < width - 2; x++) s.block(x, 0, z, "gray_concrete");
            s.block(1, 0, z, "stone_bricks");
            s.block(width - 2, 0, z, "stone_bricks");
            s.block(0, 0, z, "smooth_stone_slab");
            s.block(width - 1, 0, z, "smooth_stone_slab");
        }
        for (int z = 3; z < depth - 2; z += 7) {
            for (int x = 2; x < width - 2; x++) {
                if (x == width / 2 || x == width / 2 - 1) s.block(x, 0, z, "white_concrete");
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

    private static int park(ServerLevel level, BlockPos pos, int rotation) {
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
        return s.changed;
    }

    private static int apartment(ServerLevel level, BlockPos pos, int rotation, String name) {
        int width = name.contains("девятиэтаж") ? 19 : 17;
        int depth = 15;
        int floors = name.contains("девятиэтаж") ? 9 : name.contains("многоэтаж") ? 8 : 6;
        int height = floors * 3 + 2;
        Site s = new Site(level, pos, width, depth, rotation);
        String body = name.contains("кирпич") ? "brick_block" : "light_gray_concrete";
        String accent = name.contains("белорус") ? "red_terracotta" : "orange_terracotta";
        String glass = "light_blue_stained_glass";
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
        // Двухэтажный дом: тёмный цоколь, светлые стены и большие витражи гостиной.
        s.fill(2, 1, 2, 12, 3, 12, wall);
        s.fill(2, 1, 2, 12, 1, 12, "deepslate_tiles");
        s.fill(4, 2, 2, 9, 3, 2, "cyan_stained_glass");
        s.block(6, 2, 2, "white_concrete");
        s.block(8, 2, 2, "white_concrete");
        s.fill(3, 2, 12, 4, 3, 12, "light_blue_stained_glass");
        s.fill(10, 2, 12, 11, 3, 12, "light_blue_stained_glass");
        s.block(7, 2, 2, "spruce_door");
        s.fill(3, 4, 3, 11, 7, 11, wall);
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
        return s.changed;
    }

    private static int shop(ServerLevel level, BlockPos pos, int rotation) {
        int w = 19, d = 13;
        Site s = new Site(level, pos, w, d, rotation);
        s.fill(0, 0, 0, w - 1, 0, d - 1, "smooth_stone");
        s.fill(2, 1, 2, 16, 1, 10, "polished_andesite");
        s.fill(2, 1, 2, 16, 5, 10, "white_concrete");
        s.fill(3, 2, 2, 15, 4, 2, "light_blue_stained_glass");
        s.block(9, 2, 2, "white_concrete");
        s.block(9, 3, 2, "white_concrete");
        s.fill(3, 2, 10, 5, 4, 10, "glass");
        s.fill(13, 2, 10, 15, 4, 10, "glass");
        s.fill(7, 1, 10, 10, 3, 10, "gray_concrete");
        s.fill(1, 5, 1, 17, 5, 11, "smooth_stone");
        // Контрастный козырёк, опоры, витрина и читаемая цветовая полоса фасада.
        s.fill(1, 6, 1, 17, 6, 11, "blackstone");
        s.fill(2, 6, 1, 5, 6, 11, "orange_terracotta");
        s.fill(13, 6, 1, 16, 6, 11, "orange_terracotta");
        for (int x : new int[]{2, 16}) s.fill(x, 1, 1, x, 6, 1, "quartz_pillar");
        s.fill(0, 0, 11, 18, 0, 12, "stone_bricks");
        for (int x : new int[]{3, 9, 15}) lamp(s, x, 0, 0);
        return s.changed;
    }

    private static int mall(ServerLevel level, BlockPos pos, int rotation) {
        int w = 31, d = 25;
        Site s = new Site(level, pos, w, d, rotation);
        s.fill(0, 0, 0, w - 1, 0, d - 1, "smooth_stone");
        // Просторный торговый зал, два уровня витражей и узнаваемый центральный атриум.
        s.fill(3, 1, 3, 27, 1, 20, "polished_andesite");
        s.fill(3, 1, 3, 27, 5, 20, "white_concrete");
        s.fill(4, 2, 3, 26, 4, 3, "light_blue_stained_glass");
        s.fill(4, 2, 20, 26, 4, 20, "light_blue_stained_glass");
        s.fill(3, 2, 4, 3, 4, 19, "cyan_stained_glass");
        s.fill(27, 2, 4, 27, 4, 19, "cyan_stained_glass");
        s.fill(4, 6, 4, 26, 6, 19, "smooth_stone");
        s.fill(3, 7, 3, 27, 11, 20, "white_concrete");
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

    private static BlockState state(String path) {
        Identifier id = Identifier.withDefaultNamespace(path);
        Block block = BuiltInRegistries.BLOCK.getValue(id);
        return block.defaultBlockState();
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
            if (level.setBlock(target, state(blockId), Block.UPDATE_ALL)) changed++;
        }

        private void fill(int x1, int y1, int z1, int x2, int y2, int z2, String blockId) {
            int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
            int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
            int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (int x = minX; x <= maxX; x++) block(x, y, z, blockId);
                }
            }
        }
    }
}
