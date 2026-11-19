package dragonshoard.binnie.core.proxy;

import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.gui.KeyBindings;
import dragonshoard.binnie.core.liquid.FluidType;
import dragonshoard.binnie.core.models.ModelManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

@OnlyIn(Dist.CLIENT)
public final class BinnieProxyClient extends BinnieProxy {

    public static final ModelManager modelManager =
            new ModelManager(Constants.CORE_MOD_ID);

    private static final Set<ResourceLocation> pendingSprites =
            new HashSet<>();

    public static ModelManager getModelManager() {
        return modelManager;
    }

    private static Minecraft getMinecraft() {
        return Minecraft.getInstance();
    }

    private static ItemModelShaper getItemModelShaper() {
        return getMinecraft()
                .getItemRenderer()
                .getItemModelShaper();
    }

    @Override
    public Item registerItem(Item item) {
        getModelManager().registerItemClient(item);
        return super.registerItem(item);
    }

    @Override
    public Block registerBlock(Block block) {
        getModelManager().registerBlockClient(block);
        return super.registerBlock(block);
    }

    @Override
    public void registerModels() {
        getModelManager().registerModels();
    }

    @Override
    public void reloadSprites() {
        ModelManager.reloadSprites();
    }

    @Override
    public void registerItemAndBlockColors() {
        /*
         * Color handlers are registered through
         * RegisterColorHandlersEvent.Block and .Item.
         *
         * The legacy no-argument proxy method remains for compatibility.
         */
    }

    /**
     * The old StateMapperBase, ItemMeshDefinition and ModelBakery
     * registration APIs are no longer available in Minecraft 1.20.1.
     *
     * Fluid blockstate and item models must be supplied through model
     * resources and the modern model registration events.
     */
    @Override
    public void registerFluidStateMapper(Block block, FluidType fluid) {
        // Model registration is handled by the modern model resource system.
    }

    /**
     * Queues a sprite for registration during the block atlas stitch event.
     *
     * TextureAtlas sprites cannot be registered directly at arbitrary
     * points in the client lifecycle.
     */
    @Override
    public void registerSprite(ResourceLocation location) {
        pendingSprites.add(location);
    }

    /**
     * Registers a model for an item.
     *
     * Retained as a compatibility method for existing Binnie callers.
     */
    public void registerModel(
            Item item,
            int meta,
            ModelResourceLocation modelResourceLocation
    ) {
        getItemModelShaper().register(item, modelResourceLocation);
    }

    @Override
    public void bindTexture(ResourceLocation location) {
        getMinecraft()
                .getTextureManager()
                .bindForSetup(location);
    }

    @Override
    public boolean checkTexture(ResourceLocation location) {
        return getMinecraft()
                .getResourceManager()
                .getResource(location)
                .isPresent();
    }

    @Override
    @Nullable
    public Level getWorld() {
        return getMinecraft().level;
    }

    @Override
    public Minecraft getMinecraftInstance() {
        return getMinecraft();
    }

    @Override
    public boolean isClient() {
        return true;
    }

    @Override
    public boolean isServer() {
        return false;
    }

    @Override
    public File getDirectory() {
        return getMinecraft().gameDirectory;
    }

    /**
     * Block entity renderers are registered through
     * EntityRenderersEvent.RegisterRenderers in modern Forge.
     *
     * The old class-based ClientRegistry binding method no longer exists.
     * The renderer supplier is retained in the proxy API for compatibility;
     * the actual renderer must be registered against its BlockEntityType.
     */
    @Override
    public <T extends BlockEntity> void registerTileEntity(
            Class<? extends T> tile,
            ResourceLocation location,
            ClientSupplier<BlockEntityRenderer<T>> rendererSupplier
    ) {
        super.registerTileEntity(tile, location, rendererSupplier);
    }

    @Override
    public TextureAtlasSprite getTextureAtlasSprite(
            ResourceLocation location
    ) {
        return getMinecraft()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(location);
    }

    @Override
    @Nullable
    public Player getPlayer() {
        return getMinecraft().player;
    }

    @Override
    public void preInit() {
        /*
         * Resource reload listeners are registered through
         * RegisterClientReloadListenersEvent in modern Forge.
         *
         * StyleSheetManager must implement the modern
         * ResourceManagerReloadListener API before it can be registered.
         * I18N's reload callback must be attached through that same event.
         */
    }

    @Override
    public void init() {
        super.init();
        KeyBindings.init();
    }

    /**
     * Returns the sprites queued by registerSprite().
     * The client texture-stitch event handler should add these to the
     * block atlas using TextureStitchEvent.Pre.addSprite().
     */
    public static Set<ResourceLocation> getPendingSprites() {
        return Set.copyOf(pendingSprites);
    }
}