package dragonshoard.binnie.core.proxy;

import dragonshoard.binnie.core.AbstractMod;
import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.binnie.core.gui.IBinnieGUID;
import dragonshoard.binnie.core.network.packet.MessageBase;

import com.google.common.base.Preconditions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;

import javax.annotation.Nullable;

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
    public Item registerItem(Item item) {
        // Registration is handled by the mod's registry system.
        return item;
    }

    @Override
    public Block registerBlock(Block block) {
        // Registration is handled by the mod's registry system.
        return block;
    }

    @Override
    public void registerBlock(Block block, Item item) {
        registerBlock(block);
        registerItem(item);
    }

    @Override
    public void registerModels() {
    }

    @Override
    public void registerItemAndBlockColors() {
    }

    @Override
    public void openGui(final IBinnieGUID ID, final Player player, final BlockPos pos) {
        BinnieCore.getBinnieProxy().openGui(
            this.getMod(),
            ID.ordinal(),
            player,
            pos
        );
    }

    @Override
    public void sendToAll(final MessageBase packet) {
        this.getMod().getNetworkWrapper().sendToAll(packet.GetMessage());
    }

    @Override
    public void sendToPlayer(final MessageBase packet, final Player entityplayer) {
        if (entityplayer instanceof ServerPlayer serverPlayer) {
            this.getMod().getNetworkWrapper().sendTo(
                packet.GetMessage(),
                serverPlayer
            );
        }
    }

    @Override
    public void sendToServer(final MessageBase packet) {
        this.getMod().getNetworkWrapper().sendToServer(packet.GetMessage());
    }

    public void registerModel(Item item, int meta, net.minecraft.client.resources.model.ModelResourceLocation modelResourceLocation) {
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