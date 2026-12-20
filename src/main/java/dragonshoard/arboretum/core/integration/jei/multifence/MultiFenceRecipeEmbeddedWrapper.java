
package dragonshoard.arboretum.core.integration.jei.multifence;

import javax.annotation.Nullable;

import dragonshoard.arboretum.decor.multifence.FenceDescription;
import dragonshoard.arboretum.decor.multifence.FenceType;
import dragonshoard.arboretum.decor.multifence.MultiFenceManager;
import dragonshoard.arboretum.design.carpentry.CarpentryWoodMaterial;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;

public class MultiFenceRecipeEmbeddedWrapper implements IMultiFenceRecipeWrapper {

    private final FenceType fenceType;

    @Nullable
    private final CarpentryWoodMaterial plankType;

    @Nullable
    private final CarpentryWoodMaterial plankTypeSecondary;

    public MultiFenceRecipeEmbeddedWrapper(FenceType fenceType) {
        this.fenceType = fenceType;
        this.plankType = null;
        this.plankTypeSecondary = null;
    }

    public MultiFenceRecipeEmbeddedWrapper(
            CarpentryWoodMaterial plankType,
            FenceType fenceType
    ) {
        this.plankType = plankType;
        this.plankTypeSecondary = null;
        this.fenceType = fenceType;
    }

    public MultiFenceRecipeEmbeddedWrapper(FenceDescription fenceDesc) {
        this.plankType = fenceDesc.getPrimaryMaterial();
        this.plankTypeSecondary = fenceDesc.getSecondaryMaterial();
        this.fenceType = fenceDesc.getFenceType();
    }

    @Nullable
    public CarpentryWoodMaterial getPlankType() {
        return plankType;
    }

    @Nullable
    public CarpentryWoodMaterial getPlankTypeSecondary() {
        return plankTypeSecondary;
    }

    public FenceType getFenceType() {
        return fenceType;
    }

    public List<List<ItemStack>> getInputs() {
        List<ItemStack> fences = new ArrayList<>();
        List<ItemStack> planks = new ArrayList<>();

        for (CarpentryWoodMaterial primary :
                getPrimaryMaterials()) {
            for (CarpentryWoodMaterial secondary :
                    getSecondaryMaterials(primary)) {

                fences.add(MultiFenceManager.createFence(
                        primary,
                        secondary,
                        new FenceType(
                                fenceType.getSize(),
                                fenceType.isSolid(),
                                false
                        ),
                        1
                ));

                planks.add(primary.getStack(false));
            }
        }

        List<List<ItemStack>> inputs = new ArrayList<>();
        inputs.add(fences);
        inputs.add(planks);
        inputs.add(fences);

        return inputs;
    }

    public List<ItemStack> getOutputs() {
        List<ItemStack> fences = new ArrayList<>();

        for (CarpentryWoodMaterial primary :
                getPrimaryMaterials()) {
            for (CarpentryWoodMaterial secondary :
                    getSecondaryMaterials(primary)) {

                fences.add(MultiFenceManager.createFence(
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

        return fences;
    }

    private List<CarpentryWoodMaterial> getPrimaryMaterials() {
        if (plankType != null) {
            return List.of(plankType);
        }

        return List.of(CarpentryWoodMaterial.values());
    }

    private List<CarpentryWoodMaterial> getSecondaryMaterials(
            CarpentryWoodMaterial primary
    ) {
        if (plankTypeSecondary != null) {
            return List.of(plankTypeSecondary);
        }

        List<CarpentryWoodMaterial> materials = new ArrayList<>();

        for (CarpentryWoodMaterial material :
                CarpentryWoodMaterial.values()) {
            if (material != primary) {
                materials.add(material);
            }
        }

        return materials;
    }

    public int getWidth() {
        return 3;
    }

    public int getHeight() {
        return 1;
    }
}
