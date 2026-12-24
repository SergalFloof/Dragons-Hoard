
package dragonshoard.core.block;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.api.properties.BuildCraftProperties;
import dragonshoard.core.registry.TagManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;

public class BlockBCBase_Neptune extends Block {

    public static final Property<Direction> PROP_FACING =
            BuildCraftProperties.BLOCK_FACING;

    public static final Property<Direction> BLOCK_FACING_6 =
            BuildCraftProperties.BLOCK_FACING_6;

    public final String id;

    public BlockBCBase_Neptune(Properties properties, String id) {
        super(properties.strength(5.0F, 10.0F).sound(SoundType.METAL));

        this.id = id == null ? "" : id;

        if (!this.id.isEmpty()) {
            TagManager.getTag(
                    this.id,
                    TagManager.EnumTagType.UNLOCALIZED_NAME
            );
            TagManager.getTag(
                    this.id,
                    TagManager.EnumTagType.REGISTRY_NAME
            );
            TagManager.getTag(
                    this.id,
                    TagManager.EnumTagType.CREATIVE_TAB
            );
        }

        if (this instanceof IBlockWithFacing facingBlock) {
            registerDefaultState(
                    defaultBlockState().setValue(
                            facingBlock.getFacingProperty(),
                            Direction.NORTH
                    )
            );
        }
    }

    protected void addProperties(List<Property<?>> properties) {
        if (this instanceof IBlockWithFacing facingBlock) {
            properties.add(facingBlock.getFacingProperty());
        }
    }

    @Override
    public void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder
    ) {
        List<Property<?>> properties = new ArrayList<>();
        addProperties(properties);

        for (Property<?> property : properties) {
            addProperty(builder, property);
        }
    }

    private static <T extends Comparable<T>> void addProperty(
            StateDefinition.Builder<Block, BlockState> builder,
            Property<T> property
    ) {
        builder.add(property);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        if (this instanceof IBlockWithFacing facingBlock) {
            Property<Direction> property = facingBlock.getFacingProperty();

            state = state.setValue(
                    property,
                    rotation.rotate(state.getValue(property))
            );
        }

        return state;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        if (this instanceof IBlockWithFacing facingBlock) {
            Property<Direction> property = facingBlock.getFacingProperty();

            state = state.setValue(
                    property,
                    mirror.mirror(state.getValue(property))
            );
        }

        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);

        if (state == null) {
            return null;
        }

        if (this instanceof IBlockWithFacing facingBlock) {
            Direction orientation = context.getHorizontalDirection();
            BlockPos pos = context.getClickedPos();

            if (facingBlock.canFaceVertically()) {
                Vec3 eyePosition = context.getPlayer() == null
                        ? context.getClickLocation()
                        : context.getPlayer().getEyePosition();

                double xDistance = Math.abs(eyePosition.x - pos.getX());
                double zDistance = Math.abs(eyePosition.z - pos.getZ());

                if (xDistance < 2.0D && zDistance < 2.0D) {
                    double yDistance = eyePosition.y - pos.getY();

                    if (yDistance > 2.0D) {
                        orientation = Direction.DOWN;
                    }

                    if (pos.getY() - eyePosition.y > 0.0D) {
                        orientation = Direction.UP;
                    }
                }
            }

            state = state.setValue(
                    facingBlock.getFacingProperty(),
                    orientation.getOpposite()
            );
        }

        return state;
    }

    public static boolean isExceptBlockForAttachWithPiston(Block block) {
        return Block.isExceptionForConnection(block.defaultBlockState());
    }
}
