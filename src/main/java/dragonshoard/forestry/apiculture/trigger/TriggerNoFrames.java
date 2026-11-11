package forestry.apiculture.trigger;

import net.minecraft.world.level.block.entity.BlockEntity;

import forestry.apiculture.inventory.InventoryApiary;
import forestry.apiculture.tiles.TileApiary;
import forestry.core.triggers.Trigger;

public class TriggerNoFrames extends Trigger {

    public TriggerNoFrames() {
        super("noFrames", "no_frames");
    }

    /**
     * Returns true if the apiary has no frames installed.
     */
    @Override
    public boolean isTriggerActive(BlockEntity blockEntity) {
        if (!(blockEntity instanceof TileApiary apiary)) {
            return false;
        }

        InventoryApiary inventory =
                (InventoryApiary) apiary.getApiaryInventory();

        return inventory.getFrames().isEmpty();
    }
}