package ru.example.citybuilder.world.template;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.example.citybuilder.CityBuilderMod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = CityBuilderMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SelectionStickEvents {
    private static final String WAND_NAME = "Городской выделитель";
    private static final Map<UUID, BlockPos> POS1 = new HashMap<>();
    private static final Map<UUID, BlockPos> POS2 = new HashMap<>();

    private SelectionStickEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isSelectionStick(event.getItemStack())) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        UUID playerId = player.getUUID();

        if (player.isShiftKeyDown()) {
            BlockPos first = POS1.get(playerId);
            BlockPos second = POS2.get(playerId);
            if (first == null || second == null) {
                player.displayClientMessage(Component.literal("Сначала задайте обе точки: ПКМ — первая, ЛКМ — вторая."), true);
                return;
            }
            PlayerTemplateManager.capture(player, first, second);
            return;
        }

        BlockPos selected = event.getPos().immutable();
        POS1.put(playerId, selected);
        player.displayClientMessage(Component.literal("Первая точка выделения: " + format(selected)), true);
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isSelectionStick(event.getItemStack())) {
            return;
        }

        event.setCanceled(true);
        UUID playerId = player.getUUID();
        if (player.isShiftKeyDown()) {
            int turns = rotationFromYaw(player.getYRot());
            PlayerTemplateManager.paste(player, event.getPos().immutable(), turns);
            return;
        }

        BlockPos selected = event.getPos().immutable();
        POS2.put(playerId, selected);
        player.displayClientMessage(Component.literal("Вторая точка выделения: " + format(selected)), true);
    }

    private static boolean isSelectionStick(ItemStack stack) {
        return stack.is(Items.STICK) && stack.hasCustomHoverName()
                && WAND_NAME.equals(stack.getHoverName().getString());
    }

    private static String format(BlockPos pos) {
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    private static int rotationFromYaw(float yaw) {
        Direction direction = Direction.fromYRot(yaw);
        return switch (direction) {
            case SOUTH -> 0;
            case WEST -> 1;
            case NORTH -> 2;
            case EAST -> 3;
            default -> 0;
        };
    }
}
