package dragonshoard.forestry.botany.ceramic;


import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.design.DesignAPI;
import dragonshoard.forestry.api.design.IDesignMaterial;
import dragonshoard.forestry.api.design.IDesignSystem;
import dragonshoard.forestry.api.design.IPattern;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.debug.ModelPathDiagnostics;
import dragonshoard.forestry.botany.items.CeramicItems;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.design.EnumPattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)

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
	public int getMaterialIndex(IDesignMaterial material) {
		return ((CeramicColor) material).getMaterialIndex();
	}

	public String getTexturePath() {
		return "block/ceramic";
	}

	@Override
	@Nullable
	@OnlyIn(Dist.CLIENT)
	public TextureAtlasSprite getPrimarySprite(IPattern pattern) {
		return primary.get(pattern.getIndex());
	}

	@Override
	@Nullable
	@OnlyIn(Dist.CLIENT)
	public TextureAtlasSprite getSecondarySprite(IPattern pattern) {
		return secondary.get(pattern.getIndex());
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void registerSprites() {
	    ModelPathDiagnostics.logMessage(
	            "CERAMIC SPRITE REGISTRATION STARTED"
	    );

	    for (EnumPattern pattern : EnumPattern.values()) {
	        String patternName = pattern.toString().toLowerCase();

	        ResourceLocation primaryLocation = new ResourceLocation(
	                getModId(),
	                getTexturePath() + "/" + patternName + ".0"
	        );

	        ResourceLocation secondaryLocation = new ResourceLocation(
	                getModId(),
	                getTexturePath() + "/" + patternName + ".1"
	        );

	        ModelPathDiagnostics.logSprite(primaryLocation);
	        ModelPathDiagnostics.logSprite(secondaryLocation);
	    }
	}
	
    @SubscribeEvent
    public static void onTextureStitchPre(TextureStitchEvent.Pre event) {
        if (!TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) {
            return;
        }

        for (EnumPattern pattern : EnumPattern.values()) {
            String patternName = pattern.toString().toLowerCase();

            event.addSprite(new ResourceLocation(
                    Constants.ASSETS,
                    "block/ceramic/" + patternName + ".0"
            ));

            event.addSprite(new ResourceLocation(
                    Constants.ASSETS,
                    "block/ceramic/" + patternName + ".1"
            ));
        }
    }

	@SubscribeEvent
	public static void onTextureStitchPost(
	        TextureStitchEvent.Post event
	) {
	    TextureAtlas atlas = event.getAtlas();
	    ResourceLocation atlasLocation = atlas.location();

	    ModelPathDiagnostics.logMessage(
	            "CERAMIC TEXTURE STITCH POST EVENT FIRED"
	            + " | ATLAS: " + atlasLocation
	    );

	    if (!TextureAtlas.LOCATION_BLOCKS.equals(atlasLocation)) {
	        ModelPathDiagnostics.logMessage(
	                "CERAMIC TEXTURE STITCH POST IGNORED"
	                + " | EXPECTED ATLAS: " + TextureAtlas.LOCATION_BLOCKS
	                + " | RECEIVED ATLAS: " + atlasLocation
	        );
	        return;
	    }

	    ModelPathDiagnostics.logMessage(
	            "CERAMIC BLOCK ATLAS STITCH POST CONFIRMED"
	    );

	    ModelPathDiagnostics.logMessage(
	            "CERAMIC SPRITES RESOLVED AFTER ATLAS STITCH"
	    );

	    for (EnumPattern pattern : EnumPattern.values()) {
	        String patternName = pattern.toString().toLowerCase();

	        ResourceLocation primaryLocation = new ResourceLocation(
	                Constants.ASSETS,
	                "block/ceramic/" + patternName + ".0"
	        );

	        ResourceLocation secondaryLocation = new ResourceLocation(
	                Constants.ASSETS,
	                "block/ceramic/" + patternName + ".1"
	        );

	        TextureAtlasSprite primarySprite =
	                atlas.getSprite(primaryLocation);

	        TextureAtlasSprite secondarySprite =
	                atlas.getSprite(secondaryLocation);

	        instance.primary.put(
	                pattern.getIndex(),
	                primarySprite
	        );

	        instance.secondary.put(
	                pattern.getIndex(),
	                secondarySprite
	        );

	        ModelPathDiagnostics.logMessage(
	                "CERAMIC SPRITE CHECK: " + patternName
	                + " | PRIMARY REQUESTED: " + primaryLocation
	                + " | PRIMARY RETURNED: "
	                + primarySprite.contents().name()
	                + " | SECONDARY REQUESTED: " + secondaryLocation
	                + " | SECONDARY RETURNED: "
	                + secondarySprite.contents().name()
	        );
	    }
	}

	public String getModId() {
		return Constants.ASSETS;
	}

	@Override
	public ItemStack getAdhesive() {
		return CeramicItems.MORTAR.get(1);
	}

	@Override
	@Nullable
	public IDesignMaterial getMaterial(ItemStack itemStack) {
		if (itemStack.is(BlockRegistration.BOTANY_CERAMIC.get().asItem())) {
			if (itemStack.hasTag()) {
				return getMaterial(itemStack.getTag().getInt("Color"));
			}

			return getDefaultMaterial();
		}

		return null;
	}
}