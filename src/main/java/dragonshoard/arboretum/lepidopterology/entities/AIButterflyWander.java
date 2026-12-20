
package dragonshoard.arboretum.lepidopterology.entities;

import java.util.EnumSet;

public class AIButterflyWander extends AIButterflyMovement {

    public AIButterflyWander(EntityButterfly entity) {
        super(entity);
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (entity.getDestination() != null) {
            return false;
        }

        flightTarget = getRandomDestination();

        if (flightTarget == null) {
            if (entity.getState().doesMovement) {
                entity.setState(EnumButterflyState.HOVER);
            }

            return false;
        }

        entity.setDestination(flightTarget);
        entity.setState(EnumButterflyState.FLYING);
        return true;
    }
}
