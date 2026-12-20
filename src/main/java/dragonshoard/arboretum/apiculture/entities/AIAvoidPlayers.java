package dragonshoard.arboretum.apiculture.entities;

import javax.annotation.Nullable;

import java.util.EnumSet;


import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.RandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class AIAvoidPlayers extends Goal {

	private final PathfinderMob mob;
    private final PathNavigation pathNavigator;

    private final float farSpeed;
    private final float nearSpeed;
    private final float minDistance;

    @Nullable
    private Path path;

    @Nullable
    private Player player;

    public AIAvoidPlayers(
            PathfinderMob mob,
            float minDistance,
            float farSpeed,
            float nearSpeed
    ) {
        this.mob = mob;
        this.minDistance = minDistance;
        this.farSpeed = farSpeed;
        this.nearSpeed = nearSpeed;
        this.pathNavigator = mob.getNavigation();

        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        player = mob.level().getNearestPlayer(mob, minDistance);

        if (player == null) {
            return false;
        }

        if (!mob.getSensing().hasLineOfSight(player)) {
            return false;
        }

        Vec3 randomTarget = DefaultRandomPos.getPosAway(
                mob,
                16,
                7,
                player.position()
        );

        if (randomTarget == null) {
            return false;
        }

        // Only accept a destination that moves the mob farther away
        // from the player than its current position.
        if (player.distanceToSqr(randomTarget) < player.distanceToSqr(mob)) {
            return false;
        }

        path = pathNavigator.createPath(
                randomTarget.x,
                randomTarget.y,
                randomTarget.z,
                0
        );

        return path != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !pathNavigator.isDone();
    }

    @Override
    public void start() {
        pathNavigator.moveTo(path, farSpeed);
    }

    @Override
    public void stop() {
        player = null;
        path = null;
    }

    @Override
    public void tick() {
        if (player != null && mob.distanceTo(player) < 49.0D) {
            pathNavigator.setSpeedModifier(nearSpeed);
        } else {
            pathNavigator.setSpeedModifier(farSpeed);
        }
    }
}