package dragonshoard.arboretum.apiculture.trigger;

import dragonshoard.arboretum.apiculture.inventory.InventoryApiary;
import dragonshoard.arboretum.apiculture.tiles.TileApiary;
import dragonshoard.arboretum.core.triggers.Trigger;
import net.minecraft.world.level.block.entity.BlockEntity;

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