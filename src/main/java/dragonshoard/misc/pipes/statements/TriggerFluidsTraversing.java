package dragonshoard.misc.pipes.statements;

import dragonshoard.api.pipes.core.PipeFlow;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.ITriggerInternal;
import dragonshoard.api.gates.IGate;

import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.statements.BCStatement;
import dragonshoard.core.util.LocaleUtil;

import dragonshoard.misc.pipes.client.PipeSprites;
import dragonshoard.misc.pipes.core.flow.PipeFlowFluids;

public class TriggerFluidsTraversing extends BCStatement
        implements ITriggerInternal {

    public TriggerFluidsTraversing() {
        super("buildcraft:pipe_contains_fluids");
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
                "gate.trigger.pipe.containsFluids"
        );
    }

    @Override
    public SpriteHolder getSprite() {
        return PipeSprites.TRIGGER_FLUIDS_TRAVERSING;
    }

    @Override
    public boolean isTriggerActive(
            IStatementContainer source,
            IStatementParameter[] parameters
    ) {
        if (!(source instanceof IGate gate)) {
            return false;
        }

        if (gate.getPipeHolder() == null
                || gate.getPipeHolder().getPipe() == null) {
            return false;
        }

        PipeFlow flow = gate.getPipeHolder()
                .getPipe()
                .getFlow();

        return flow instanceof PipeFlowFluids fluids
                && fluids.doesContainFluid();
    }
}