package ru.example.citybuilder.world.placement;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import ru.example.citybuilder.world.generator.CityTemplateGenerator;

/** Обрабатывает активное строительство по направлению взгляда игрока. */
public final class PlacementTickHandler {
    public static final EventBus<TickEvent.PlayerTickEvent.Post> BUS = EventBus.create(TickEvent.PlayerTickEvent.Post.class);
    private static final double MAX_DISTANCE = 64.0D;

    private PlacementTickHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        ServerPlayer player = (ServerPlayer) event.getEntity();
        if (player.level().isClientSide()) return;
        String templateId = PendingPlacementStore.get(player);
        if (templateId == null) return;

        HitResult hit = player.pick(MAX_DISTANCE, 1.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos placeAt = ((BlockHitResult) hit).getBlockPos().relative(((BlockHitResult) hit).getDirection());
        CityTemplateGenerator.place((ServerLevel) player.level(), templateId, placeAt, player.getDirection());
    }
}
