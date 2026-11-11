package dragonshoard.forestry.core.proxy;

import java.io.File;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.common.MinecraftForge;

import dragonshoard.forestry.core.TickHandlerCoreServer;
import dragonshoard.forestry.core.multiblock.MultiblockServerTickHandler;
import dragonshoard.forestry.core.worldgen.WorldGenerator;

public class ProxyCommon {

    public void registerItem(Item item) {
        // Item registration is handled by Forestry's registry system.
    }

    public void registerBlock(Block block) {
        // Block registration is handled by Forestry's registry system.
    }

    public void registerTickHandlers() {
        TickHandlerCoreServer tickHandlerCoreServer =
                new TickHandlerCoreServer();
        MinecraftForge.EVENT_BUS.register(tickHandlerCoreServer);

        MultiblockServerTickHandler multiblockServerTickHandler =
                new MultiblockServerTickHandler();
        MinecraftForge.EVENT_BUS.register(multiblockServerTickHandler);
    }

    public void registerEventHandlers() {
    }

    public File getForestryRoot() {
        return new File(".");
    }

    public double getBlockReachDistance(Player player) {
        return 4.0D;
    }
}
