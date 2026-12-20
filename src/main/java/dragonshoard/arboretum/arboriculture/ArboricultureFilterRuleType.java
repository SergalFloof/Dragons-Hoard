package dragonshoard.arboretum.arboriculture;

import java.util.Locale;

import dragonshoard.arboretum.api.arboriculture.EnumGermlingType;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IFilterData;
import dragonshoard.arboretum.api.genetics.IFilterRule;
import dragonshoard.arboretum.api.genetics.IFilterRuleType;
import dragonshoard.arboretum.core.render.TextureManagerForestry;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public enum ArboricultureFilterRuleType implements IFilterRuleType {
	TREE {
		@Override
		public boolean isValid(ItemStack itemStack, IFilterData data) {
			return data.isPresent();
		}
	},
	SAPLING {
		@Override
		public boolean isValid(ItemStack itemStack, IFilterData data) {
			return data.isPresent() && data.getType() == EnumGermlingType.SAPLING;
		}
	},
	POLLEN {
		@Override
		public boolean isValid(ItemStack itemStack, IFilterData data) {
			return data.isPresent() && data.getType() == EnumGermlingType.POLLEN;
		}
	};

	private final String uid;

	ArboricultureFilterRuleType() {
		this.uid = "dragonshoard.arboretum.arboriculture." + name().toLowerCase(Locale.ENGLISH);
	}

	public static void init() {
		for (ArboricultureFilterRuleType rule : values()) {
			AlleleManager.filterRegistry.registerFilter(rule);
		}
	}

	@Override
	public void addLogic(IFilterRule logic) {
	}

	@Override
	public boolean isContainer() {
		return false;
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public TextureAtlasSprite getSprite() {
		return TextureManagerForestry.getInstance().getDefault("analyzer/" + name().toLowerCase(Locale.ENGLISH));
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public ResourceLocation getTextureMap() {
		return TextureManagerForestry.LOCATION_FORESTRY_TEXTURE;
	}

	@Override
	public String getRootUID() {
		return TreeManager.treeRoot.getUID();
	}

	@Override
	public String getUID() {
		return uid;
	}
}
