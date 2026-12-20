package dragonshoard.arboretum.api.core;

import net.minecraft.nbt.CompoundTag;

public interface INbtReadable {
	void readFromNBT(CompoundTag nbt);
}