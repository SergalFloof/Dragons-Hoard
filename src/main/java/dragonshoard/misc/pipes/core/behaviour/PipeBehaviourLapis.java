package dragonshoard.misc.pipes.core.behaviour;

import java.io.IOException;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeHolder.PipeMessageReceiver;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.api.pipes.core.PipeEventHandler;
import dragonshoard.api.pipes.core.PipeEventItem;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.HitResult;

import net.minecraftforge.fml.LogicalSide;

public class PipeBehaviourLapis extends PipeBehaviour {

    private DyeColor colour = DyeColor.WHITE;

    public PipeBehaviourLapis(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourLapis(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);

        if (nbt.contains("colour")) {
            colour = DyeColor.byId(nbt.getInt("colour"));
        }
    }

    @Override
    public CompoundTag writeToNbt() {
        CompoundTag nbt = super.writeToNbt();
        nbt.putInt("colour", colour.getId());
        return nbt;
    }

    @Override
    public void writePayload(FriendlyByteBuf buffer, LogicalSide side) {
        buffer.writeEnum(colour);
    }

    @Override
    public void readPayload(
            FriendlyByteBuf buffer,
            LogicalSide side
    ) throws IOException {
        colour = buffer.readEnum(DyeColor.class);
    }

    @Override
    public int getTextureIndex(Direction face) {
        return colour.getId();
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

        int next = colour.getId() + (player.isShiftKeyDown() ? -1 : 1);
        colour = DyeColor.byId(Math.floorMod(next, 16));

        pipe.getHolder().scheduleNetworkUpdate(PipeMessageReceiver.BEHAVIOUR);
        pipe.markForUpdate();

        return true;
    }

    @PipeEventHandler
    public void onReachCenter(PipeEventItem.ReachCenter reachCenter) {
        reachCenter.colour = colour;
    }
}