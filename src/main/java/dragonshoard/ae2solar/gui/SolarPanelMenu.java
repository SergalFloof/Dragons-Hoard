package dragonshoard.ae2solar.gui;

import dragonshoard.ae2solar.AE2SolarBlockEntity;
import dragonshoard.registry.AE2;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SolarPanelMenu extends AbstractContainerMenu {

    private static final int DATA_COUNT = 7;

    private final AE2SolarBlockEntity solar;
    private final BlockPos pos;
    private final ContainerLevelAccess access;
    private final int[] clientData = new int[DATA_COUNT];

    public SolarPanelMenu(int containerId, Inventory inventory, AE2SolarBlockEntity solar) {
        this(containerId, inventory, solar.getBlockPos(), solar);
    }

    public SolarPanelMenu(int containerId, Inventory inventory, FriendlyByteBuf data) {
        this(containerId, inventory, data.readBlockPos(), null);
    }

    private SolarPanelMenu(int containerId, Inventory inventory, BlockPos pos, AE2SolarBlockEntity solar) {
        super(AE2.SOLAR_PANEL_MENU.get(), containerId);

        this.pos = pos;
        this.solar = solar;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);

        this.addDataSlots(new ContainerData() {
            @Override
            public int get(int index) {
                if (SolarPanelMenu.this.solar == null) {
                    return clientData[index];
                }
                return switch (index) {
                    case 0 -> SolarPanelMenu.this.solar.getStoredEnergy() & 0xFFFF;
                    case 1 -> SolarPanelMenu.this.solar.getStoredEnergy() >>> 16;
                    case 2 -> SolarPanelMenu.this.solar.getBufferCapacity() & 0xFFFF;
                    case 3 -> SolarPanelMenu.this.solar.getBufferCapacity() >>> 16;
                    case 4 -> SolarPanelMenu.this.solar.getDayGeneration();
                    case 5 -> SolarPanelMenu.this.solar.getNightGeneration();
                    case 6 -> SolarPanelMenu.this.solar.getGenerationState();
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                clientData[index] = value & 0xFFFF;
            }

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        });

        // Player inventory (3 rows) + hotbar aligned to 192x168 GUI
        for (int row = 0; row != 3; row++) {
            for (int col = 0; col != 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 16 + col * 18, 86 + row * 18));
            }
        }
        for (int col = 0; col != 9; col++) {
            this.addSlot(new Slot(inventory, col, 16 + col * 18, 144));
        }
    }

    public int getStoredEnergy() {
        return (clientData[0] & 0xFFFF) | (clientData[1] << 16);
    }

    public int getBufferCapacity() {
        return (clientData[2] & 0xFFFF) | (clientData[3] << 16);
    }

    public int getDayGeneration() {
        return clientData[4];
    }

    public int getNightGeneration() {
        return clientData[5];
    }

    public int getGenerationState() {
        return clientData[6];
    }

    public BlockPos getBlockPos() {
        return this.pos;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.access.evaluate(
                (level, p) -> level.getBlockEntity(p) instanceof AE2SolarBlockEntity
                        && player.distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) <= 64.0,
                true);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
