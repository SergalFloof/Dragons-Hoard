package dragonshoard.misc.pipes.statements;

import java.util.Collection;
import java.util.Collections;

import javax.annotation.Nonnull;

import dragonshoard.api.gates.IGate;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.api.pipes.core.PipeEventStatement;
import dragonshoard.api.statements.IActionExternal;
import dragonshoard.api.statements.IActionInternal;
import dragonshoard.api.statements.IActionInternalSided;
import dragonshoard.api.statements.IActionProvider;
import dragonshoard.api.statements.IStatementContainer;

import dragonshoard.misc.pipes.core.BCTransportPipes;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

public enum ActionProviderPipes implements IActionProvider {
    INSTANCE;

    @Override
    public void addInternalActions(
            Collection<IActionInternal> actions,
            IStatementContainer container
    ) {
        if (!(container instanceof IGate gate)) {
            return;
        }

        IPipeHolder holder = gate.getPipeHolder();
        if (holder == null) {
            return;
        }

        holder.fireEvent(
                new PipeEventStatement.AddActionInternal(holder, actions)
        );

        IPipe pipe = holder.getPipe();
        if (pipe == null) {
            return;
        }

        PipeDefinition definition = pipe.getDefinition();

        if (definition == BCTransportPipes.ironRf) {
            Collections.addAll(
                    actions,
                    BCTransportStatements.ACTION_IRON_RF_LIMIT
            );
        }

        if (definition == BCTransportPipes.diamondRf) {
            Collections.addAll(
                    actions,
                    BCTransportStatements.ACTION_DIAMOND_RF_LIMIT
            );
        }
    }

    @Override
    public void addInternalSidedActions(
            Collection<IActionInternalSided> actions,
            IStatementContainer container,
            @Nonnull Direction side
    ) {
        if (!(container instanceof IGate gate)) {
            return;
        }

        IPipeHolder holder = gate.getPipeHolder();
        if (holder == null) {
            return;
        }

        holder.fireEvent(
                new PipeEventStatement.AddActionInternalSided(
                        holder,
                        actions,
                        side
                )
        );
    }

    @Override
    public void addExternalActions(
            Collection<IActionExternal> actions,
            @Nonnull Direction side,
            BlockEntity tile
    ) {
        // Pipe action provider does not add external actions.
    }
}