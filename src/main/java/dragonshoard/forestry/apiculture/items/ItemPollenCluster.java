package forestry.apiculture.items;

import net.minecraft.world.item.ItemStack;

import forestry.core.items.ItemOverlay;

public class ItemPollenCluster extends ItemOverlay {

    public ItemPollenCluster() {
        super(EnumPollenCluster.VALUES);
    }

    public ItemStack get(EnumPollenCluster pollenCluster, int amount) {
        return createOverlayStack(pollenCluster.ordinal(), amount);
    }
}