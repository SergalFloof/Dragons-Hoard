package dragonshoard.binnie.core.proxy;

import dragonshoard.binnie.core.AbstractMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.io.File;
import java.util.function.Supplier;

public interface IBinnieProxy extends IProxyCore {

    boolean isClient();

    boolean isServer();

    File getDirectory();

    void bindTexture(ResourceLocation location);

    void openGui(
        final AbstractMod mod,
        final int id,
        final Player player,
        final BlockPos pos
    );

    Level getWorld();

    Minecraft getMinecraftInstance();

    boolean needsTagCompoundSynched(Item item);

    void registerTileEntity(
        final Class<? extends BlockEntity> tile,
        final ResourceLocation location
    );

    <T extends BlockEntity> void registerTileEntity(
        Class<? extends T> tile,
        ResourceLocation location,
        ClientSupplier<BlockEntityRenderer<T>> rendererSupplier
    );

    interface ClientSupplier<T> extends Supplier<T> {

        @OnlyIn(Dist.CLIENT)
        @Override
        T get();
    }
}