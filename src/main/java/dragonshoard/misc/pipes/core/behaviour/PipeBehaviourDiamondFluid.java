package dragonshoard.misc.pipes.core.behaviour;

import java.util.Optional;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.PipeEventFluid;
import dragonshoard.api.pipes.core.PipeEventHandler;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

public class PipeBehaviourDiamondFluid extends PipeBehaviourDiamond {

    public PipeBehaviourDiamondFluid(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourDiamondFluid(IPipe pipe, net.minecraft.nbt.CompoundTag nbt) {
        super(pipe, nbt);
    }

    @PipeEventHandler
    public void sideCheck(PipeEventFluid.SideCheck sideCheck) {
        FluidStack toCompare = sideCheck.fluid;

        for (Direction face : Direction.values()) {
            if (!sideCheck.isAllowed(face) || !pipe.isConnected(face)) {
                continue;
            }

            int offset = FILTERS_PER_SIDE * face.ordinal();
            boolean sideAllowed = false;
            boolean foundItem = false;

            for (int i = 0; i < FILTERS_PER_SIDE; i++) {
                ItemStack compareTo = filters.getStackInSlot(offset + i);

                if (compareTo.isEmpty()) {
                    continue;
                }

                Optional<FluidStack> contained = FluidUtil.getFluidContained(compareTo);

                if (contained.isEmpty() || contained.get().isEmpty()) {
                    continue;
                }

                FluidStack target = contained.get();
                foundItem = true;

                if (FluidStack.isSameFluidSameComponents(target, toCompare)) {
                    sideAllowed = true;
                    break;
                }
            }

            if (foundItem) {
                if (sideAllowed) {
                    sideCheck.increasePriority(face, 12);
                } else {
                    sideCheck.disallow(face);
                }
            }
        }
    }
}