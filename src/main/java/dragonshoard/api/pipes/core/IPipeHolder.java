package dragonshoard.api.pipes.core;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dragonshoard.api.statements.containers.IRedstoneStatementContainer;
//import dragonshoard.api.transport.IWireManager;
import dragonshoard.api.pipes.pluggable.PipePluggable;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;

public interface IPipeHolder extends IRedstoneStatementContainer {

    Level getPipeWorld();

    BlockPos getPipePos();

    BlockEntity getPipeTile();

    IPipe getPipe();

    boolean canPlayerInteract(Player player);

    @Nullable
    PipePluggable getPluggable(Direction direction);

    @Nullable
    BlockEntity getNeighbourTile(Direction direction);

    @Nullable
    IPipe getNeighbourPipe(Direction direction);

    @Nullable
    <T> T getCapabilityFromPipe(
            Direction direction,
            @Nonnull Capability<T> capability
    );

    //IWireManager getWireManager();

    GameProfile getOwner();

    boolean fireEvent(PipeEvent pipeEvent);

    void scheduleRenderUpdate();

    void scheduleNetworkUpdate(PipeMessageReceiver... receivers);

    void scheduleNetworkGuiUpdate(PipeMessageReceiver... receivers);

    void sendMessage(PipeMessageReceiver receiver, IWriter writer);

    void sendGuiMessage(PipeMessageReceiver receiver, IWriter writer);

    void onPlayerOpen(Player player);

    void onPlayerClose(Player player);

    interface IWriter {
        void write(FriendlyByteBuf buffer);
    }

    enum PipeMessageReceiver {
        BEHAVIOUR(null),
        FLOW(null),
        PLUGGABLE_DOWN(Direction.DOWN),
        PLUGGABLE_UP(Direction.UP),
        PLUGGABLE_NORTH(Direction.NORTH),
        PLUGGABLE_SOUTH(Direction.SOUTH),
        PLUGGABLE_WEST(Direction.WEST),
        PLUGGABLE_EAST(Direction.EAST),
        WIRES(null);

        public static final PipeMessageReceiver[] VALUES = values();
        public static final PipeMessageReceiver[] PLUGGABLES =
                new PipeMessageReceiver[6];

        static {
            for (PipeMessageReceiver type : VALUES) {
                if (type.face != null) {
                    PLUGGABLES[type.face.ordinal()] = type;
                }
            }
        }

        public final Direction face;

        PipeMessageReceiver(Direction face) {
            this.face = face;
        }
    }
}