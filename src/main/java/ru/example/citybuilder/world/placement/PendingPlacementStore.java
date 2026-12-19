package ru.example.citybuilder.world.placement;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerPlayer;

/** Временный выбор шаблона на встроенном/выделенном Forge-сервере. */
public final class PendingPlacementStore {
    private static final Map<UUID, String> PENDING = new ConcurrentHashMap<>();

    private PendingPlacementStore() {
    }

    public static void select(ServerPlayer player, String templateId) {
        if (templateId == null || templateId.isBlank() || templateId.length() > 128) return;
        PENDING.put(player.getUUID(), templateId);
    }

    public static String get(ServerPlayer player) {
        return PENDING.get(player.getUUID());
    }

    public static void clear(ServerPlayer player) {
        PENDING.remove(player.getUUID());
    }
}
