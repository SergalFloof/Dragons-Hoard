
package dragonshoard.forestry.core.models;

import com.google.common.base.Preconditions;
import com.mojang.logging.LogUtils;

import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import org.slf4j.Logger;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.ISpriteRegister;
import dragonshoard.forestry.api.core.IStateMapperRegister;
import dragonshoard.forestry.arboriculture.models.WoodModelBaker;
import dragonshoard.forestry.botany.blocks.BlockPlant;
import dragonshoard.forestry.botany.blocks.BlockSoil;
import dragonshoard.forestry.botany.items.ItemFlowerGE;
import dragonshoard.forestry.botany.models.StateMapperFlower;
import dragonshoard.forestry.core.blocks.IColoredBlock;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.debug.BotanyModelDebug;
import dragonshoard.forestry.core.debug.ModelPathDiagnostics;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;

@OnlyIn(Dist.CLIENT)
public class ModelManager implements IModelManager {

    private static final ModelManager INSTANCE = new ModelManager();
    private static final Logger LOGGER = LogUtils.getLogger();

    /*
     * Shared model registrations.
     *
     * These are static because both Forestry and the integrated
     * Binnie modules register models through this manager.
     */
    private static final List<BlockModelEntry> customBlockModels =
            new CopyOnWriteArrayList<>();

    private static final List<ISpriteRegister> spriteRegisters =
            new ArrayList<>();

    @Nullable
    private static ModelState defaultFenceState;

    private final Set<IItemModelProvider> itemModelProviders =
            new HashSet<>();

    private final Set<IItemModelRegister> itemModelRegisters =
            new HashSet<>();

    private final Set<IStateMapperRegister> stateMapperRegisters =
            new HashSet<>();

    private final Set<IColoredBlock> blockColorList =
            new HashSet<>();

    private final Set<IColoredItem> itemColorList =
            new HashSet<>();

    private final List<ModelEntry> customModels =
            new CopyOnWriteArrayList<>();

    static {
        ForestryAPI.modelManager = INSTANCE;
    }

    private ModelManager() {
        BotanyModelDebug.initialize();
        BotanyModelDebug.log("Botany model manager initialized.");
    }

    public static ModelManager getInstance() {
        return INSTANCE;
    }

    @Nullable
    public static ModelState getDefaultFenceState() {
        return defaultFenceState;
    }

    public static void reloadSprites() {
        for (ISpriteRegister register : spriteRegisters) {
            register.registerSprites(ForestryAPI.textureManager);
        }
    }

    @Override
    public void registerItemModel(
            Item item,
            int meta,
            String identifier
    ) {
    	registerItemModel(item, meta, Constants.ASSETS, identifier);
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
        ResourceLocation location =
                BuiltInRegistries.ITEM.getKey(item);

        Preconditions.checkNotNull(location);

        registerItemModel(
                item,
                meta,
                Constants.ASSETS,
                location.getPath()
        );
    }

    @Override
    public void registerItemModel(
            Item item,
            ItemModelShaper definition
    ) {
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
        ResourceLocation location =
                BuiltInRegistries.ITEM.getKey(item);

        Preconditions.checkNotNull(location);

        return getModelLocation(location.getPath());
    }

    @Override
    public ModelResourceLocation getModelLocation(String identifier) {
        return getModelLocation(Constants.ASSETS, identifier);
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
    	ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);

    	ModelPathDiagnostics.logMessage(
    	        "BLOCK CLIENT REGISTRATION: "
    	        + blockId
    	        + " | CLASS: "
    	        + block.getClass().getName()
    	        + " | STATE MAPPER: "
    	        + (block instanceof IStateMapperRegister)
    	);
        if (block instanceof IItemModelProvider provider) {
            itemModelProviders.add(provider);
        }

        if (block instanceof IItemModelRegister register) {
            itemModelRegisters.add(register);
        }

        if (block instanceof IStateMapperRegister register) {
            stateMapperRegisters.add(register);
        }

        if (block instanceof IColoredBlock coloredBlock) {
            blockColorList.add(coloredBlock);
        }

        if (block instanceof ISpriteRegister register) {
            spriteRegisters.add(register);
        }
    }

    public void registerItemClient(Item item) {
        if (item instanceof IItemModelProvider provider) {
            itemModelProviders.add(provider);
        }

        if (item instanceof IItemModelRegister register) {
            itemModelRegisters.add(register);
        }

        if (item instanceof IColoredItem coloredItem) {
            itemColorList.add(coloredItem);
        }

        if (item instanceof ISpriteRegister register) {
            spriteRegisters.add(register);
        }
    }

    public void registerModels() {
        for (IItemModelProvider provider : itemModelProviders) {
            Item item = getRegisteredItem(provider);

            if (item != null && item != Items.AIR) {
                provider.registerModel(item, this);
            }
        }

        for (IItemModelRegister register : itemModelRegisters) {
            Item item = getRegisteredItem(register);

            if (item != null && item != Items.AIR) {
                register.registerModel(item, this);
            }
        }

        for (IStateMapperRegister register : stateMapperRegisters) {
            if (register instanceof Block block) {
                ModelPathDiagnostics.logMessage(
                        "STATE MAPPER CALLED: "
                        + BuiltInRegistries.BLOCK.getKey(block)
                        + " | CLASS: "
                        + block.getClass().getName()
                );
            }

            register.registerStateMapper();
        }
    }

    @Nullable
    private static Item getRegisteredItem(Object register) {
        if (register instanceof Block block) {
            return block.asItem();
        }

        if (register instanceof Item item) {
            return item;
        }

        return null;
    }

    public void registerBlockColors(
            RegisterColorHandlersEvent.Block event
    ) {
        for (IColoredBlock coloredBlock : blockColorList) {
            if (coloredBlock instanceof Block block) {
                event.register(
                        ColoredBlockBlockColor.INSTANCE,
                        block
                );
            }
        }
    }

    public void registerItemColors(
            RegisterColorHandlersEvent.Item event
    ) {
        event.register(
                new net.minecraftforge.client.model.DynamicFluidContainerModel.Colors(),
                ItemRegistration.DRINK.get()
        );

        for (IColoredItem coloredItem : itemColorList) {
            if (coloredItem instanceof Item item) {
                event.register(
                        ColoredItemItemColor.INSTANCE,
                        item
                );
            }
        }
    }

    /*
     * Static so existing Binnie registration call sites can be
     * redirected to this manager without needing a second registry.
     * Calling this through getInstance() also remains valid.
     */
    public static void registerCustomBlockModel(BlockModelEntry entry) {
        customBlockModels.add(entry);

        ModelPathDiagnostics.logMessage(
                "CUSTOM MODEL QUEUED: "
                + entry.blockModelLocation
                + " | ITEM MODEL: "
                + entry.itemModelLocation
                + " | MODEL CLASS: "
                + entry.model.getClass().getName()
        );
    }

    public void registerCustomModel(ModelEntry entry) {
        customModels.add(entry);
    }

    private void registerFlowerStateModels(
            Map<ResourceLocation, BakedModel> models
    ) {
        Block block = BlockRegistration.BOTANY_FLOWER.get();
        StateMapperFlower mapper = new StateMapperFlower();

        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            ModelResourceLocation mappedLocation =
                    mapper.getModelResourceLocation(state);

            BakedModel model = models.get(mappedLocation);

            if (model == null) {
                LOGGER.error(
                        "Missing flower model: {} for state {}",
                        mappedLocation,
                        state
                );
                continue;
            }

            ModelResourceLocation actualLocation =
                    BlockModelShaper.stateToModelLocation(state);

            models.put(actualLocation, model);
        }
    }

    public void onBakeModels(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        registerFlowerStateModels(models);

        BotanyModelDebug.log("========== MODEL BAKE EVENT STARTED ==========");
        BotanyModelDebug.log("Registered item model entries: "
                + itemModelRegisters.size());

        for (Object register : itemModelRegisters) {
            BotanyModelDebug.log(
                    "Registered entry: "
                    + register.getClass().getName()
                    + " | Is BlockSoil: " + (register instanceof BlockSoil)
                    + " | Is BlockPlant: " + (register instanceof BlockPlant)
            );
        }

        for (BlockModelEntry entry : customBlockModels) {
        	ModelPathDiagnostics.logMessage(
        	        "CUSTOM MODEL BAKE STARTED: "
        	        + entry.blockModelLocation
        	        + " | ITEM MODEL: "
        	        + entry.itemModelLocation
        	        + " | MODEL CLASS: "
        	        + entry.model.getClass().getName()
        	);
            if (entry.addStateMapper) {
                for (BlockState state :
                        entry.block.getStateDefinition().getPossibleStates()) {
                	ModelPathDiagnostics.logMessage(
                	        "CUSTOM MODEL BAKE INSERTED: "
                	        + entry.blockModelLocation
                	        + " | BLOCK MODEL PRESENT: "
                	        + models.containsKey(entry.blockModelLocation)
                	        + " | ITEM MODEL PRESENT: "
                	        + (entry.itemModelLocation != null
                	                && models.containsKey(entry.itemModelLocation))
                	);
                    models.put(
                    		
                            BlockModelShaper.stateToModelLocation(state),
                            entry.model
                    );
                }
            } else {
                models.put(entry.blockModelLocation, entry.model);
            }

            models.put(entry.blockModelLocation, entry.model);

            if (entry.itemModelLocation != null) {
                models.put(entry.itemModelLocation, entry.model);
            }
        }
        
        for (ModelEntry entry : customModels) {
            models.put(entry.modelLocation, entry.model);
        }
        
     // Botany item model selectors.
        for (Object register : itemModelRegisters) {
        	if (!(register instanceof BlockSoil)
        	        && !(register instanceof BlockPlant)
        	        && !(register instanceof ItemFlowerGE)) {
        	    continue;
        	}

            Item item = getRegisteredItem(register);

            if (item == null || item == Items.AIR) {
                continue;
            }

            ResourceLocation itemKey = BuiltInRegistries.ITEM.getKey(item);

            if (itemKey == null) {
                continue;
            }

            ModelResourceLocation rootLocation =
                    new ModelResourceLocation(itemKey, "inventory");


BakedModel baseModel = models.get(rootLocation);

BotanyModelDebug.log(
        "Root lookup: item=" + itemKey
        + " | requested=" + rootLocation
        + " | found=" + (baseModel != null)
);

if (baseModel == null) {
    BotanyModelDebug.log(
            "ERROR: Cannot install variant selector for "
            + itemKey + " because its root model is missing."
    );
    continue;
}


            models.put(
                    rootLocation,
                    new BotanyItemModel(baseModel, models)
            );
        }
        
        WoodModelBaker.bakeModels(event);

        defaultFenceState = BlockModelRotation.X0_Y0;
        
    }

    public void registerItemAndBlockColors() {
        // Color handlers are registered through Forge's color events.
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
                return coloredItem.getColorFromItemstack(
                        stack,
                        tintIndex
                );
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
