
package dragonshoard.arboretum.factory.machines.distillery;

import dragonshoard.arboretum.core.fluids.IFluidDefinition;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachineUtil;
import dragonshoard.arboretum.core.machines.errors.ErrorState;
import dragonshoard.arboretum.core.machines.errors.MachineErrorCode;
import dragonshoard.arboretum.core.machines.network.INetwork;
import dragonshoard.arboretum.core.machines.power.ComponentProcessSetCost;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.arboretum.factory.machines.ErrorCode;
import dragonshoard.arboretum.factory.recipes.DistilleryRecipeManager;
import dragonshoard.core.util.Translator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import java.util.Map;

public class DistilleryLogic extends ComponentProcessSetCost
        implements IProcess, INetwork.SendGuiNBT, INetwork.ReceiveGuiNBT {

    public static final int INPUT_FLUID_AMOUNT =
            IFluidDefinition.BUCKET_VOLUME;

    @Nullable
    private FluidStack currentFluid;

    private int level;

    public DistilleryLogic(final Machine machine) {
        super(machine, 16000, 800);
        this.currentFluid = null;
        this.level = 0;
    }

    @Override
    public float getEnergyPerTick() {
        return 2.0F;
    }

    @Override
    public int getProcessLength() {
        return 2000 + 800 * this.level;
    }

    @Override
    public void readFromNBT(final CompoundTag nbt) {
        super.readFromNBT(nbt);

        this.level = nbt.getByte("dlevel");

        final CompoundTag fluidNbt = nbt.getCompound("fluid");
        final FluidStack savedFluid =
                FluidStack.loadFluidStackFromNBT(fluidNbt);

        this.currentFluid =
                savedFluid == null || savedFluid.isEmpty()
                        ? null
                        : savedFluid;
    }

    @Override
    public CompoundTag writeToNBT(final CompoundTag nbt) {
        final CompoundTag result = super.writeToNBT(nbt);

        result.putByte("dlevel", (byte) this.level);

        final CompoundTag fluidNbt = new CompoundTag();

        if (this.currentFluid != null) {
            this.currentFluid.writeToNBT(fluidNbt);
        }

        result.put("fluid", fluidNbt);

        return result;
    }

    @Override
    @Nullable
    public ErrorState canWork() {
        if (this.getUtil().isTankEmpty(DistilleryMachine.TANK_INPUT)
                && (this.currentFluid == null || this.currentFluid.isEmpty())) {
            return new ErrorState(
                    ErrorCode.DISTILLERY_INSUFFICIENT_LIQUID,
                    DistilleryMachine.TANK_INPUT
            );
        }

        return super.canWork();
    }

    @Override
    public ErrorState canProgress() {
        if (this.currentFluid == null || this.currentFluid.isEmpty()) {
            return new ErrorState(MachineErrorCode.TANK_EMPTY);
        }

        final MachineUtil util = this.getUtil();

        final FluidStack fluidInOutputTank =
                util.getFluid(DistilleryMachine.TANK_OUTPUT);

        final FluidStack recipeOutput =
                DistilleryRecipeManager.getOutput(this.currentFluid, this.level);

        if (recipeOutput != null) {
            if (fluidInOutputTank != null
                    && !fluidInOutputTank.isEmpty()
                    && !recipeOutput.isFluidEqual(fluidInOutputTank)) {
                return new ErrorState(
                        MachineErrorCode.TANK_DIFFRENT_FLUID,
                        DistilleryMachine.TANK_OUTPUT
                );
            }

            if (!util.spaceInTank(
                    DistilleryMachine.TANK_OUTPUT,
                    recipeOutput.getAmount()
            )) {
                return new ErrorState(
                        MachineErrorCode.NO_SPACE_TANK,
                        DistilleryMachine.TANK_OUTPUT
                );
            }
        }

        return super.canProgress();
    }

    @Override
    protected void onFinishTask() {
        final FluidStack output =
                DistilleryRecipeManager.getOutput(
                        this.currentFluid,
                        this.level
                );

        if (output != null && !output.isEmpty()) {
            this.getUtil().fillTank(
                    DistilleryMachine.TANK_OUTPUT,
                    output
            );
        }

        this.currentFluid = null;
    }

    @Override
    public void receiveGuiNBTOnServer(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
    }

    @Override
    public void receiveGuiNBTOnClient(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        if (name.equals("still-level")) {
            this.level = nbt.getByte("i");
            this.setProgress(0);
        }

        if (name.equals("still-recipe")) {
            if (nbt.getBoolean("null")) {
                this.currentFluid = null;
            } else {
                final FluidStack receivedFluid =
                        FluidStack.loadFluidStackFromNBT(nbt);

                this.currentFluid =
                        receivedFluid == null || receivedFluid.isEmpty()
                                ? null
                                : receivedFluid;
            }
        }
    }

    @Override
    public void sendGuiNBTToClient(
            final Map<String, CompoundTag> data
    ) {
        final CompoundTag nbt = new CompoundTag();

        if (this.currentFluid == null) {
            nbt.putBoolean("null", true);
        } else {
            this.currentFluid.writeToNBT(nbt);
        }

        data.put("still-recipe", nbt);

        nbt.putByte("i", (byte) this.level);
        data.put("still-level", nbt);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (this.canWork() == null
                && (this.currentFluid == null || this.currentFluid.isEmpty())
                && this.getUtil()
                        .getTank(DistilleryMachine.TANK_INPUT)
                        .getFluidAmount() >= INPUT_FLUID_AMOUNT) {

            this.currentFluid = this.getUtil().drainTank(
                    DistilleryMachine.TANK_INPUT,
                    INPUT_FLUID_AMOUNT
            );
        }
    }

    @Override
    public String getTooltip() {
        if (this.currentFluid == null || this.currentFluid.isEmpty()) {
            return Translator.translateToLocal(
                    "dragonshoard.arboretum.machine.distillery.tooltips.empty"
            );
        }

        final FluidStack output =
                DistilleryRecipeManager.getOutput(
                        this.currentFluid,
                        this.level
                );

        if (output == null) {
            return Translator.translateToLocal(
                    "dragonshoard.arboretum.machine.distillery.tooltips.empty"
            );
        }

        return Translator.translateToLocalFormatted(
                "dragonshoard.arboretum.machine.distillery.tooltips.creating",
                output.getDisplayName().getString()
        );
    }

    @Nullable
    public FluidStack getCurrentFluid() {
        return this.currentFluid;
    }

    public int getLevel() {
        return this.level;
    }

    public void setLevel(final int level) {
        this.level = level;
    }
}
