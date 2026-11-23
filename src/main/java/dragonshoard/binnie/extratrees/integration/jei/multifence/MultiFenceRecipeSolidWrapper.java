
package dragonshoard.binnie.extratrees.integration.jei.multifence;

import dragonshoard.binnie.extratrees.blocks.decor.FenceDescription;
import dragonshoard.binnie.extratrees.blocks.decor.FenceType;
import dragonshoard.binnie.extratrees.wood.WoodManager;
import dragonshoard.binnie.extratrees.wood.planks.IPlankType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;

public class MultiFenceRecipeSolidWrapper {

    private final FenceType fenceType;

    @Nullable
    private final IPlankType plankType;

    @Nullable
    private final IPlankType plankTypeSecondary;

    public MultiFenceRecipeSolidWrapper(FenceType fenceType) {
        this.fenceType = fenceType;
        this.plankType = null;
        this.plankTypeSecondary = null;
    }

    public MultiFenceRecipeSolidWrapper(FenceDescription fenceDesc) {
        this.fenceType = fenceDesc.getFenceType();
        this.plankType = fenceDesc.getPlankType();
        this.plankTypeSecondary = fenceDesc.getSecondaryPlankType();
    }

    public FenceType getFenceType() {
        return fenceType;
    }

    @Nullable
    public IPlankType getPlankType() {
        return plankType;
    }

    @Nullable
    public IPlankType getPlankTypeSecondary() {
        return plankTypeSecondary;
    }

    public List<List<ItemStack>> getInputs() {
        List<ItemStack> fences = new ArrayList<>();
        List<ItemStack> outputFences = new ArrayList<>();

        if (plankType != null) {
            if (plankTypeSecondary == null) {
                for (IPlankType secondary : WoodManager.getAllPlankTypes()) {
                    if (plankType != secondary) {
                        fences.add(WoodManager.getFence(
                                plankType,
                                secondary,
                                new FenceType(
                                        fenceType.getSize(),
                                        false,
                                        fenceType.isEmbossed()
                                ),
                                1
                        ));

                        outputFences.add(WoodManager.getFence(
                                plankType,
                                secondary,
                                new FenceType(
                                        fenceType.getSize(),
                                        true,
                                        fenceType.isEmbossed()
                                ),
                                2
                        ));
                    }
                }
            } else {
                fences.add(WoodManager.getFence(
                        plankType,
                        plankTypeSecondary,
                        new FenceType(
                                fenceType.getSize(),
                                false,
                                fenceType.isEmbossed()
                        ),
                        1
                ));

                outputFences.add(WoodManager.getFence(
                        plankType,
                        plankTypeSecondary,
                        new FenceType(
                                fenceType.getSize(),
                                true,
                                fenceType.isEmbossed()
                        ),
                        2
                ));
            }
        } else {
            for (IPlankType secondary : WoodManager.getAllPlankTypes()) {
                for (IPlankType primary : WoodManager.getAllPlankTypes()) {
                    if (primary != secondary) {
                        fences.add(WoodManager.getFence(
                                primary,
                                secondary,
                                new FenceType(
                                        fenceType.getSize(),
                                        false,
                                        fenceType.isEmbossed()
                                ),
                                1
                        ));

                        outputFences.add(WoodManager.getFence(
                                primary,
                                secondary,
                                new FenceType(
                                        fenceType.getSize(),
                                        true,
                                        fenceType.isEmbossed()
                                ),
                                2
                        ));
                    }
                }
            }
        }

        List<List<ItemStack>> inputs = new ArrayList<>();
        inputs.add(fences);
        inputs.add(fences);
        inputs.add(fences);

        return inputs;
    }

    public List<ItemStack> getOutputs() {
        List<ItemStack> fences = new ArrayList<>();

        if (plankType != null) {
            if (plankTypeSecondary == null) {
                for (IPlankType secondary : WoodManager.getAllPlankTypes()) {
                    if (plankType != secondary) {
                        fences.add(WoodManager.getFence(
                                plankType,
                                secondary,
                                new FenceType(
                                        fenceType.getSize(),
                                        true,
                                        fenceType.isEmbossed()
                                ),
                                2
                        ));
                    }
                }
            } else {
                fences.add(WoodManager.getFence(
                        plankType,
                        plankTypeSecondary,
                        new FenceType(
                                fenceType.getSize(),
                                true,
                                fenceType.isEmbossed()
                        ),
                        2
                ));
            }
        } else {
            for (IPlankType secondary : WoodManager.getAllPlankTypes()) {
                for (IPlankType primary : WoodManager.getAllPlankTypes()) {
                    if (primary != secondary) {
                        fences.add(WoodManager.getFence(
                                primary,
                                secondary,
                                new FenceType(
                                        fenceType.getSize(),
                                        true,
                                        fenceType.isEmbossed()
                                ),
                                2
                        ));
                    }
                }
            }
        }

        return fences;
    }

    public int getWidth() {
        return 3;
    }

    public int getHeight() {
        return 1;
    }
}
