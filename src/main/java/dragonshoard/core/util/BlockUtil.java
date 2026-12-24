
package dragonshoard.core.util;

import dragonshoard.api.core.BuildCraftAPI;
import dragonshoard.api.mj.MjAPI;
import buildcraft.core.BCCoreConfig;
import buildcraft.lib.BCLibConfig;
import buildcraft.lib.compat.CompatManager;
import buildcraft.lib.inventory.TransactorEntityItem;
import buildcraft.lib.inventory.filter.StackFilter;

import com.mojang.authlib.GameProfile;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;

public final class BlockUtil {

    private BlockUtil() {
    }

    @Nullable
    public static List<ItemStack> getItemStackFromBlock(
            ServerLevel world,
            BlockPos pos,
            GameProfile owner
    ) {
        BlockState state = world.getBlockState(pos);

        if (state.isAir()) {
            return null;
        }

        FakePlayer player = BuildCraftAPI.fakePlayerProvider.getFakePlayer(
                world, owner, pos
        );

        return Block.getDrops(
                state,
                world,
                pos,
                world.getBlockEntity(pos),
                player,
                ItemStack.EMPTY
        );
    }

    public static boolean breakBlock(
            ServerLevel world,
            BlockPos pos,
            BlockPos ownerPos,
            GameProfile owner
    ) {
        return breakBlock(
                world,
                pos,
                BCLibConfig.itemLifespan * 20,
                ownerPos,
                owner
        );
    }

    public static boolean breakBlock(
            ServerLevel world,
            BlockPos pos,
            int forcedLifespan,
            BlockPos ownerPos,
            GameProfile owner
    ) {
        NonNullList<ItemStack> drops = NonNullList.create();

        if (!breakBlock(world, pos, drops, ownerPos, owner)) {
            return false;
        }

        for (ItemStack stack : drops) {
            dropItem(world, pos, forcedLifespan, stack);
        }

        return true;
    }

    public static boolean harvestBlock(
            ServerLevel world,
            BlockPos pos,
            @Nonnull ItemStack tool,
            GameProfile owner
    ) {
        FakePlayer player = getFakePlayerWithTool(world, tool, owner);
        BlockState state = world.getBlockState(pos);

        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(
                world, pos, state, player
        );

        if (MinecraftForge.EVENT_BUS.post(event)) {
            return false;
        }

        if (state.isAir()) {
            return false;
        }

        if (!state.canHarvestBlock(world, pos, player)) {
            return false;
        }

        state.getBlock().playerWillDestroy(world, pos, state, player);
        state.getBlock().playerDestroy(
                world, player, pos, state, world.getBlockEntity(pos), tool
        );

        return world.removeBlock(pos, false);
    }

    public static boolean destroyBlock(
            ServerLevel world,
            BlockPos pos,
            @Nonnull ItemStack tool,
            GameProfile owner
    ) {
        FakePlayer player = getFakePlayerWithTool(world, tool, owner);
        BlockState state = world.getBlockState(pos);

        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(
                world, pos, state, player
        );

        if (MinecraftForge.EVENT_BUS.post(event)) {
            return false;
        }

        return world.destroyBlock(pos, true, player);
    }

    public static FakePlayer getFakePlayerWithTool(
            ServerLevel world,
            @Nonnull ItemStack tool,
            GameProfile owner
    ) {
        FakePlayer player = BuildCraftAPI.fakePlayerProvider.getFakePlayer(
                world, owner
        );

        player.getInventory().setItem(0, tool);
        player.getInventory().selected = 0;

        return player;
    }

    public static boolean breakBlock(
            ServerLevel world,
            BlockPos pos,
            NonNullList<ItemStack> drops,
            BlockPos ownerPos,
            GameProfile owner
    ) {
        FakePlayer player = BuildCraftAPI.fakePlayerProvider.getFakePlayer(
                world, owner, ownerPos
        );

        BlockState state = world.getBlockState(pos);

        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(
                world, pos, state, player
        );

        if (MinecraftForge.EVENT_BUS.post(event)) {
            return false;
        }

        if (!state.isAir() && world.getGameRules().getBoolean(
                net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS
        )) {
        	List<ItemStack> blockDrops = getItemStackFromBlock(
        	        world, pos, owner
        	);

            if (blockDrops != null) {
                drops.addAll(blockDrops);
            }
        }

        return world.removeBlock(pos, false);
    }

    public static void dropItem(
            ServerLevel world,
            BlockPos pos,
            int forcedLifespan,
            ItemStack stack
    ) {
        if (stack.isEmpty()) {
            return;
        }

        float spread = 0.7F;

        double dx = world.random.nextFloat() * spread
                + (1.0F - spread) * 0.5D;
        double dy = world.random.nextFloat() * spread
                + (1.0F - spread) * 0.5D;
        double dz = world.random.nextFloat() * spread
                + (1.0F - spread) * 0.5D;

        ItemEntity entity = new ItemEntity(
                world,
                pos.getX() + dx,
                pos.getY() + dy,
                pos.getZ() + dz,
                stack
        );

        entity.setUnlimitedLifetime();
        world.addFreshEntity(entity);
    }

    public static Optional<List<ItemStack>> breakBlockAndGetDrops(
            ServerLevel world,
            BlockPos pos,
            @Nonnull ItemStack tool,
            GameProfile owner
    ) {
        return breakBlockAndGetDrops(world, pos, tool, owner, false);
    }

    public static Optional<List<ItemStack>> breakBlockAndGetDrops(
            ServerLevel world,
            BlockPos pos,
            @Nonnull ItemStack tool,
            GameProfile owner,
            boolean grabAll
    ) {
        AABB bounds = new AABB(pos).inflate(1.0D);

        Set<Entity> existingEntities = new HashSet<>();

        if (!grabAll) {
            existingEntities.addAll(
                    world.getEntitiesOfClass(ItemEntity.class, bounds)
            );
        }

        if (!harvestBlock(world, pos, tool, owner)
                && !destroyBlock(world, pos, tool, owner)) {
            return Optional.empty();
        }

        List<ItemStack> stacks = new ArrayList<>();

        for (ItemEntity entity : world.getEntitiesOfClass(
                ItemEntity.class, bounds
        )) {
            if (existingEntities.contains(entity)) {
                continue;
            }

            TransactorEntityItem transactor =
                    new TransactorEntityItem(entity);

            ItemStack stack;

            while (!(stack = transactor.extract(
                    StackFilter.ALL,
                    0,
                    Integer.MAX_VALUE,
                    false
            )).isEmpty()) {
                stacks.add(stack);
            }
        }

        return Optional.of(stacks);
    }

    public static boolean canChangeBlock(
            Level world,
            BlockPos pos,
            GameProfile owner
    ) {
        return canChangeBlock(world.getBlockState(pos), world, pos, owner);
    }

    public static boolean canChangeBlock(
            BlockState state,
            Level world,
            BlockPos pos,
            GameProfile owner
    ) {
        if (state == null || state.isAir()) {
            return true;
        }

        if (isUnbreakableBlock(world, pos, state, owner)) {
            return false;
        }

        FluidState fluidState = state.getFluidState();

        if (fluidState.isSource()
                && fluidState.getType() == net.minecraft.world.level.material.Fluids.LAVA) {
            return false;
        }

        return true;
    }

    public static float getBlockHardnessMining(
            Level world,
            BlockPos pos,
            BlockState state,
            GameProfile owner
    ) {
        if (world instanceof ServerLevel serverLevel) {
            FakePlayer player = BuildCraftAPI.fakePlayerProvider.getFakePlayer(
                    serverLevel, owner
            );

            float destroySpeed = state.getDestroyProgress(
                    player, world, pos
            );

            if (destroySpeed <= 0.0F) {
                return -1.0F;
            }
        }

        return state.getDestroySpeed(world, pos);
    }

    public static boolean isUnbreakableBlock(
            Level world,
            BlockPos pos,
            BlockState state,
            GameProfile owner
    ) {
        return getBlockHardnessMining(world, pos, state, owner) < 0.0F;
    }

    public static boolean isUnbreakableBlock(
            Level world,
            BlockPos pos,
            GameProfile owner
    ) {
        return isUnbreakableBlock(
                world, pos, world.getBlockState(pos), owner
        );
    }

    public static boolean isToughBlock(Level world, BlockPos pos) {
        return !world.getBlockState(pos).isSolid();
    }

    public static boolean isFullFluidBlock(Level world, BlockPos pos) {
        return isFullFluidBlock(world.getBlockState(pos), world, pos);
    }

    public static boolean isFullFluidBlock(
            BlockState state,
            Level world,
            BlockPos pos
    ) {
        FluidState fluid = state.getFluidState();

        return !fluid.isEmpty() && fluid.isSource();
    }

    @Nullable
    public static Fluid getFluid(Level world, BlockPos pos) {
        FluidStack stack = drainBlock(world, pos, false);

        if (stack != null && !stack.isEmpty()) {
            return stack.getFluid();
        }

        return null;
    }

    @Nullable
    public static Fluid getFluidWithFlowing(Level world, BlockPos pos) {
        return world.getFluidState(pos).getType();
    }

    @Nullable
    public static Fluid getFluid(Block block) {
        return block.defaultBlockState().getFluidState().getType();
    }

    @Nullable
    public static Fluid getFluidWithoutFlowing(BlockState state) {
        FluidState fluid = state.getFluidState();

        if (fluid.isEmpty() || !fluid.isSource()) {
            return null;
        }

        return fluid.getType();
    }

    @Nullable
    public static Fluid getFluidWithFlowing(Block block) {
        return block.defaultBlockState().getFluidState().getType();
    }

    @Nullable
    public static FluidStack drainBlock(
            Level world,
            BlockPos pos,
            boolean doDrain
    ) {
        return FluidUtil.getFluidHandler(world, pos, null)
                .map(handler -> handler.drain(
                        1000,
                        doDrain
                                ? IFluidHandler.FluidAction.EXECUTE
                                : IFluidHandler.FluidAction.SIMULATE
                ))
                .orElse(FluidStack.EMPTY);
    }

    public static void explodeBlock(Level world, BlockPos pos) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }

        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.5D;
        double z = pos.getZ() + 0.5D;

        serverLevel.explode(
                null,
                x,
                y,
                z,
                3.0F,
                Level.ExplosionInteraction.BLOCK
        );
    }

    public static long computeBlockBreakPower(Level world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        float hardness = state.getDestroySpeed(world, pos);

        return (long) Math.floor(
                (16L * MjAPI.MJ)
                        * (hardness + 1.0F)
                        * 2.0F
                        * BCCoreConfig.miningMultiplier
        );
    }

    @Nullable
    public static BlockEntity getTileEntity(Level world, BlockPos pos) {
        return getTileEntity(world, pos, false);
    }

    @Nullable
    public static BlockEntity getTileEntity(
            Level world,
            BlockPos pos,
            boolean force
    ) {
        return CompatManager.getTile(world, pos, force);
    }

    public static BlockState getBlockState(Level world, BlockPos pos) {
        return getBlockState(world, pos, false);
    }

    public static BlockState getBlockState(
            Level world,
            BlockPos pos,
            boolean force
    ) {
        return CompatManager.getState(world, pos, force);
    }

    public static boolean useItemOnBlock(
            Level world,
            Player player,
            ItemStack stack,
            BlockPos pos,
            Direction direction
    ) {
        BlockHitResult hit = new BlockHitResult(
                Vec3.atCenterOf(pos),
                direction,
                pos,
                false
        );

        InteractionResult result = stack.useOn(
                new UseOnContext(player, player.getUsedItemHand(), hit)
        );

        return result.consumesAction();
    }

    public static void onComparatorUpdate(
            Level world,
            BlockPos pos,
            Block block
    ) {
        world.updateNeighbourForOutputSignal(pos, block);
    }

    @Nullable
    public static ChestBlockEntity getOtherDoubleChest(BlockEntity inventory) {
        if (!(inventory instanceof ChestBlockEntity chest)) {
            return null;
        }

        BlockState state = chest.getBlockState();

        if (!(state.getBlock() instanceof ChestBlock)
                || !state.hasProperty(ChestBlock.TYPE)
                || state.getValue(ChestBlock.TYPE) == ChestType.SINGLE) {
            return null;
        }

        Direction facing = state.getValue(ChestBlock.FACING);
        Direction direction = state.getValue(ChestBlock.TYPE) == ChestType.LEFT
                ? facing.getCounterClockWise()
                : facing.getClockWise();

        BlockEntity adjacent = chest.getLevel().getBlockEntity(
                chest.getBlockPos().relative(direction)
        );

        return adjacent instanceof ChestBlockEntity other ? other : null;
    }

    public static <T extends Comparable<T>> BlockState copyProperty(
            Property<T> property,
            BlockState dst,
            BlockState src
    ) {
        if (dst.hasProperty(property) && src.hasProperty(property)) {
            return dst.setValue(property, src.getValue(property));
        }

        return dst;
    }

    public static <T extends Comparable<T>> int compareProperty(
            Property<T> property,
            BlockState a,
            BlockState b
    ) {
        return a.getValue(property).compareTo(b.getValue(property));
    }

    public static <T extends Comparable<T>> String getPropertyStringValue(
            BlockState blockState,
            Property<T> property
    ) {
        return property.getName(blockState.getValue(property));
    }

    public static Map<String, String> getPropertiesStringMap(
            BlockState blockState,
            Collection<Property<?>> properties
    ) {
        Map<String, String> result = new TreeMap<>();

        for (Property<?> property : properties) {
            result.put(
                    property.getName(),
                    getPropertyStringValueUnchecked(blockState, property)
            );
        }

        return Map.copyOf(result);
    }

    public static Map<String, String> getPropertiesStringMap(
            BlockState blockState
    ) {
        return getPropertiesStringMap(
                blockState,
                blockState.getProperties()
        );
    }

    public static Comparator<BlockState> blockStateComparator() {
        return (a, b) -> {
            Block blockA = a.getBlock();
            Block blockB = b.getBlock();

            if (blockA != blockB) {
                return BuiltInRegistries.BLOCK.getKey(blockA).toString()
                        .compareTo(
                                BuiltInRegistries.BLOCK.getKey(blockB).toString()
                        );
            }

            List<Property<?>> properties = new ArrayList<>(a.getProperties());
            properties.retainAll(b.getProperties());

            for (Property<?> property : properties) {
                int result = comparePropertyUnchecked(property, a, b);

                if (result != 0) {
                    return result;
                }
            }

            return 0;
        };
    }

    public static boolean blockStatesWithoutBlockEqual(
            BlockState a,
            BlockState b,
            Collection<Property<?>> ignoredProperties
    ) {
        return commonProperties(a, b).stream()
                .filter(property -> !ignoredProperties.contains(property))
                .allMatch(property -> Objects.equals(
                        getValueUnchecked(a, property),
                        getValueUnchecked(b, property)
                ));
    }

    public static boolean blockStatesWithoutBlockEqual(
            BlockState a,
            BlockState b
    ) {
        return blockStatesWithoutBlockEqual(a, b, List.of());
    }

    public static boolean blockStatesEqual(
            BlockState a,
            BlockState b,
            Collection<Property<?>> ignoredProperties
    ) {
        return a.getBlock() == b.getBlock()
                && blockStatesWithoutBlockEqual(a, b, ignoredProperties);
    }

    public static boolean blockStatesEqual(BlockState a, BlockState b) {
        return blockStatesEqual(a, b, List.of());
    }

    public static Comparator<BlockPos> uniqueBlockPosComparator(
            Comparator<BlockPos> parent
    ) {
        return (a, b) -> {
            int result = parent.compare(a, b);

            if (result != 0) {
                return result;
            }

            result = Integer.compare(a.getX(), b.getX());

            if (result != 0) {
                return result;
            }

            result = Integer.compare(a.getY(), b.getY());

            if (result != 0) {
                return result;
            }

            return Integer.compare(a.getZ(), b.getZ());
        };
    }

    private static String getPropertyStringValueUnchecked(
            BlockState state,
            Property<?> property
    ) {
        return getPropertyStringValueUncheckedTyped(state, property);
    }

    private static <T extends Comparable<T>> String getPropertyStringValueUncheckedTyped(
            BlockState state,
            Property<T> property
    ) {
        return property.getName(state.getValue(property));
    }

    private static int comparePropertyUnchecked(
            Property<?> property,
            BlockState a,
            BlockState b
    ) {
        return comparePropertyUncheckedTyped(property, a, b);
    }

    private static <T extends Comparable<T>> int comparePropertyUncheckedTyped(
            Property<T> property,
            BlockState a,
            BlockState b
    ) {
        return a.getValue(property).compareTo(b.getValue(property));
    }

    private static Comparable<?> getValueUnchecked(
            BlockState state,
            Property<?> property
    ) {
        return getValueUncheckedTyped(state, property);
    }

    private static <T extends Comparable<T>> T getValueUncheckedTyped(
            BlockState state,
            Property<T> property
    ) {
        return state.getValue(property);
    }

    private static List<Property<?>> commonProperties(
            BlockState a,
            BlockState b
    ) {
        List<Property<?>> properties = new ArrayList<>(a.getProperties());
        properties.retainAll(b.getProperties());
        return properties;
    }
}
