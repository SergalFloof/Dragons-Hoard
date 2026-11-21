
package dragonshoard.forestry.core.proxy;

import java.io.File;

import dragonshoard.forestry.core.AbstractMod;
import dragonshoard.forestry.core.TickHandlerCoreServer;
import dragonshoard.forestry.core.multiblock.MultiblockServerTickHandler;
import dragonshoard.forestry.core.blocks.MachinePropertiesTesr;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.tiles.TileAnalyzer;
import dragonshoard.forestry.core.tiles.TileBase;
import dragonshoard.forestry.core.tiles.TileEscritoire;
import dragonshoard.forestry.core.tiles.TileMill;
import dragonshoard.forestry.core.tiles.TileNaturalistChest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.server.ServerLifecycleHooks;

public class ProxyCommon extends ModProxy implements IProxy {

    public void registerTickHandlers() {
        MinecraftForge.EVENT_BUS.register(new TickHandlerCoreServer());
        MinecraftForge.EVENT_BUS.register(new MultiblockServerTickHandler());
    }

    public void registerEventHandlers() {
    }

    public File getForestryRoot() {
        return new File(".");
    }

    public double getBlockReachDistance(Player player) {
        return 4.0D;
    }

    /*
     * Binnie and Forestry common proxy functionality.
     */

    public boolean checkTexture(ResourceLocation location) {
        return false;
    }

    @Override
    public void openGui(
            AbstractMod mod,
            int id,
            Player player,
            BlockPos pos
    ) {
        throw new UnsupportedOperationException(
                "GUI opening must be handled by the registered menu system"
        );
    }

    public TextureAtlasSprite getTextureAtlasSprite(ResourceLocation location) {
        throw new UnsupportedOperationException(
                "Cannot call getTextureAtlasSprite on the server side"
        );
    }

    @Override
    public boolean needsTagCompoundSynched(Item item) {
        return item.getDefaultInstance().getTag() != null;
    }

    @Override
    public Level getWorld() {
        var server = ServerLifecycleHooks.getCurrentServer();
        return server != null ? server.overworld() : null;
    }

    @Override
    public Minecraft getMinecraftInstance() {
        throw new UnsupportedOperationException(
                "Cannot call getMinecraftInstance on the server side"
        );
    }

    @Override
    public boolean isClient() {
        return false;
    }

    @Override
    public boolean isServer() {
        return true;
    }

    @Override
    public File getDirectory() {
        return new File("./");
    }

    @Override
    public <T extends BlockEntity> void registerTileEntity(
            Class<? extends T> tile,
            ResourceLocation location,
            ClientSupplier<BlockEntityRenderer<T>> rendererSupplier
    ) {
        registerTileEntity(tile, location);
    }

    @Override
    public void registerTileEntity(
            Class<? extends BlockEntity> tile,
            ResourceLocation location
    ) {
        // Block entity registration is handled through DeferredRegister.
    }

    public void registerSprite(ResourceLocation location) {
        // Sprite registration is handled by the client proxy.
    }

    @Override
    public void bindTexture(ResourceLocation location) {
        // Texture binding is handled by the client proxy.
    }

    public void reloadSprites() {
        // Sprite reloading is handled by the client proxy.
    }

    public Player getPlayer() {
        throw new UnsupportedOperationException(
                "Cannot call getPlayer on the server side"
        );
    }

    /*
     * Forestry rendering proxy functionality.
     * Actual rendering is handled by ProxyClient.
     */

    public boolean fancyGraphicsEnabled() {
        return false;
    }

    public void initRendering() {
    }

    public void setRenderDefaultMachine(
            MachinePropertiesTesr<? extends TileBase> machineProperties,
            String gfxBase
    ) {
    }

    public void setRenderMill(
            MachinePropertiesTesr<? extends TileMill> machineProperties,
            String gfxBase
    ) {
    }

    public void setRenderMill(
            MachinePropertiesTesr<? extends TileMill> machineProperties,
            String gfxBase,
            byte charges
    ) {
    }

    public void setRenderEscritoire(
            MachinePropertiesTesr<? extends TileEscritoire> machineProperties
    ) {
    }

    public void setRendererAnalyzer(
            MachinePropertiesTesr<? extends TileAnalyzer> machineProperties
    ) {
    }

    public void setRenderChest(
            MachinePropertiesTesr<? extends TileNaturalistChest> machineProperties,
            String textureName
    ) {
    }

    public void registerFluidStateMapper(Block block, Fluids fluid) {
    }
}
