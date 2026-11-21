package dragonshoard.binnie.extrabees.machines.hatchery;

import dragonshoard.binnie.core.machines.transfer.TransferRequest;
import dragonshoard.binnie.extrabees.machines.TileExtraBeeAlveary;
import dragonshoard.binnie.extrabees.utils.ComponentBeeModifier;
import dragonshoard.binnie.extrabees.utils.Utils;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.core.machines.Machine;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import java.util.Random;

public class ComponentFrameModifier extends ComponentBeeModifier implements IBeeModifier, IBeeListener {
	public ComponentFrameModifier(final Machine machine) {
		super(machine);
	}

	@Override
	public void onUpdate() {
		if (new Random().nextInt(2400) == 0) {
			TileEntity tile = this.getMachine().getTileEntity();
			if (tile instanceof TileExtraBeeAlveary) {
				final IBeeHousing house = ((TileExtraBeeAlveary) tile).getMultiblockLogic().getController();
				if (house != null && !house.getErrorLogic().hasErrors()) {
					final ItemStack queenStack = house.getBeeInventory().getQueen();
					final IBee queen = (queenStack.isEmpty()) ? null : Utils.getBeeRoot().getMember(queenStack);
					if (queen != null) {
						final ItemStack larvae = Utils.getBeeRoot().getMemberStack(Utils.getBeeRoot().getBee(queen.getGenome()), EnumBeeType.LARVAE);
						new TransferRequest(larvae, this.getInventory()).transfer(null, true);
					}
				}
			}
		}
	}
}
