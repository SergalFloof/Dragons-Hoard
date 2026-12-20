
package dragonshoard.arboretum.lepidopterology.blocks;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class MaterialCocoon {

    public static final BlockBehaviour.Properties INSTANCE = createProperties();

    private MaterialCocoon() {
    }

    private static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOL)
                .strength(0.5F)
                .sound(SoundType.GRAVEL)
                .requiresCorrectToolForDrops()
                .ignitedByLava();
    }
}
