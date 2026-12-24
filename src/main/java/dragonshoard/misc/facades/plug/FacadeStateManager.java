package dragonshoard.misc.facades.plug;

import dragonshoard.api.core.BCLog;
import dragonshoard.api.facades.FacadeAPI;
import dragonshoard.api.facades.IFacade;
import dragonshoard.api.facades.IFacadePhasedState;
import dragonshoard.api.facades.IFacadeRegistry;
import dragonshoard.api.facades.IFacadeState;
import dragonshoard.core.util.BlockUtil;
import dragonshoard.core.world.SingleBlockAccess;
import com.google.common.collect.ImmutableSet;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public enum FacadeStateManager implements IFacadeRegistry {
    INSTANCE;

    private static final Set<Block> disabledBlocks = new HashSet<>();
    private static final Map<BlockState, ItemStack> customBlocks =
        new HashMap<>();

    public static FacadeBlockStateInfo defaultState;
    public static FacadeBlockStateInfo previewState;

    public static final Map<FacadeStackKey, List<FacadeBlockStateInfo>>
        stackFacades = new HashMap<>();

    public static final SortedMap<BlockState, FacadeBlockStateInfo>
        validFacadeStates = new TreeMap<>(
            BlockUtil.blockStateComparator()
        );

    public static final boolean DEBUG = Boolean.getBoolean(
        "buildcraft.silicon.facade.debug"
    );

    public static FacadeBlockStateInfo getInfoForBlock(Block block) {
        return getInfoForState(block.defaultBlockState());
    }

    private static FacadeBlockStateInfo getInfoForState(BlockState state) {
        return validFacadeStates.get(state);
    }

    /**
     * Register a block that must not be used as a facade.
     *
     * This replaces the old Forge IMC disable message.
     */
    public static void disableBlock(Block block) {
        disabledBlocks.add(block);
    }

    /**
     * Register a custom item stack to represent a block state.
     *
     * This replaces the old Forge IMC custom block/item mapping.
     */
    public static void mapStateToStack(
        BlockState state,
        ItemStack stack
    ) {
        if (state == null || stack == null || stack.isEmpty()) {
            throw new IllegalArgumentException(
                "A facade mapping requires a block state and non-empty stack."
            );
        }

        customBlocks.put(state, stack.copy());
    }

    private static boolean isValidFacadeBlock(Block block) {
        if (disabledBlocks.contains(block)) {
            return false;
        }

        if (block instanceof LiquidBlock) {
            return false;
        }

        // Glass blocks are explicitly allowed by the original rules.
        return true;
    }

    private static boolean isSpecialAllowedBlock(Block block) {
        return block == Blocks.GLASS
            || block instanceof StainedGlassBlock;
    }

    private static boolean isValidFacadeState(BlockState state) {
        if (state.hasBlockEntity()) {
            return false;
        }

        if (state.getRenderShape()
            != net.minecraft.world.level.block.RenderShape.MODEL) {
            return false;
        }

        if (!state.getFluidState().isEmpty()) {
            return false;
        }

        if (!state.isCollisionShapeFullBlock(
            new SingleBlockAccess(state),
            BlockPos.ZERO
        )) {
            return false;
        }

        return true;
    }

    @Nonnull
    private static ItemStack getRequiredStack(BlockState state) {
        ItemStack custom = customBlocks.get(state);

        if (custom != null) {
            return custom.copy();
        }

        Item item = state.getBlock().asItem();

        if (item == Items.AIR) {
            return ItemStack.EMPTY;
        }

        return new ItemStack(item);
    }

    public static void init() {
        FacadeAPI.registry = INSTANCE;

        defaultState = new FacadeBlockStateInfo(
            Blocks.AIR.defaultBlockState(),
            ItemStack.EMPTY,
            ImmutableSet.of()
        );

        if (FacadeAPI.facadeItem == null) {
            previewState = defaultState;
            return;
        }

        validFacadeStates.clear();
        stackFacades.clear();

        for (Block block : BuiltInRegistries.BLOCK) {
            scanBlock(block);
        }

        previewState = validFacadeStates.get(
            Blocks.GLASS.defaultBlockState()
        );

        if (previewState == null) {
            previewState = defaultState;
        }

    }

    private static void scanBlock(Block block) {
        try {
            if (!isValidFacadeBlock(block)) {
                return;
            }

            boolean specialAllowed = isSpecialAllowedBlock(block);

            for (Property<?> property
                : block.getStateDefinition().getProperties()) {
                if (!doesPropertyConform(property)) {
                    return;
                }
            }

            Map<BlockState, ItemStack> usedStates = new HashMap<>();

            Map<FacadeStackKey, Map<Property<?>, Comparable<?>>>
                varyingProperties = new HashMap<>();

            for (BlockState state
                : block.getStateDefinition().getPossibleStates()) {

                if (!specialAllowed && !isValidFacadeState(state)) {
                    continue;
                }

                ItemStack requiredStack;

                try {
                    requiredStack = getRequiredStack(state);
                } catch (RuntimeException e) {
                    BCLog.logger.warn(
                        "[silicon.facade] Disallowed state "
                            + state
                            + " because getting its required stack failed.",
                        e
                    );
                    continue;
                }

                usedStates.put(state, requiredStack);

                FacadeStackKey stackKey = new FacadeStackKey(requiredStack);

                Map<Property<?>, Comparable<?>> varying =
                    varyingProperties.get(stackKey);

                if (varying == null) {
                    varying = new HashMap<>(state.getValues());
                    varyingProperties.put(stackKey, varying);
                } else {
                    for (Map.Entry<Property<?>, Comparable<?>> entry
                        : state.getValues().entrySet()) {

                        Property<?> property = entry.getKey();
                        Comparable<?> value = entry.getValue();

                        if (!Objects.equals(varying.get(property), value)) {
                            varying.put(property, null);
                        }
                    }
                }
            }

            for (Map.Entry<BlockState, ItemStack> entry
                : usedStates.entrySet()) {

                BlockState state = entry.getKey();
                ItemStack stack = entry.getValue();

                Map<Property<?>, Comparable<?>> varying =
                    varyingProperties.get(new FacadeStackKey(stack));

                if (varying == null) {
                    continue;
                }

                ImmutableSet<Property<?>> varyingSet =
                    ImmutableSet.copyOf(varying.keySet());

                FacadeBlockStateInfo info =
                    new FacadeBlockStateInfo(
                        state,
                        stack,
                        varyingSet
                    );

                validFacadeStates.put(state, info);

                if (!info.requiredStack.isEmpty()) {
                	FacadeStackKey stackKey =
                        new FacadeStackKey(info.requiredStack);

                    stackFacades.computeIfAbsent(
                        stackKey,
                        key -> new ArrayList<>()
                    ).add(info);
                }

                if (DEBUG) {
                    BCLog.logger.info(
                        "[silicon.facade] Added " + info
                    );
                }
            }

        } catch (RuntimeException e) {
            BCLog.logger.warn(
                "[silicon.facade] Skipping " + block
                    + " because something about it threw an exception.",
                e
            );
        }
    }
    
    private static final class FacadeStackKey {

        private final ItemStack stack;

        private FacadeStackKey(ItemStack stack) {
            this.stack = stack.copy();
            this.stack.setCount(1);
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof FacadeStackKey other)) {
                return false;
            }

            return ItemStack.isSameItemSameTags(stack, other.stack);
        }

        @Override
        public int hashCode() {
            return Objects.hash(stack.getItem(), stack.getTag());
        }
    }

    private static <V extends Comparable<V>> boolean doesPropertyConform(
        Property<V> property
    ) {
        try {
            for (V value : property.getPossibleValues()) {
                String name = property.getName(value);

                V parsed = property.getValue(name).orElse(null);

                if (!Objects.equals(value, parsed)) {
                    if (DEBUG) {
                        BCLog.logger.warn(
                            "[silicon.facade] Invalid property value: "
                                + property + " = " + value
                        );
                    }

                    return false;
                }
            }

            return true;
        } catch (RuntimeException e) {
            BCLog.logger.warn(
                "[silicon.facade] Invalid block-state property "
                    + property,
                e
            );

            return false;
        }
    }

    @Override
    public Collection<? extends IFacadeState> getValidFacades() {
        return validFacadeStates.values();
    }

    @Override
    public IFacadePhasedState createPhasedState(
        IFacadeState state,
        @Nullable DyeColor activeColor
    ) {
        return new FacadePhasedState(
            (FacadeBlockStateInfo) state,
            activeColor
        );
    }

    @Override
    public IFacade createPhasedFacade(
        IFacadePhasedState[] states,
        boolean isHollow
    ) {
        FacadePhasedState[] realStates =
            new FacadePhasedState[states.length];

        for (int i = 0; i < states.length; i++) {
            realStates[i] = (FacadePhasedState) states[i];
        }

        return new FacadeInstance(realStates, isHollow);
    }
}