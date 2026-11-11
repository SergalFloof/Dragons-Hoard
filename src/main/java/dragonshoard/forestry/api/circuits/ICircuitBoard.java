package dragonshoard.forestry.api.circuits;

import java.util.List;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.core.INbtWritable;

public interface ICircuitBoard extends INbtWritable {
	@SideOnly(Side.CLIENT)
	int getPrimaryColor();

	@SideOnly(Side.CLIENT)
	int getSecondaryColor();

	@SideOnly(Side.CLIENT)
	void addTooltip(List<String> list);

	void onInsertion(Object tile);

	void onLoad(Object tile);

	void onRemoval(Object tile);

	void onTick(Object tile);

	ICircuit[] getCircuits();

	/**
	 * Specifies where a circuit can be used.
	 */
	ICircuitSocketType getSocketType();

}
