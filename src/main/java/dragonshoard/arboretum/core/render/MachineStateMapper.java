
package dragonshoard.arboretum.core.render;

import com.google.common.collect.Maps;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.blocks.IBlockType;
import dragonshoard.arboretum.core.blocks.IMachinePropertiesTesr;
import dragonshoard.core.client.render.BlockStateMapper;

@OnlyIn(Dist.CLIENT)
public class MachineStateMapper<
        T extends Enum<T> & IBlockType & StringRepresentable
> extends BlockStateMapper {

    private final T type;

    @Nullable
    private final String directory;

    public MachineStateMapper(T type) {
        this(type, null);
    }

    public MachineStateMapper(T type, @Nullable String directory) {
        this.type = type;
        this.directory = directory;
    }

    public Map<BlockState, ModelResourceLocation> putStateModelLocations(Block block) {
        if (!(type.getMachineProperties() instanceof IMachinePropertiesTesr<?>)) {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState state = block.defaultBlockState()
                        .setValue(BlockBase.FACING, facing);

                LinkedHashMap<Property<?>, Comparable<?>> properties =
                        Maps.newLinkedHashMap(state.getValues());

                ResourceLocation blockLocation =
                        BuiltInRegistries.BLOCK.getKey(block);

                String path = (directory != null ? directory : "")
                        + blockLocation.getPath();

                ResourceLocation modelLocation = new ResourceLocation(
                        blockLocation.getNamespace(),
                        path
                );

                mapStateModelLocations.put(
                        state,
                        new ModelResourceLocation(
                                modelLocation,
                                getPropertyString(properties)
                        )
                );
            }
        }

        return mapStateModelLocations;
    }
}
