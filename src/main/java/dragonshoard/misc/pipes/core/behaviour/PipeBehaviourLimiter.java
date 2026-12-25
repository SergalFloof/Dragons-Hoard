package dragonshoard.misc.pipes.core.behaviour;

import java.io.IOException;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.pipes.core.IFlowPowerLike;
import dragonshoard.api.pipes.core.IFlowRedstoneFlux;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeHolder.PipeMessageReceiver;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.api.pipes.core.PipeEventHandler;
import dragonshoard.api.pipes.core.PipeEventRedstoneFlux;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;

import net.minecraftforge.fml.LogicalSide;

public class PipeBehaviourLimiter extends PipeBehaviour {

    public static final int MAX_SHIFT = 6;

    private int limitShift;

    public PipeBehaviourLimiter(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourLimiter(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);
        limitShift = Math.max(0, Math.min(MAX_SHIFT, nbt.getInt("limitShift")));
    }

    @Override
    public CompoundTag writeToNbt() {
        CompoundTag nbt = super.writeToNbt();
        nbt.putInt("limitShift", limitShift);
        return nbt;
    }

    @Override
    public void writePayload(FriendlyByteBuf buffer, LogicalSide side) {
        buffer.writeByte(limitShift);
    }

    @Override
    public void readPayload(
            FriendlyByteBuf buffer,
            LogicalSide side
    ) throws IOException {
        limitShift = Math.max(0, Math.min(MAX_SHIFT, buffer.readUnsignedByte()));
    }

    @PipeEventHandler
    public void configureRedstoneFlux(PipeEventRedstoneFlux.Configure event) {
        if (limitShift == MAX_SHIFT) {
            event.disableTransfer();
        } else {
            event.setMaxPower(event.getMaxPower() >> limitShift);
        }
    }

    @Override
    public boolean onPipeActivate(
            Player player,
            HitResult trace,
            float hitX,
            float hitY,
            float hitZ,
            EnumPipePart part
    ) {
        if (player.level().isClientSide) {
            return true;
        }

        limitShift++;
        if (limitShift > MAX_SHIFT) {
            limitShift = 0;
        }

        int limit = limitShift == MAX_SHIFT
                ? 0
                : PipeApi.getRfTransferInfo(pipe.getDefinition()).transferPerTick >> limitShift;

        player.displayClientMessage(
                Component.translatable("chat.pipe.rf.iron.mode", limit),
                true
        );

        requestReconfigure();
        return true;
    }

    private void requestReconfigure() {
        if (pipe.getFlow() instanceof IFlowPowerLike flow) {
            flow.reconfigure();
            pipe.getHolder().scheduleNetworkUpdate(PipeMessageReceiver.BEHAVIOUR);
        }
    }

    @Override
    public int getTextureIndex(Direction face) {
        return MAX_SHIFT - limitShift;
    }
}