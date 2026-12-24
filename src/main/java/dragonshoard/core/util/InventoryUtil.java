
package dragonshoard.core.util;



import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nonnull;

import dragonshoard.api.pipes.IInjectable;
import dragonshoard.api.pipes.core.PipeApi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;

public class InventoryUtil {

    public static void dropAll(
            Level world,
            Vec3 vec,
            IItemHandlerModifiable handler
    ) {
        dropAll(world, vec.x, vec.y, vec.z, handler);
    }

    public static void dropAll(
            Level world,
            BlockPos pos,
            IItemHandlerModifiable handler
    ) {
        dropAll(world, pos.getX(), pos.getY(), pos.getZ(), handler);
    }

    public static void dropAll(
            Level world,
            double x,
            double y,
            double z,
            IItemHandlerModifiable handler
    ) {
        for (int i = 0; i < handler.getSlots(); i++) {
            drop(world, x, y, z, handler.extractItem(i, Integer.MAX_VALUE, false));
        }
    }

    public static void dropAll(
            Level world,
            BlockPos pos,
            NonNullList<ItemStack> toDrop
    ) {
        for (ItemStack stack : toDrop) {
            if (stack == null) {
                throw new NullPointerException("Null stack!");
            }
            drop(world, pos, stack);
        }
    }

    public static void drop(
            Level world,
            BlockPos pos,
            @Nonnull ItemStack stack
    ) {
        drop(world,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                stack);
    }

    public static void drop(
            Level world,
            Vec3 vec,
            @Nonnull ItemStack stack
    ) {
        drop(world, vec.x, vec.y, vec.z, stack);
    }

    public static void drop(
            Level world,
            double x,
            double y,
            double z,
            @Nonnull ItemStack stack
    ) {
        if (world.isClientSide || stack.isEmpty()) {
            return;
        }

        ItemEntity entity = new ItemEntity(world, x, y, z, stack);
        world.addFreshEntity(entity);
    }

    @Nonnull
    public static ItemStack addToRandomInventory(
            Level world,
            BlockPos pos,
            @Nonnull ItemStack stack
    ) {
        if (stack.isEmpty()) {
            return StackUtil.EMPTY;
        }

        List<Direction> toTry = new ArrayList<>(List.of(Direction.values()));
        Collections.shuffle(toTry);

        for (Direction face : toTry) {
            BlockEntity tile = world.getBlockEntity(pos.relative(face));
            if (tile == null) {
                continue;
            }

            IItemHandler handler = tile.getCapability(
                    ForgeCapabilities.ITEM_HANDLER,
                    face.getOpposite()
            ).resolve().orElse(null);

            if (handler == null) {
                continue;
            }

            for (int slot = 0; slot < handler.getSlots(); slot++) {
                stack = handler.insertItem(slot, stack, false);

                if (stack.isEmpty()) {
                    return StackUtil.EMPTY;
                }
            }
        }

        return stack;
    }

    @Nonnull
    public static ItemStack addToRandomInjectable(
            Level world,
            BlockPos pos,
            Direction ignore,
            @Nonnull ItemStack stack
    ) {
        if (stack.isEmpty()) {
            return StackUtil.EMPTY;
        }

        List<Direction> toTry = new ArrayList<>(List.of(Direction.values()));
        Collections.shuffle(toTry);

        for (Direction face : toTry) {
            if (face == ignore) {
                continue;
            }

            BlockEntity tile = world.getBlockEntity(pos.relative(face));
            if (tile == null) {
                continue;
            }

            IInjectable injectable = tile.getCapability(
                    PipeApi.CAP_INJECTABLE,
                    face.getOpposite()
            ).resolve().orElse(null);

            if (injectable == null) {
                continue;
            }

            stack = injectable.injectItem(
                    stack,
                    true,
                    face.getOpposite(),
                    null,
                    0.0D
            );

            if (stack.isEmpty()) {
                return StackUtil.EMPTY;
            }
        }

        return stack;
    }

    public static void addToBestAcceptor(
            Level world,
            BlockPos pos,
            Direction ignore,
            @Nonnull ItemStack stack
    ) {
        stack = addToRandomInjectable(world, pos, ignore, stack);
        stack = addToRandomInventory(world, pos, stack);
        drop(world, pos, stack);
    }

    public static void addAll(
            IItemHandler src,
            NonNullList<ItemStack> dst
    ) {
        for (int i = 0; i < src.getSlots(); i++) {
            ItemStack stack = src.getStackInSlot(i);

            if (!stack.isEmpty()) {
                dst.add(stack);
            }
        }
    }

    public static void addToPlayer(Player player, ItemStack stack) {
        if (player.getInventory().add(stack)) {
            player.containerMenu.broadcastChanges();
        } else {
            player.drop(stack, false);
        }
    }
}
