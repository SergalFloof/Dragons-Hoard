
package dragonshoard.arboretum.lepidopterology.entities;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.lepidopterology.IButterflyNursery;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.arboretum.lepidopterology.ModuleLepidopterology;
import net.minecraft.world.phys.AABB;

public class AIButterflyMate extends AIButterflyInteract {

    @Nullable
    private EntityButterfly targetMate;

    public AIButterflyMate(EntityButterfly entity) {
        super(entity);
    }

    @Override
    protected boolean canInteract() {
        if (entity.getButterfly().getMate() == null && entity.canMate()) {
            return true;
        }

        if (entity.cooldownEgg > 0) {
            return false;
        }

        if (entity.getButterfly().getMate() == null) {
            return false;
        }

        AABB worldBounds = new AABB(
                -3.0E7D,
                entity.level().getMinBuildHeight(),
                -3.0E7D,
                3.0E7D,
                entity.level().getMaxBuildHeight(),
                3.0E7D
        );

        if (entity.level().getEntitiesOfClass(EntityButterfly.class, worldBounds).size()
                > ModuleLepidopterology.spawnConstraint) {
            return false;
        }

        return rest != null
                && GeneticsUtil.canNurse(entity.getButterfly(), entity.level(), rest);
    }

    @Override
    public void tick() {
        if (canContinueToUse()) {
            if (entity.getButterfly().getMate() == null && targetMate != null) {
                if (entity.cooldownMate <= 0 && entity.distanceTo(targetMate) < 9.0D) {
                    entity.getButterfly().mate(targetMate.getButterfly());
                    targetMate.getButterfly().mate(entity.getButterfly());
                    entity.cooldownMate = EntityButterfly.COOLDOWNS;
                }
            } else if (rest != null) {
                IButterflyNursery nursery = GeneticsUtil.getOrCreateNursery(
                        null,
                        entity.level(),
                        rest,
                        false
                );

                if (nursery != null && nursery.canNurse(entity.getButterfly())) {
                    nursery.setCaterpillar(
                            entity.getButterfly().spawnCaterpillar(
                                    entity.level(),
                                    nursery
                            )
                    );

                    if (entity.getRandom().nextFloat()
                            < 1.0F / entity.getButterfly().getGenome().getFertility()) {
                        entity.setHealth(0.0F);
                    }
                }

                setHasInteracted();
                entity.cooldownEgg = EntityButterfly.COOLDOWNS;
            }
        }
    }

    @Override
    public boolean canUse() {
        if (!super.canUse()) {
            return false;
        }

        if (entity.getButterfly().getMate() == null) {
            if (!entity.canMate()) {
                return false;
            }

            targetMate = getNearbyMate();
            return targetMate != null;
        }

        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (!super.canContinueToUse()) {
            return false;
        }

        if (entity.getButterfly().getMate() == null) {
            return targetMate != null
                    && targetMate.isAlive()
                    && targetMate.canMate();
        }

        return true;
    }

    @Override
    public void stop() {
        super.stop();
        targetMate = null;
    }

    @Nullable
    private EntityButterfly getNearbyMate() {
        double range = 8.0D;
        AABB searchArea = entity.getBoundingBox().inflate(range);

        List<EntityButterfly> nearbyButterflies =
                entity.level().getEntitiesOfClass(
                        EntityButterfly.class,
                        searchArea
                );

        double closestDistance = Double.MAX_VALUE;
        EntityButterfly closestButterfly = null;

        for (EntityButterfly butterfly : nearbyButterflies) {
            double distance = entity.distanceTo(butterfly);

            if (entity.canMateWith(butterfly) && distance < closestDistance) {
                closestButterfly = butterfly;
                closestDistance = distance;
            }
        }

        return closestButterfly;
    }
}
