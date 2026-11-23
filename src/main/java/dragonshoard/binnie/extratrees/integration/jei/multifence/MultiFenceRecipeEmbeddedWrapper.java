
package dragonshoard.binnie.extratrees.integration.jei.multifence;

import dragonshoard.binnie.extratrees.blocks.decor.FenceDescription;
import dragonshoard.binnie.extratrees.blocks.decor.FenceType;
import dragonshoard.binnie.extratrees.wood.WoodManager;
import dragonshoard.binnie.extratrees.wood.planks.IPlankType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import net.minecraft.world.item.ItemStack;

public class MultiFenceRecipeEmbeddedWrapper {

    private final FenceType fenceType;

    @Nullable
    private final IPlankType plankType;

    @Nullable
    private final IPlankType plankTypeSecondary;

    public MultiFenceRecipeEmbeddedWrapper(FenceType fenceType) {
        this.fenceType = fenceType;
        this.plankType = null;
        this.plankTypeSecondary = null;
    }

    public MultiFenceRecipeEmbeddedWrapper(
            IPlankType plankType,
            FenceType fenceType
    ) {
        this.plankType = plankType;
        this.plankTypeSecondary = null;
        this.fenceType = fenceType;
    }

    public MultiFenceRecipeEmbeddedWrapper(FenceDescription fenceDesc) {
        this.plankType = fenceDesc.getPlankType();
        this.plankTypeSecondary = fenceDesc.getSecondaryPlankType();
        this.fenceType = fenceDesc.getFenceType();
    }

    @Nullable
    public IPlankType getPlankType() {
        return plankType;
    }

    @Nullable
    public IPlankType getPlankTypeSecondary() {
        return plankTypeSecondary;
    }

    public FenceType getFenceType() {
        return fenceType;
    }

    public List<List<ItemStack>> getInputs() {
        List<ItemStack> fences = new ArrayList<>();
        List<ItemStack> planks = new ArrayList<>();

        if (plankType != null) {
            if (plankTypeSecondary == null) {
                for (Entry<IPlankType, ItemStack> secondary
                        : WoodManager.getAllPlankStacks().entrySet()) {

                    IPlankType secondaryType = secondary.getKey();

                    if (plankType != secondaryType) {
                        planks.add(plankType.getStack(false));

                        fences.add(WoodManager.getFence(
                                plankType,
                                secondaryType,
                                new FenceType(
                                        fenceType.getSize(),
                                        fenceType.isSolid(),
                                        false
                                ),
                                1
                        ));
                    }
                }
            } else {
                planks.add(plankType.getStack(false));

                fences.add(WoodManager.getFence(
                        plankType,
                        plankTypeSecondary,
                        new FenceType(
                                fenceType.getSize(),
                                fenceType.isSolid(),
                                false
                        ),
                        1
                ));
            }
        } else {
            for (IPlankType secondaryType : WoodManager.getAllPlankTypes()) {
                for (IPlankType primaryType : WoodManager.getAllPlankTypes()) {
                    if (primaryType != secondaryType) {
                        planks.add(primaryType.getStack(false));

                        fences.add(WoodManager.getFence(
                                primaryType,
                                secondaryType,
                                new FenceType(
                                        fenceType.getSize(),
                                        fenceType.isSolid(),
                                        false
                                ),
                                1
                        ));
                    }
                }
            }
        }

        List<List<ItemStack>> inputs = new ArrayList<>();
        inputs.add(fences);
        inputs.add(planks);
        inputs.add(fences);

        return inputs;
    }

    public List<ItemStack> getOutputs() {
        List<ItemStack> outputFences = new ArrayList<>();

        if (plankType != null) {
            if (plankTypeSecondary == null) {
                for (IPlankType secondary : WoodManager.getAllPlankTypes()) {
                    if (plankType != secondary) {
                        outputFences.add(WoodManager.getFence(
                                plankType,
                                secondary,
                                new FenceType(
                                        fenceType.getSize(),
                                        fenceType.isSolid(),
                                        true
                                ),
                                2
                        ));
                    }
                }
            } else {
                outputFences.add(WoodManager.getFence(
                        plankType,
                        plankTypeSecondary,
                        new FenceType(
                                fenceType.getSize(),
                                fenceType.isSolid(),
                                true
                        ),
                        2
                ));
            }
        } else {
            for (IPlankType secondary : WoodManager.getAllPlankTypes()) {
                for (IPlankType primary : WoodManager.getAllPlankTypes()) {
                    if (primary != secondary) {
                        outputFences.add(WoodManager.getFence(
                                primary,
                                secondary,
                                new FenceType(
                                        fenceType.getSize(),
                                        fenceType.isSolid(),
                                        true
                                ),
                                2
                        ));
                    }
                }
            }
        }

        return outputFences;
    }

    public int getWidth() {
        return 3;
    }

    public int getHeight() {
        return 1;
    }
}
