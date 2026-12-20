
package dragonshoard.arboretum.lepidopterology.entities;

import dragonshoard.arboretum.api.genetics.ICheckPollinatable;
import dragonshoard.arboretum.api.genetics.IPollinatable;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.arboretum.lepidopterology.ModuleLepidopterology;

public class AIButterflyPollinate extends AIButterflyInteract {

    public AIButterflyPollinate(EntityButterfly entity) {
        super(entity);
    }

    /**
     * Should pollinate?
     */
    @Override
    protected boolean canInteract() {
        if (entity.cooldownPollination > 0
                || !ModuleLepidopterology.isPollinationAllowed()) {
            return false;
        }

        if (rest == null) {
            return false;
        }

        ICheckPollinatable checkPollinatable =
                GeneticsUtil.getCheckPollinatable(entity.level(), rest);

        if (checkPollinatable == null) {
            return false;
        }

        if (!entity.getButterfly().getGenome()
                .getFlowerProvider()
                .isAcceptedPollinatable(entity.level(), checkPollinatable)) {
            return false;
        }

        return entity.getPollen() == null
                || checkPollinatable.canMateWith(entity.getPollen());
    }

    @Override
    public void tick() {
        if (canContinueToUse() && rest != null) {
            ICheckPollinatable checkPollinatable =
                    GeneticsUtil.getCheckPollinatable(entity.level(), rest);

            if (checkPollinatable != null) {
                if (entity.getPollen() == null) {
                    entity.setPollen(checkPollinatable.getPollen());
                } else if (checkPollinatable.canMateWith(entity.getPollen())) {
                    IPollinatable realPollinatable =
                            GeneticsUtil.getOrCreatePollinatable(
                                    null,
                                    entity.level(),
                                    rest,
                                    false
                            );

                    if (realPollinatable != null) {
                        realPollinatable.mateWith(entity.getPollen());
                        entity.setPollen(null);
                    }
                }
            }

            setHasInteracted();
            entity.cooldownPollination = EntityButterfly.COOLDOWNS;
        }
    }
}
