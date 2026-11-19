package dragonshoard.binnie.core.proxy;

import dragonshoard.binnie.core.AbstractMod;
import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.binnie.core.liquid.FluidType;
import dragonshoard.binnie.core.network.BinnieCorePacketID;
import dragonshoard.binnie.core.network.INetworkedEntity;
import dragonshoard.binnie.core.network.packet.MessageUpdate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.io.File;

public abstract class BinnieProxy extends BinnieModProxy implements IBinnieProxy {

    private short uniqueTextureUID;

    public BinnieProxy() {
        this.uniqueTextureUID = 1200;
    }

    public boolean checkTexture(final ResourceLocation location) {
        return false;
    }

    @Override
    public void openGui(final AbstractMod mod, final int id, final Player player, final BlockPos pos) {
        // GUI opening is handled by the Forge menu system.
        throw new UnsupportedOperationException(
            "GUI opening must be handled by the registered menu system"
        );
    }

    public TextureAtlasSprite getTextureAtlasSprite(ResourceLocation location) {
        throw new UnsupportedOperationException(
            "Cannot call getTextureAtlasSprite on server side"
        );
    }

    @Override
    public boolean needsTagCompoundSynched(final Item item) {
        return item.getDefaultInstance().getTag() != null;
    }

    @Override
    public Level getWorld() {
        return getServer().overworld();
    }

    @Override
    public Minecraft getMinecraftInstance() {
        throw new UnsupportedOperationException(
            "Cannot call getMinecraftInstance on server side"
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
        final Class<? extends BlockEntity> tile,
        final ResourceLocation location
    ) {
        // Block entity registration is handled through DeferredRegister.
    }

    public void sendNetworkEntityPacket(final INetworkedEntity entity) {
        final MessageUpdate packet = new MessageUpdate(
            BinnieCorePacketID.NETWORK_ENTITY_UPDATE.ordinal(),
            entity
        );

        this.sendToAll(packet);
    }

    public void registerSprite(ResourceLocation location) {
    }

    public void registerFluidStateMapper(Block block, FluidType fluid) {
    }

    public short getUniqueTextureUID() {
        final short uniqueTextureUID = this.uniqueTextureUID;
        this.uniqueTextureUID = (short) (uniqueTextureUID + 1);
        return uniqueTextureUID;
    }

    /**
     * Binds GL to this texture location.
     */
    @Override
    public void bindTexture(final ResourceLocation location) {
    }

    /**
     * Reloads the sprites on the client side.
     */
    public void reloadSprites() {
    }

    public Player getPlayer() {
        throw new UnsupportedOperationException(
            "Cannot call getPlayer on server side"
        );
    }

    public MinecraftServer getServer() {
        throw new UnsupportedOperationException(
            "MinecraftServer must be supplied by the active server context"
        );
    }
}