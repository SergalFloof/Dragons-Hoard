
package dragonshoard.binnie.extrabees.machines.frame;

import javax.annotation.Nullable;

import dragonshoard.binnie.extrabees.machines.TileExtraBeeAlveary;
import dragonshoard.binnie.extrabees.utils.ComponentBeeModifier;
import dragonshoard.binnie.extrabees.utils.Utils;

import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeRoot;
import dragonshoard.forestry.api.apiculture.IHiveFrame;
import dragonshoard.forestry.api.multiblock.IAlvearyController;
import dragonshoard.forestry.core.machines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ComponentFrameModifier extends ComponentBeeModifier
        implements IBeeModifier, IBeeListener {

    public ComponentFrameModifier(final Machine machine) {
        super(machine);
    }

    @Override
    public void wearOutEquipment(final int amount) {
        IHiveFrame hiveFrame = this.getHiveFrame();

        if (hiveFrame == null) {
            return;
        }

        Level level = this.getMachine().getWorld();

        IBeeRoot beeRoot = Utils.getBeeRoot();

        TileExtraBeeAlveary tile =
                (TileExtraBeeAlveary) this.getMachine().getTileEntity();

        IAlvearyController alvearyController =
                tile.getMultiblockLogic().getController();

        ItemStack queenStack =
                alvearyController.getBeeInventory().getQueen();

        if (queenStack.isEmpty()) {
            return;
        }

        IBee queen = beeRoot.getMember(queenStack);

        if (queen == null) {
            return;
        }

        final int wear = Math.round(
                amount * 5 * beeRoot.getBeekeepingMode(level).getWearModifier()
        );

        ItemStack frame =
                this.getInventory().getItem(AlvearyFrame.SLOT_FRAME);

        ItemStack frameUsed = hiveFrame.frameUsed(
                alvearyController,
                frame,
                queen,
                wear
        );

        this.getInventory().setItem(
                AlvearyFrame.SLOT_FRAME,
                frameUsed
        );
    }

    @Nullable
    public IHiveFrame getHiveFrame() {
        ItemStack stackInSlot =
                this.getInventory().getItem(AlvearyFrame.SLOT_FRAME);

        if (!stackInSlot.isEmpty()
                && stackInSlot.getItem() instanceof IHiveFrame hiveFrame) {
            return hiveFrame;
        }

        return null;
    }

    @Override
    public float getTerritoryModifier(
            final IBeeGenome genome,
            final float currentModifier
    ) {
        IHiveFrame frame = this.getHiveFrame();

        return frame == null
                ? 1.0F
                : frame.getBeeModifier(
                        this.getInventory().getItem(AlvearyFrame.SLOT_FRAME)
                ).getTerritoryModifier(genome, currentModifier);
    }

    @Override
    public float getMutationModifier(
            final IBeeGenome genome,
            final IBeeGenome mate,
            final float currentModifier
    ) {
        IHiveFrame frame = this.getHiveFrame();

        return frame == null
                ? 1.0F
                : frame.getBeeModifier(
                        this.getInventory().getItem(AlvearyFrame.SLOT_FRAME)
                ).getMutationModifier(genome, mate, currentModifier);
    }

    @Override
    public float getLifespanModifier(
            final IBeeGenome genome,
            @Nullable final IBeeGenome mate,
            final float currentModifier
    ) {
        IHiveFrame frame = this.getHiveFrame();

        return frame == null
                ? 1.0F
                : frame.getBeeModifier(
                        this.getInventory().getItem(AlvearyFrame.SLOT_FRAME)
                ).getLifespanModifier(genome, mate, currentModifier);
    }

    @Override
    public float getProductionModifier(
            final IBeeGenome genome,
            final float currentModifier
    ) {
        IHiveFrame frame = this.getHiveFrame();

        return frame == null
                ? 1.0F
                : frame.getBeeModifier(
                        this.getInventory().getItem(AlvearyFrame.SLOT_FRAME)
                ).getProductionModifier(genome, currentModifier);
    }

    @Override
    public float getFloweringModifier(
            final IBeeGenome genome,
            final float currentModifier
    ) {
        IHiveFrame frame = this.getHiveFrame();

        return frame == null
                ? 1.0F
                : frame.getBeeModifier(
                        this.getInventory().getItem(AlvearyFrame.SLOT_FRAME)
                ).getFloweringModifier(genome, currentModifier);
    }
}
