package dragonshoard.forestry.core.tiles;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import dragonshoard.forestry.core.utils.MigrationHelper;

public abstract class TileUtil {

    public static void registerTile(Class<? extends BlockEntity> tileClass, String key) {
        // Block entities are registered through DeferredRegister<BlockEntityType<?>>.
        // Keep this method temporarily for legacy callers and migration tracking.
        MigrationHelper.addTileName(key);
    }

    public static boolean isUsableByPlayer(Player player, BlockEntity tile) {
        BlockPos pos = tile.getBlockPos();
        Level level = tile.getLevel();

        return !tile.isRemoved()
                && level != null
                && getTile(level, pos) == tile
                && player.distanceToSqr(
                        pos.getX() + 0.5D,
                        pos.getY() + 0.5D,
                        pos.getZ() + 0.5D) <= 64.0D;
    }

    /**
     * Returns the block entity at the specified position, or null if absent.
     */
    @Nullable
    public static BlockEntity getTile(BlockGetter world, BlockPos pos) {
        if (world instanceof Level level) {
            return level.getBlockEntity(pos);
        }

        return null;
    }

    /**
     * Returns the block entity if it is an instance of the requested class.
     */
    @Nullable
    public static <T> T getTile(BlockGetter world, BlockPos pos, Class<T> tileClass) {
        BlockEntity tile = getTile(world, pos);
        return tileClass.isInstance(tile) ? tileClass.cast(tile) : null;
    }

    public interface ITileGetResult<T, R> {
        @Nullable
        R getResult(T tile);
    }

    @Nullable
    public static <T, R> R getResultFromTile(
            BlockGetter world,
            BlockPos pos,
            Class<T> tileClass,
            ITileGetResult<T, R> tileGetResult) {
        T tile = getTile(world, pos, tileClass);
        return tile != null ? tileGetResult.getResult(tile) : null;
    }

    public interface ITileAction<T> {
        void actOnTile(T tile);
    }

    public static <T> void actOnTile(
            BlockGetter world,
            BlockPos pos,
            Class<T> tileClass,
            ITileAction<T> tileAction) {
        T tile = getTile(world, pos, tileClass);
        if (tile != null) {
            tileAction.actOnTile(tile);
        }
    }

    @Nullable
    public static IItemHandler getInventoryFromTile(
            @Nullable BlockEntity tile,
            @Nullable Direction side) {
        if (tile == null) {
            return null;
        }

        var itemHandler = tile.getCapability(ForgeCapabilities.ITEM_HANDLER, side);
        if (itemHandler.isPresent()) {
            return itemHandler.orElse(null);
        }

        if (tile instanceof WorldlyContainer sidedInventory && side != null) {
            return new SidedInvWrapper(sidedInventory, side);
        }

        if (tile instanceof Container inventory) {
            return new InvWrapper(inventory);
        }

        return null;
    }

    @Nullable
    public static <T> T getInterface(
            Level level,
            BlockPos pos,
            Capability<T> capability,
            @Nullable Direction side) {
        BlockEntity tile = level.getBlockEntity(pos);
        if (tile == null) {
            return null;
        }

        var result = tile.getCapability(capability, side);
        return result.orElse(null);
    }
}