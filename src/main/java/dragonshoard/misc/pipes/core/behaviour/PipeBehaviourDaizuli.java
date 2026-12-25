
package dragonshoard.misc.pipes.core.behaviour;

import java.io.IOException;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeHolder.PipeMessageReceiver;
import dragonshoard.api.pipes.core.PipeEventHandler;
import dragonshoard.api.pipes.core.PipeEventItem;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;

import net.minecraftforge.fml.LogicalSide;

public class PipeBehaviourDaizuli extends PipeBehaviourDirectional {

    private DyeColor colour = DyeColor.WHITE;

    public PipeBehaviourDaizuli(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourDaizuli(IPipe pipe, CompoundTag nbt) {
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
        super.writePayload(buffer, side);

        if (side == LogicalSide.SERVER) {
            buffer.writeByte(colour.getId());
        }
    }

    @Override
    public void readPayload(FriendlyByteBuf buffer, LogicalSide side) throws IOException {
        super.readPayload(buffer, side);

        if (side == LogicalSide.CLIENT) {
            colour = DyeColor.byId(buffer.readUnsignedByte());
        }
    }

    @Override
    public int getTextureIndex(net.minecraft.core.Direction face) {
        if (face != null && face != currentDir.face) {
            return 16;
        }

        return colour.getId();
    }

    @Override
    protected boolean canFaceDirection(net.minecraft.core.Direction direction) {
        return true;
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
        if (part != EnumPipePart.CENTER && part != currentDir) {
            return super.onPipeActivate(player, trace, hitX, hitY, hitZ, part);
        }

        if (!player.level().isClientSide) {
            int offset = player.isShiftKeyDown() ? -1 : 1;
            colour = DyeColor.byId(Math.floorMod(colour.getId() + offset, 16));
            pipe.getHolder().scheduleNetworkUpdate(PipeMessageReceiver.BEHAVIOUR);
        }

        return true;
    }

    @PipeEventHandler
    public void sideCheck(PipeEventItem.SideCheck sideCheck) {
        if (colour == sideCheck.colour) {
            sideCheck.disallowAllExcept(currentDir.face);
        } else {
            sideCheck.disallow(currentDir.face);
        }
    }
}
