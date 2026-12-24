package dragonshoard.core.item;

import dragonshoard.core.marker.volume.VolumeBox;
import dragonshoard.core.marker.volume.WorldSavedDataVolumeBoxes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class ItemVolumeBox extends ItemBC_Neptune {

    public ItemVolumeBox(String id) {
        super(id);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();

        if (level.isClientSide) {
            return InteractionResult.PASS;
        }

        BlockPos pos = context.getClickedPos();
        Direction facing = context.getClickedFace();
        BlockPos offset = pos.relative(facing);

        WorldSavedDataVolumeBoxes volumeBoxes =
            WorldSavedDataVolumeBoxes.get(level);

        VolumeBox current = volumeBoxes.getVolumeBoxAt(offset);

        if (current == null) {
            volumeBoxes.addVolumeBox(offset);
            volumeBoxes.setDirty();
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.FAIL;
    }
}