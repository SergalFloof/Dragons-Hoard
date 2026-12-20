
package dragonshoard.arboretum.core.gui;

import net.minecraft.world.Container;

public interface IContainerCrafting {

    void onCraftMatrixChanged(Container inventory, int slot);
}
