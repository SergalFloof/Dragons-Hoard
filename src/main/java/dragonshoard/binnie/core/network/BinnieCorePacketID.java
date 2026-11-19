package dragonshoard.binnie.core.network;

import dragonshoard.binnie.core.block.TileEntityMetadata;
import dragonshoard.binnie.core.gui.minecraft.ContainerCraftGUI;
import dragonshoard.binnie.core.machines.IMachine;
import dragonshoard.binnie.core.machines.Machine;
import dragonshoard.binnie.core.machines.network.INetwork;
import dragonshoard.binnie.core.network.packet.MessageBinnie;
import dragonshoard.binnie.core.network.packet.MessageCraftGUI;
import dragonshoard.binnie.core.network.packet.MessageMetadata;
import dragonshoard.binnie.core.network.packet.MessageSyncTile;
import dragonshoard.binnie.core.network.packet.MessageUpdate;

import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public enum BinnieCorePacketID implements IPacketID {

    NETWORK_ENTITY_UPDATE,
    TILE_METADATA,
    CRAFT_GUI_ACTION,
    TILE_DESCRIPTION_SYNC;

    @Override
    public void onMessage(
            final MessageBinnie message,
            final Supplier<NetworkEvent.Context> contextSupplier
    ) {
        final NetworkEvent.Context context = contextSupplier.get();
        final boolean clientSide =
                context.getDirection().getReceptionSide().isClient();

        context.enqueueWork(() -> {
            if (this == NETWORK_ENTITY_UPDATE) {
                final MessageUpdate packet = new MessageUpdate(message);
                handleNetworkEntityUpdate(packet, context, clientSide);

            } else if (this == TILE_METADATA) {
                final MessageMetadata packet = new MessageMetadata(message);
                handleTileMetadata(packet, context, clientSide);

            } else if (this == CRAFT_GUI_ACTION) {
                final MessageCraftGUI packet = new MessageCraftGUI(message);

                if (clientSide) {
                    DistExecutor.unsafeRunWhenOn(
                            Dist.CLIENT,
                            () -> () -> handleCraftGuiClient(packet)
                    );
                } else {
                    handleCraftGuiServer(packet, context);
                }

            } else if (this == TILE_DESCRIPTION_SYNC && clientSide) {
                final MessageSyncTile packet = new MessageSyncTile(message);

                DistExecutor.unsafeRunWhenOn(
                        Dist.CLIENT,
                        () -> () -> handleTileDescriptionSync(packet)
                );
            }
        });

        context.setPacketHandled(true);
    }

    private static void handleNetworkEntityUpdate(
            final MessageUpdate packet,
            final NetworkEvent.Context context,
            final boolean clientSide
    ) {
        final Level level = getWorld(context, clientSide);

        if (level == null) {
            return;
        }

        final BlockEntity tile = packet.getTileEntity(level);

        if (tile instanceof INetworkedEntity networkedEntity) {
            networkedEntity.readFromPacket(packet.getPayload());
        }
    }

    private static void handleTileMetadata(
            final MessageMetadata packet,
            final NetworkEvent.Context context,
            final boolean clientSide
    ) {
        final Level level = getWorld(context, clientSide);

        if (level == null) {
            return;
        }

        final BlockEntity tile = packet.getTileEntity(level);

        if (tile instanceof TileEntityMetadata metadata) {
            metadata.setTileMetadata(packet.getMeta(), true);
        }
    }

    private static void handleCraftGuiClient(final MessageCraftGUI packet) {
        final Player player = Minecraft.getInstance().player;

        if (player != null
                && player.containerMenu instanceof ContainerCraftGUI
                && packet.getTagCompound() != null) {

            ((ContainerCraftGUI) player.containerMenu)
                    .receiveNBTClient(player, packet.getTagCompound());
        }
    }

    private static void handleCraftGuiServer(
            final MessageCraftGUI packet,
            final NetworkEvent.Context context
    ) {
        final ServerPlayer player = context.getSender();

        if (player != null
                && player.containerMenu instanceof ContainerCraftGUI
                && packet.getTagCompound() != null) {

            ((ContainerCraftGUI) player.containerMenu)
                    .receiveNBTServer(player, packet.getTagCompound());
        }
    }

    private static void handleTileDescriptionSync(final MessageSyncTile packet) {
        final Level level = Minecraft.getInstance().level;

        if (level == null) {
            return;
        }

        final BlockEntity tile = packet.getTarget(level);

        if (tile != null && packet.getTagCompound() != null) {
            final IMachine machine = Machine.getMachine(tile);

            if (machine instanceof INetwork.TilePacketSync packetSync) {
                packetSync.syncFromNBT(packet.getTagCompound());
            }
        }
    }

    private static Level getWorld(
            final NetworkEvent.Context context,
            final boolean clientSide
    ) {
        if (clientSide) {
            return Minecraft.getInstance().level;
        }

        final ServerPlayer sender = context.getSender();

        return sender == null ? null : sender.serverLevel();
    }
}