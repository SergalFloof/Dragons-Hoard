package dragonshoard.misc.pipes.statements;

import javax.annotation.Nullable;

import dragonshoard.api.gates.IGate;
import dragonshoard.api.pipes.core.PipeFlow;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.ITriggerInternal;

import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.statements.BCStatement;
import dragonshoard.core.util.LocaleUtil;

import dragonshoard.misc.pipes.client.PipeSprites;
import dragonshoard.misc.pipes.core.flow.PipeFlowRedstoneFlux;

public class TriggerPowerRequested extends BCStatement
        implements ITriggerInternal {

    public TriggerPowerRequested() {
        super("buildcraft:powerRequested");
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

        return flow instanceof PipeFlowRedstoneFlux rfFlow
                && rfFlow.getPowerRequested(null) > 0;
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
                "gate.trigger.pipe.requestsEnergy"
        );
    }

    @Nullable
    @Override
    public SpriteHolder getSprite() {
        return PipeSprites.TRIGGER_POWER_REQUESTED;
    }
}