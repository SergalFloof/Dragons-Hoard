
package dragonshoard.binnie.extratrees.blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class BlockDrink extends Block {

    public BlockDrink() {
        super(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.NONE)
                        .strength(0.3F)
                        .sound(SoundType.GLASS)
        );
    }
}
