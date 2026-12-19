package ru.example.citybuilder.client.preview;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class PlacementPreview {
    private static boolean active;
    private static String preset = "Прямая городская улица";
    private static BlockPos anchor = BlockPos.ZERO;
    private static int rotation;
    private static int width = 7;
    private static int length = 15;

    private PlacementPreview() {
    }

    public static void start(String selectedPreset) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        preset = selectedPreset;
        BlockPos playerPos = minecraft.player.blockPosition();
        Direction forward = Direction.fromYRot(minecraft.player.getYRot());
        anchor = playerPos.relative(forward, 5).below();
        rotation = 0;
        active = true;
        configureFootprint();
    }

    public static void stop() {
        active = false;
    }

    /** Обновляет точку установки по поверхности, на которую сейчас наведён прицел. */
    public static void updateFromLook() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!active || minecraft.player == null || minecraft.level == null) return;
        var hit = minecraft.player.pick(64.0D, 1.0F, false);
        if (hit instanceof net.minecraft.world.phys.BlockHitResult blockHit
                && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
            anchor = blockHit.getBlockPos().relative(blockHit.getDirection());
        }
    }

    public static boolean isActive() {
        return active;
    }

    public static BlockPos anchor() {
        return anchor;
    }

    public static int rotation() {
        return rotation;
    }

    public static int width() {
        return width;
    }

    public static int length() {
        return length;
    }

    public static String preset() {
        return preset;
    }

    public static void move(int dx, int dz) {
        if (active) {
            anchor = anchor.offset(dx, 0, dz);
        }
    }

    public static void rotate() {
        if (active) {
            rotation = (rotation + 1) & 3;
            int oldWidth = width;
            width = length;
            length = oldWidth;
        }
    }

    public static void moveHeight(int dy) {
        if (active) {
            anchor = anchor.offset(0, dy, 0);
        }
    }

    private static void configureFootprint() {
        String lower = preset.toLowerCase(java.util.Locale.ROOT);
        if (lower.contains("дорог") || lower.contains("улиц") || lower.contains("переход")
                || lower.contains("перекрёст") || lower.contains("поворот")) {
            width = 7;
            length = 15;
        } else if (lower.contains("парк") || lower.contains("сквер") || lower.contains("площад")) {
            width = 17;
            length = 17;
        } else if (lower.contains("коттедж") || lower.contains("дом с гаражом")) {
            width = 13;
            length = 12;
        } else if (lower.contains("магазин")) {
            width = 13;
            length = 11;
        } else {
            width = 19;
            length = 17;
        }
    }
}
