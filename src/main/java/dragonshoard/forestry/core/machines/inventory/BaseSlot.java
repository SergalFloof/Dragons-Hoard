package dragonshoard.forestry.core.machines.inventory;


import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.core.utils.IValidator;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.EnumSet;

public abstract class BaseSlot<V> implements INbtWritable, INbtReadable, IValidator<V> {

    @Nullable
    protected final ResourceLocation unlocLocation;

    @Nullable
    private Validator<V> validator;

    private final SidedAccess access;

    private boolean readOnly;
    private int index;

    public BaseSlot(int index, @Nullable ResourceLocation unlocLocation) {
        this.access = new SidedAccess();
        this.setIndex(index);
        this.unlocLocation = unlocLocation;
    }

    public void setReadOnly() {
        this.readOnly = true;
        this.forbidInsertion();
    }

    @Override
    public boolean isValid(@Nullable V item) {
        return item == null || this.validator == null || this.validator.isValid(item);
    }

    @Nullable
    public abstract V getContent();

    public boolean isReadOnly() {
        return this.readOnly;
    }

    public int getIndex() {
        return this.index;
    }

    private void setIndex(int index) {
        this.index = index;
    }

    public boolean canInsert() {
        return !this.access.getInsertionSides().isEmpty();
    }

    public boolean canExtract() {
        return !this.access.getExtractionSides().isEmpty();
    }

    public void forbidInteraction() {
        this.readOnly = true;
        this.forbidInsertion();
        this.forbidExtraction();
    }

    public void forbidExtraction() {
        this.access.setExtract(false);
        this.access.forbidExtractChange();
    }

    public void forbidInsertion() {
        this.access.setInsert(false);
        this.access.forbidInsertChange();
    }

    public boolean canInsert(@Nullable Direction direction) {
        return this.access.canInsert(direction);
    }

    public boolean canExtract(@Nullable Direction direction) {
        return this.access.canExtract(direction);
    }

    public Collection<Direction> getInputSides() {
        return this.access.getInsertionSides();
    }

    public Collection<Direction> getOutputSides() {
        return this.access.getExtractionSides();
    }

    public void setOutputSides(EnumSet<Direction> sides) {
        for (Direction side : EnumSet.complementOf(sides)) {
            this.access.setExtract(side, false);
        }
    }

    public abstract String getName();

    @Nullable
    public Validator<V> getValidator() {
        return this.validator;
    }

    public BaseSlot<V> setValidator(Validator<V> validator) {
        this.validator = validator;
        return this;
    }
}