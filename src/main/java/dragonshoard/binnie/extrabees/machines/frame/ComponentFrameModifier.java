package dragonshoard.binnie.extrabees.machines.frame;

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
import dragonshoard.forestry.api.multiblock.IMultiblockLogicAlveary;
import dragonshoard.forestry.core.machines.Machine;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class ComponentFrameModifier extends ComponentBeeModifier implements IBeeModifier, IBeeListener {
	public ComponentFrameModifier(final Machine machine) {
		super(machine);
	}

	@Override
	public void wearOutEquipment(final int amount) {
		IHiveFrame hiveFrame = this.getHiveFrame();
		if (hiveFrame != null) {
			final World world = this.getMachine().getTileEntity().getWorld();
			IBeeRoot beeRoot = Utils.getBeeRoot();
			IMultiblockLogicAlveary multiblockLogic = ((TileExtraBeeAlveary) this.getMachine().getTileEntity()).getMultiblockLogic();
			IAlvearyController alvearyController = multiblockLogic.getController();
			ItemStack queenStack = alvearyController.getBeeInventory().getQueen();
			IBee queen = beeRoot.getMember(queenStack);
			if (queen != null) {
				final int wear = Math.round(amount * 5 * beeRoot.getBeekeepingMode(world).getWearModifier());
				ItemStack frame = this.getInventory().getStackInSlot(AlvearyFrame.SLOT_FRAME);
				ItemStack frameUsed = hiveFrame.frameUsed(alvearyController, frame, queen, wear);
				this.getInventory().setInventorySlotContents(AlvearyFrame.SLOT_FRAME, frameUsed);
			}
		}
	}

	@Nullable
	public IHiveFrame getHiveFrame() {
		ItemStack stackInSlot = this.getInventory().getStackInSlot(AlvearyFrame.SLOT_FRAME);
		if (!stackInSlot.isEmpty()) {
			return (IHiveFrame) stackInSlot.getItem();
		}
		return null;
	}

	@Override
	public float getTerritoryModifier(final IBeeGenome genome, final float currentModifier) {
		return (this.getHiveFrame() == null) ? 1.0f : this.getHiveFrame().getBeeModifier().getTerritoryModifier(genome, currentModifier);
	}

	@Override
	public float getMutationModifier(final IBeeGenome genome, final IBeeGenome mate, final float currentModifier) {
		return (this.getHiveFrame() == null) ? 1.0f : this.getHiveFrame().getBeeModifier().getMutationModifier(genome, mate, currentModifier);
	}

	@Override
	public float getLifespanModifier(final IBeeGenome genome, @Nullable final IBeeGenome mate, final float currentModifier) {
		return (this.getHiveFrame() == null) ? 1.0f : this.getHiveFrame().getBeeModifier().getLifespanModifier(genome, mate, currentModifier);
	}

	@Override
	public float getProductionModifier(final IBeeGenome genome, final float currentModifier) {
		return (this.getHiveFrame() == null) ? 1.0f : this.getHiveFrame().getBeeModifier().getProductionModifier(genome, currentModifier);
	}

	@Override
	public float getFloweringModifier(final IBeeGenome genome, final float currentModifier) {
		return (this.getHiveFrame() == null) ? 1.0f : this.getHiveFrame().getBeeModifier().getFloweringModifier(genome, currentModifier);
	}
}
