
package dragonshoard.binnie.extratrees.proxy;

import dragonshoard.forestry.core.models.BlockModelEntry;
import dragonshoard.forestry.core.models.ModelManager;

import dragonshoard.binnie.extratrees.blocks.BlockETDecorativeLeaves;
import dragonshoard.binnie.extratrees.blocks.BlockETDefaultLeaves;
import dragonshoard.binnie.extratrees.blocks.BlockETDefaultLeavesFruit;
import dragonshoard.binnie.extratrees.blocks.wood.BlockETSlab;
import dragonshoard.binnie.extratrees.models.ModelDefaultETLeaves;
import dragonshoard.binnie.extratrees.models.ModelDefaultETLeavesFruit;
import dragonshoard.binnie.extratrees.models.ModelETDecorativeLeaves;
import dragonshoard.binnie.extratrees.modules.ModuleWood;

import dragonshoard.forestry.arboriculture.proxy.ProxyArboricultureClient;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ProxyClient extends Proxy implements IExtraTreeProxy {

    private static final ModelManager MODEL_MANAGER =
            ModelManager.getInstance();

    public static ModelManager getModelManager() {
        return MODEL_MANAGER;
    }

    @Override
    public void init() {
        // Client initialization is handled by the shared Forestry proxy.
    }

    @Override
    public void setCustomStateMapper(String name, Block block) {
        /*
         * The old StateMapperBase system has been removed.
         * Custom block-state model mappings are now defined in blockstate JSON.
         */
    }

    @Override
    public Item registerItem(Item item) {
        MODEL_MANAGER.registerItemClient(item);
        return super.registerItem(item);
    }

    @Override
    public Block registerBlock(Block block) {
        MODEL_MANAGER.registerBlockClient(block);
        return super.registerBlock(block);
    }

    private static void registerBlockModel(
            Block block,
            BakedModel model
    ) {
    	ResourceLocation blockLocation = BuiltInRegistries.BLOCK.getKey(block);

        if (blockLocation == null) {
            throw new IllegalStateException(
                    "Cannot register a model for an unregistered block: "
                            + block
            );
        }

        ModelResourceLocation itemLocation =
                new ModelResourceLocation(
                        blockLocation,
                        "inventory"
                );

        BlockModelEntry entry = new BlockModelEntry(
                blockLocation,
                itemLocation,
                model,
                block
        );

        ModelManager.registerCustomBlockModel(entry);
    }

    @Override
    public void registerModels() {
    	
    	

        // Decorative leaves
        for (BlockETDecorativeLeaves leaves : ModuleWood.leavesDecorative) {
            registerBlockModel(
                    leaves,
                    new ModelETDecorativeLeaves()
            );
        }

        // Default leaves
        for (BlockETDefaultLeaves leaves : ModuleWood.leavesDefault) {
            registerBlockModel(
                    leaves,
                    new ModelDefaultETLeaves()
            );
        }

        // Default leaves with fruit
        for (BlockETDefaultLeavesFruit leaves : ModuleWood.leavesDefaultFruit) {
            registerBlockModel(
                    leaves,
                    new ModelDefaultETLeavesFruit()
            );
        }

        ProxyArboricultureClient arboricultureProxy =
                new ProxyArboricultureClient();

        for (BlockETSlab slab : ModuleWood.slabsDouble) {
            arboricultureProxy.registerWoodModel(slab, true);
        }

        for (BlockETSlab slab : ModuleWood.slabsDoubleFireproof) {
            arboricultureProxy.registerWoodModel(slab, true);
        }

        MODEL_MANAGER.registerModels();
    }

    @Override
    public void registerItemAndBlockColors() {
        MODEL_MANAGER.registerItemAndBlockColors();
    }
    
    
}
