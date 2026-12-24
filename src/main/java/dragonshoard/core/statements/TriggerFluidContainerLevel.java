package dragonshoard.core.statements;

import java.util.Locale;
import java.util.Objects;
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
import dragonshoard.core.util.StringUtilBC;

public class TriggerFluidContainerLevel extends BCStatement implements ITriggerExternal {

    public final TriggerType type;

    public TriggerFluidContainerLevel(TriggerType type) {
        super(
            "buildcraft:fluid." + type.name().toLowerCase(Locale.ROOT),
            "buildcraft.fluid." + type.name().toLowerCase(Locale.ROOT)
        );
        this.type = type;
    }

    @Override
    public SpriteHolder getSprite() {
        return BCCoreSprites.TRIGGER_FLUID_LEVEL.get(type);
    }

    @Override
    public int maxParameters() {
        return 1;
    }

    @Override
    public String getDescription() {
        return String.format(
            Locale.ROOT,
            LocaleUtil.localize("gate.trigger.fluidlevel.below"),
            (int) (type.level * 100)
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

        Direction capabilitySide = side == null ? null : side.getOpposite();

        IFluidHandler handler = tile.getCapability(
            ForgeCapabilities.FLUID_HANDLER,
            capabilitySide
        ).resolve().orElse(null);

        if (handler == null) {
            return false;
        }

        FluidStack searchedFluid = FluidStack.EMPTY;

        if (parameters != null
            && parameters.length >= 1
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

        int tankCount = handler.getTanks();

        if (tankCount <= 0) {
            return false;
        }

        for (int i = 0; i < tankCount; i++) {
            FluidStack fluid = handler.getFluidInTank(i);

            if (fluid.isEmpty()) {
                return searchedFluid.isEmpty()
                    || handler.fill(searchedFluid, FluidAction.SIMULATE) > 0;
            }

            if (searchedFluid.isEmpty() || sameFluid(searchedFluid, fluid)) {
                int capacity = handler.getTankCapacity(i);

                if (capacity <= 0) {
                    continue;
                }

                float percentage = fluid.getAmount() / (float) capacity;
                return percentage < type.level;
            }
        }

        return false;
    }

    private static boolean sameFluid(FluidStack first, FluidStack second) {
        return first.getFluid() == second.getFluid()
            && Objects.equals(first.getTag(), second.getTag());
    }

    @Override
    public IStatementParameter createParameter(int index) {
        return new StatementParameterItemStack();
    }

    @Override
    public IStatement[] getPossible() {
        return BCCoreStatements.TRIGGER_FLUID_ALL;
    }

    public enum TriggerType {
        BELOW25(0.25F),
        BELOW50(0.5F),
        BELOW75(0.75F);

        public static final TriggerType[] VALUES = values();

        public final float level;

        TriggerType(float level) {
            this.level = level;
        }
    }
}