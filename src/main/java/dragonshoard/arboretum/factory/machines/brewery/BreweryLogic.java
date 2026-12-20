
package dragonshoard.arboretum.factory.machines.brewery;

import dragonshoard.arboretum.core.fluids.IFluidDefinition;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.errors.ErrorState;
import dragonshoard.arboretum.core.machines.errors.MachineErrorCode;
import dragonshoard.arboretum.core.machines.network.INetwork;
import dragonshoard.arboretum.core.machines.power.ComponentProcessSetCost;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.arboretum.factory.machines.ErrorCode;
import dragonshoard.arboretum.factory.machines.brewery.recipes.BreweryCrafting;
import dragonshoard.arboretum.factory.recipes.BreweryRecipeManager;
import dragonshoard.core.util.Translator;

import com.google.common.base.Preconditions;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.Map;

public class BreweryLogic extends ComponentProcessSetCost
        implements IProcess, INetwork.GuiNBT {

    @Nullable
    private BreweryCrafting currentCrafting;

    public BreweryLogic(final Machine machine) {
        super(machine, 16000, 800);
        this.currentCrafting = null;
    }

    @Override
    public ErrorState canWork() {
        if (this.getUtil().isTankEmpty(BreweryMachine.TANK_INPUT)
                && this.currentCrafting == null) {
            return new ErrorState(
                    MachineErrorCode.TANK_EMPTY,
                    BreweryMachine.TANK_INPUT
            );
        }

        if (BreweryRecipeManager.getOutput(this.getInputCrafting()) == null
                && this.currentCrafting == null) {
            return new ErrorState(
                    ErrorCode.BREWERY_NO_RECIPE
            );
        }

        if (!this.getUtil().hasIngredients(
                new int[]{0, 1, 2, 3, 4},
                BreweryMachine.SLOTS_INVENTORY
        ) && this.currentCrafting == null) {
            return new ErrorState(
                    ErrorCode.BREWERY_INSUFFICIENT_INGREDIENTS
            );
        }

        return super.canWork();
    }

    private BreweryCrafting getInputCrafting() {
        final FluidStack inputFluid =
                this.getUtil().getFluid(BreweryMachine.TANK_INPUT);

        final ItemStack inputIngredient =
                this.getUtil().getStack(BreweryMachine.SLOT_RECIPE_INPUT);

        final ItemStack[] inputGrains =
                this.getUtil().getStacks(BreweryMachine.SLOT_RECIPE_GRAINS);

        final ItemStack inputYeast =
                this.getUtil().getStack(BreweryMachine.SLOT_YEAST);

        return new BreweryCrafting(
                inputFluid,
                inputIngredient,
                inputGrains,
                inputYeast
        );
    }

    @Override
    public ErrorState canProgress() {
        if (this.currentCrafting == null) {
            return new ErrorState(MachineErrorCode.TANK_EMPTY);
        }

        if (!this.getUtil().spaceInTank(
                BreweryMachine.TANK_OUTPUT,
                IFluidDefinition.BUCKET_VOLUME
        )) {
            return new ErrorState(
                    MachineErrorCode.NO_SPACE_TANK,
                    BreweryMachine.TANK_OUTPUT
            );
        }

        final FluidStack outputFluid =
                this.getUtil().getFluid(BreweryMachine.TANK_OUTPUT);

        if (outputFluid != null && !outputFluid.isEmpty()) {
            final FluidStack craftingOutputFluid =
                    BreweryRecipeManager.getOutput(this.currentCrafting);

            if (craftingOutputFluid == null
                    || !outputFluid.isFluidEqual(craftingOutputFluid)) {
                return new ErrorState(
                        MachineErrorCode.TANK_DIFFRENT_FLUID,
                        BreweryMachine.TANK_OUTPUT
                );
            }
        }

        return super.canProgress();
    }

    @Override
    protected void onFinishTask() {
        Preconditions.checkState(this.currentCrafting != null);

        final FluidStack output =
                BreweryRecipeManager.getOutput(this.currentCrafting);

        if (output != null) {
            this.getUtil().fillTank(
                    BreweryMachine.TANK_OUTPUT,
                    output
            );

            this.currentCrafting = null;
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (this.canWork() == null
                && this.currentCrafting == null
                && this.getUtil()
                        .getTank(BreweryMachine.TANK_INPUT)
                        .getFluidAmount() >= IFluidDefinition.BUCKET_VOLUME) {

            final FluidStack stack = this.getUtil().drainTank(
                    BreweryMachine.TANK_INPUT,
                    IFluidDefinition.BUCKET_VOLUME
            );

            this.currentCrafting = this.getInputCrafting();
            this.currentCrafting.setInputFluid(stack);

            this.getUtil().drainTank(
                    BreweryMachine.TANK_INPUT,
                    stack.getAmount()
            );

            this.getUtil().removeIngredients(
                    new int[]{0, 1, 2, 3, 4},
                    BreweryMachine.SLOTS_INVENTORY
            );
        }
    }

    @Override
    public void sendGuiNBTToClient(
            final Map<String, CompoundTag> data
    ) {
        final CompoundTag nbt = new CompoundTag();

        if (this.currentCrafting == null) {
            nbt.putBoolean("null", true);
        } else {
            this.currentCrafting.writeToNBT(nbt);
        }

        data.put("brewery-recipe", nbt);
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
        if (name.equals("brewery-recipe")) {
            if (nbt.getBoolean("null")) {
                this.currentCrafting = null;
            } else {
                this.currentCrafting = BreweryCrafting.create(nbt);
            }
        }
    }

    @Override
    public String getTooltip() {
        if (this.currentCrafting == null) {
            return Translator.translateToLocal(
                    "dragonshoard.arboretum.machine.brewery.tooltips.empty"
            );
        }

        final FluidStack output =
                BreweryRecipeManager.getOutput(this.currentCrafting);

        if (output == null) {
            return Translator.translateToLocal(
                    "dragonshoard.arboretum.machine.brewery.tooltips.empty"
            );
        }

        return Translator.translateToLocalFormatted(
                "dragonshoard.arboretum.machine.brewery.tooltips.creating",
                output.getFluid()
                        .getFluidType()
                        .getDescription()
                        .getString()
        );
    }

    @Nullable
    public BreweryCrafting getCurrentCrafting() {
        return this.currentCrafting;
    }
}
