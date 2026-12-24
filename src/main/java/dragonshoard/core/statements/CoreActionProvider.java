package dragonshoard.core.statements;

import java.util.Collection;

import javax.annotation.Nonnull;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import dragonshoard.api.statements.IActionExternal;
import dragonshoard.api.statements.IActionInternal;
import dragonshoard.api.statements.IActionInternalSided;
import dragonshoard.api.statements.IActionProvider;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.containers.IRedstoneStatementContainer;
import dragonshoard.api.tiles.IControllable;
import dragonshoard.api.tiles.TilesAPI;

public enum CoreActionProvider implements IActionProvider {

    INSTANCE;

    @Override
    public void addInternalActions(
            Collection<IActionInternal> res,
            IStatementContainer container
    ) {
        if (container instanceof IRedstoneStatementContainer) {
            res.add(BCCoreStatements.ACTION_REDSTONE);
        }
    }

    @Override
    public void addInternalSidedActions(
            Collection<IActionInternalSided> actions,
            IStatementContainer container,
            @Nonnull Direction side
    ) {
    }

    @Override
    public void addExternalActions(
            Collection<IActionExternal> res,
            @Nonnull Direction side,
            BlockEntity tile
    ) {
        if (tile == null || side == null) {
            return;
        }

        IControllable controllable = tile.getCapability(
                TilesAPI.CAP_CONTROLLABLE,
                side.getOpposite()
        ).resolve().orElse(null);

        if (controllable != null) {
            for (ActionMachineControl action : BCCoreStatements.ACTION_MACHINE_CONTROL) {
                if (controllable.acceptsControlMode(action.mode)) {
                    res.add(action);
                }
            }
        }
    }
}