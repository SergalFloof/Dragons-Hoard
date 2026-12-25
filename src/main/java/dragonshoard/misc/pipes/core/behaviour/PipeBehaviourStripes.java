package dragonshoard.misc.pipes.core.behaviour;

import java.io.IOException;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeHolder.PipeMessageReceiver;
import dragonshoard.api.pipes.core.IFlowItems;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.api.pipes.core.PipeEventHandler;
import dragonshoard.api.pipes.core.PipeEventItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.fml.LogicalSide;

public class PipeBehaviourStripes extends PipeBehaviour {

    private Direction direction;

    public PipeBehaviourStripes(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourStripes(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);

        if (nbt.contains("direction")) {
            direction = Direction.from3DDataValue(
                    nbt.getInt("direction")
            );
        }
    }

    @Override
    public CompoundTag writeToNbt() {
        CompoundTag nbt = super.writeToNbt();

        if (direction != null) {
            nbt.putInt("direction", direction.get3DDataValue());
        }

        return nbt;
    }

    @Override
    public void writePayload(
            FriendlyByteBuf buffer,
            LogicalSide side
    ) {
        super.writePayload(buffer, side);
        buffer.writeBoolean(direction != null);

        if (direction != null) {
            buffer.writeEnum(direction);
        }
    }

    @Override
    public void readPayload(
            FriendlyByteBuf buffer,
            LogicalSide side
    ) throws IOException {
        super.readPayload(buffer, side);

        direction = buffer.readBoolean()
                ? buffer.readEnum(Direction.class)
                : null;
    }

    private void setDirection(Direction newDirection) {
        if (direction == newDirection) {
            return;
        }

        direction = newDirection;

        if (!pipe.getHolder().getPipeWorld().isClientSide) {
            pipe.getHolder().scheduleNetworkUpdate(
                    PipeMessageReceiver.BEHAVIOUR
            );
        }
    }

    @Override
    public boolean onPipeActivate(
            net.minecraft.world.entity.player.Player player,
            net.minecraft.world.phys.HitResult trace,
            float hitX,
            float hitY,
            float hitZ,
            EnumPipePart part
    ) {
        if (part == EnumPipePart.CENTER) {
            return advanceDirection();
        }

        if (part.face != null && !pipe.isConnected(part.face)) {
            setDirection(part.face);
            return true;
        }

        return false;
    }

    private boolean advanceDirection() {
        Direction[] directions = Direction.values();

        int start = direction == null
                ? -1
                : direction.ordinal();

        for (int i = 1; i <= directions.length; i++) {
            Direction next = directions[
                    (start + i + directions.length) % directions.length
            ];

            if (!pipe.isConnected(next)) {
                setDirection(next);
                return true;
            }
        }

        setDirection(null);
        return false;
    }

    @Override
    public void onTick() {
        Level level = pipe.getHolder().getPipeWorld();

        if (level.isClientSide) {
            return;
        }

        if (direction == null || pipe.isConnected(direction)) {
            Direction found = null;
            int connectedSides = 0;

            for (Direction face : Direction.values()) {
                if (pipe.isConnected(face)) {
                    connectedSides++;
                    found = face;
                }
            }

            if (connectedSides == 1) {
                setDirection(found.getOpposite());
            } else {
                setDirection(null);
            }
        }
    }

    @PipeEventHandler
    public void onDrop(PipeEventItem.Drop event) {
        // Stripes registry item processing will be restored
        // when its modern registry API is migrated.
    }

    public void dropItem(ItemStack stack, Direction dropDirection) {
        if (stack.isEmpty()) {
            return;
        }

        Level level = pipe.getHolder().getPipeWorld();

        if (level.isClientSide) {
            return;
        }

        BlockPos pos = pipe.getHolder().getPipePos();
        Vec3 center = Vec3.atCenterOf(pos);

        ItemEntity entity = new ItemEntity(
                level,
                center.x,
                center.y,
                center.z,
                stack.copy()
        );

        entity.setDeltaMovement(
                dropDirection.getStepX() * 0.1,
                dropDirection.getStepY() * 0.1,
                dropDirection.getStepZ() * 0.1
        );

        level.addFreshEntity(entity);
    }

    public boolean sendItem(ItemStack stack, Direction from) {
        if (stack.isEmpty()) {
            return false;
        }

        if (pipe.getFlow() instanceof IFlowItems flow) {
            flow.insertItemsForce(stack, from, null, 0.02);
            return true;
        }

        return false;
    }

    public Direction getDirection() {
        return direction;
    }
}