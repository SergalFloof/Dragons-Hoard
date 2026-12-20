package dragonshoard.arboretum.apiculture.inventory;

import java.util.ArrayList;
import java.util.Collection;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeekeepingMode;
import dragonshoard.arboretum.api.apiculture.IHiveFrame;
import dragonshoard.arboretum.apiculture.InventoryBeeHousing;
import dragonshoard.arboretum.core.utils.SlotUtil;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;

public class InventoryApiary extends InventoryBeeHousing implements IApiaryInventory {

    public static final int SLOT_FRAMES_1 = 9;
    public static final int SLOT_FRAMES_COUNT = 3;

    public InventoryApiary() {
        super(12);
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (SlotUtil.isSlotInRange(
                slotIndex,
                SLOT_FRAMES_1,
                SLOT_FRAMES_COUNT
        )) {
            return itemStack.getItem() instanceof IHiveFrame
                    && getStackInSlot(slotIndex).isEmpty();
        }

        return super.canSlotAccept(slotIndex, itemStack);
    }

    /**
     * Prevents automation from inserting items into frame slots.
     */
    @Override
    public boolean isItemValidForSlot(int slotIndex, ItemStack itemStack) {
        return !SlotUtil.isSlotInRange(
                slotIndex,
                SLOT_FRAMES_1,
                SLOT_FRAMES_COUNT
        ) && super.isItemValidForSlot(slotIndex, itemStack);
    }

    public Collection<Tuple<IHiveFrame, ItemStack>> getFrames() {
        Collection<Tuple<IHiveFrame, ItemStack>> hiveFrames =
                new ArrayList<>(SLOT_FRAMES_COUNT);

        for (int i = SLOT_FRAMES_1;
             i < SLOT_FRAMES_1 + SLOT_FRAMES_COUNT;
             i++) {

            ItemStack stackInSlot = getStackInSlot(i);

            if (stackInSlot.getItem() instanceof IHiveFrame frame) {
                hiveFrames.add(new Tuple<>(frame, stackInSlot.copy()));
            }
        }

        return hiveFrames;
    }

    @Override
    public void wearOutFrames(IBeeHousing beeHousing, int amount) {
        IBeekeepingMode beekeepingMode =
                BeeManager.beeRoot.getBeekeepingMode(beeHousing.getWorldObj());

        int wear = Math.round(amount * beekeepingMode.getWearModifier());

        for (int i = SLOT_FRAMES_1;
             i < SLOT_FRAMES_1 + SLOT_FRAMES_COUNT;
             i++) {

            ItemStack hiveFrameStack = getStackInSlot(i);

            if (hiveFrameStack.getItem() instanceof IHiveFrame hiveFrame) {
                ItemStack queenStack = getQueen();
                IBee queen = BeeManager.beeRoot.getMember(queenStack);

                if (queen != null) {
                    ItemStack usedFrame = hiveFrame.frameUsed(
                            beeHousing,
                            hiveFrameStack,
                            queen,
                            wear
                    );

                    setInventorySlotContents(i, usedFrame);
                }
            }
        }
    }
}