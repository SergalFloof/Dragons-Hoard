
package dragonshoard.forestry.core.models;

import javax.annotation.Nullable;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public class BlockModelEntry {

    public final ResourceLocation blockModelLocation;

    @Nullable
    public final ModelResourceLocation itemModelLocation;

    public final BakedModel model;

    public final boolean addStateMapper;

    public final Block block;

    public BlockModelEntry(
            ResourceLocation blockModelLocation,
            @Nullable ModelResourceLocation itemModelLocation,
            BakedModel model,
            Block block) {
        this(blockModelLocation, itemModelLocation, model, block, true);
    }

    public BlockModelEntry(
            ResourceLocation blockModelLocation,
            @Nullable ModelResourceLocation itemModelLocation,
            BakedModel model,
            Block block,
            boolean addStateMapper) {
        this.blockModelLocation = blockModelLocation;
        this.itemModelLocation = itemModelLocation;
        this.model = model;
        this.block = block;
        this.addStateMapper = addStateMapper;
    }
}
