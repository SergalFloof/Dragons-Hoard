package dragonshoard.arboretum.core.gui;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.network.NetworkHooks;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.MenuProvider;

public final class GuiHandler {
    private GuiHandler() {
    }

    public static int encodeGuiData(IGuiHandlerForestry guiHandler, int data) {
        GuiId guiId = GuiIdRegistry.getGuiIdForGuiHandler(guiHandler);
        return (data << 16) | (guiId.getId() & 0xFF);
    }

    @Nullable
    public static GuiId decodeGuiId(int guiData) {
        return GuiIdRegistry.getGuiId(guiData & 0xFF);
    }

    public static int decodeGuiData(int guiData) {
        return (short) (guiData >> 16);
    }

    /**
     * Opens an item GUI and sends the selected hand and GUI data to the client.
     */
    public static void openGui(Player player, IGuiHandlerItem guiHandler, int data) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        InteractionHand hand = null;

        for (InteractionHand candidate : InteractionHand.values()) {
            ItemStack heldStack = player.getItemInHand(candidate);

            if (!heldStack.isEmpty() && heldStack.getItem() == guiHandler) {
                hand = candidate;
                break;
            }
        }

        if (hand == null) {
            return;
        }

        InteractionHand selectedHand = hand;
        ItemStack heldStack = player.getItemInHand(selectedHand);

        NetworkHooks.openScreen(
                serverPlayer,
                new MenuProvider() {
                    @Override
                    public Component getDisplayName() {
                        return heldStack.getHoverName();
                    }

                    @Override
                    public AbstractContainerMenu createMenu(
                            int containerId,
                            net.minecraft.world.entity.player.Inventory inventory,
                            Player menuPlayer
                    ) {
                        return guiHandler.getContainer(containerId, menuPlayer, heldStack, data);
                    }
                },
                buffer -> {
                    buffer.writeEnum(selectedHand);
                    buffer.writeVarInt(data);
                }
        );
    }

    @Nullable
    public static IGuiHandlerItem findItemHandler(Player player, GuiId guiId) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack heldItem = player.getItemInHand(hand);

            if (!heldItem.isEmpty()
                    && guiId.getGuiHandlerClass().isInstance(heldItem.getItem())
                    && heldItem.getItem() instanceof IGuiHandlerItem handler) {
                return handler;
            }
        }

        return null;
    }

    @Nullable
    public static IGuiHandlerTile findTileHandler(
            Level level,
            BlockPos pos,
            GuiId guiId
    ) {
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity != null
                && guiId.getGuiHandlerClass().isInstance(blockEntity)
                && blockEntity instanceof IGuiHandlerTile handler) {
            return handler;
        }

        return null;
    }

    @Nullable
    public static IGuiHandlerEntity findEntityHandler(
            Level level,
            int entityId,
            GuiId guiId
    ) {
        Entity entity = level.getEntity(entityId);

        if (entity != null
                && guiId.getGuiHandlerClass().isInstance(entity)
                && entity instanceof IGuiHandlerEntity handler) {
            return handler;
        }

        return null;
    }
    

/**
 * Opens a tile entity GUI and sends its block position and GUI data
 * to the client.
 */
public static void openGui(Player player, IGuiHandlerTile guiHandler, int data) {
    if (!(player instanceof ServerPlayer serverPlayer)) {
        return;
    }

    if (!(guiHandler instanceof BlockEntity blockEntity)
            || blockEntity.isRemoved()
            || blockEntity.getLevel() == null) {
        return;
    }

    BlockPos pos = blockEntity.getBlockPos();

    NetworkHooks.openScreen(
            serverPlayer,
            new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return blockEntity.getBlockState().getBlock().getName();
                }

                @Override
                public AbstractContainerMenu createMenu(
                        int containerId,
                        net.minecraft.world.entity.player.Inventory inventory,
                        Player menuPlayer
                ) {
                    return guiHandler.getContainer(menuPlayer, containerId, data);
                }
            },
            buffer -> {
                buffer.writeBlockPos(pos);
                buffer.writeVarInt(data);
            }
    );
}

}