package ru.example.citybuilder.network;

import net.minecraft.resources.Identifier;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import ru.example.citybuilder.CityBuilderMod;
import ru.example.citybuilder.world.placement.PendingPlacementStore;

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
                    var player = context.getSender();
                    if (player != null) PendingPlacementStore.select(player, message.templateId());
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
                    var player = context.getSender();
                    if (player != null) PendingPlacementStore.clear(player);
                    context.setPacketHandled(true);
                })
                .add();

        CHANNEL.build();
    }

    public static void selectTemplate(String templateId) {
        initialize();
        CHANNEL.send(new SelectTemplateMessage(templateId), PacketDistributor.SERVER.noArg());
    }

    public static void cancelPlacement() {
        initialize();
        CHANNEL.send(new CancelPlacementMessage(), PacketDistributor.SERVER.noArg());
    }

    public record SelectTemplateMessage(String templateId) {
    }

    public record CancelPlacementMessage() {
    }
}
