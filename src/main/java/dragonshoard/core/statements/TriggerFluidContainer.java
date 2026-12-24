package dragonshoard.core.statements;

import java.util.Locale;
import java.util.Optional;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;

import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.ITriggerExternal;
import dragonshoard.api.statements.StatementParameterItemStack;
import dragonshoard.core.client.BCCoreSprites;
import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.util.LocaleUtil;


public class TriggerFluidContainer extends BCStatement
        implements ITriggerExternal {

    public State state;

    public TriggerFluidContainer(State state) {
        super(
                "buildcraft:fluid." + state.name().toLowerCase(Locale.ROOT),
                "buildcraft.fluid." + state.name().toLowerCase(Locale.ROOT)
        );

        this.state = state;
    }

    @Override
    public SpriteHolder getSprite() {
        return BCCoreSprites.TRIGGER_FLUID.get(state);
    }

    @Override
    public int maxParameters() {
        return state == State.CONTAINS || state == State.SPACE ? 1 : 0;
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
                "gate.trigger.fluid."
                        + state.name().toLowerCase(Locale.ROOT)
        );
    }

    @Override
    public boolean isTriggerActive(
            BlockEntity tile,
            Direction side,
            IStatementContainer statementContainer,
            IStatementParameter[] parameters
    ) {
        if (tile == null) {
            return false;
        }

        Direction capabilitySide =
                side == null ? null : side.getOpposite();

        IFluidHandler handler = tile.getCapability(
                ForgeCapabilities.FLUID_HANDLER,
                capabilitySide
        ).resolve().orElse(null);

        if (handler == null) {
            return false;
        }

        FluidStack searchedFluid = FluidStack.EMPTY;

        if (parameters != null
                && parameters.length > 0
                && parameters[0] != null
                && !parameters[0].getItemStack().isEmpty()) {

            Optional<FluidStack> contained = FluidUtil.getFluidContained(
                    parameters[0].getItemStack()
            );

            searchedFluid = contained.orElse(FluidStack.EMPTY);

            if (!searchedFluid.isEmpty()) {
                searchedFluid = searchedFluid.copy();
                searchedFluid.setAmount(1);
            }
        }

        int tanks = handler.getTanks();

        if (tanks <= 0) {
            return false;
        }

        switch (state) {
            case EMPTY:
                FluidStack drained = handler.drain(1, FluidAction.SIMULATE);

                return drained.isEmpty();

            case CONTAINS:
                for (int i = 0; i < tanks; i++) {
                    FluidStack fluid = handler.getFluidInTank(i);

                    if (!fluid.isEmpty()
                            && (searchedFluid.isEmpty()
                                    || searchedFluid.isFluidEqual(fluid))) {
                        return true;
                    }
                }

                return false;

            case SPACE:
                if (searchedFluid.isEmpty()) {
                    for (int i = 0; i < tanks; i++) {
                        FluidStack fluid = handler.getFluidInTank(i);

                        if (fluid.isEmpty()
                                || fluid.getAmount()
                                        < handler.getTankCapacity(i)) {
                            return true;
                        }
                    }

                    return false;
                }

                return handler.fill(
                        searchedFluid,
                        FluidAction.SIMULATE
                ) > 0;

            case FULL:
                if (searchedFluid.isEmpty()) {
                    for (int i = 0; i < tanks; i++) {
                        FluidStack fluid = handler.getFluidInTank(i);

                        if (fluid.isEmpty()
                                || fluid.getAmount()
                                        < handler.getTankCapacity(i)) {
                            return false;
                        }
                    }

                    return true;
                }

                return handler.fill(
                        searchedFluid,
                        FluidAction.SIMULATE
                ) <= 0;
        }

        return false;
    }

    @Override
    public IStatementParameter createParameter(int index) {
        return new StatementParameterItemStack();
    }

    @Override
    public IStatement[] getPossible() {
        return BCCoreStatements.TRIGGER_FLUID_ALL;
    }

    public enum State {
        EMPTY,
        CONTAINS,
        SPACE,
        FULL;

        public static final State[] VALUES = values();
    }
}