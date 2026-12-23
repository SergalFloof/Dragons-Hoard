package dragonshoard.api.pipes.core;

import java.io.IOException;

import javax.annotation.Nonnull;

import dragonshoard.api.core.EnumPipePart;

import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.LogicalSide;

public abstract class PipeFlow implements ICapabilityProvider {

    public static final int NET_ID_FULL_STATE = 0;
    public static final int NET_ID_UPDATE = 1;

    public final IPipe pipe;

    public PipeFlow(IPipe pipe) {
        this.pipe = pipe;
    }

    public PipeFlow(IPipe pipe, CompoundTag nbt) {
        this.pipe = pipe;
    }

    public CompoundTag writeToNbt() {
        return new CompoundTag();
    }

    public void writePayload(
            int id,
            FriendlyByteBuf buffer,
            LogicalSide side
    ) {
    }

    public void readPayload(
            int id,
            FriendlyByteBuf buffer,
            LogicalSide side
    ) throws IOException {
    }

    public void sendPayload(int id) {
        Level world = pipe.getHolder().getPipeWorld();

        LogicalSide side = world.isClientSide
                ? LogicalSide.CLIENT
                : LogicalSide.SERVER;

        sendCustomPayload(
                id,
                buffer -> writePayload(id, buffer, side)
        );
    }

    public final void sendCustomPayload(
            int id,
            IPipeHolder.IWriter writer
    ) {
        pipe.getHolder().sendMessage(
                IPipeHolder.PipeMessageReceiver.FLOW,
                buffer -> {
                    buffer.writeBoolean(true);
                    buffer.writeShort(id);
                    writer.write(buffer);
                }
        );
    }

    public boolean shouldForceConnection(
            Direction face,
            BlockEntity otherTile
    ) {
        return false;
    }

    public void onTick() {
    }

    public void postPluggableTick() {
    }

    public void addDrops(
            NonNullList<ItemStack> toDrop,
            int fortune
    ) {
    }

    public boolean onFlowActivate(
            Player player,
            HitResult trace,
            float hitX,
            float hitY,
            float hitZ,
            EnumPipePart part
    ) {
        return false;
    }

    public final boolean hasCapability(
            @Nonnull Capability<?> capability,
            Direction facing
    ) {
        return getCapability(capability, facing).isPresent();
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            @Nonnull Capability<T> capability,
            Direction facing
    ) {
        return LazyOptional.empty();
    }

    public abstract boolean canConnect(
            Direction direction,
            PipeFlow otherFlow
    );

    public abstract boolean canConnect(
            Direction direction,
            BlockEntity otherTile
    );
}