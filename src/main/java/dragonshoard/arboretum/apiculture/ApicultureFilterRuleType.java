package dragonshoard.arboretum.apiculture;

import java.util.Locale;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.EnumBeeType;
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

public enum ApicultureFilterRuleType implements IFilterRuleType {
	BEE {
		@Override
		public boolean isValid(ItemStack itemStack, IFilterData data) {
			return data.isPresent();
		}
	},
	DRONE {
		@Override
		public boolean isValid(ItemStack itemStack, IFilterData data) {
			return data.isPresent() && data.getType() == EnumBeeType.DRONE;
		}
	},
	PRINCESS {
		@Override
		public boolean isValid(ItemStack itemStack, IFilterData data) {
			return data.isPresent() && data.getType() == EnumBeeType.PRINCESS;
		}
	},
	QUEEN {
		@Override
		public boolean isValid(ItemStack itemStack, IFilterData data) {
			return data.isPresent() && data.getType() == EnumBeeType.QUEEN;
		}
	};

	private final String uid;

	ApicultureFilterRuleType() {
		this.uid = "dragonshoard.arboretum.apiculture." + name().toLowerCase(Locale.ENGLISH);
	}

	public static void init() {
		for (ApicultureFilterRuleType rule : values()) {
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
		return BeeManager.beeRoot.getUID();
	}

	@Override
	public String getUID() {
		return uid;
	}
}
