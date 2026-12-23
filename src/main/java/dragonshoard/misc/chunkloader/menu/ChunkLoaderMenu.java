
package dragonshoard.misc.chunkloader.menu;

import dragonshoard.misc.chunkloader.Owner;
import dragonshoard.misc.chunkloader.Shape;
import dragonshoard.misc.chunkloader.tile.TileChunkLoader;
import dragonshoard.registry.BlockReg;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ChunkLoaderMenu extends AbstractContainerMenu {

    public static final int BUTTON_RADIUS_DOWN = 0;
    public static final int BUTTON_RADIUS_UP = 1;
    public static final int BUTTON_SHAPE_NEXT = 2;

    private final TileChunkLoader tile;
    private final ContainerLevelAccess access;


private final int[] syncedData = new int[4];

private final ContainerData data = new ContainerData() {
    @Override
    public int get(int index) {
        if (tile.getLevel() != null && tile.getLevel().isClientSide) {
            return syncedData[index];
        }

        return switch (index) {
            case 0 -> tile.getRadius();
            case 1 -> tile.getShape().ordinal();
            case 2 -> tile.getCurrentFuelTicks();
            case 3 -> tile.getRemainingFuelTicks();
            default -> 0;
        };
    }

    @Override
    public void set(int index, int value) {
        syncedData[index] = value;
    }

    @Override
    public int getCount() {
        return 4;
    }
};


    public ChunkLoaderMenu(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            TileChunkLoader tile
    ) {
        super(menuType, containerId);

        this.tile = tile;
        this.access = ContainerLevelAccess.create(
                tile.getLevel(),
                tile.getBlockPos()
        );

        addDataSlots(data);

        // Fuel slot
        addSlot(new SlotItemHandler(
                tile.getFuelInventory(),
                0,
                80,
                35
        ));

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        playerInventory,
                        column + row * 9 + 9,
                        8 + column * 18,
                        84 + row * 18
                ));
            }
        }

        // Hotbar
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(
                    playerInventory,
                    column,
                    8 + column * 18,
                    142
            ));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (player.level().isClientSide) {
            return true;
        }

        if (tile.getLoader() == null) {
            return false;
        }

        boolean isOp = player.hasPermissions(2);
        boolean isOwner = player.getUUID().equals(
                Owner.getGameProfileID(tile.getLoader().getOwner())
        );

        if (!isOp && !isOwner) {
            return false;
        }

        switch (buttonId) {
            case BUTTON_RADIUS_DOWN:
                tile.setRadius(Math.max(0, tile.getRadius() - 1));
                break;

            case BUTTON_RADIUS_UP:
                tile.setRadius(tile.getRadius() + 1);
                break;

            case BUTTON_SHAPE_NEXT:
                Shape[] shapes = Shape.values();
                int nextShape = (tile.getShape().ordinal() + 1)
                        % shapes.length;
                tile.setShape(shapes[nextShape]);
                break;

            default:
                return false;
        }

        return true;
    }

    public int getRadius() {
        return data.get(0);
    }

    public Shape getShape() {
        int index = data.get(1);
        Shape[] shapes = Shape.values();

        if (index < 0 || index >= shapes.length) {
            return Shape.SQUARE;
        }

        return shapes[index];
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }

        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);

        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();

            if (index == 0) {
                if (!moveItemStackTo(stack, 1, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(
                access,
                player,
                BlockReg.CHUNK_LOADER.get()
        );
    }
    
    public int getCurrentFuelTicks() {
        return data.get(2);
    }

    public int getRemainingFuelTicks() {
        return data.get(3);
    }

    public int getScaledFuelTime(int max) {
        int current = getCurrentFuelTicks();

        if (current <= 0) {
            return 0;
        }

        return Math.min(max, getRemainingFuelTicks() * max / current);
    }
}
