
package dragonshoard.misc.quarry.block;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.api.properties.BuildCraftProperties;
import dragonshoard.core.block.BlockBCTile_Neptune;
import dragonshoard.core.block.IBlockWithFacing;
import dragonshoard.core.util.AdvancementUtil;
import dragonshoard.misc.quarry.tile.TileQuarry;
import dragonshoard.registry.BlockEntityReg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

import net.minecraftforge.common.capabilities.ForgeCapabilities;

public class BlockQuarry extends BlockBCTile_Neptune
        implements IBlockWithFacing {

	private static final ResourceLocation ADVANCEMENT =
	        new ResourceLocation("buildcraftbuilders", "shaping_the_world");

    public BlockQuarry(Properties properties, String id) {
        super(properties, id);
    }

    @Override
    protected void addProperties(List<Property<?>> properties) {
        super.addProperties(properties);
        properties.addAll(BuildCraftProperties.CONNECTED_MAP.values());
    }

    private boolean isConnected(
            LevelReader level,
            BlockPos pos,
            BlockState state,
            Direction side
    ) {
        Direction direction = side;

        if (side.getAxis().isHorizontal()) {
            Direction facing = state.getValue(getFacingProperty());

            int horizontalIndex =
                    (side.get2DDataValue()
                            + 2
                            + facing.get2DDataValue()) & 3;

            direction = Direction.from2DDataValue(horizontalIndex);
        }

        var neighbour = level.getBlockEntity(pos.relative(direction));

        return neighbour != null
                && neighbour.getCapability(
                        ForgeCapabilities.ITEM_HANDLER,
                        direction.getOpposite()
                ).isPresent();
    }

    @Override
    public BlockState getStateForPlacement(
            net.minecraft.world.item.context.BlockPlaceContext context
    ) {
        return super.getStateForPlacement(context);
    }

    @Override
    public void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder
    ) {
        super.createBlockStateDefinition(builder);

        for (Property<Boolean> property :
                BuildCraftProperties.CONNECTED_MAP.values()) {
            builder.add(property);
        }
    }

    @Nullable
    @Override
    protected TileQuarry createTileEntity(BlockPos pos, BlockState state) {
        return new TileQuarry(
                BlockEntityReg.QUARRY.get(),
                pos,
                state
        );
    }

    @Override
    public boolean canBeRotated(
            Level level,
            BlockPos pos,
            BlockState state
    ) {
        return false;
    }

    @Override
    public SoundType getSoundType(
            BlockState state,
            LevelReader level,
            BlockPos pos,
            @Nullable Entity entity
    ) {
        return SoundType.ANVIL;
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            @Nullable LivingEntity placer,
            net.minecraft.world.item.ItemStack stack
    ) {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (!level.isClientSide && placer instanceof ServerPlayer player) {
            AdvancementUtil.unlockAdvancement(player, ADVANCEMENT);
        }
    }
}
