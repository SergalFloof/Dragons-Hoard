package dragonshoard.arboretum.api.core;

import net.minecraft.nbt.CompoundTag;

public interface INbtWritable {
	CompoundTag writeToNBT(CompoundTag nbt);
}