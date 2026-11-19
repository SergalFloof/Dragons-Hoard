package dragonshoard.binnie.botany.ceramic;

import dragonshoard.binnie.botany.Botany;
import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.botany.items.CeramicItems;
import dragonshoard.binnie.botany.modules.ModuleCeramic;
import dragonshoard.binnie.design.EnumPattern;
import dragonshoard.binnie.design.api.DesignAPI;
import dragonshoard.binnie.design.api.IDesignMaterial;
import dragonshoard.binnie.design.api.IDesignSystem;
import dragonshoard.binnie.design.api.IPattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class CeramicDesignSystem implements IDesignSystem {
	public static final CeramicDesignSystem instance = new CeramicDesignSystem();
	private final Map<Integer, TextureAtlasSprite> primary;
	private final Map<Integer, TextureAtlasSprite> secondary;

	CeramicDesignSystem() {
		primary = new HashMap<>();
		secondary = new HashMap<>();
		DesignAPI.manager.registerDesignSystem(this);
	}

	@Override
	public IDesignMaterial getDefaultMaterial() {
		return CeramicColor.get(EnumFlowerColor.White);
	}

	@Override
	public IDesignMaterial getDefaultMaterial2() {
		return CeramicColor.get(EnumFlowerColor.Black);
	}

	@Override
	public IDesignMaterial getMaterial(int id) {
		return CeramicColor.get(EnumFlowerColor.get(id));
	}

	@Override
	public int getMaterialIndex(IDesignMaterial id) {
		return ((CeramicColor) id).getMaterialIndex();
	}

	public String getTexturePath() {
		return "blocks/ceramic";
	}

	@Override
	@Nullable
	@SideOnly(Side.CLIENT)
	public TextureAtlasSprite getPrimarySprite(IPattern pattern) {
		int index = pattern.getIndex();
		if (index >= 0 && index < primary.size()) {
			return primary.get(index);
		}
		return null;
	}

	@Override
	@Nullable
	@SideOnly(Side.CLIENT)
	public TextureAtlasSprite getSecondarySprite(IPattern pattern) {
		int index = pattern.getIndex();
		if (index >= 0 && index < secondary.size()) {
			return secondary.get(index);
		}
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerSprites() {
		TextureMap textureMap = Minecraft.getMinecraft().getTextureMapBlocks();
		for (EnumPattern pattern : EnumPattern.values()) {
			ResourceLocation primaryLocation = new ResourceLocation(getModId(), getTexturePath() + '/' + pattern.toString().toLowerCase() + ".0");
			ResourceLocation secondaryLocation = new ResourceLocation(getModId(), getTexturePath() + '/' + pattern.toString().toLowerCase() + ".1");
			primary.put(pattern.getIndex(), textureMap.registerSprite(primaryLocation));
			secondary.put(pattern.getIndex(), textureMap.registerSprite(secondaryLocation));
		}
	}

	public String getModId() {
		return Botany.instance.getModId();
	}

	@Override
	public ItemStack getAdhesive() {
		return CeramicItems.MORTAR.get(1);
	}

	@Override
	@Nullable
	public IDesignMaterial getMaterial(ItemStack itemStack) {
		return (itemStack.getItem() == Item.getItemFromBlock(ModuleCeramic.ceramic))
			? getMaterial(itemStack.getItemDamage())
			: null;
	}
}
