package dragonshoard.misc.pipes.core.behaviour;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.PipeEventHandler;
import dragonshoard.api.pipes.core.PipeEventItem;
import dragonshoard.api.pipes.core.PipeEventItem.ItemEntry;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

public class PipeBehaviourDiamondItem extends PipeBehaviourDiamond {

    public PipeBehaviourDiamondItem(IPipe pipe) {
        super(pipe);
    }

    public PipeBehaviourDiamondItem(IPipe pipe, net.minecraft.nbt.CompoundTag nbt) {
        super(pipe, nbt);
    }

    @PipeEventHandler
    public void sideCheck(PipeEventItem.SideCheck sideCheck) {
        ItemStack toCompare = sideCheck.stack;

        for (Direction face : Direction.values()) {
            if (sideCheck.isAllowed(face) && pipe.isConnected(face)) {
                int offset = FILTERS_PER_SIDE * face.ordinal();
                boolean sideAllowed = false;
                boolean foundItem = false;

                for (int i = 0; i < FILTERS_PER_SIDE; i++) {
                    ItemStack compareTo = filters.getStackInSlot(offset + i);

                    if (compareTo.isEmpty()) {
                        continue;
                    }

                    foundItem = true;

                    if (ItemStack.isSameItemSameComponents(compareTo, toCompare)) {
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

    @PipeEventHandler
    public void split(PipeEventItem.Split split) {
        Direction[] allSides = split.getAllPossibleDestinations()
                .toArray(new Direction[0]);

        if (allSides.length <= 1) {
            return;
        }

        ItemEntry[] items = split.items.toArray(new ItemEntry[0]);
        split.items.clear();

        for (ItemEntry item : items) {
            int[] countPerSide = new int[allSides.length];
            int totalCount = 0;

            for (int s = 0; s < allSides.length; s++) {
                int offset = FILTERS_PER_SIDE * allSides[s].ordinal();

                for (int i = 0; i < FILTERS_PER_SIDE; i++) {
                    ItemStack compareTo = filters.getStackInSlot(offset + i);

                    if (compareTo.isEmpty()) {
                        continue;
                    }

                    if (ItemStack.isSameItemSameComponents(compareTo, item.stack)) {
                        int count = compareTo.getCount();
                        totalCount += count;
                        countPerSide[s] += count;
                    }
                }
            }

            if (totalCount == 0) {
                totalCount = allSides.length;
                Arrays.fill(countPerSide, 1);
            } else {
                int hcf = countPerSide[0];

                for (int count : countPerSide) {
                    hcf = greatestCommonFactor(hcf, count);
                }

                if (hcf > 1) {
                    totalCount /= hcf;

                    for (int i = 0; i < countPerSide.length; i++) {
                        countPerSide[i] /= hcf;
                    }
                }
            }

            ItemEntry[] entries = new ItemEntry[allSides.length];
            ItemStack toSplit = item.stack;

            if (toSplit.getCount() >= totalCount) {
                int leftOver = toSplit.getCount() % totalCount;
                int multiples = (toSplit.getCount() - leftOver) / totalCount;

                for (int s = 0; s < allSides.length; s++) {
                    ItemStack toSide = toSplit.copy();
                    toSide.setCount(countPerSide[s] * multiples);

                    ItemEntry entry = new ItemEntry(item.colour, toSide, item.from);
                    entry.to = new ArrayList<>(List.of(allSides[s]));
                    entries[s] = entry;
                }

                toSplit.setCount(leftOver);
            }

            if (!toSplit.isEmpty()) {
                int[] randomLookup = new int[totalCount];
                int index = 0;

                for (int s = 0; s < allSides.length; s++) {
                    int length = countPerSide[s];
                    Arrays.fill(randomLookup, index, index + length, s);
                    index += length;
                }

                while (!toSplit.isEmpty()) {
                    int random = split.holder.getPipeWorld()
                            .getRandom().nextInt(totalCount);
                    int face = randomLookup[random];

                    if (entries[face] == null) {
                        ItemStack stack = toSplit.copy();
                        stack.setCount(1);

                        ItemEntry entry = new ItemEntry(item.colour, stack, item.from);
                        entry.to = new ArrayList<>(List.of(allSides[face]));
                        entries[face] = entry;
                    } else {
                        entries[face].stack.grow(1);
                    }

                    toSplit.shrink(1);
                }
            }

            for (ItemEntry entry : entries) {
                if (entry != null) {
                    split.items.add(entry);
                }
            }
        }
    }

    private static int greatestCommonFactor(int a, int b) {
        while (b != 0) {
            int remainder = a % b;
            a = b;
            b = remainder;
        }

        return Math.abs(a);
    }
}