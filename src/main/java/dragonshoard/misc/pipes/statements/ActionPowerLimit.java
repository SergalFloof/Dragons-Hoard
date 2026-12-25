package dragonshoard.misc.pipes.statements;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.api.statements.IActionInternal;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.api.pipes.core.PipeApi.RedstoneFluxTransferInfo;

import dragonshoard.core.statements.BCStatement;
import dragonshoard.core.util.LocaleUtil;

import dragonshoard.misc.pipes.core.BCTransportPipes;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourLimiter;
import dragonshoard.misc.pipes.client.PipeSprites;

public abstract class ActionPowerLimit extends BCStatement
        implements IActionInternal {

    public final PipeDefinition pipe;
    public final int limitShift;

    public ActionPowerLimit(
            PipeDefinition pipe,
            int limitShift,
            String... uniqueTags
    ) {
        super(uniqueTags);
        this.pipe = pipe;
        this.limitShift = limitShift;
    }

    public ActionPowerLimit(
            String suffix,
            PipeDefinition pipe,
            int limitShift
    ) {
        this(
                pipe,
                limitShift,
                "buildcraft:pipe.power_limit." + suffix + "_s" + limitShift
        );
    }

    @Override
    public String getDescription() {
        RedstoneFluxTransferInfo pipeInfo =
                PipeApi.getRfTransferInfo(pipe);

        int max = limitShift == PipeBehaviourLimiter.MAX_SHIFT
                ? 0
                : pipeInfo.transferPerTick >> limitShift;

        return LocaleUtil.localize("gate.action.pipe.rf_limit", max);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ISprite getSprite() {
        return PipeSprites.getPowerLimitSprite(limitShift);
    }

    @Override
    public void actionActivate(
            IStatementContainer source,
            IStatementParameter[] parameters
    ) {
        // PipeBehaviourLimiter handles this action.
    }

    @Override
    public abstract IStatement[] getPossible();

    public static class ActionIronRfLimit extends ActionPowerLimit {

        public ActionIronRfLimit(int limitShift) {
            super("iron_rf", BCTransportPipes.ironRf, limitShift);
        }

        @Override
        public IStatement[] getPossible() {
            return PipeStatements.ACTION_IRON_RF_LIMIT;
        }
    }

    public static class ActionDiamondRfLimit extends ActionPowerLimit {

        public ActionDiamondRfLimit(int limitShift) {
            super("diamond_rf", BCTransportPipes.diamondRf, limitShift);
        }

        @Override
        public IStatement[] getPossible() {
            return PipeStatements.ACTION_DIAMOND_RF_LIMIT;
        }
    }
}