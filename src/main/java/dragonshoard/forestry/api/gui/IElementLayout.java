package dragonshoard.forestry.api.gui;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public interface IElementLayout extends IElementGroup {
	/**
	 * @param distance
	 * @return
	 */
	IElementLayout setDistance(int distance);

	/**
	 * @return The distance between the different elements of this layout.
	 */
	int getDistance();

	int getSize();
}
