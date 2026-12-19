package ru.example.citybuilder.world.placement;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Stores only the most recent generated structure per player for /plundo. */
public final class PlacementUndoManager {
    private static final int MAX_SAVED_BLOCKS = 32768;
    private static final Map<UUID, UndoRecord> LAST_PLACEMENT = new java.util.concurrent.ConcurrentHashMap<>();
    private static final ThreadLocal<Recording> ACTIVE = new ThreadLocal<>();

    private PlacementUndoManager() { }

    public static void begin(UUID playerId, ServerLevel level) {
        ACTIVE.set(new Recording(playerId, level));
    }

    public static void capture(ServerLevel level, BlockPos pos, BlockState oldState) {
        Recording recording = ACTIVE.get();
        if (recording == null || recording.level != level || recording.changes.size() >= MAX_SAVED_BLOCKS) return;
        recording.changes.putIfAbsent(pos.immutable(), oldState);
    }

    public static void finish(UUID playerId) {
        Recording recording = ACTIVE.get();
        ACTIVE.remove();
        if (recording == null || !recording.playerId.equals(playerId) || recording.changes.isEmpty()) return;
        LAST_PLACEMENT.put(playerId, new UndoRecord(recording.level, new ArrayList<>(recording.changes.entrySet())));
    }

    public static void undo(ServerPlayer player) {
        UndoRecord record = LAST_PLACEMENT.get(player.getUUID());
        if (record == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Нечего отменять: для вас нет последней установки."));
            return;
        }
        if (record.level != player.level()) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Последняя постройка была в другом измерении."));
            return;
        }
        LAST_PLACEMENT.remove(player.getUUID());
        int restored = 0;
        for (int i = record.changes.size() - 1; i >= 0; i--) {
            Map.Entry<BlockPos, BlockState> change = record.changes.get(i);
            if (record.level.setBlock(change.getKey(), change.getValue(), Block.UPDATE_ALL)) restored++;
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Последняя установка отменена. Восстановлено блоков: " + restored));
    }

    private static final class Recording {
        private final UUID playerId;
        private final ServerLevel level;
        private final LinkedHashMap<BlockPos, BlockState> changes = new LinkedHashMap<>();

        private Recording(UUID playerId, ServerLevel level) {
            this.playerId = playerId;
            this.level = level;
        }
    }

    private record UndoRecord(ServerLevel level, List<Map.Entry<BlockPos, BlockState>> changes) { }
}
