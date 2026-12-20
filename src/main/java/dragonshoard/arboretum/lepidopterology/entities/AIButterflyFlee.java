
package dragonshoard.arboretum.lepidopterology.entities;

import java.util.EnumSet;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class AIButterflyFlee extends AIButterflyMovement {

    public AIButterflyFlee(EntityButterfly entity) {
        super(entity);
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        Player player = entity.level().getNearestPlayer(
                entity,
                entity.getButterfly().getGenome().getPrimary().getFlightDistance()
        );

        if (player == null || player.isShiftKeyDown()) {
            return false;
        }

        if (!entity.getSensing().hasLineOfSight(player)) {
            return false;
        }

        flightTarget = getRandomDestination();

        if (flightTarget == null) {
            return false;
        }

        if (player.distanceToSqr(flightTarget) < player.distanceTo(entity)) {
            return false;
        }

        entity.setDestination(flightTarget);
        entity.setState(EnumButterflyState.FLYING);
        return true;
    }
}
