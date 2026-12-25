package dragonshoard.misc.pipes.statements;

import java.util.Collection;

import javax.annotation.Nonnull;

import dragonshoard.api.gates.IGate;
import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.core.PipeEventStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.ITriggerExternal;
import dragonshoard.api.statements.ITriggerInternal;
import dragonshoard.api.statements.ITriggerInternalSided;
import dragonshoard.api.statements.ITriggerProvider;

import dragonshoard.misc.pipes.core.flow.PipeFlowRedstoneFlux;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

public enum TriggerProviderPipes implements ITriggerProvider {
    INSTANCE;

    @Override
    public void addInternalTriggers(
            Collection<ITriggerInternal> triggers,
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
                new PipeEventStatement.AddTriggerInternal(holder, triggers)
        );

        if (holder.getPipe() != null
                && holder.getPipe().getFlow() instanceof PipeFlowRedstoneFlux) {
            triggers.add(BCTransportStatements.TRIGGER_POWER_REQUESTED);
        }
    }

    @Override
    public void addInternalSidedTriggers(
            Collection<ITriggerInternalSided> triggers,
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
                new PipeEventStatement.AddTriggerInternalSided(
                        holder,
                        triggers,
                        side
                )
        );
    }

    @Override
    public void addExternalTriggers(
            Collection<ITriggerExternal> triggers,
            @Nonnull Direction side,
            BlockEntity tile
    ) {
        // No external pipe triggers.
    }
}