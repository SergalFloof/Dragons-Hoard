package dragonshoard.arboretum.core.circuits;

import dragonshoard.arboretum.api.circuits.ICircuitSocketType;
import net.minecraft.world.item.ItemStack;

public interface ISocketable {
	int getSocketCount();

	ItemStack getSocket(int slot);

	void setSocket(int slot, ItemStack stack);

	ICircuitSocketType getSocketType();
}
