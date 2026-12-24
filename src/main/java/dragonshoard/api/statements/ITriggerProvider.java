package dragonshoard.api.statements;

import java.util.Collection;

import javax.annotation.Nonnull;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface ITriggerProvider {

    void addInternalTriggers(
            Collection<ITriggerInternal> triggers,
            IStatementContainer container
    );

    void addInternalSidedTriggers(
            Collection<ITriggerInternalSided> triggers,
            IStatementContainer container,
            @Nonnull Direction direction
    );

    void addExternalTriggers(
            Collection<ITriggerExternal> triggers,
            @Nonnull Direction direction,
            BlockEntity blockEntity
    );
}