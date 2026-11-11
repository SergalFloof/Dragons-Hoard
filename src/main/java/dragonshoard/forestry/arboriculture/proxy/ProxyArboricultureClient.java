
package forestry.arboriculture.proxy;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.level.FoliageColor;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.client.resources.model.ModelResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import forestry.api.arboriculture.IWoodItemMeshDefinition;
import forestry.api.arboriculture.IWoodStateMapper;

import forestry.arboriculture.IWoodTyped;
import forestry.arboriculture.blocks.BlockDecorativeLeaves;
import forestry.arboriculture.blocks.BlockDefaultLeaves;
import forestry.arboriculture.blocks.BlockDefaultLeavesFruit;
import forestry.arboriculture.blocks.BlockArbSlab;

import forestry.arboriculture.models.ModelDecorativeLeaves;
import forestry.arboriculture.models.ModelDefaultLeaves;
import forestry.arboriculture.models.ModelDefaultLeavesFruit;
import forestry.arboriculture.models.ModelLeaves;

import forestry.core.models.BlockModelEntry;
import forestry.core.models.ModelManager;
import forestry.core.models.WoodModelEntry;

import forestry.registration.BlockRegistration;

@OnlyIn(Dist.CLIENT)
public class ProxyArboricultureClient extends ProxyArboriculture {

    private static final Set<WoodModelEntry<?>> woodModelEntries =
            new HashSet<>();

    private static final Map<IWoodTyped, IWoodStateMapper> stateMappers =
            new HashMap<>();

    private static final Map<Item, IWoodItemMeshDefinition> shapers =
            new HashMap<>();

    @Override
    public void initializeModels() {

        // Forestry leaves use cutout rendering for their transparent textures.
        ItemBlockRenderTypes.setRenderLayer(
                BlockRegistration.LEAVES.get(),
                RenderType.cutoutMipped()
        );
        BlockRegistration.LEAVES_DEFAULT.forEach(block ->
                ItemBlockRenderTypes.setRenderLayer(
                        block.get(), RenderType.cutoutMipped()
                )
        );
        BlockRegistration.LEAVES_DEFAULT_FRUIT.forEach(block ->
                ItemBlockRenderTypes.setRenderLayer(
                        block.get(), RenderType.cutoutMipped()
                )
        );
        BlockRegistration.LEAVES_DECORATIVE.forEach(block ->
                ItemBlockRenderTypes.setRenderLayer(
                        block.get(), RenderType.cutoutMipped()
                )
        );

        // Forestry leaves
        BlockModelEntry leavesEntry = new BlockModelEntry(
                new net.minecraft.resources.ResourceLocation(
                        "forestry", "leaves"),
                new ModelResourceLocation(
                        new net.minecraft.resources.ResourceLocation(
                                "forestry", "leaves"),
                        "inventory"
                ),
                new ModelLeaves(),
                BlockRegistration.LEAVES.get()
        );

        ModelManager.getInstance().registerCustomBlockModel(leavesEntry);

        // Decorative leaves
        for (var leavesObject : BlockRegistration.LEAVES_DECORATIVE) {
            BlockDecorativeLeaves leaves = leavesObject.get();

            String path = "leaves.decorative." + leaves.getBlockNumber();

            registerLeavesModel(
                    path,
                    leaves,
                    new ModelDecorativeLeaves()
            );
        }

        // Default leaves
        for (var leavesObject : BlockRegistration.LEAVES_DEFAULT) {
            BlockDefaultLeaves leaves = leavesObject.get();

            String path = "leaves.default." + leaves.getBlockNumber();

            registerLeavesModel(
                    path,
                    leaves,
                    new ModelDefaultLeaves()
            );
        }

        // Default fruit leaves
        for (var leavesObject : BlockRegistration.LEAVES_DEFAULT_FRUIT) {
            BlockDefaultLeavesFruit leaves = leavesObject.get();

            String path = "leaves.default.fruit." + leaves.getBlockNumber();

            registerLeavesModel(
                    path,
                    leaves,
                    new ModelDefaultLeavesFruit()
            );
        }

        // Double slabs need their wood models registered.
        for (var slabObject : BlockRegistration.SLABS_DOUBLE) {
            registerWoodModel(slabObject.get(), true);
        }

        for (var slabObject : BlockRegistration.SLABS_DOUBLE_FIREPROOF) {
            registerWoodModel(slabObject.get(), true);
        }
    }

    private void registerLeavesModel(
            String path,
            Block block,
            net.minecraft.client.resources.model.BakedModel model) {

        net.minecraft.resources.ResourceLocation location =
                new net.minecraft.resources.ResourceLocation(
                        "forestry", path
                );

        // Multipart blockstates reference a model ResourceLocation directly,
        // not a ModelResourceLocation with a #normal variant.
        net.minecraft.resources.ResourceLocation blockModelLocation = location;

        // Blockstate JSON uses the dotted custom model path above, but the
        // inventory model is looked up by the registered block-item ID,
        // whose path uses underscores (for example leaves_default_0).
        net.minecraft.resources.ResourceLocation itemLocation =
                BuiltInRegistries.ITEM.getKey(block.asItem());

        ModelResourceLocation itemModelLocation =
                new ModelResourceLocation(itemLocation, "inventory");

        BlockModelEntry entry = new BlockModelEntry(
                blockModelLocation,
                itemModelLocation,
                model,
                block
        );

        ModelManager.getInstance().registerCustomBlockModel(entry);
    }

    public static void registerWoodMeshDefinition(
            Item item,
            IWoodItemMeshDefinition definition) {

        shapers.put(item, definition);
    }

    public static void registerWoodStateMapper(
            Block block,
            IWoodStateMapper stateMapper) {

        if (block instanceof IWoodTyped woodTyped) {
            stateMappers.put(woodTyped, stateMapper);
        }
    }

    @Override
    public <T extends Block & IWoodTyped> void registerWoodModel(
            T woodTyped,
            boolean withVariants) {

        woodModelEntries.add(
                new WoodModelEntry<>(woodTyped, withVariants)
        );
    }

    @Override
    public int getFoliageColorBasic() {
        return FoliageColor.getDefaultColor();
    }

    @Override
    public int getFoliageColorBirch() {
        return FoliageColor.getBirchColor();
    }

    @Override
    public int getFoliageColorPine() {
        return FoliageColor.getEvergreenColor();
    }
}
