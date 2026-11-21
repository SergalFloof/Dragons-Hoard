package dragonshoard.binnie.core.resource;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface IForestryTexture {
	@SideOnly(Side.CLIENT)
	BinnieResource getTexture();
}
