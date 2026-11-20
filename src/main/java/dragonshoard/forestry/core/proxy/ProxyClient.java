
package dragonshoard.forestry.core.proxy;

import java.io.File;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.MinecraftForge;

import dragonshoard.forestry.core.ClimateHandlerClient;
import dragonshoard.forestry.core.TickHandlerCoreClient;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.models.ModelManager;
import dragonshoard.forestry.core.multiblock.MultiblockClientTickHandler;
import dragonshoard.forestry.core.multiblock.MultiblockEventHandlerClient;
import dragonshoard.forestry.core.render.TextureManagerForestry;
import dragonshoard.forestry.core.worldgen.WorldGenerator;
import dragonshoard.forestry.storage.items.ItemBackpack;

@SuppressWarnings("unused")
@OnlyIn(Dist.CLIENT)
public class ProxyClient extends ProxyCommon {

	@Override
	public void registerTickHandlers() {
	    super.registerTickHandlers();

	    MinecraftForge.EVENT_BUS.register(new TickHandlerCoreClient());
	    MinecraftForge.EVENT_BUS.register(new MultiblockClientTickHandler());
	}

    @Override
    public void registerEventHandlers() {
        MinecraftForge.EVENT_BUS.register(new MultiblockEventHandlerClient());
        MinecraftForge.EVENT_BUS.register(new ClimateHandlerClient());
    }

    @Override
    public void registerBlock(Block block) {
        ModelManager.getInstance().registerBlockClient(block);
        TextureManagerForestry.getInstance().registerBlock(block);
    }

    @Override
    public void registerItem(Item item) {
        ModelManager.getInstance().registerItemClient(item);
        TextureManagerForestry.getInstance().registerItem(item);

        if (item instanceof ItemBackpack) {
            ItemProperties.register(
                    item,
                    new ResourceLocation(Constants.MOD_ID, "backpack_mode"),
                    (stack, level, entity, seed) ->
                            ItemBackpack.getMode(stack).ordinal()
            );
        }
    }

    @Override
    public File getForestryRoot() {
        return Minecraft.getInstance().gameDirectory;
    }

    @Override
    public double getBlockReachDistance(Player player) {
        Minecraft minecraft = Minecraft.getInstance();

        if (player instanceof LocalPlayer && minecraft.gameMode != null) {
            return minecraft.gameMode.getPickRange();
        }

        return 4.0D;
    }
}
