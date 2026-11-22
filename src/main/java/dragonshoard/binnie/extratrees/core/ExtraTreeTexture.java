package dragonshoard.binnie.extratrees.core;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.core.render.ForestryResource;
import dragonshoard.binnie.core.resource.IForestryTexture;
import dragonshoard.forestry.core.render.ResourceType;
import dragonshoard.binnie.extratrees.ExtraTrees;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

public enum ExtraTreeTexture implements IForestryTexture {
	GUI(ResourceType.GUI, "gui");

	private final String texture;
	private final ResourceType type;

	@SideOnly(Side.CLIENT)
	@Nullable
	private BinnieResource resource;

	ExtraTreeTexture(final ResourceType base, final String texture) {
		this.texture = texture;
		this.type = base;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public BinnieResource getTexture() {
		if (resource == null) {
			resource = ForestryResourceManager.getInstance().getPNG(ExtraTrees.instance, this.type, this.texture);
		}
		return resource;
	}

}
