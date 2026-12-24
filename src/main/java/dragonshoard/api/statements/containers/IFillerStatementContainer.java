package dragonshoard.api.statements.containers;

import javax.annotation.Nullable;

import dragonshoard.api.core.IBox;
import dragonshoard.api.filler.IFillerPattern;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface IFillerStatementContainer extends IStatementContainer {

    @Override
    @Nullable
    BlockEntity getTile();

    Level getFillerWorld();

    boolean hasBox();

    IBox getBox() throws IllegalStateException;

    void setPattern(
            IFillerPattern pattern,
            IStatementParameter[] parameters
    );
}