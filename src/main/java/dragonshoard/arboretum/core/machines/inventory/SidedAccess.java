package dragonshoard.arboretum.core.machines.inventory;

import net.minecraft.core.Direction;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class SidedAccess {

    private final Map<Direction, AccessDirection> accesses;
    private AccessDirection base;
    private boolean insertLocked;
    private boolean extractLocked;

    public SidedAccess() {
        this.accesses = new HashMap<>();
        this.base = AccessDirection.BOTH;
        this.insertLocked = false;
        this.extractLocked = false;
    }

    public AccessDirection getAccess(@Nullable Direction side) {
        return this.accesses.getOrDefault(side, this.base);
    }

    public boolean canInsert(@Nullable Direction side) {
        return this.getAccess(side).canInsert();
    }

    public boolean canExtract(@Nullable Direction side) {
        return this.getAccess(side).canExtract();
    }

    public boolean canAccess(Direction side) {
        return this.getAccess(side).canAccess();
    }

    public boolean canChangeInsert() {
        return !this.insertLocked;
    }

    public boolean canChangeExtract() {
        return !this.extractLocked;
    }

    public void forbidInsertChange() {
        this.insertLocked = true;
    }

    public void forbidExtractChange() {
        this.extractLocked = true;
    }

    public Collection<Direction> getInsertionSides() {
        List<Direction> directions = new ArrayList<>();

        for (Direction side : Direction.values()) {
            AccessDirection direction = getAccess(side);

            if (direction.canInsert()) {
                directions.add(side);
            }
        }

        return directions;
    }

    public Collection<Direction> getExtractionSides() {
        List<Direction> directions = new ArrayList<>();

        for (Direction side : Direction.values()) {
            AccessDirection direction = getAccess(side);

            if (direction.canExtract()) {
                directions.add(side);
            }
        }

        return directions;
    }

    public void setInsert(Direction side, boolean value) {
        AccessDirection direction = getAccess(side);

        if (direction.canInsert() != value) {
            this.accesses.put(side, direction.changeInsert(value));
        }
    }

    public void setExtract(Direction side, boolean value) {
        AccessDirection direction = getAccess(side);

        if (direction.canExtract() != value) {
            this.accesses.put(side, direction.changeExtract(value));
        }
    }

    public void setInsert(boolean value) {
        if (this.base.canInsert() != value) {
            this.base = this.base.changeInsert(value);
        }
    }

    public void setExtract(boolean value) {
        if (this.base.canExtract() != value) {
            this.base = this.base.changeExtract(value);
        }
    }
}