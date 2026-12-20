
package dragonshoard.arboretum.lepidopterology.entities;

import java.util.EnumSet;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;

public abstract class AIButterflyInteract extends AIButterflyBase {

    @Nullable
    protected BlockPos rest;

    private boolean canInteract = false;
    private boolean hasInteracted = false;

    protected AIButterflyInteract(EntityButterfly entity) {
        super(entity);
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (entity.getState() != EnumButterflyState.RESTING) {
            return false;
        }

        rest = BlockPos.containing(
                entity.getX(),
                Math.floor(entity.getY()) - 1.0D,
                entity.getZ()
        );

        if (entity.level().isEmptyBlock(rest)) {
            return false;
        }

        canInteract = canInteract();

        return canInteract;
    }

    protected abstract boolean canInteract();

    @Override
    public boolean canContinueToUse() {
        return canInteract && !hasInteracted;
    }

    @Override
    public void start() {
    }

    @Override
    public void stop() {
        canInteract = false;
        hasInteracted = false;
        rest = null;
    }

    protected void setHasInteracted() {
        hasInteracted = true;
    }
}
