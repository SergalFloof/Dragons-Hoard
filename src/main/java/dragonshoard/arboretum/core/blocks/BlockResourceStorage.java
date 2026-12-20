package dragonshoard.arboretum.core.blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * A resource storage block associated with one resource type.
 *
 * Each resource type is registered as its own block, rather than as a
 * metadata variant of a shared block.
 */
public class BlockResourceStorage extends Block {
    private final EnumResourceType resourceType;

    public BlockResourceStorage(EnumResourceType resourceType) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(3.0F, 5.0F)
                .sound(SoundType.METAL));

        this.resourceType = resourceType;
    }

    public EnumResourceType getResourceType() {
        return resourceType;
    }
}
