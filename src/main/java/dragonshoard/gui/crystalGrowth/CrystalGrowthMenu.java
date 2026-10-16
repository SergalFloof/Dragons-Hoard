package dragonshoard.gui.crystalGrowth;

import appeng.api.inventories.InternalInventory;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.interfaces.IProgressProvider;
import dragonshoard.DragonsHoard;
import dragonshoard.block.entity.BECrystalGrowth;
import dragonshoard.inventory.CrystalGrowthSlot;
import dragonshoard.registry.AE2;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;

public class CrystalGrowthMenu extends UpgradeableMenu<BECrystalGrowth> {

    public static MenuType<CrystalGrowthMenu> CRYSTAL_GROWTH_SHT = MenuTypeBuilder.create(CrystalGrowthMenu::new, BECrystalGrowth.class).build("crystal_growth");

    private final InternalInventory inventory;
    private final Level world;

    @GuiSync(2)
    public int topRowProg = 0;
    @GuiSync(3)
    public int midRowProg = 0;
    @GuiSync(4)
    public int botRowProg = 0;

    public final IProgressProvider topRow = new IProgressProvider() {
        @Override
        public int getCurrentProgress() {
            return topRowProg;
        }

        @Override
        public int getMaxProgress() {
            return 100;
        }
    };
    public final IProgressProvider midRow = new IProgressProvider() {
        @Override
        public int getCurrentProgress() {
            return midRowProg;
        }

        @Override
        public int getMaxProgress() {
            return 100;
        }
    };
    public final IProgressProvider botRow = new IProgressProvider() {
        @Override
        public int getCurrentProgress() {
            return botRowProg;
        }

        @Override
        public int getMaxProgress() {
            return 100;
        }
    };

    public CrystalGrowthMenu(int id, Inventory ip, BECrystalGrowth crystalGrowth) {
        super(CRYSTAL_GROWTH_SHT, id, ip, crystalGrowth);
        world = ip.player.level();
        inventory = crystalGrowth.getInternalInventory();
        int i = 0;
        int[] slotX = {11, 47, 83, 118, 141};
        int[] slotY = {17, 35, 53};

        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 5; x++) {
                int xx = slotX[x];
                int yy = slotY[y];

                CrystalGrowthSlot slot =
                        new CrystalGrowthSlot(
                                inventory,
                                i,
                                xx,
                                yy,
                                x,
                                world
                        );

                this.addSlot(slot, AE2.CG_SEMANTIC);
                i++;
            }
        }
    }

    @Override
    protected void standardDetectAndSendChanges() {
        if(isServerSide()) {
            topRowProg = getHost().getTopProg();
            midRowProg = getHost().getMidProg();
            botRowProg = getHost().getBotProg();
        }
        super.standardDetectAndSendChanges();
    }

    @Override
    public boolean stillValid(Player PlayerEntity) {
        return true;
    }
}
