package dragonshoard.binnie.core.proxy;

import javax.annotation.Nullable;

import com.google.common.base.Preconditions;

import dragonshoard.binnie.core.AbstractMod;
import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.binnie.core.gui.IBinnieGUID;
import dragonshoard.binnie.core.network.packet.MessageBase;
import dragonshoard.forestry.core.proxy.IBinnieModProxy;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.network.PacketDistributor;

public class BinnieModProxy implements IBinnieModProxy {

    @Nullable
    private AbstractMod mod;

    public BinnieModProxy() {
    }

    private AbstractMod getMod() {
        Preconditions.checkState(mod != null, "Mod has not been set");
        return mod;
    }

    @Override
    public void setMod(final AbstractMod mod) {
        this.mod = mod;
    }

    @Override
    public Item registerItem(final Item item) {
        // Registration is handled by the mod's registry system.
        return item;
    }

    @Override
    public Block registerBlock(final Block block) {
        // Registration is handled by the mod's registry system.
        return block;
    }

    @Override
    public <B extends Block> void registerBlock(final B block, final BlockItem blockItem) {
        registerBlock(block);
        registerItem(blockItem);
    }

    @Override
    public void registerModels() {
    }

    @Override
    public void registerItemAndBlockColors() {
    }

    @Override
    public void openGui(final IBinnieGUID id, final Player player, final BlockPos pos) {
        BinnieCore.getBinnieProxy().openGui(getMod(), id.ordinal(), player, pos);
    }

    @Override
    public void sendToAll(final MessageBase packet) {
        getMod().getNetworkWrapper().send(
            PacketDistributor.ALL.noArg(),
            packet.GetMessage()
        );
    }

    @Override
    public void sendToPlayer(final MessageBase packet, final Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            getMod().getNetworkWrapper().send(
                PacketDistributor.PLAYER.with(() -> serverPlayer),
                packet.GetMessage()
            );
        }
    }

    @Override
    public void sendToServer(final MessageBase packet) {
        getMod().getNetworkWrapper().sendToServer(packet.GetMessage());
    }

    public void registerModel(
        final Item item,
        final int meta,
        final net.minecraft.client.resources.model.ModelResourceLocation modelResourceLocation
    ) {
        // Model registration is handled by the client model system.
    }

    @Override
    public void preInit() {
    }

    @Override
    public void init() {
    }

    @Override
    public void postInit() {
    }
}