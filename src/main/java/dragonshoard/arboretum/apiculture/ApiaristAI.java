
package dragonshoard.arboretum.apiculture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.apiculture.items.ItemBeeGE;
import dragonshoard.arboretum.apiculture.tiles.TileBeeHouse;
import dragonshoard.core.util.CoreInventoryUtil;

public class ApiaristAI extends MoveToBlockGoal {

    private final Villager villager;
    private final Container villagerInventory;

    private boolean hasDrone;
    private boolean hasPrincess;

    private static final int SLOT_PRODUCT_1 =
            InventoryBeeHousing.SLOT_PRODUCT_1;
    private static final int SLOT_PRODUCT_COUNT =
            InventoryBeeHousing.SLOT_PRODUCT_COUNT;
    private static final int SLOT_QUEEN =
            InventoryBeeHousing.SLOT_QUEEN;
    private static final int SLOT_DRONE =
            InventoryBeeHousing.SLOT_DRONE;

    public ApiaristAI(Villager villager, double speed) {
        super(villager, speed, 16);

        this.villager = villager;
        this.villagerInventory = villager.getInventory();
    }

    @Override
    public boolean canUse() {
        this.hasDrone = hasBeeType(EnumBeeType.DRONE);
        this.hasPrincess = hasBeeType(EnumBeeType.PRINCESS);

        return super.canUse();
    }

    @Override
    public void tick() {
        super.tick();

        BlockPos housePos = this.blockPos.north().above();

        this.villager.getLookControl().setLookAt(
                housePos.getX() + 0.5D,
                housePos.getY(),
                housePos.getZ() + 0.5D
        );

        if (isReachedTarget()) {
            if (!(this.villager.level().getBlockEntity(housePos)
                    instanceof TileBeeHouse beeHouse)) {
                return;
            }

            InventoryBeeHousing inventory =
                    (InventoryBeeHousing) beeHouse.getBeeInventory();

            // Fill slots from inside the bee house.
            for (ItemStack stack : CoreInventoryUtil.getStacks(
                    inventory,
                    SLOT_PRODUCT_1,
                    SLOT_PRODUCT_COUNT)) {

                if (stack.isEmpty()
                        || !(stack.getItem() instanceof ItemBeeGE beeItem)) {
                    continue;
                }

                EnumBeeType type = beeItem.getType();

                if (inventory.getStackInSlot(SLOT_QUEEN).isEmpty()
                        && type == EnumBeeType.PRINCESS) {

                    inventory.setQueen(stack.copy());
                    stack.setCount(0);

                } else if (type == EnumBeeType.DRONE) {

                    int moved = CoreInventoryUtil.addStack(
                            inventory,
                            stack,
                            SLOT_DRONE,
                            1,
                            true
                    );

                    stack.shrink(moved);
                }
            }

            // Fill slots from the villager inventory.
            if (inventory.getStackInSlot(SLOT_DRONE).isEmpty()
                    || inventory.getStackInSlot(SLOT_QUEEN).isEmpty()) {

                boolean princessAdded = false;
                boolean droneAdded = false;

                for (ItemStack stack : CoreInventoryUtil.getStacks(
                        villagerInventory)) {

                    if (princessAdded && droneAdded) {
                        break;
                    }

                    if (stack.isEmpty()
                            || !(stack.getItem() instanceof ItemBeeGE beeItem)) {
                        continue;
                    }

                    EnumBeeType type = beeItem.getType();

                    if (type == EnumBeeType.DRONE
                            && inventory.getStackInSlot(SLOT_DRONE).isEmpty()) {

                        int moved = CoreInventoryUtil.addStack(
                                inventory,
                                stack,
                                SLOT_DRONE,
                                1,
                                true
                        );

                        stack.shrink(moved);
                        droneAdded = moved > 0;

                    } else if (type == EnumBeeType.PRINCESS
                            && inventory.getStackInSlot(SLOT_QUEEN).isEmpty()) {

                        int moved = CoreInventoryUtil.addStack(
                                inventory,
                                stack,
                                SLOT_QUEEN,
                                1,
                                true
                        );

                        stack.shrink(moved);
                        princessAdded = moved > 0;
                    }
                }
            }

            // Return remaining bees from the bee house to the villager.
            for (ItemStack stack : CoreInventoryUtil.getStacks(
                    inventory,
                    SLOT_PRODUCT_1,
                    SLOT_PRODUCT_COUNT)) {

                if (stack.isEmpty()
                        || !(stack.getItem() instanceof ItemBeeGE)) {
                    continue;
                }

                int moved = CoreInventoryUtil.addStack(
                        villagerInventory,
                        stack,
                        true
                );

                stack.shrink(moved);
            }
        }

        this.nextStartTick = 20;
    }

    public boolean hasBeeType(EnumBeeType type) {
        if (villagerInventory.isEmpty()) {
            return false;
        }

        for (ItemStack stack : CoreInventoryUtil.getStacks(villagerInventory)) {
            if (!stack.isEmpty()
                    && stack.getItem() instanceof ItemBeeGE beeItem
                    && beeItem.getType() == type) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected boolean isValidTarget(
            LevelReader level,
            BlockPos pos) {

        BlockPos housePos = pos.north().above();

        if (!(level.getBlockEntity(housePos)
                instanceof TileBeeHouse beeHouse)) {
            return false;
        }

        InventoryBeeHousing inventory =
                (InventoryBeeHousing) beeHouse.getBeeInventory();

        if (inventory.isEmpty()) {
            return false;
        }

        ItemStack queenStack = inventory.getStackInSlot(SLOT_QUEEN);

        if (!queenStack.isEmpty()) {
            if (!(queenStack.getItem() instanceof ItemBeeGE queenItem)) {
                return false;
            }

            EnumBeeType type = queenItem.getType();

            if (type == EnumBeeType.QUEEN) {
                return false;
            }

            if (type == EnumBeeType.PRINCESS
                    && !inventory.getStackInSlot(SLOT_DRONE).isEmpty()
                    && !hasDrone) {
                return false;
            }
        }

        boolean foundPrincess = hasPrincess;
        boolean foundDrone = hasDrone;

        if (foundDrone && foundPrincess) {
            return true;
        }

        for (ItemStack stack : CoreInventoryUtil.getStacks(
                inventory,
                SLOT_PRODUCT_1,
                SLOT_PRODUCT_COUNT)) {

            if (stack.isEmpty()
                    || !(stack.getItem() instanceof ItemBeeGE beeItem)) {
                continue;
            }

            EnumBeeType type = beeItem.getType();

            if (type == EnumBeeType.PRINCESS) {
                foundPrincess = true;
            }

            if (type == EnumBeeType.DRONE) {
                foundDrone = true;
            }

            if (foundDrone && foundPrincess) {
                return true;
            }
        }

        return false;
    }
}
