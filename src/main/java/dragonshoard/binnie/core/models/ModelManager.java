package dragonshoard.binnie.core.models;

import com.google.common.base.Preconditions;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.ISpriteRegister;
import dragonshoard.forestry.api.core.IStateMapperRegister;
import dragonshoard.forestry.core.blocks.IColoredBlock;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.models.BlockModelEntry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.ModelResourceLocation;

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

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@OnlyIn(Dist.CLIENT)
public class ModelManager implements IModelManager {

    private static final List<BlockModelEntry> customBlockModels =
            new ArrayList<>();

    private static final List<ISpriteRegister> spriteRegisters =
            new ArrayList<>();

    @Nullable
    private static ModelState defaultFenceState;

    private final String modID;

    private final Set<IItemModelRegister> itemModelRegisters =
            new HashSet<>();

    private final Set<IStateMapperRegister> stateMapperRegisters =
            new HashSet<>();

    private final Set<IColoredBlock> blockColorList =
            new HashSet<>();

    private final Set<IColoredItem> itemColorList =
            new HashSet<>();

    public ModelManager(String modID) {
        this.modID = modID;
    }

    @Nullable
    public static ModelState getDefaultFenceState() {
        return defaultFenceState;
    }

    public static void reloadSprites() {
        for (ISpriteRegister register : spriteRegisters) {
            if (register != null) {
                register.registerSprites(ForestryAPI.textureManager);
            }
        }
    }

    /**
     * Registers Binnie's custom baked block models.
     *
     * This is called during Forge's model baking modification event.
     */
    public static void registerCustomModels(
            ModelEvent.ModifyBakingResult event
    ) {
        var models = event.getModels();

        for (BlockModelEntry entry : customBlockModels) {

            /*
             * When a custom state mapper is used, replace the baked
             * model for every possible state of the block.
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
                models.put(
                        entry.blockModelLocation,
                        entry.model
                );
            }

            // Keep the explicitly registered model location available.
            models.put(
                    entry.blockModelLocation,
                    entry.model
            );

            if (entry.itemModelLocation != null) {
                models.put(
                        entry.itemModelLocation,
                        entry.model
                );
            }
        }

        /*
         * The old Forge model-state merging API was removed.
         * BlockModelRotation is the modern ModelState implementation.
         */
        defaultFenceState = BlockModelRotation.X0_Y0;
    }

    public static void registerCustomBlockModel(
            BlockModelEntry entry
    ) {
        customBlockModels.add(entry);
    }

    @Override
    public void registerItemModel(
            Item item,
            int meta,
            String identifier
    ) {
        registerItemModel(
                item,
                meta,
                modID,
                identifier
        );
    }

    @Override
    public void registerItemModel(
            Item item,
            int meta,
            String namespace,
            String identifier
    ) {
        ResourceLocation location =
                new ResourceLocation(namespace, identifier);

        ModelResourceLocation modelLocation =
                new ModelResourceLocation(location, "inventory");

        getItemModelShaper().register(item, modelLocation);
    }

    @Override
    public void registerItemModel(
            Item item,
            int meta
    ) {
        ResourceLocation registryName =
                BuiltInRegistries.ITEM.getKey(item);

        Preconditions.checkNotNull(registryName);

        registerItemModel(
                item,
                meta,
                registryName.getNamespace(),
                registryName.getPath()
        );
    }

    /**
     * The old ItemMeshDefinition API has no direct equivalent in
     * Minecraft 1.20.1. Items needing stack-dependent models must
     * use the modern item model/property system.
     */
    @Override
    public void registerItemModel(
            Item item,
            ItemModelShaper definition
    ) {
        throw new UnsupportedOperationException(
                "ItemModelShaper definitions cannot be registered here. "
                + "Use the modern item model/property system."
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
    public ModelResourceLocation getModelLocation(
            String identifier
    ) {
        return getModelLocation(modID, identifier);
    }

    @Override
    public ModelResourceLocation getModelLocation(
            String namespace,
            String identifier
    ) {
        ResourceLocation location =
                new ResourceLocation(namespace, identifier);

        return new ModelResourceLocation(
                location,
                "inventory"
        );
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

        if (block instanceof ISpriteRegister register) {
            spriteRegisters.add(register);
        }
    }

    public void registerItemClient(Item item) {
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
        for (IItemModelRegister register : itemModelRegisters) {
            Item item = null;

            if (register instanceof Block block) {
                item = block.asItem();
            } else if (register instanceof Item registeredItem) {
                item = registeredItem;
            }

            if (item != null && item != Items.AIR) {
                register.registerModel(item, this);
            }
        }

        for (IStateMapperRegister register : stateMapperRegisters) {
            register.registerStateMapper();
        }
    }

    /**
     * Registers block color handlers using Forge's modern event API.
     */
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

    /**
     * Registers item color handlers using Forge's modern event API.
     */
    public void registerItemColors(
            RegisterColorHandlersEvent.Item event
    ) {
        for (IColoredItem coloredItem : itemColorList) {
            if (coloredItem instanceof Item item) {
                event.register(
                        ColoredItemItemColor.INSTANCE,
                        item
                );
            }
        }
    }

    /**
     * Compatibility entry point for the existing proxy interface.
     *
     * The actual registrations are handled by the Forge color events.
     */
    public void registerItemAndBlockColors() {
        // Color registration is performed by registerBlockColors
        // and registerItemColors when Forge fires their events.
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

            if (block instanceof IColoredBlock coloredBlock) {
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