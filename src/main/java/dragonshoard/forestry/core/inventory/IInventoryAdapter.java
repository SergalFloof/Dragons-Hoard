package dragonshoard.forestry.core.inventory;

import net.minecraft.world.WorldlyContainer;

import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.core.tiles.IFilterSlotDelegate;

public interface IInventoryAdapter extends WorldlyContainer, IFilterSlotDelegate, INbtWritable, INbtReadable {

}