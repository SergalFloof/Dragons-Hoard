
package dragonshoard.binnie.extrabees.machines.hatchery;

import dragonshoard.binnie.extrabees.machines.TileExtraBeeAlveary;
import dragonshoard.binnie.extrabees.utils.ComponentBeeModifier;
import dragonshoard.binnie.extrabees.utils.Utils;

import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeRoot;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.transfer.TransferRequest;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;

public class ComponentFrameModifier extends ComponentBeeModifier
        implements IBeeModifier, IBeeListener {

    public ComponentFrameModifier(final Machine machine) {
        super(machine);
    }

    @Override
    public void onUpdate() {
        Level level = this.getMachine().getWorld();

        if (level.random.nextInt(2400) != 0) {
            return;
        }

        BlockEntity tile = this.getMachine().getTileEntity();

        if (!(tile instanceof TileExtraBeeAlveary alveary)) {
            return;
        }

        IBeeHousing house = alveary.getMultiblockLogic().getController();

        if (house == null || house.getErrorLogic().hasErrors()) {
            return;
        }

        ItemStack queenStack = house.getBeeInventory().getQueen();

        if (queenStack.isEmpty()) {
            return;
        }

        IBeeRoot beeRoot = Utils.getBeeRoot();
        IBee queen = beeRoot.getMember(queenStack);

        if (queen == null) {
            return;
        }

        ItemStack larvae = beeRoot.getMemberStack(
                beeRoot.getBee(queen.getGenome()),
                EnumBeeType.LARVAE
        );

        new TransferRequest(larvae, this.getInventory())
                .transfer(null, true);
    }
}
