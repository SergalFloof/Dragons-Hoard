
package dragonshoard.arboretum.lepidopterology.entities;

import javax.annotation.Nullable;

import net.minecraft.world.phys.Vec3;

public abstract class AIButterflyMovement extends AIButterflyBase {

    @Nullable
    protected Vec3 flightTarget;

    protected AIButterflyMovement(EntityButterfly entity) {
        super(entity);
    }

    @Override
    public boolean canContinueToUse() {
        if (entity.getState() != EnumButterflyState.FLYING) {
            return false;
        }

        if (flightTarget == null) {
            return false;
        }

        // Abort if the flight target changed on us.
        if (entity.getDestination() == null
                || !entity.getDestination().equals(flightTarget)) {
            return false;
        }

        // Continue if we have not yet reached the destination.
        if (entity.getDestination().distanceToSqr(entity.position()) > 2.0D) {
            return true;
        }

        entity.setDestination(null);
        return false;
    }

    @Override
    public void tick() {
        // Reset destination if we collided.
        if (entity.isInWater()) {
            flightTarget = getRandomDestinationUpwards();
        } else if (entity.horizontalCollision || entity.verticalCollision) {
            flightTarget = entity.getRandom().nextBoolean()
                    ? getRandomDestination()
                    : null;
        } else if (entity.getRandom().nextInt(300) == 0) {
            flightTarget = getRandomDestination();
        }

        entity.setDestination(flightTarget);
        entity.changeExhaustion(1);
    }

    @Override
    public void start() {
    }

    @Override
    public void stop() {
        flightTarget = null;
    }
}
