package ru.example.citybuilder.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.example.citybuilder.CityBuilderMod;
import ru.example.citybuilder.world.placement.PlacementUndoManager;

/** Player command that rolls back the most recent MeCityBuilder placement. */
@Mod.EventBusSubscriber(modid = CityBuilderMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlacementUndoCommand {
    private PlacementUndoCommand() { }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("plundo")
                .requires(source -> source.getEntity() instanceof ServerPlayer)
                .executes(context -> {
                    ServerPlayer player = (ServerPlayer) context.getSource().getEntity();
                    PlacementUndoManager.undo(player);
                    return 1;
                }));
    }
}
