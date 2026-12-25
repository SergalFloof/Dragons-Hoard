package dragonshoard.misc.pipes.core.behaviour;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import dragonshoard.api.pipes.core.IFlowItems;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.api.pipes.core.PipeEventHandler;
import dragonshoard.api.pipes.core.PipeEventItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PipeBehaviourObsidian extends PipeBehaviour {

    private static final double INSERT_SPEED = 0.04;
    private static final int DROP_GAP = 20;
    private static final int SUCK_DISTANCE = 4;

    private final Map<ItemEntity, Long> entityDropTime = new WeakHashMap<>();

    private int toWaitTicks;

    public PipeBehaviourObsidian(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourObsidian(IPipe pipe, net.minecraft.nbt.CompoundTag nbt) {
        super(pipe, nbt);
        toWaitTicks = DROP_GAP;
    }

    @Override
    public boolean canConnect(Direction face, PipeBehaviour other) {
        return !(other instanceof PipeBehaviourObsidian);
    }

    @Override
    public void onEntityCollide(Entity entity) {
        Level level = pipe.getHolder().getPipeWorld();

        if (level.isClientSide || toWaitTicks > 0) {
            return;
        }

        if (!(entity instanceof ItemEntity itemEntity)) {
            return;
        }

        Direction openFace = getOpenFace();

        if (openFace != null) {
            trySuckItem(itemEntity, openFace);
        }
    }

    private Direction getOpenFace() {
        Direction openFace = null;

        for (Direction face : Direction.values()) {
            if (pipe.isConnected(face)) {
                if (openFace == null) {
                    openFace = face.getOpposite();
                } else {
                    return null;
                }
            }
        }

        return openFace;
    }

    protected AABB getSuckingBox(Direction openFace, int distance) {
        BlockPos pos = pipe.getHolder().getPipePos();
        Vec3 center = Vec3.atCenterOf(pos);

        AABB box = new AABB(
                center.x - 0.4,
                center.y - 0.4,
                center.z - 0.4,
                center.x + 0.4,
                center.y + 0.4,
                center.z + 0.4
        );

        return switch (openFace) {
            case WEST -> box.move(-distance, 0, 0)
                    .inflate(0.5, distance, distance);
            case EAST -> box.move(distance, 0, 0)
                    .inflate(0.5, distance, distance);
            case DOWN -> box.move(0, -distance, 0)
                    .inflate(distance, 0.5, distance);
            case UP -> box.move(0, distance, 0)
                    .inflate(distance, 0.5, distance);
            case NORTH -> box.move(0, 0, -distance)
                    .inflate(distance, distance, 0.5);
            case SOUTH -> box.move(0, 0, distance)
                    .inflate(distance, distance, 0.5);
        };
    }

    private boolean trySuckItem(ItemEntity entity, Direction faceFrom) {
        if (entity.isRemoved() || entity.getItem().isEmpty()) {
            return false;
        }

        Long pickupTime = entityDropTime.get(entity);
        long currentTime = pipe.getHolder().getPipeWorld().getGameTime();

        if (pickupTime != null) {
            if (currentTime < pickupTime) {
                return false;
            }

            entityDropTime.remove(entity);
        }

        if (!(pipe.getFlow() instanceof IFlowItems flow)) {
            return false;
        }

        ItemStack stack = entity.getItem().copy();

        flow.insertItemsForce(stack, faceFrom, null, INSERT_SPEED);

        entity.discard();
        toWaitTicks = DROP_GAP;
        return true;
    }

    @PipeEventHandler
    public void onPipeDrop(PipeEventItem.Drop drop) {
        entityDropTime.put(
                drop.getEntity(),
                pipe.getHolder().getPipeWorld().getGameTime() + DROP_GAP
        );
    }

    @Override
    public void onTick() {
        Level level = pipe.getHolder().getPipeWorld();

        if (level.isClientSide || toWaitTicks > 0) {
            if (toWaitTicks > 0) {
                toWaitTicks--;
            }
            return;
        }

        Direction openFace = getOpenFace();

        if (openFace == null || !(pipe.getFlow() instanceof IFlowItems)) {
            return;
        }

        for (int distance = 1; distance <= SUCK_DISTANCE; distance++) {
            AABB box = getSuckingBox(openFace, distance);
            List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box);

            for (ItemEntity item : items) {
                if (trySuckItem(item, openFace)) {
                    return;
                }
            }
        }
    }
}