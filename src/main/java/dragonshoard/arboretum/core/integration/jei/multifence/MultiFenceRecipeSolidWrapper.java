
package dragonshoard.arboretum.core.integration.jei.multifence;

import javax.annotation.Nullable;

import dragonshoard.arboretum.decor.multifence.FenceDescription;
import dragonshoard.arboretum.decor.multifence.FenceType;
import dragonshoard.arboretum.decor.multifence.MultiFenceManager;
import dragonshoard.arboretum.design.carpentry.CarpentryWoodMaterial;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;

public class MultiFenceRecipeSolidWrapper implements IMultiFenceRecipeWrapper {

    private final FenceType fenceType;

    @Nullable
    private final CarpentryWoodMaterial plankType;

    @Nullable
    private final CarpentryWoodMaterial plankTypeSecondary;

    public MultiFenceRecipeSolidWrapper(FenceType fenceType) {
        this.fenceType = fenceType;
        this.plankType = null;
        this.plankTypeSecondary = null;
    }

    public MultiFenceRecipeSolidWrapper(FenceDescription fenceDesc) {
        this.fenceType = fenceDesc.getFenceType();
        this.plankType = fenceDesc.getPrimaryMaterial();
        this.plankTypeSecondary = fenceDesc.getSecondaryMaterial();
    }

    public FenceType getFenceType() {
        return fenceType;
    }

    @Nullable
    public CarpentryWoodMaterial getPlankType() {
        return plankType;
    }

    @Nullable
    public CarpentryWoodMaterial getPlankTypeSecondary() {
        return plankTypeSecondary;
    }

    public List<List<ItemStack>> getInputs() {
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
                                false,
                                fenceType.isEmbossed()
                        ),
                        1
                ));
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

        for (CarpentryWoodMaterial primary :
                getPrimaryMaterials()) {
            for (CarpentryWoodMaterial secondary :
                    getSecondaryMaterials(primary)) {

                fences.add(MultiFenceManager.createFence(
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
