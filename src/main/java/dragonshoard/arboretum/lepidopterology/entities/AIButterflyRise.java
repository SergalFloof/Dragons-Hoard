
package dragonshoard.arboretum.lepidopterology.entities;

import java.util.EnumSet;

public class AIButterflyRise extends AIButterflyMovement {

    public AIButterflyRise(EntityButterfly entity) {
        super(entity);
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (entity.getDestination() != null) {
            return false;
        }

        if (!entity.horizontalCollision && entity.getRandom().nextInt(64) != 0) {
            return false;
        }

        flightTarget = getRandomDestinationUpwards();

        if (flightTarget == null) {
            if (entity.getState().doesMovement) {
                entity.setState(EnumButterflyState.HOVER);
            }
            return false;
        }

        entity.setDestination(flightTarget);
        entity.setState(EnumButterflyState.RISING);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (entity.getState() != EnumButterflyState.RISING) {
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
        if (entity.isInWater()) {
            flightTarget = getRandomDestinationUpwards();
        } else if (entity.verticalCollision && entity.getRandom().nextInt(62) == 0) {
            flightTarget = null;
        }

        entity.setDestination(flightTarget);
        entity.changeExhaustion(1);
    }
}
