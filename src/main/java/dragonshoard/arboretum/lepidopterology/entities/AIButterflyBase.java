package dragonshoard.arboretum.lepidopterology.entities;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

public abstract class AIButterflyBase extends Goal {

    protected final EntityButterfly entity;

    protected AIButterflyBase(EntityButterfly entity) {
        this.entity = entity;
    }

    @Nullable
    protected Vec3 getRandomDestination() {
        if (entity.isInWater()) {
            return getRandomDestinationUpwards();
        }

        Vec3 entityPos = entity.position();
        Vec3 randomTarget = DefaultRandomPos.getPosAway(
                entity,
                16,
                7,
                entityPos
        );

        if (randomTarget != null && validateDestination(randomTarget, false)) {
            return randomTarget;
        }

        return null;
    }

    @Nullable
    protected Vec3 getRandomDestinationUpwards() {
        Vec3 destination = new Vec3(
                entity.getX(),
                entity.getY() + entity.getRandom().nextInt(10) + 2,
                entity.getZ()
        );

        if (validateDestination(destination, true)) {
            return destination;
        }

        return null;
    }

    private boolean validateDestination(Vec3 destination, boolean allowFluids) {
        if (destination.y < 1) {
            return false;
        }

        BlockPos pos = BlockPos.containing(destination);

        if (!entity.level().hasChunkAt(pos)) {
            return false;
        }

        var blockState = entity.level().getBlockState(pos);

        if (!allowFluids && !blockState.getFluidState().isEmpty()) {
            return false;
        }

        if (!blockState.getCollisionShape(entity.level(), pos).isEmpty()) {
            return false;
        }

        return entity.getButterfly().isAcceptedEnvironment(
                entity.level(),
                destination.x,
                destination.y,
                destination.z
        );
    }
}