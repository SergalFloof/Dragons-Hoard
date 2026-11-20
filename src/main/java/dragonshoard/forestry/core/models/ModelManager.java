
package dragonshoard.forestry.core.models;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.IStateMapperRegister;
import dragonshoard.forestry.core.blocks.IColoredBlock;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.IColoredItem;

@OnlyIn(Dist.CLIENT)
public class ModelManager implements IModelManager {

    private static final ModelManager INSTANCE = new ModelManager();
    private final Set<IItemModelProvider> itemModelProviders = new HashSet<>();

    /* CUSTOM MODELS */
    private final List<BlockModelEntry> customBlockModels = new ArrayList<>();
    private final List<ModelEntry> customModels = new ArrayList<>();

    /* ITEM AND BLOCK REGISTERS */
    private final Set<IItemModelRegister> itemModelRegisters = new HashSet<>();
    private final Set<IStateMapperRegister> stateMapperRegisters = new HashSet<>();
    private final Set<IColoredBlock> blockColorList = new HashSet<>();
    private final Set<IColoredItem> itemColorList = new HashSet<>();

    static {
        ForestryAPI.modelManager = INSTANCE;
    }

    private ModelManager() {
    }

    public static ModelManager getInstance() {
        return INSTANCE;
    }

    @Override
    public void registerItemModel(Item item, int meta, String identifier) {
        registerItemModel(item, meta, Constants.MOD_ID, identifier);
    }

    @Override
    public void registerItemModel(
            Item item,
            int meta,
            String modID,
            String identifier
    ) {
        ResourceLocation location =
        		new ResourceLocation(modID, identifier);

        ModelResourceLocation modelLocation =
                new ModelResourceLocation(location, "inventory");

        getItemModelShaper().register(item, modelLocation);
    }

    @Override
    public void registerItemModel(Item item, int meta) {
        ResourceLocation registryName =
                BuiltInRegistries.ITEM.getKey(item);

        Preconditions.checkNotNull(registryName);

        registerItemModel(item, meta, registryName.getNamespace(),
                registryName.getPath());
    }

    @Override
    public void registerItemModel(Item item, ItemModelShaper definition) {
        // The old ItemMeshDefinition API has no direct equivalent.
        // ItemModelShaper is managed by Minecraft in 1.20.1.
        throw new UnsupportedOperationException(
                "Register item models using registerItemModel(Item, int, String)"
        );
    }

    private static ItemModelShaper getItemModelShaper() {
        return Minecraft.getInstance()
                .getItemRenderer()
                .getItemModelShaper();
    }

    @Override
    public ModelResourceLocation getModelLocation(Item item) {
        ResourceLocation location = BuiltInRegistries.ITEM.getKey(item);
        Preconditions.checkNotNull(location);
        return getModelLocation(location.getPath());
    }

    @Override
    public ModelResourceLocation getModelLocation(String identifier) {
        return getModelLocation(Constants.MOD_ID, identifier);
    }

    @Override
    public ModelResourceLocation getModelLocation(
            String modID,
            String identifier
    ) {
        ResourceLocation location =
        		new ResourceLocation(modID, identifier);

        return new ModelResourceLocation(location, "inventory");
    }

    public void registerBlockClient(Block block) {
        if (block instanceof IItemModelRegister register) {
            itemModelRegisters.add(register);
        }

        if (block instanceof IStateMapperRegister register) {
            stateMapperRegisters.add(register);
        }

        if (block instanceof IColoredBlock coloredBlock) {
            blockColorList.add(coloredBlock);
        }
        if (block instanceof IItemModelProvider provider) {
            itemModelProviders.add(provider);
        }
    }

    public void registerItemClient(Item item) {
        if (item instanceof IItemModelRegister register) {
            itemModelRegisters.add(register);
        }

        if (item instanceof IColoredItem coloredItem) {
            itemColorList.add(coloredItem);
        }
        if (item instanceof IItemModelProvider provider) {
            itemModelProviders.add(provider);
        }
    }

    public void registerModels() {
        for (IItemModelRegister register : itemModelRegisters) {
            Item item = null;

            if (register instanceof Block block) {
                item = block.asItem();
            } else if (register instanceof Item registeredItem) {
                item = registeredItem;
            }

            if (item != null && item != net.minecraft.world.item.Items.AIR) {
                register.registerModel(item, this);
            }
        }

        for (IStateMapperRegister register : stateMapperRegisters) {
            register.registerStateMapper();
        }
        for (IItemModelProvider provider : itemModelProviders) {
            Item item = null;

            if (provider instanceof Block block) {
                item = block.asItem();
            } else if (provider instanceof Item registeredItem) {
                item = registeredItem;
            }

            if (item != null && item != net.minecraft.world.item.Items.AIR) {
                provider.registerModel(item, this);
            }
        }
    }

    public void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        for (IColoredBlock coloredBlock : blockColorList) {
            if (coloredBlock instanceof Block block) {
                event.register(
                        ColoredBlockBlockColor.INSTANCE,
                        block
                );
            }
        }
    }

    public void registerItemColors(RegisterColorHandlersEvent.Item event) {
        for (IColoredItem coloredItem : itemColorList) {
            if (coloredItem instanceof Item item) {
                event.register(
                        ColoredItemItemColor.INSTANCE,
                        item
                );
            }
        }
    }

    public void registerCustomBlockModel(BlockModelEntry entry) {
        customBlockModels.add(entry);
    }

    public void registerCustomModel(ModelEntry entry) {
        customModels.add(entry);
    }

    public void onBakeModels(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();

        for (BlockModelEntry entry : customBlockModels) {
            /*
             * Replacing only the custom model resource location is too late
             * for blockstates that have already baked their multipart/variant
             * model references. Replace the baked model registered for every
             * state of the block as well, before BlockModelShaper caches them.
             */
            if (entry.addStateMapper) {
                for (BlockState state :
                        entry.block.getStateDefinition().getPossibleStates()) {
                    models.put(
                            BlockModelShaper.stateToModelLocation(state),
                            entry.model
                    );
                }
            } else {
                models.put(entry.blockModelLocation, entry.model);
            }

            // Keep the custom model location available for other model refs.
            models.put(entry.blockModelLocation, entry.model);

            if (entry.itemModelLocation != null) {
                models.put(entry.itemModelLocation, entry.model);
            }
        }

        for (ModelEntry entry : customModels) {
            models.put(entry.modelLocation, entry.model);
        }
    }

    private static class ColoredItemItemColor implements ItemColor {

        private static final ColoredItemItemColor INSTANCE =
                new ColoredItemItemColor();

        private ColoredItemItemColor() {
        }

        @Override
        public int getColor(ItemStack stack, int tintIndex) {
            Item item = stack.getItem();

            if (item instanceof IColoredItem coloredItem) {
                return coloredItem.getColorFromItemstack(stack, tintIndex);
            }

            return 0xFFFFFF;
        }
    }

    private static class ColoredBlockBlockColor implements BlockColor {

        private static final ColoredBlockBlockColor INSTANCE =
                new ColoredBlockBlockColor();

        private ColoredBlockBlockColor() {
        }

        @Override
        public int getColor(
                BlockState state,
                @Nullable BlockAndTintGetter level,
                @Nullable BlockPos pos,
                int tintIndex
        ) {
            Block block = state.getBlock();

            if (block instanceof IColoredBlock coloredBlock
                    && level != null
                    && pos != null) {
                return coloredBlock.colorMultiplier(
                        state,
                        level,
                        pos,
                        tintIndex
                );
            }

            return 0xFFFFFF;
        }
    }
}