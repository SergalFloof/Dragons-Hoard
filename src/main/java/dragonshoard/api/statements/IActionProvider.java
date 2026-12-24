package dragonshoard.api.statements;

import java.util.Collection;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nonnull;

public interface IActionProvider {

    void addInternalActions(
            Collection<IActionInternal> actions,
            IStatementContainer container
    );

    void addInternalSidedActions(
            Collection<IActionInternalSided> actions,
            IStatementContainer container,
            @Nonnull Direction direction
    );

    void addExternalActions(
            Collection<IActionExternal> actions,
            @Nonnull Direction direction,
            BlockEntity blockEntity
    );
}