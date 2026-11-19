package dragonshoard.binnie.genetics.core;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.resource.BinnieResource;
import dragonshoard.binnie.core.resource.BinnieSprite;
import dragonshoard.binnie.core.resource.IBinnieTexture;
import dragonshoard.binnie.core.resource.ResourceType;
import dragonshoard.binnie.genetics.Genetics;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

public enum GeneticsTexture implements IBinnieTexture {
	GUI_PROCESS(ResourceType.GUI, "process"),
	GUI_PROCESS_2(ResourceType.GUI, "process2"),
	GUI_PROCESS_3(ResourceType.GUI, "process3"),
	;

	public static BinnieSprite dnaIcon;

	private final String texture;
	private final ResourceType type;

	@SideOnly(Side.CLIENT)
	@Nullable
	private BinnieResource resource;

	GeneticsTexture(ResourceType base, String texture) {
		this.texture = texture;
		type = base;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public BinnieResource getTexture() {
		if (resource == null) {
			resource = dragonshoard.binnie.RESOURCE.getPNG(Genetics.instance, type, texture);
		}
		return resource;
	}

}
