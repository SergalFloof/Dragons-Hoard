package dragonshoard.core.statements;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.statements.IAction;
import dragonshoard.api.statements.IActionExternal;
import dragonshoard.api.statements.IActionInternal;
import dragonshoard.api.statements.IActionInternalSided;
import dragonshoard.api.statements.IActionReceptor;
import dragonshoard.api.statements.IActionSingle;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class ActionWrapper extends StatementWrapper implements IActionInternal {

    protected boolean isActive = false;

    public ActionWrapper(IAction delegate, EnumPipePart sourcePart) {
        super(delegate, sourcePart);
    }

    public IAction getDelegate() {
        return (IAction) delegate;
    }

    public static ActionWrapper wrap(IStatement statement, Direction side) {
        if (statement == null) {
            return null;
        } else if (statement instanceof ActionWrapper) {
            return (ActionWrapper) statement;
        } else if (statement instanceof IActionInternal && side == null) {
            return new ActionWrapperInternal((IActionInternal) statement);
        } else if (statement instanceof IActionInternalSided) {
            if (side == null) {
                throw new NullPointerException("side");
            }
            return new ActionWrapperInternalSided(
                    (IActionInternalSided) statement, side
            );
        } else if (statement instanceof IActionExternal) {
            if (side == null) {
                throw new NullPointerException("side");
            }
            return new ActionWrapperExternal((IActionExternal) statement, side);
        } else {
            throw new IllegalArgumentException(
                    "Unknown class or interface " + statement.getClass()
            );
        }
    }

    @Override
    public ActionWrapper[] getPossible() {
        IStatement[] possible = delegate.getPossible();
        boolean andSides = sourcePart != EnumPipePart.CENTER;

        List<ActionWrapper> list = new ArrayList<>(possible.length + 5);

        for (IStatement candidate : possible) {
            list.add(wrap(candidate, sourcePart.face));
        }

        if (andSides) {
            EnumPipePart part = sourcePart;

            for (int j = 0; j < 5; j++) {
                part = part.next();

                ActionWrapper action = wrap(delegate, part.face);

                // TODO: Check the GUI container to see if this is a valid action.
                list.add(action);
            }
        }

        return list.toArray(new ActionWrapper[0]);
    }

    public void actionDeactivated(
            IStatementContainer source,
            IStatementParameter[] parameters
    ) {
        isActive = false;
    }

    public static class ActionWrapperInternal extends ActionWrapper {

        public final IActionInternal action;

        public ActionWrapperInternal(IActionInternal action) {
            super(action, EnumPipePart.CENTER);
            this.action = action;
        }

        @Override
        public void actionActivate(
                IStatementContainer source,
                IStatementParameter[] parameters
        ) {
            if (isActive && action instanceof IActionSingle) {
                if (((IActionSingle) action).singleActionTick()) {
                    return;
                }
            }

            action.actionActivate(source, parameters);
            isActive = true;
        }
    }

    public static class ActionWrapperInternalSided extends ActionWrapper {

        public final IActionInternalSided action;

        public ActionWrapperInternalSided(
                IActionInternalSided action,
                Direction side
        ) {
            super(action, EnumPipePart.fromFacing(
                    Objects.requireNonNull(side, "side")
            ));
            this.action = action;
        }

        @Override
        public void actionActivate(
                IStatementContainer source,
                IStatementParameter[] parameters
        ) {
            if (isActive && action instanceof IActionSingle) {
                if (((IActionSingle) action).singleActionTick()) {
                    return;
                }
            }

            action.actionActivate(sourcePart.face, source, parameters);
            isActive = true;
        }
    }

    public static class ActionWrapperExternal extends ActionWrapper {

        public final IActionExternal action;

        public ActionWrapperExternal(
                IActionExternal action,
                Direction side
        ) {
            super(action, EnumPipePart.fromFacing(
                    Objects.requireNonNull(side, "side")
            ));
            this.action = action;
        }

        @Override
        public void actionActivate(
                IStatementContainer source,
                IStatementParameter[] parameters
        ) {
            if (isActive && action instanceof IActionSingle) {
                if (((IActionSingle) action).singleActionTick()) {
                    return;
                }
            }

            BlockEntity neighbourTile = getNeighbourTile(source);

            if (neighbourTile == null) {
                return;
            }

            action.actionActivate(
                    neighbourTile,
                    sourcePart.face,
                    source,
                    parameters
            );

            if (neighbourTile instanceof IActionReceptor) {
                IActionReceptor receptor = (IActionReceptor) neighbourTile;
                receptor.actionActivated(action, parameters);
            }

            isActive = true;
        }
    }
}