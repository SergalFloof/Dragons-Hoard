
package dragonshoard.core.util;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.api.core.IFluidFilter;
import dragonshoard.api.core.IFluidHandlerAdv;
import dragonshoard.core.fluid.Tank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.items.ItemHandlerHelper;

public final class FluidUtilBC {

    private FluidUtilBC() {
    }

    public static void pushFluidAround(LevelAccessor level, BlockPos pos, Tank tank) {
        FluidStack potential = tank.drain(tank.getFluidAmount(), FluidAction.SIMULATE);

        if (potential.isEmpty()) {
            return;
        }

        FluidStack working = potential.copy();
        int drained = 0;

        for (Direction side : Direction.values()) {
            if (potential.isEmpty()) {
                break;
            }

            BlockEntity target = level.getBlockEntity(pos.relative(side));
            if (target == null) {
                continue;
            }

            target.getCapability(ForgeCapabilities.FLUID_HANDLER, side.getOpposite())
                    .ifPresent(handler -> {
                        // The actual transfer is performed below.
                    });

            var optional = target.getCapability(
                    ForgeCapabilities.FLUID_HANDLER, side.getOpposite()
            );

            if (optional.isPresent()) {
                IFluidHandler handler = optional.resolve().orElse(null);
                int used = handler.fill(potential.copy(), FluidAction.EXECUTE);

                if (used > 0) {
                    drained += used;
                    potential.shrink(used);
                }
            }
        }

        if (drained > 0) {
            FluidStack actuallyDrained = tank.drain(drained, FluidAction.EXECUTE);

            if (actuallyDrained.getAmount() != drained) {
                throw new IllegalStateException(
                        "Bad tank! Could drain " + StringUtilBC.fluidToString(working)
                        + " but only drained " + StringUtilBC.fluidToString(actuallyDrained)
                        + " (tank " + tank.getClass() + ")"
                );
            }
        }
    }

    public static List<FluidStack> mergeSameFluids(List<FluidStack> fluids) {
        List<FluidStack> stacks = new ArrayList<>();

        for (FluidStack toAdd : fluids) {
            if (toAdd.isEmpty()) {
                continue;
            }

            boolean found = false;

            for (FluidStack stack : stacks) {
                if (stack.isFluidEqual(toAdd)) {
                    stack.grow(toAdd.getAmount());
                    found = true;
                    break;
                }
            }

            if (!found) {
                stacks.add(toAdd.copy());
            }
        }

        return stacks;
    }

    public static boolean areFluidStackEqual(FluidStack a, FluidStack b) {
        if (a == null || a.isEmpty()) {
            return b == null || b.isEmpty();
        }

        return b != null
                && !b.isEmpty()
                && FluidStack.isSameFluidSameComponents(a, b)
                && a.getAmount() == b.getAmount();
    }

    public static boolean areFluidsEqual(Fluid a, Fluid b) {
        return a == b;
    }

    @Nullable
    public static FluidStack move(IFluidHandler from, IFluidHandler to) {
        return move(from, to, Integer.MAX_VALUE);
    }

    @Nullable
    public static FluidStack move(IFluidHandler from, IFluidHandler to, int max) {
        if (from == null || to == null || max <= 0) {
            return null;
        }

        FluidStack potential;

        if (from instanceof IFluidHandlerAdv advanced) {
            IFluidFilter filter = fluid -> to.fill(fluid, FluidAction.SIMULATE) > 0;
            potential = advanced.drain(filter, max, false);
        } else {
            potential = from.drain(max, FluidAction.SIMULATE);
        }

        if (potential == null || potential.isEmpty()) {
            return null;
        }

        int accepted = to.fill(potential.copy(), FluidAction.SIMULATE);
        if (accepted <= 0) {
            return null;
        }

        FluidStack toDrain = potential.copyWithAmount(accepted);

        if (accepted < potential.getAmount()) {
            potential = from.drain(toDrain, FluidAction.SIMULATE);

            if (potential == null || potential.getAmount() < accepted) {
                return null;
            }
        }

        FluidStack drained = from.drain(toDrain.copy(), FluidAction.EXECUTE);

        if (drained.isEmpty()
                || drained.getAmount() != accepted
                || !FluidStack.isSameFluidSameComponents(toDrain, drained)) {
            throw new IllegalStateException(
                    "Drained fluid did not equal expected fluid!\n"
                    + "(To Drain = " + StringUtilBC.fluidToString(toDrain)
                    + ", potential drain = " + StringUtilBC.fluidToString(potential)
                    + ", actually drained = " + StringUtilBC.fluidToString(drained)
                    + ")\nIFluidHandler (from) = " + from.getClass() + " (" + from + ")"
                    + "\nIFluidHandler (to) = " + to.getClass() + " (" + to + ")"
            );
        }

        int actuallyAccepted = to.fill(drained, FluidAction.EXECUTE);

        if (actuallyAccepted != accepted) {
            throw new IllegalStateException(
                    "Mismatched IFluidHandler implementations! (actually accepted = "
                    + actuallyAccepted + ", accepted = " + accepted + ")"
            );
        }

        return drained;
    }

    public static boolean onTankActivated(
            Player player,
            BlockPos pos,
            InteractionHand hand,
            IFluidHandler fluidHandler
    ) {
        ItemStack held = player.getItemInHand(hand);

        if (held.isEmpty()) {
            return false;
        }

        boolean replace = !player.getAbilities().instabuild;
        boolean single = held.getCount() == 1;

        ItemStack fluidItemStack;

        if (replace && single) {
            fluidItemStack = held;
        } else {
            fluidItemStack = held.copyWithCount(1);
        }

        IFluidHandlerItem fluidItem = FluidUtil.getFluidHandler(fluidItemStack)
                .resolve()
                .orElse(null);

        if (fluidItem == null) {
            return false;
        }

        Level level = player.level();

        if (level.isClientSide) {
            return true;
        }

        FluidStack moved = move(fluidItem, fluidHandler);

        if (moved != null) {
            SoundUtil.playBucketEmpty(level, pos, moved);
        } else {
            moved = move(fluidHandler, fluidItem);

            if (moved != null) {
                SoundUtil.playBucketFill(level, pos, moved);
            } else {
                return true;
            }
        }

        if (replace) {
            ItemStack container = fluidItem.getContainer();

            if (single) {
                player.setItemInHand(hand, container);
            } else {
                held.shrink(1);
                ItemHandlerHelper.giveItemToPlayer(player, container);
            }

            player.containerMenu.broadcastChanges();
        }

        return true;
    }
}
