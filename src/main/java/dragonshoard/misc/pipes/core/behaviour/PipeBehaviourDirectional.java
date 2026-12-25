
package dragonshoard.misc.pipes.core.behaviour;

import java.io.IOException;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeHolder.PipeMessageReceiver;
import dragonshoard.api.pipes.core.PipeBehaviour;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;

import net.minecraftforge.fml.LogicalSide;

public abstract class PipeBehaviourDirectional extends PipeBehaviour {

    protected EnumPipePart currentDir = EnumPipePart.CENTER;

    private static final Direction[] ROTATION_ORDER = {
            Direction.DOWN,
            Direction.NORTH,
            Direction.SOUTH,
            Direction.WEST,
            Direction.EAST,
            Direction.UP
    };

    public PipeBehaviourDirectional(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourDirectional(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);

        if (nbt.contains("currentDir")) {
            currentDir = EnumPipePart.readFromNBT(
                    nbt.get("currentDir")
            );
        }
    }

    @Override
    public CompoundTag writeToNbt() {
        CompoundTag nbt = super.writeToNbt();
        nbt.put("currentDir", currentDir.writeToNBT());
        return nbt;
    }

    @Override
    public void writePayload(
            FriendlyByteBuf buffer,
            LogicalSide side
    ) {
        super.writePayload(buffer, side);
        buffer.writeEnum(currentDir);
    }

    @Override
    public void readPayload(
            FriendlyByteBuf buffer,
            LogicalSide side
    ) throws IOException {
        super.readPayload(buffer, side);
        currentDir = buffer.readEnum(EnumPipePart.class);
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
        if (part == EnumPipePart.CENTER) {
            return advanceFacing();
        }

        if (part.face != null && canFaceDirection(part.face)) {
            setCurrentDir(part.face);
            return true;
        }

        return false;
    }

    @Override
    public void onTick() {
        if (pipe.getHolder().getPipeWorld().isClientSide) {
            return;
        }

        if (!canFaceDirection(getCurrentDir())) {
            if (!advanceFacing()) {
                setCurrentDir(null);
            }
        }
    }

    protected abstract boolean canFaceDirection(Direction direction);

    public boolean advanceFacing() {
        Direction current = getCurrentDir();

        int start = -1;

        for (int i = 0; i < ROTATION_ORDER.length; i++) {
            if (ROTATION_ORDER[i] == current) {
                start = i;
                break;
            }
        }

        for (int i = 1; i <= ROTATION_ORDER.length; i++) {
            Direction next = ROTATION_ORDER[
                    (start + i + ROTATION_ORDER.length)
                            % ROTATION_ORDER.length
            ];

            if (canFaceDirection(next)) {
                setCurrentDir(next);
                return true;
            }
        }

        return false;
    }

    protected Direction getCurrentDir() {
        return currentDir.face;
    }

    protected void setCurrentDir(Direction direction) {
        if (currentDir.face == direction) {
            return;
        }

        currentDir = EnumPipePart.fromFacing(direction);

        if (!pipe.getHolder().getPipeWorld().isClientSide) {
            pipe.getHolder().scheduleNetworkUpdate(
                    PipeMessageReceiver.BEHAVIOUR
            );
        }
    }
}
