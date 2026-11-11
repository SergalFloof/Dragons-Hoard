package dragonshoard.forestry.api.core;

import net.minecraft.nbt.CompoundTag;

public interface INbtReadable {
	void readFromNBT(CompoundTag nbt);
}