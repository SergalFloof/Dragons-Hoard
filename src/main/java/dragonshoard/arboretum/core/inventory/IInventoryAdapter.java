package dragonshoard.arboretum.core.inventory;

import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.arboretum.core.tiles.IFilterSlotDelegate;
import net.minecraft.world.WorldlyContainer;

public interface IInventoryAdapter extends WorldlyContainer, IFilterSlotDelegate, INbtWritable, INbtReadable {

}