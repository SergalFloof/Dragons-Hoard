
package dragonshoard.binnie.extratrees.carpentry;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.arboriculture.ICarpentryInterface;
import dragonshoard.forestry.api.design.IDesignMaterial;

import net.minecraft.world.item.ItemStack;

public class CarpentryInterface implements ICarpentryInterface {

    private static final Map<Integer, IDesignMaterial> woodMap =
            new LinkedHashMap<>();

    @Override
    public boolean registerCarpentryWood(
            final int index,
            final IDesignMaterial wood
    ) {
        return woodMap.put(index, wood) == null;
    }

    @Override
    public int getCarpentryWoodIndex(final IDesignMaterial wood) {
        for (Map.Entry<Integer, IDesignMaterial> entry : woodMap.entrySet()) {
            if (entry.getValue().equals(wood)) {
                return entry.getKey();
            }
        }

        return -1;
    }

    @Override
    public IDesignMaterial getWoodMaterial(final int index) {
        return woodMap.get(index);
    }

    @Override
    @Nullable
    public IDesignMaterial getWoodMaterial(final ItemStack stack) {
        for (IDesignMaterial material : woodMap.values()) {
            for (boolean fireproof : new boolean[]{true, false}) {
                ItemStack key = material.getStack(fireproof);

                if (ItemStack.isSameItem(key, stack)
                        && ItemStack.isSameItemSameTags(key, stack)) {
                    return material;
                }
            }
        }

        return null;
    }
}
