package dragonshoard.core.statements;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.core.render.ISprite;
import dragonshoard.api.statements.IAction;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.ITrigger;

import dragonshoard.core.util.LocaleUtil;

import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class StatementWrapper
        implements IStatement, Comparable<StatementWrapper> {

    public final IStatement delegate;

    /**
     * Used to determine the background colour of triggers and actions.
     */
    public final EnumPipePart sourcePart;

    public StatementWrapper(IStatement delegate, EnumPipePart sourcePart) {
        this.delegate = delegate;
        this.sourcePart = sourcePart;
    }

    @Override
    public String getUniqueTag() {
        return this.delegate.getUniqueTag();
    }

    @Override
    public int maxParameters() {
        return this.delegate.maxParameters();
    }

    @Override
    public int minParameters() {
        return this.delegate.minParameters();
    }

    @Override
    public String getDescription() {
        return this.delegate.getDescription();
    }

    @Override
    public IStatementParameter createParameter(int index) {
        return this.delegate.createParameter(index);
    }

    @Override
    public IStatement rotateLeft() {
        return this.delegate.rotateLeft();
    }

    @Override
    public ISprite getSprite() {
        return this.delegate.getSprite();
    }

    public BlockEntity getNeighbourTile(IStatementContainer source) {
        return source.getNeighbourTile(sourcePart.face);
    }

    @Override
    public abstract StatementWrapper[] getPossible();

    @Override
    public boolean isPossibleOrdered() {
        return delegate.isPossibleOrdered();
    }

    @Override
    public List<String> getTooltip() {
        List<String> list = delegate.getTooltip();

        if (sourcePart != EnumPipePart.CENTER) {
            list = new ArrayList<>(list);
            String translated = LocaleUtil.localizeFacing(sourcePart.face);
            list.add(LocaleUtil.localize("gate.side", translated));
        }

        return list;
    }

    @Override
    public <T> T convertTo(Class<T> clazz) {
        T converted = delegate.convertTo(clazz);

        if (converted != null) {
            return converted;
        }

        // Preserve the wrapper when converting to another statement type.
        if (clazz.isAssignableFrom(TriggerWrapper.class)) {
            ITrigger trigger = delegate.convertTo(ITrigger.class);

            if (trigger != null) {
                return clazz.cast(
                        TriggerWrapper.wrap(trigger, sourcePart.face)
                );
            }
        } else if (clazz.isAssignableFrom(ActionWrapper.class)) {
            IAction action = delegate.convertTo(IAction.class);

            if (action != null) {
                return clazz.cast(
                        ActionWrapper.wrap(action, sourcePart.face)
                );
            }
        }

        return null;
    }

    @Override
    public int compareTo(StatementWrapper other) {
        if (sourcePart != other.sourcePart) {
            return Integer.compare(
                    other.sourcePart.getIndex(),
                    sourcePart.getIndex()
            );
        }

        if (delegate == other.delegate) {
            return 0;
        }

        if (delegate.getClass() == other.delegate.getClass()) {
            IStatement[] possible = delegate.getPossible();
            IStatement[] otherPossible = other.delegate.getPossible();

            if (Arrays.equals(possible, otherPossible)) {
                int thisIndex = -1;
                int otherIndex = -1;

                for (int i = 0; i < possible.length; i++) {
                    if (possible[i] == delegate) {
                        thisIndex = i;
                    }

                    if (possible[i] == other.delegate) {
                        otherIndex = i;
                    }
                }

                if (thisIndex != otherIndex
                        && thisIndex != -1
                        && otherIndex != -1) {
                    return Integer.compare(thisIndex, otherIndex);
                }
            }
        }

        return getUniqueTag().compareTo(other.getUniqueTag());
    }

    @Override
    public int hashCode() {
        return Objects.hash(sourcePart, getUniqueTag());
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }

        if (obj == null || obj.getClass() != getClass()) {
            return false;
        }

        StatementWrapper other = (StatementWrapper) obj;

        return sourcePart == other.sourcePart
                && getUniqueTag().equals(other.getUniqueTag());
    }
}