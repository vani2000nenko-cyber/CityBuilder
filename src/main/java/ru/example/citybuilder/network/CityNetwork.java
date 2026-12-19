package ru.example.citybuilder.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import ru.example.citybuilder.CityBuilderMod;
import ru.example.citybuilder.world.generator.CityTemplateGenerator;
import ru.example.citybuilder.world.placement.PendingPlacementStore;

/** Клиент-серверные команды режима установки построек. */
public final class CityNetwork {
    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(Identifier.fromNamespaceAndPath(CityBuilderMod.MOD_ID, "main"))
            .networkProtocolVersion(1)
            .optional()
            .simpleChannel();

    private static boolean initialized;

    private CityNetwork() {
    }

    public static synchronized void initialize() {
        if (initialized) return;
        initialized = true;

        CHANNEL.messageBuilder(SelectTemplateMessage.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder((message, buffer) -> buffer.writeUtf(message.templateId(), 128))
                .decoder(buffer -> new SelectTemplateMessage(buffer.readUtf(128)))
                .consumerMainThread((message, context) -> {
                    ServerPlayer player = context.getSender();
                    if (player != null) {
                        PendingPlacementStore.select(player, message.templateId());
                        player.displayClientMessage(Component.literal("Выбрано: " + message.templateId()
                                + ". Наведите прицел и нажмите P для установки; R — поворот, X — отмена."), true);
                    }
                    context.setPacketHandled(true);
                })
                .add();

        CHANNEL.messageBuilder(CancelPlacementMessage.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder((message, buffer) -> buffer.writeBoolean(true))
                .decoder(buffer -> {
                    buffer.readBoolean();
                    return new CancelPlacementMessage();
                })
                .consumerMainThread((message, context) -> {
                    ServerPlayer player = context.getSender();
                    if (player != null) PendingPlacementStore.clear(player);
                    context.setPacketHandled(true);
                })
                .add();

        CHANNEL.messageBuilder(PlaceTemplateMessage.class, 2, NetworkDirection.PLAY_TO_SERVER)
                .encoder((message, buffer) -> buffer.writeVarInt(message.rotation()))
                .decoder(buffer -> new PlaceTemplateMessage(buffer.readVarInt()))
                .consumerMainThread((message, context) -> {
                    ServerPlayer player = context.getSender();
                    if (player != null) placeAtLook(player, message.rotation());
                    context.setPacketHandled(true);
                })
                .add();

        CHANNEL.build();
    }

    private static void placeAtLook(ServerPlayer player, int extraRotation) {
        String templateId = PendingPlacementStore.get(player);
        if (templateId == null) return;
        if (extraRotation < 0 || extraRotation > 3) return;

        HitResult result = player.pick(64.0D, 1.0F, false);
        if (!(result instanceof BlockHitResult hit) || result.getType() != HitResult.Type.BLOCK) {
            player.displayClientMessage(Component.literal("Нет подходящей поверхности в пределах 64 блоков."), true);
            return;
        }

        BlockPos anchor = hit.getBlockPos().relative(hit.getDirection());
        int rotation = Math.floorMod(player.getDirection().get2DDataValue() + extraRotation, 4);
        int changed = CityTemplateGenerator.place((ServerLevel) player.level(), anchor, templateId, rotation);
        PendingPlacementStore.clear(player);
        player.displayClientMessage(Component.literal(changed > 0
                ? "Постройка установлена. Изменено блоков: " + changed
                : "Постройка не установлена: проверьте место и выбранный шаблон."), true);
    }

    public static void selectTemplate(String templateId) {
        initialize();
        CHANNEL.send(new SelectTemplateMessage(templateId), PacketDistributor.SERVER.noArg());
    }

    public static void cancelPlacement() {
        initialize();
        CHANNEL.send(new CancelPlacementMessage(), PacketDistributor.SERVER.noArg());
    }

    public static void placeTemplate(int rotation) {
        initialize();
        CHANNEL.send(new PlaceTemplateMessage(Math.floorMod(rotation, 4)), PacketDistributor.SERVER.noArg());
    }

    public record SelectTemplateMessage(String templateId) { }
    public record CancelPlacementMessage() { }
    public record PlaceTemplateMessage(int rotation) { }
}
