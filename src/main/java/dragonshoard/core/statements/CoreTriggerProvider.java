package dragonshoard.core.statements;

import java.util.Collection;

import javax.annotation.Nonnull;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;

import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.ITriggerExternal;
import dragonshoard.api.statements.ITriggerInternal;
import dragonshoard.api.statements.ITriggerInternalSided;
import dragonshoard.api.statements.ITriggerProvider;
import dragonshoard.api.statements.containers.IRedstoneStatementContainer;
import dragonshoard.api.tiles.TilesAPI;

public enum CoreTriggerProvider implements ITriggerProvider {

    INSTANCE;

    @Override
    public void addInternalTriggers(
            Collection<ITriggerInternal> res,
            IStatementContainer container
    ) {
        res.add(BCCoreStatements.TRIGGER_TRUE);

        if (container instanceof IRedstoneStatementContainer) {
            res.add(BCCoreStatements.TRIGGER_REDSTONE_ACTIVE);
            res.add(BCCoreStatements.TRIGGER_REDSTONE_INACTIVE);
        }

        if (TriggerPower.isTriggeringTile(container.getTile())) {
            res.add(BCCoreStatements.TRIGGER_POWER_HIGH);
            res.add(BCCoreStatements.TRIGGER_POWER_LOW);
        }
    }

    @Override
    public void addInternalSidedTriggers(
            Collection<ITriggerInternalSided> res,
            IStatementContainer container,
            @Nonnull Direction side
    ) {
    }

    @Override
    public void addExternalTriggers(
            Collection<ITriggerExternal> res,
            @Nonnull Direction side,
            BlockEntity tile
    ) {
        if (tile == null || side == null) {
            return;
        }

        Direction capabilitySide = side.getOpposite();

        if (TriggerPower.isTriggeringTile(tile, capabilitySide)) {
            res.add(BCCoreStatements.TRIGGER_POWER_HIGH);
            res.add(BCCoreStatements.TRIGGER_POWER_LOW);
        }

        boolean blockInventoryTriggers = false;
        boolean blockFluidHandlerTriggers = false;

        if (tile instanceof IBlockDefaultTriggers defaults) {
            blockInventoryTriggers = defaults.blockInventoryTriggers(side);
            blockFluidHandlerTriggers = defaults.blockFluidHandlerTriggers(side);
        }

        if (!blockInventoryTriggers) {
            IItemHandler itemHandler = tile.getCapability(
                    ForgeCapabilities.ITEM_HANDLER,
                    capabilitySide
            ).resolve().orElse(null);

            if (itemHandler != null) {
                res.add(BCCoreStatements.TRIGGER_INVENTORY_EMPTY);
                res.add(BCCoreStatements.TRIGGER_INVENTORY_SPACE);
                res.add(BCCoreStatements.TRIGGER_INVENTORY_CONTAINS);
                res.add(BCCoreStatements.TRIGGER_INVENTORY_FULL);
                res.add(BCCoreStatements.TRIGGER_INVENTORY_BELOW_25);
                res.add(BCCoreStatements.TRIGGER_INVENTORY_BELOW_50);
                res.add(BCCoreStatements.TRIGGER_INVENTORY_BELOW_75);
            }
        }

        if (!blockFluidHandlerTriggers) {
            IFluidHandler fluidHandler = tile.getCapability(
                    ForgeCapabilities.FLUID_HANDLER,
                    capabilitySide
            ).resolve().orElse(null);

            if (fluidHandler != null && fluidHandler.getTanks() > 0) {
                res.add(BCCoreStatements.TRIGGER_FLUID_EMPTY);
                res.add(BCCoreStatements.TRIGGER_FLUID_SPACE);
                res.add(BCCoreStatements.TRIGGER_FLUID_CONTAINS);
                res.add(BCCoreStatements.TRIGGER_FLUID_FULL);
                res.add(BCCoreStatements.TRIGGER_FLUID_BELOW_25);
                res.add(BCCoreStatements.TRIGGER_FLUID_BELOW_50);
                res.add(BCCoreStatements.TRIGGER_FLUID_BELOW_75);
            }
        }

        if (tile.getCapability(TilesAPI.CAP_HAS_WORK, null).isPresent()) {
            res.add(BCCoreStatements.TRIGGER_MACHINE_ACTIVE);
            res.add(BCCoreStatements.TRIGGER_MACHINE_INACTIVE);
        }

        if (TriggerEnginePowerStage.isTriggeringTile(tile)) {
            res.add(BCCoreStatements.TRIGGER_POWER_BLUE);
            res.add(BCCoreStatements.TRIGGER_POWER_GREEN);
            res.add(BCCoreStatements.TRIGGER_POWER_YELLOW);
            res.add(BCCoreStatements.TRIGGER_POWER_RED);
            res.add(BCCoreStatements.TRIGGER_POWER_OVERHEAT);
        }
    }
}