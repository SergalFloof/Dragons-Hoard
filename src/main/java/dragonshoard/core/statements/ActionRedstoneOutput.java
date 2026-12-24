package dragonshoard.core.statements;

import dragonshoard.api.statements.IActionInternal;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.containers.IRedstoneStatementContainer;
import dragonshoard.api.statements.containers.ISidedStatementContainer;

import dragonshoard.core.client.BCCoreSprites;
import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.util.LocaleUtil;

import net.minecraft.core.Direction;

public class ActionRedstoneOutput extends BCStatement
        implements IActionInternal {

    protected ActionRedstoneOutput(String s) {
        // Used by fader output
        super(s);
    }

    public ActionRedstoneOutput() {
        super(
                "buildcraft:redstone.output",
                "buildcraft.redstone.output"
        );
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize("gate.action.redstone.signal");
    }

    @Override
    public IStatementParameter createParameter(int index) {
        if (index == 0) {
            return StatementParamGateSideOnly.ANY;
        }

        return null;
    }

    @Override
    public int maxParameters() {
        return 1;
    }

    protected boolean isSideOnly(IStatementParameter[] parameters) {
        if (parameters != null
                && parameters.length > getRGSOSlot()
                && parameters[getRGSOSlot()]
                        instanceof StatementParamGateSideOnly parameter) {
            return parameter.isSpecific;
        }

        return false;
    }

    @Override
    public void actionActivate(
            IStatementContainer source,
            IStatementParameter[] parameters
    ) {
        if (!(source instanceof IRedstoneStatementContainer redstone)) {
            return;
        }

        Direction side = null;

        if (source instanceof ISidedStatementContainer sided
                && isSideOnly(parameters)) {
            side = sided.getSide();
        }

        redstone.setRedstoneOutput(side, getSignalLevel(parameters));
    }

    protected int getRGSOSlot() {
        return 0;
    }

    protected int getSignalLevel(IStatementParameter[] parameters) {
        return 15;
    }

    @Override
    public SpriteHolder getSprite() {
        return BCCoreSprites.ACTION_REDSTONE;
    }

    @Override
    public <T> T convertTo(Class<T> clazz) {
        T obj = super.convertTo(clazz);

        if (obj != null) {
            return obj;
        }

        if (clazz.isInstance(BCCoreStatements.TRIGGER_REDSTONE_ACTIVE)) {
            return clazz.cast(BCCoreStatements.TRIGGER_REDSTONE_ACTIVE);
        }

        return null;
    }
}