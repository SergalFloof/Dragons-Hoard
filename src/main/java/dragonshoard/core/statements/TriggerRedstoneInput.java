package dragonshoard.core.statements;

import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.ITriggerInternal;
import dragonshoard.api.statements.containers.IRedstoneStatementContainer;
import dragonshoard.api.statements.containers.ISidedStatementContainer;
import dragonshoard.core.client.BCCoreSprites;
import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.util.LocaleUtil;
import net.minecraft.core.Direction;


public class TriggerRedstoneInput extends BCStatement implements ITriggerInternal {

    public final boolean active;

    public TriggerRedstoneInput(boolean active) {
        super(
            "buildcraft:redstone.input." + (active ? "active" : "inactive"),
            "buildcraft.redstone.input." + (active ? "active" : "inactive")
        );
        this.active = active;
    }

    @Override
    public SpriteHolder getSprite() {
        return active
            ? BCCoreSprites.TRIGGER_REDSTONE_ACTIVE
            : BCCoreSprites.TRIGGER_REDSTONE_INACTIVE;
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
            "gate.trigger.redstone.input." + (active ? "active" : "inactive")
        );
    }

    @Override
    public IStatementParameter createParameter(int index) {
        return index == 0 ? StatementParamGateSideOnly.ANY : null;
    }

    @Override
    public int maxParameters() {
        return 1;
    }

    @Override
    public boolean isTriggerActive(
        IStatementContainer container,
        IStatementParameter[] parameters
    ) {
        if (!(container instanceof IRedstoneStatementContainer redstoneContainer)) {
            return false;
        }

        Direction side = null;

        if (parameters != null
            && parameters.length > 0
            && parameters[0] instanceof StatementParamGateSideOnly parameter
            && parameter.isSpecific
            && container instanceof ISidedStatementContainer sidedContainer) {
            side = sidedContainer.getSide();
        }

        int level = redstoneContainer.getRedstoneInput(side);
        return active ? level > 0 : level == 0;
    }

    @Override
    public IStatement[] getPossible() {
        return BCCoreStatements.TRIGGER_REDSTONE;
    }

    @Override
    public <T> T convertTo(Class<T> clazz) {
        T result = super.convertTo(clazz);

        if (result != null) {
            return result;
        }

        if (active && clazz.isInstance(BCCoreStatements.ACTION_REDSTONE)) {
            return clazz.cast(BCCoreStatements.ACTION_REDSTONE);
        }

        return null;
    }
}