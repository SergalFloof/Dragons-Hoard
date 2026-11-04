
package dragonshoard.advancesolar.gui;



import dragonshoard.advancesolar.entity.TileEntitySolarPanel;
import dragonshoard.registry.AE2;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public class SolarPanelMenu extends AbstractContainerMenu {

    private static final int DATA_COUNT = 8;

    private final TileEntitySolarPanel panel;
    private final BlockPos pos;
    private final ContainerLevelAccess access;
    private final int[] clientData = new int[DATA_COUNT];

    // Used when the server opens the menu.
    public SolarPanelMenu(
            int containerId,
            Inventory inventory,
            TileEntitySolarPanel panel) {

        this(containerId, inventory, panel.getBlockPos(), panel);
    }

    // Used when the client receives the menu opening packet.
    public SolarPanelMenu(
            int containerId,
            Inventory inventory,
            FriendlyByteBuf data) {

        this(containerId, inventory, data.readBlockPos(), null);
    }

    private SolarPanelMenu(
            int containerId,
            Inventory inventory,
            BlockPos pos,
            TileEntitySolarPanel panel) {

        super(AE2.SOLAR_PANEL_MENU.get(), containerId);

        this.pos = pos;
        this.panel = panel;
        this.access = ContainerLevelAccess.create(
                inventory.player.level(),
                pos);

        this.addDataSlots(new ContainerData() {
            @Override
            public int get(int index) {
                if (SolarPanelMenu.this.panel == null) {
                    return clientData[index];
                }

                return switch (index) {
                    case 0 -> SolarPanelMenu.this.panel.getStorage() & 0xFFFF;
                    case 1 -> SolarPanelMenu.this.panel.getStorage() >>> 16;
                    case 2 -> SolarPanelMenu.this.panel.getMaxStorage() & 0xFFFF;
                    case 3 -> SolarPanelMenu.this.panel.getMaxStorage() >>> 16;
                    case 4 -> SolarPanelMenu.this.panel.getDayPower();
                    case 5 -> SolarPanelMenu.this.panel.getNightPower();
                    case 6 -> SolarPanelMenu.this.panel.getTier();
                    case 7 -> SolarPanelMenu.this.panel.getGenerationState();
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
    }

    public int getStorage() {
        return combine(0, 1);
    }

    public int getMaxStorage() {
        return combine(2, 3);
    }

    private int combine(int lowIndex, int highIndex) {
        return (clientData[lowIndex] & 0xFFFF)
                | (clientData[highIndex] << 16);
    }

    public int getDayPower() {
        return clientData[4];
    }

    public int getNightPower() {
        return clientData[5];
    }

    public int getTier() {
        return clientData[6];
    }

    public int getGenerationState() {
        return clientData[7];
    }

    public BlockPos getBlockPos() {
        return this.pos;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.access.evaluate(
                (level, pos) ->
                        level.getBlockEntity(pos) instanceof TileEntitySolarPanel
                        && player.distanceToSqr(
                                pos.getX() + 0.5,
                                pos.getY() + 0.5,
                                pos.getZ() + 0.5) <= 64.0,
                true);
    }
    
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}