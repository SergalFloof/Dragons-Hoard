
package dragonshoard.forestry.core.render;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.core.ISpriteRegister;
import dragonshoard.forestry.api.core.ITextureManager;
import dragonshoard.forestry.core.config.Constants;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(
        modid = dragonshoard.DragonsHoard.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class TextureManagerForestry implements ITextureManager {

    /**
     * Minecraft's block atlas is used for Forestry's GUI sprites.
     */
	public static final ResourceLocation LOCATION_FORESTRY_TEXTURE =
	        new ResourceLocation(Constants.MOD_ID, "gui");

    private static final TextureManagerForestry INSTANCE =
            new TextureManagerForestry();

    private final List<ISpriteRegister> spriteRegisters = new ArrayList<>();

    static {
        ForestryAPI.textureManager = INSTANCE;
    }


    /**
     * Dynamic Forestry models choose leaf and butterfly textures at runtime.
     * Merely looking up a sprite with TextureAtlas.apply() does not register
     * it for stitching, so add every bridged Forestry PNG to the block atlas
     * before the atlas is built.
     */
    @SubscribeEvent
    public static void onTextureStitch(TextureStitchEvent.Pre event) {
        if (!TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) {
            return;
        }

        Minecraft.getInstance().getResourceManager()
                .listResources("textures", location ->
                        "forestry".equals(location.getNamespace())
                                && location.getPath().endsWith(".png"))
                .keySet()
                .forEach(location -> {
                    String path = location.getPath();
                    String spritePath = path.substring(
                            "textures/".length(),
                            path.length() - ".png".length()
                    );
                    event.addSprite(new ResourceLocation(
                            location.getNamespace(),
                            spritePath
                    ));
                });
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
     * Resolve the registered GUI sprites after the block atlas has stitched.
     */
    public static void initDefaultSprites() {
        for (String identifier : getDefaultIconNames()) {
            INSTANCE.registerGuiSprite(getForestryGuiLocation(identifier));
        }
    }

    private static ResourceLocation getForestryGuiLocation(String identifier) {
        return new ResourceLocation(Constants.MOD_ID, "gui/" + identifier);
    }

    /**
     * Register a sprite location with the block atlas.
     *
     * Sprite registration must occur before the atlas is stitched.
     */
    public static TextureAtlasSprite registerSprite(ResourceLocation location) {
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
    public TextureAtlasSprite registerGuiSprite(ResourceLocation location) {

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
        // Leaf textures are selected dynamically by species and graphics mode,
        // so they are not referenced by ordinary block model JSON files.
    	dragonshoard.forestry.arboriculture.models.TextureLeaves.registerSprites();

        for (ISpriteRegister spriteRegister : spriteRegisters) {
            spriteRegister.registerSprites(this);
        }
    }

}
