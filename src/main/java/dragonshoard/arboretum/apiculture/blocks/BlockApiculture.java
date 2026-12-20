package dragonshoard.arboretum.apiculture.blocks;

import dragonshoard.arboretum.core.blocks.BlockBase;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class BlockApiculture extends BlockBase<BlockTypeApiculture> {

    public BlockApiculture(BlockTypeApiculture type) {
        super(type, BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0F, 3.0F)
                .sound(SoundType.WOOD));
    }
}