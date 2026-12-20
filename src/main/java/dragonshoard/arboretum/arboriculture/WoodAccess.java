package dragonshoard.arboretum.arboriculture;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;
import dragonshoard.arboretum.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.arboretum.api.arboriculture.IWoodAccess;
import dragonshoard.arboretum.api.arboriculture.IWoodType;
import dragonshoard.arboretum.api.arboriculture.WoodBlockKind;
import dragonshoard.arboretum.arboriculture.blocks.BlockShrubLog;
import dragonshoard.arboretum.registration.BlockRegistration;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.RegistryObject;

public class WoodAccess implements IWoodAccess {

    @Nullable
    private static WoodAccess INSTANCE;
    
    //private boolean forestryBlocksRegistered;

    public static WoodAccess getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new WoodAccess();
        }
        return INSTANCE;
    }

    private final Map<WoodBlockKind, WoodMap> woodMaps =
            new EnumMap<>(WoodBlockKind.class);

    private final List<IWoodType> registeredWoodTypes = new ArrayList<>();

    private WoodAccess() {
        for (WoodBlockKind kind : WoodBlockKind.values()) {
            woodMaps.put(kind, new WoodMap(kind));
        }

        registerVanilla();
    }

    /**
     * Registers Forestry's modern deferred block registrations.
     *
     * The double-slab blocks are deliberately excluded. The single-slab
     * registrations are the item and block representation used by the
     * wood-access API.
     */
    public void registerForestryBlocks() {
        registerVariantBlocks(BlockRegistration.LOGS, WoodBlockKind.LOG);
        registerVariantBlocks(BlockRegistration.LOGS_FIREPROOF, WoodBlockKind.LOG);
        registerVariantBlocks(BlockRegistration.LOGS_VANILLA_FIREPROOF, WoodBlockKind.LOG);

        registerVariantBlocks(BlockRegistration.PLANKS, WoodBlockKind.PLANKS);
        registerVariantBlocks(BlockRegistration.PLANKS_FIREPROOF, WoodBlockKind.PLANKS);
        registerVariantBlocks(BlockRegistration.PLANKS_VANILLA_FIREPROOF, WoodBlockKind.PLANKS);

        registerVariantBlocks(BlockRegistration.SLABS, WoodBlockKind.SLAB);
        registerVariantBlocks(BlockRegistration.SLABS_FIREPROOF, WoodBlockKind.SLAB);
        registerVariantBlocks(BlockRegistration.SLABS_VANILLA_FIREPROOF, WoodBlockKind.SLAB);

        registerVariantBlocks(BlockRegistration.FENCES, WoodBlockKind.FENCE);
        registerVariantBlocks(BlockRegistration.FENCES_FIREPROOF, WoodBlockKind.FENCE);
        registerVariantBlocks(BlockRegistration.FENCES_VANILLA_FIREPROOF, WoodBlockKind.FENCE);

        registerBlocks(BlockRegistration.FENCE_GATES, WoodBlockKind.FENCE_GATE);
        registerBlocks(BlockRegistration.FENCE_GATES_FIREPROOF, WoodBlockKind.FENCE_GATE);
        registerBlocks(BlockRegistration.FENCE_GATES_VANILLA_FIREPROOF, WoodBlockKind.FENCE_GATE);

        registerBlocks(BlockRegistration.STAIRS, WoodBlockKind.STAIRS);
        registerBlocks(BlockRegistration.STAIRS_FIREPROOF, WoodBlockKind.STAIRS);
        registerBlocks(BlockRegistration.STAIRS_VANILLA_FIREPROOF, WoodBlockKind.STAIRS);

        registerBlocks(BlockRegistration.DOORS, WoodBlockKind.DOOR);
        
        BlockShrubLog shrubLog = BlockRegistration.SHRUB_LOG.get();
        BlockState shrubState = shrubLog.defaultBlockState();

        register(
                EnumForestryWoodType.SHRUB_LOG,
                WoodBlockKind.LOG,
                false,
                shrubState.setValue(BlockShrubLog.FIREPROOF, false),
                new ItemStack(shrubLog)
        );

        register(
                EnumForestryWoodType.SHRUB_LOG,
                WoodBlockKind.LOG,
                true,
                shrubState.setValue(BlockShrubLog.FIREPROOF, true),
                new ItemStack(shrubLog)
        );
    }

    private void registerVariantBlocks(
            List<? extends RegistryObject<? extends Block>> registrations,
            WoodBlockKind kind) {

        for (RegistryObject<? extends Block> registration : registrations) {
            registerVariantBlock(registration.get(), kind);
        }
    }

    private void registerBlocks(
            List<? extends RegistryObject<? extends Block>> registrations,
            WoodBlockKind kind) {

        for (RegistryObject<? extends Block> registration : registrations) {
            registerWithoutVariants(registration.get(), kind);
        }
    }

    /**
     * Registers blocks whose wood type is stored in a block-state property.
     *
     * This replaces the old metadata-based variant registration. It finds
     * the property containing IWoodType values, then creates one block state
     * and item stack for each supported wood type.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void registerVariantBlock(Block block, WoodBlockKind kind) {
        if (!(block instanceof IWoodTyped woodTyped)) {
            return;
        }

        boolean fireproof = woodTyped.isFireproof();
        BlockState defaultState = block.defaultBlockState();

        for (Property<?> property : block.getStateDefinition().getProperties()) {
            if (property.getPossibleValues().isEmpty()) {
                continue;
            }

            Object firstValue = property.getPossibleValues().iterator().next();
            if (!(firstValue instanceof IWoodType)) {
                continue;
            }

            for (Object value : property.getPossibleValues()) {
                if (!(value instanceof IWoodType woodType)) {
                    continue;
                }

                BlockState state = defaultState.setValue(
                        (Property) property,
                        (Comparable) value
                );

                ItemStack stack = new ItemStack(block);
                register(woodType, kind, fireproof, state, stack);
            }

            return;
        }

        // Some wood blocks expose their wood type without a variant property.
        registerWithoutVariants(block, kind);
    }

    /**
     * Registers blocks with one fixed wood type, such as fence gates,
     * stairs, and doors.
     */
    private void registerWithoutVariants(Block block, WoodBlockKind kind) {
        if (!(block instanceof IWoodTyped woodTyped)) {
            return;
        }

        boolean fireproof = woodTyped.isFireproof();
        BlockState state = block.defaultBlockState();
        IWoodType woodType = woodTyped.getWoodType(0);
        ItemStack stack = new ItemStack(block);

        register(woodType, kind, fireproof, state, stack);
    }

    private void registerVanilla() {
        registerVanillaLogs();
        registerVanillaPlanksAndSlabs();
        registerVanillaFences();
        registerVanillaFenceGates();
        registerVanillaStairs();
        registerVanillaDoors();
    }

    private void registerVanillaLogs() {
        registerVanillaBlock(
                EnumVanillaWoodType.OAK,
                WoodBlockKind.LOG,
                Blocks.OAK_LOG
        );
        registerVanillaBlock(
                EnumVanillaWoodType.SPRUCE,
                WoodBlockKind.LOG,
                Blocks.SPRUCE_LOG
        );
        registerVanillaBlock(
                EnumVanillaWoodType.BIRCH,
                WoodBlockKind.LOG,
                Blocks.BIRCH_LOG
        );
        registerVanillaBlock(
                EnumVanillaWoodType.JUNGLE,
                WoodBlockKind.LOG,
                Blocks.JUNGLE_LOG
        );
        registerVanillaBlock(
                EnumVanillaWoodType.ACACIA,
                WoodBlockKind.LOG,
                Blocks.ACACIA_LOG
        );
        registerVanillaBlock(
                EnumVanillaWoodType.DARK_OAK,
                WoodBlockKind.LOG,
                Blocks.DARK_OAK_LOG
        );
    }

    private void registerVanillaPlanksAndSlabs() {
        registerVanillaBlock(EnumVanillaWoodType.OAK, WoodBlockKind.PLANKS, Blocks.OAK_PLANKS);
        registerVanillaBlock(EnumVanillaWoodType.SPRUCE, WoodBlockKind.PLANKS, Blocks.SPRUCE_PLANKS);
        registerVanillaBlock(EnumVanillaWoodType.BIRCH, WoodBlockKind.PLANKS, Blocks.BIRCH_PLANKS);
        registerVanillaBlock(EnumVanillaWoodType.JUNGLE, WoodBlockKind.PLANKS, Blocks.JUNGLE_PLANKS);
        registerVanillaBlock(EnumVanillaWoodType.ACACIA, WoodBlockKind.PLANKS, Blocks.ACACIA_PLANKS);
        registerVanillaBlock(EnumVanillaWoodType.DARK_OAK, WoodBlockKind.PLANKS, Blocks.DARK_OAK_PLANKS);

        registerVanillaBlock(EnumVanillaWoodType.OAK, WoodBlockKind.SLAB, Blocks.OAK_SLAB);
        registerVanillaBlock(EnumVanillaWoodType.SPRUCE, WoodBlockKind.SLAB, Blocks.SPRUCE_SLAB);
        registerVanillaBlock(EnumVanillaWoodType.BIRCH, WoodBlockKind.SLAB, Blocks.BIRCH_SLAB);
        registerVanillaBlock(EnumVanillaWoodType.JUNGLE, WoodBlockKind.SLAB, Blocks.JUNGLE_SLAB);
        registerVanillaBlock(EnumVanillaWoodType.ACACIA, WoodBlockKind.SLAB, Blocks.ACACIA_SLAB);
        registerVanillaBlock(EnumVanillaWoodType.DARK_OAK, WoodBlockKind.SLAB, Blocks.DARK_OAK_SLAB);
    }

    private void registerVanillaFences() {
        registerVanillaBlock(EnumVanillaWoodType.OAK, WoodBlockKind.FENCE, Blocks.OAK_FENCE);
        registerVanillaBlock(EnumVanillaWoodType.SPRUCE, WoodBlockKind.FENCE, Blocks.SPRUCE_FENCE);
        registerVanillaBlock(EnumVanillaWoodType.BIRCH, WoodBlockKind.FENCE, Blocks.BIRCH_FENCE);
        registerVanillaBlock(EnumVanillaWoodType.JUNGLE, WoodBlockKind.FENCE, Blocks.JUNGLE_FENCE);
        registerVanillaBlock(EnumVanillaWoodType.ACACIA, WoodBlockKind.FENCE, Blocks.ACACIA_FENCE);
        registerVanillaBlock(EnumVanillaWoodType.DARK_OAK, WoodBlockKind.FENCE, Blocks.DARK_OAK_FENCE);
    }

    private void registerVanillaFenceGates() {
        registerVanillaBlock(EnumVanillaWoodType.OAK, WoodBlockKind.FENCE_GATE, Blocks.OAK_FENCE_GATE);
        registerVanillaBlock(EnumVanillaWoodType.SPRUCE, WoodBlockKind.FENCE_GATE, Blocks.SPRUCE_FENCE_GATE);
        registerVanillaBlock(EnumVanillaWoodType.BIRCH, WoodBlockKind.FENCE_GATE, Blocks.BIRCH_FENCE_GATE);
        registerVanillaBlock(EnumVanillaWoodType.JUNGLE, WoodBlockKind.FENCE_GATE, Blocks.JUNGLE_FENCE_GATE);
        registerVanillaBlock(EnumVanillaWoodType.ACACIA, WoodBlockKind.FENCE_GATE, Blocks.ACACIA_FENCE_GATE);
        registerVanillaBlock(EnumVanillaWoodType.DARK_OAK, WoodBlockKind.FENCE_GATE, Blocks.DARK_OAK_FENCE_GATE);
    }

    private void registerVanillaStairs() {
        registerVanillaBlock(EnumVanillaWoodType.OAK, WoodBlockKind.STAIRS, Blocks.OAK_STAIRS);
        registerVanillaBlock(EnumVanillaWoodType.SPRUCE, WoodBlockKind.STAIRS, Blocks.SPRUCE_STAIRS);
        registerVanillaBlock(EnumVanillaWoodType.BIRCH, WoodBlockKind.STAIRS, Blocks.BIRCH_STAIRS);
        registerVanillaBlock(EnumVanillaWoodType.JUNGLE, WoodBlockKind.STAIRS, Blocks.JUNGLE_STAIRS);
        registerVanillaBlock(EnumVanillaWoodType.ACACIA, WoodBlockKind.STAIRS, Blocks.ACACIA_STAIRS);
        registerVanillaBlock(EnumVanillaWoodType.DARK_OAK, WoodBlockKind.STAIRS, Blocks.DARK_OAK_STAIRS);
    }

    private void registerVanillaDoors() {
        registerVanillaDoor(EnumVanillaWoodType.OAK, Blocks.OAK_DOOR, Items.OAK_DOOR);
        registerVanillaDoor(EnumVanillaWoodType.SPRUCE, Blocks.SPRUCE_DOOR, Items.SPRUCE_DOOR);
        registerVanillaDoor(EnumVanillaWoodType.BIRCH, Blocks.BIRCH_DOOR, Items.BIRCH_DOOR);
        registerVanillaDoor(EnumVanillaWoodType.JUNGLE, Blocks.JUNGLE_DOOR, Items.JUNGLE_DOOR);
        registerVanillaDoor(EnumVanillaWoodType.ACACIA, Blocks.ACACIA_DOOR, Items.ACACIA_DOOR);
        registerVanillaDoor(EnumVanillaWoodType.DARK_OAK, Blocks.DARK_OAK_DOOR, Items.DARK_OAK_DOOR);
    }

    private void registerVanillaDoor(
            EnumVanillaWoodType woodType,
            Block block,
            net.minecraft.world.item.Item item) {

        register(
                woodType,
                WoodBlockKind.DOOR,
                true,
                block.defaultBlockState(),
                new ItemStack(item)
        );
    }

    private void registerVanillaBlock(
            EnumVanillaWoodType woodType,
            WoodBlockKind kind,
            Block block) {

        register(
                woodType,
                kind,
                false,
                block.defaultBlockState(),
                new ItemStack(block)
        );
    }

    @Override
    public void register(
            IWoodType woodType,
            WoodBlockKind kind,
            boolean fireproof,
            BlockState blockState,
            ItemStack itemStack) {

        if (kind == WoodBlockKind.DOOR) {
            fireproof = true;
        }

        Preconditions.checkArgument(!itemStack.isEmpty(), "Empty ItemStack");

        WoodMap woodMap = woodMaps.get(kind);

        if (!registeredWoodTypes.contains(woodType)) {
            registeredWoodTypes.add(woodType);
        }

        woodMap.getItem(fireproof).put(woodType, itemStack);
        woodMap.getBlock(fireproof).put(woodType, blockState);
    }

    @Override
    public ItemStack getStack(
            IWoodType woodType,
            WoodBlockKind kind,
            boolean fireproof) {

        if (kind == WoodBlockKind.DOOR) {
            fireproof = true;
        }

        WoodMap woodMap = woodMaps.get(kind);
        ItemStack itemStack = woodMap.getItem(fireproof).get(woodType);

        if (itemStack == null) {
            throw new IllegalStateException(
                    String.format(
                            "No stack found for %s %s %s",
                            woodType,
                            woodMap.getName(),
                            fireproof ? "fireproof" : "non-fireproof"
                    )
            );
        }

        return itemStack.copy();
    }

    @Override
    public BlockState getBlock(
            IWoodType woodType,
            WoodBlockKind kind,
            boolean fireproof) {

        if (kind == WoodBlockKind.DOOR) {
            fireproof = true;
        }

        WoodMap woodMap = woodMaps.get(kind);
        BlockState blockState = woodMap.getBlock(fireproof).get(woodType);

        if (blockState == null) {
            throw new IllegalStateException(
                    String.format(
                            "No block found for %s %s %s",
                            woodType,
                            woodMap.getName(),
                            fireproof ? "fireproof" : "non-fireproof"
                    )
            );
        }

        return blockState;
    }

    @Override
    public List<IWoodType> getRegisteredWoodTypes() {
        return registeredWoodTypes;
    }

    private static class WoodMap {
        private final Map<IWoodType, ItemStack> normalItems = new HashMap<>();
        private final Map<IWoodType, ItemStack> fireproofItems = new HashMap<>();
        private final Map<IWoodType, BlockState> normalBlocks = new HashMap<>();
        private final Map<IWoodType, BlockState> fireproofBlocks = new HashMap<>();
        private final WoodBlockKind woodBlockKind;

        private WoodMap(WoodBlockKind woodBlockKind) {
            this.woodBlockKind = woodBlockKind;
        }

        public String getName() {
            return woodBlockKind.name();
        }

        public Map<IWoodType, ItemStack> getItem(boolean fireproof) {
            return fireproof ? fireproofItems : normalItems;
        }

        public Map<IWoodType, BlockState> getBlock(boolean fireproof) {
            return fireproof ? fireproofBlocks : normalBlocks;
        }
    }
}