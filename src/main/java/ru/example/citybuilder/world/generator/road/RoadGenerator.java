package ru.example.citybuilder.world.generator.road;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.Objects;

/**
 * Создаёт прямой участок городской дороги только из ванильных блоков.
 * Метод должен вызываться на серверной стороне.
 */
public final class RoadGenerator {
    private static final int MAX_LENGTH = 128;
    private static final int MAX_WIDTH = 32;

    private RoadGenerator() {
    }

    /**
     * Генерирует дорогу, начиная от start и продолжая в направлении forward.
     * Ширина проезжей части не включает тротуары.
     *
     * @param level          серверный мир
     * @param start          начальная позиция первого блока покрытия
     * @param forward        направление вдоль дороги; только север/юг/восток/запад
     * @param roadWidth      ширина проезжей части, от 3 до 32 блоков
     * @param length         длина дороги, от 1 до 128 блоков
     * @param sidewalks      добавить тротуары шириной 2 блока по обеим сторонам
     * @param crosswalkAtEnd добавить пешеходную разметку у дальнего конца дороги
     * @return количество изменённых блоков
     */
    public static int generateStraight(
            ServerLevel level,
            BlockPos start,
            Direction forward,
            int roadWidth,
            int length,
            boolean sidewalks,
            boolean crosswalkAtEnd
    ) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(forward, "forward");

        if (forward.getAxis() == Direction.Axis.Y) {
            throw new IllegalArgumentException("Направление дороги должно быть горизонтальным");
        }
        if (roadWidth < 3 || roadWidth > MAX_WIDTH) {
            throw new IllegalArgumentException("Ширина дороги должна быть от 3 до " + MAX_WIDTH);
        }
        if (length < 1 || length > MAX_LENGTH) {
            throw new IllegalArgumentException("Длина дороги должна быть от 1 до " + MAX_LENGTH);
        }
        if (!level.isInWorldBounds(start)) {
            throw new IllegalArgumentException("Начальная позиция находится за пределами мира");
        }

        Direction across = forward.getClockWise();
        int roadStartOffset = sidewalks ? 2 : 0;
        int totalWidth = roadWidth + roadStartOffset * 2;
        if ((long) totalWidth * length > 4096L) {
            throw new IllegalArgumentException("Участок превышает ограничение в 4096 блоков");
        }

        int changed = 0;
        for (int along = 0; along < length; along++) {
            for (int acrossIndex = 0; acrossIndex < totalWidth; acrossIndex++) {
                BlockPos pos = start.relative(forward, along).relative(across, acrossIndex);
                if (!level.isInWorldBounds(pos) || pos.getY() < level.getMinY() || pos.getY() >= level.getMaxY()) {
                    continue;
                }

                if (sidewalks && (acrossIndex < 2 || acrossIndex >= totalWidth - 2)) {
                    BlockState state = sidewalkState(acrossIndex, totalWidth);
                    if (level.setBlock(pos, state, Block.UPDATE_ALL)) {
                        changed++;
                    }
                } else {
                    int roadLaneIndex = acrossIndex - roadStartOffset;
                    BlockState pavement = pavementState(roadLaneIndex, roadWidth);
                    if (level.setBlock(pos, pavement, Block.UPDATE_ALL)) {
                        changed++;
                    }
                }
            }
        }

        if (crosswalkAtEnd) {
            changed += placeCrosswalk(level, start, forward, across, roadWidth, length, roadStartOffset);
        }

        return changed;
    }

    private static BlockState sidewalkState(int acrossIndex, int totalWidth) {
        boolean outerEdge = acrossIndex == 0 || acrossIndex == totalWidth - 1;
        if (outerEdge) {
            return Blocks.STONE_BRICK_SLAB.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.SlabBlock.TYPE, SlabType.BOTTOM);
        }
        return Blocks.SMOOTH_STONE_SLAB.defaultBlockState()
                .setValue(net.minecraft.world.level.block.SlabBlock.TYPE, SlabType.BOTTOM);
    }

    private static BlockState pavementState(int laneIndex, int roadWidth) {
        if (roadWidth >= 5 && laneIndex == roadWidth / 2) {
            return vanillaBlock("white_concrete").defaultBlockState();
        }
        return vanillaBlock("gray_concrete").defaultBlockState();
    }

    private static int placeCrosswalk(
            ServerLevel level,
            BlockPos start,
            Direction forward,
            Direction across,
            int roadWidth,
            int length,
            int sidewalkOffset
    ) {
        int changed = 0;
        int stripeCount = Math.max(3, roadWidth / 2);
        int crosswalkAlong = length - 1;

        for (int stripe = 0; stripe < stripeCount; stripe++) {
            int acrossIndex = Math.min(roadWidth - 1, stripe * roadWidth / stripeCount);
            BlockPos pos = start.relative(forward, crosswalkAlong)
                    .relative(across, sidewalkOffset + acrossIndex);
            if (level.isInWorldBounds(pos)
                    && pos.getY() >= level.getMinY()
                    && pos.getY() < level.getMaxY()
                    && level.setBlock(pos, vanillaBlock("white_concrete").defaultBlockState(), Block.UPDATE_ALL)) {
                changed++;
            }
        }
        return changed;
    }

    private static Block vanillaBlock(String path) {
        return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(path));
    }
}
