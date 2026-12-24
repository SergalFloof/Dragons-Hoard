package buildcraft.transport.statements;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.api.mj.MjAPI;
import dragonshoard.api.statements.IActionInternal;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.transport.pipe.PipeApi;
import dragonshoard.api.transport.pipe.PipeApi.PowerTransferInfo;
import dragonshoard.api.transport.pipe.PipeApi.RedstoneFluxTransferInfo;
import dragonshoard.api.transport.pipe.PipeDefinition;

import buildcraft.lib.client.sprite.SpriteHolderRegistry.SpriteHolder;
import buildcraft.lib.misc.LocaleUtil;

import buildcraft.core.statements.BCStatement;
import buildcraft.transport.BCTransportConfig;
import buildcraft.transport.BCTransportPipes;
import buildcraft.transport.BCTransportSprites;
import buildcraft.transport.BCTransportStatements;
import buildcraft.transport.pipe.behaviour.PipeBehaviourLimiter;

public abstract class ActionPowerLimit extends BCStatement implements IActionInternal {

    public final PipeDefinition pipe;

    /** Behaves identically to {@link PipeBehaviourLimiter} */
    public final int limitShift;

    public ActionPowerLimit(PipeDefinition pipe, int limitShift, String... uniqueTags) {
        super(uniqueTags);
        this.pipe = pipe;
        this.limitShift = limitShift;
    }

    public ActionPowerLimit(String suffix, PipeDefinition pipe, int limitShift) {
        this(pipe, limitShift, "buildcraft:pipe.power_limit." + suffix + "_s" + limitShift);
    }

    protected boolean isRf() {
        return false;
    }

    @Override
    public String getDescription() {
        if (isRf()) {
            RedstoneFluxTransferInfo pipeInfo = PipeApi.rfTransferData.get(pipe);
            final Object max;
            if (limitShift == PipeBehaviourLimiter.MAX_SHIFT) {
                max = 0;
            } else if (pipeInfo == null) {
                max = "??[INVALID_PIPE]??";
            } else {
                max = pipeInfo.transferPerTick >> limitShift;
            }
            return LocaleUtil.localize("gate.action.pipe.rf_limit", max);
        }
        PowerTransferInfo pipeInfo = PipeApi.powerTransferData.get(pipe);
        final Object max;
        if (limitShift == PipeBehaviourLimiter.MAX_SHIFT) {
            max = 0;
        } else if (pipeInfo == null) {
            max = "??[INVALID_PIPE]??";
        } else {
            max = (int) ((pipeInfo.transferPerTick >> limitShift) / MjAPI.MJ);
        }
        return LocaleUtil.localize("gate.action.pipe.power_limit", max);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ISprite getSprite() {
        SpriteHolder[] sprites;
        if (BCTransportConfig.powerPipeUseOldMjTexture || !isRf()) {
            sprites = BCTransportSprites.POWER_LIMIT;
        } else {
            sprites = BCTransportSprites.POWER_LIMIT_RF;
        }
        return sprites[limitShift];
    }

    @Override
    public void actionActivate(IStatementContainer source, IStatementParameter[] parameters) {
        // The behaviour handles this
    }

    @Override
    public abstract IStatement[] getPossible();

    public static class ActionIronPowerLimit extends ActionPowerLimit {

        public ActionIronPowerLimit(int limitShift) {
            super("iron", BCTransportPipes.ironPower, limitShift);
        }

        @Override
        public IStatement[] getPossible() {
            return BCTransportStatements.ACTION_IRON_POWER_LIMIT;
        }
    }

    public static class ActionDiamondPowerLimit extends ActionPowerLimit {

        public ActionDiamondPowerLimit(int limitShift) {
            super("diamond", BCTransportPipes.diamondPower, limitShift);
        }

        @Override
        public IStatement[] getPossible() {
            return BCTransportStatements.ACTION_DIAMOND_POWER_LIMIT;
        }
    }

    public static class ActionIronRfLimit extends ActionPowerLimit {

        public ActionIronRfLimit(int limitShift) {
            super("iron_rf", BCTransportPipes.ironRf, limitShift);
        }

        @Override
        public IStatement[] getPossible() {
            return BCTransportStatements.ACTION_IRON_RF_LIMIT;
        }

        @Override
        protected boolean isRf() {
            return true;
        }
    }

    public static class ActionDiamondRfLimit extends ActionPowerLimit {

        public ActionDiamondRfLimit(int limitShift) {
            super("diamond_rf", BCTransportPipes.diamondRf, limitShift);
        }

        @Override
        public IStatement[] getPossible() {
            return BCTransportStatements.ACTION_DIAMOND_RF_LIMIT;
        }

        @Override
        protected boolean isRf() {
            return true;
        }
    }
}
