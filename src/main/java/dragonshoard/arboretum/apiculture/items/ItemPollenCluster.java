package dragonshoard.arboretum.apiculture.items;

import dragonshoard.arboretum.core.items.ItemOverlay;
import net.minecraft.world.item.ItemStack;

public class ItemPollenCluster extends ItemOverlay {

    public ItemPollenCluster() {
        super(EnumPollenCluster.VALUES);
    }

    public ItemStack get(EnumPollenCluster pollenCluster, int amount) {
        return createOverlayStack(pollenCluster.ordinal(), amount);
    }
}