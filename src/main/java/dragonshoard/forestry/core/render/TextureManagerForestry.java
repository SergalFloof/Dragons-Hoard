
package dragonshoard.forestry.core.render;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import dragonshoard.forestry.api.arboriculture.EnumForestryWoodType;
import dragonshoard.forestry.api.arboriculture.IAlleleFruit;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.core.ISpriteRegister;
import dragonshoard.forestry.api.core.ITextureManager;
import dragonshoard.forestry.arboriculture.genetics.alleles.AlleleFruits;
import dragonshoard.forestry.arboriculture.models.TextureLeaves;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.design.EnumPattern;
import dragonshoard.forestry.design.carpentry.DesignSystem;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(
		modid = Constants.MOD_ID,
		bus = Mod.EventBusSubscriber.Bus.MOD,
		value = Dist.CLIENT
		)
public class TextureManagerForestry implements ITextureManager {

	/**
	 * Minecraft's block atlas is used for Forestry's GUI sprites.
	 */
	public static final ResourceLocation LOCATION_FORESTRY_TEXTURE =
			new ResourceLocation(Constants.ASSETS, "gui");

	private static final TextureManagerForestry INSTANCE =
			new TextureManagerForestry();

	private final Map<ResourceLocation, ForestrySprite> resourceSprites =
			new LinkedHashMap<>();
	

	private final List<ISpriteRegister> spriteRegisters = new ArrayList<>();

	static {
		ForestryAPI.textureManager = INSTANCE;
	}


	public static TextureManagerForestry getInstance() {
		return INSTANCE;
	}

	private TextureManagerForestry() {
	}



	private static String[] getDefaultIconNames() {
		return new String[] {
				"habitats/desert", "habitats/end", "habitats/forest",
				"habitats/hills", "habitats/jungle", "habitats/mushroom",
				"habitats/nether", "habitats/ocean", "habitats/plains",
				"habitats/snow", "habitats/swamp", "habitats/taiga",
				"misc/access.shared", "misc/energy", "misc/hint",
				"analyzer/anything", "analyzer/bee", "analyzer/cave",
				"analyzer/closed", "analyzer/drone", "analyzer/flyer",
				"analyzer/item", "analyzer/nocturnal", "analyzer/princess",
				"analyzer/pure_breed", "analyzer/pure_cave",
				"analyzer/pure_flyer", "analyzer/pure_nocturnal",
				"analyzer/queen", "analyzer/tree", "analyzer/sapling",
				"analyzer/pollen", "analyzer/flutter", "analyzer/butterfly",
				"analyzer/serum", "analyzer/caterpillar", "analyzer/cocoon",
				"errors/errored", "errors/unknown",
				"slots/blocked", "slots/blocked_2", "slots/liquid",
				"slots/container", "slots/locked", "slots/cocoon", "slots/bee",
				"mail/carrier.player", "mail/carrier.trader"
		};
	}

	/**
	 * Resolve the default GUI sprites after the block atlas has stitched.
	 */
	public static void initDefaultSprites() {
		for (String identifier : getDefaultIconNames()) {
			INSTANCE.registerGuiSprite(getForestryGuiLocation(identifier));
		}
	}

	private static ResourceLocation getForestryGuiLocation(String identifier) {
		return new ResourceLocation(Constants.ASSETS, "gui/" + identifier);
	}

	/**
	 * Register a sprite location with the block atlas.
	 *
	 * Sprite registration must occur before the atlas is stitched.
	 */
	public static TextureAtlasSprite registerSprite(
	        ResourceLocation location
	) {
	    return Minecraft.getInstance()
	            .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
	            .apply(location);
	}

	@Override
	public TextureAtlasSprite getDefault(String identifier) {
		ResourceLocation location = getForestryGuiLocation(identifier);
		return Minecraft.getInstance()
				.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
				.apply(location);
	}

	@Override
	public ResourceLocation getGuiTextureMap() {
		return LOCATION_FORESTRY_TEXTURE;
	}

	public void bindGuiTextureMap() {
		TextureManager textureManager =
				Minecraft.getInstance().getTextureManager();

		textureManager.bindForSetup(LOCATION_FORESTRY_TEXTURE);
	}

	@Override
	public TextureAtlasSprite registerGuiSprite(
	        ResourceLocation location
	) {
	    return Minecraft.getInstance()
	            .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
	            .apply(location);
	}

	public void registerBlock(Block block) {
		if (block instanceof ISpriteRegister spriteRegister) {
			spriteRegisters.add(spriteRegister);
		}
	}

	public void registerItem(Item item) {
		if (item instanceof ISpriteRegister spriteRegister) {
			spriteRegisters.add(spriteRegister);
		}
	}

	public void registerSprites() {
	    // Dynamic leaf textures are not referenced by ordinary block models.
	    TextureLeaves.registerSprites();

	    // Register decorative fruit overlays for Forestry fruits.
	    for (IAlleleFruit fruit : AlleleFruits.getFruitAlleles()) {
	        ResourceLocation sprite =
	                fruit.getProvider().getDecorativeSprite();

	        if (sprite != null) {
	            registerSprite(sprite);
	        }
	    }

	    // Register sprites requested by Forestry blocks and items.
	    for (ISpriteRegister spriteRegister : spriteRegisters) {
	        spriteRegister.registerSprites(this);
	    }
	}

	/**
	 * Adds a resource sprite to the block atlas registration list.
	 */
	public void registerSpriteResource(ForestrySprite sprite) {
	    resourceSprites.put(sprite, sprite);
	}
	




	/**
	 * Add every carpentry and ceramic design layer to the block atlas before
	 * stitching. Calling TextureAtlas.apply() alone only returns the missing
	 * sprite when a texture has not been registered with the atlas.
	 */
	@SubscribeEvent
	public static void onTextureStitchPre(TextureStitchEvent.Pre event) {
		if (!TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) {
			return;
		}

		for (DesignSystem system : DesignSystem.values()) {
			for (EnumPattern pattern : EnumPattern.values()) {
				String basePath = "block/" + system.getTexturePath() + '/'
						+ pattern.toString().toLowerCase();

				event.addSprite(new ResourceLocation(
						Constants.ASSETS, basePath + ".0"
				));
				event.addSprite(new ResourceLocation(
						Constants.ASSETS, basePath + ".1"
				));
			}
		}

		// Ceramic uses the same pattern set and the same two-layer atlas layout.
		for (EnumPattern pattern : EnumPattern.values()) {
			String basePath = "block/ceramic/"
					+ pattern.toString().toLowerCase();

			event.addSprite(new ResourceLocation(
					Constants.ASSETS, basePath + ".0"
			));
			event.addSprite(new ResourceLocation(
					Constants.ASSETS, basePath + ".1"
			));
		}
	}

	/**
	 * Resolves resource sprites after the block atlas has been stitched.
	 */
	@SubscribeEvent
	public static void onTextureStitchPost(TextureStitchEvent.Post event) {
		if (!TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) {
			return;
		}

		TextureAtlas atlas = event.getAtlas();

		// Carpentry's wood and glass pattern sprites are resolved only after
		// the atlas has finished stitching.
		for (DesignSystem system : DesignSystem.values()) {
			system.resolveSprites(atlas);
		}

		for (Map.Entry<ResourceLocation, ForestrySprite> entry :
			INSTANCE.resourceSprites.entrySet()) {
			entry.getValue().setSprite(
					atlas.getSprite(entry.getKey())
					);
		}
	}

}
