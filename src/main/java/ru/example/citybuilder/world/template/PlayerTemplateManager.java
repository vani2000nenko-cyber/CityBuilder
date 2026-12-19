package ru.example.citybuilder.world.template;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Временное хранилище пользовательских шаблонов для текущего запуска сервера. */
public final class PlayerTemplateManager {
    private static final int MAX_AXIS = 64;
    private static final int MAX_BLOCKS = 32768;
    private static final Map<UUID, Template> TEMPLATES = new HashMap<>();

    private PlayerTemplateManager() {
    }

    public static boolean capture(ServerPlayer player, BlockPos first, BlockPos second) {
        int sizeX = Math.abs(first.getX() - second.getX()) + 1;
        int sizeY = Math.abs(first.getY() - second.getY()) + 1;
        int sizeZ = Math.abs(first.getZ() - second.getZ()) + 1;
        long volume = (long) sizeX * sizeY * sizeZ;

        if (sizeX > MAX_AXIS || sizeY > MAX_AXIS || sizeZ > MAX_AXIS || volume > MAX_BLOCKS) {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("Выделение слишком большое: максимум 64 блока по оси и 32768 блоков всего."),
                    true
            );
            return false;
        }

        BlockPos min = new BlockPos(
                Math.min(first.getX(), second.getX()),
                Math.min(first.getY(), second.getY()),
                Math.min(first.getZ(), second.getZ())
        );
        BlockState[] states = new BlockState[(int) volume];
        int index = 0;
        for (int y = 0; y < sizeY; y++) {
            for (int z = 0; z < sizeZ; z++) {
                for (int x = 0; x < sizeX; x++) {
                    states[index++] = player.serverLevel().getBlockState(min.offset(x, y, z));
                }
            }
        }

        TEMPLATES.put(player.getUUID(), new Template(sizeX, sizeY, sizeZ, states));
        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal("Шаблон скопирован: " + sizeX + "×" + sizeY + "×" + sizeZ + " блоков. Он хранится до остановки сервера."),
                false
        );
        return true;
    }

    public static boolean paste(ServerPlayer player, BlockPos destination, int quarterTurns) {
        Template template = TEMPLATES.get(player.getUUID());
        if (template == null) {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("Сначала выделите область и скопируйте её: присядьте и нажмите ПКМ."),
                    true
            );
            return false;
        }

        ServerLevel level = player.serverLevel();
        int normalizedTurns = Math.floorMod(quarterTurns, 4);
        int index = 0;
        for (int y = 0; y < template.sizeY; y++) {
            for (int z = 0; z < template.sizeZ; z++) {
                for (int x = 0; x < template.sizeX; x++) {
                    BlockState state = template.states[index++];
                    int rotatedX;
                    int rotatedZ;
                    switch (normalizedTurns) {
                        case 1 -> {
                            rotatedX = template.sizeZ - 1 - z;
                            rotatedZ = x;
                        }
                        case 2 -> {
                            rotatedX = template.sizeX - 1 - x;
                            rotatedZ = template.sizeZ - 1 - z;
                        }
                        case 3 -> {
                            rotatedX = z;
                            rotatedZ = template.sizeX - 1 - x;
                        }
                        default -> {
                            rotatedX = x;
                            rotatedZ = z;
                        }
                    }

                    BlockPos target = destination.offset(rotatedX, y, rotatedZ);
                    if (level.isInWorldBounds(target)
                            && target.getY() >= level.getMinY()
                            && target.getY() < level.getMaxY()) {
                        level.setBlock(target, state, 3);
                    }
                }
            }
        }

        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal("Шаблон установлен из ванильных блоков."),
                false
        );
        return true;
    }

    private record Template(int sizeX, int sizeY, int sizeZ, BlockState[] states) {
    }
}
