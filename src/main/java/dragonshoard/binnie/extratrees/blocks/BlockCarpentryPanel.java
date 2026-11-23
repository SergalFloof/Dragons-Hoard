
package dragonshoard.binnie.extratrees.blocks;

import dragonshoard.binnie.extratrees.modules.ModuleCarpentry;
import dragonshoard.forestry.core.blocks.BlockMetadata;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.design.DesignHelper;
import dragonshoard.forestry.design.blocks.DesignBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockCarpentryPanel extends BlockCarpentry {

    private static final VoxelShape DOWN_SHAPE =
            Block.box(0, 0, 0, 16, 1, 16);

    private static final VoxelShape UP_SHAPE =
            Block.box(0, 15, 0, 16, 16, 16);

    private static final VoxelShape NORTH_SHAPE =
            Block.box(0, 0, 0, 16, 16, 1);

    private static final VoxelShape SOUTH_SHAPE =
            Block.box(0, 0, 15, 16, 16, 16);

    private static final VoxelShape EAST_SHAPE =
            Block.box(15, 0, 0, 16, 16, 16);

    private static final VoxelShape WEST_SHAPE =
            Block.box(0, 0, 0, 1, 16, 16);

    private static final VoxelShape ITEM_SHAPE = DOWN_SHAPE;

    public BlockCarpentryPanel() {
        super("carpentryPanel");
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter world,
            BlockPos pos,
            CollisionContext context
    ) {
        DesignBlock block = getCarpentryBlock(world, pos);

        return switch (block.getFacing()) {
            case DOWN -> DOWN_SHAPE;
            case UP -> UP_SHAPE;
            case NORTH -> NORTH_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
            case EAST -> EAST_SHAPE;
            case WEST -> WEST_SHAPE;
        };
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter world,
            BlockPos pos,
            CollisionContext context
    ) {
        return getShape(state, world, pos, context);
    }

    @Override
    public VoxelShape getOcclusionShape(
            BlockState state,
            BlockGetter world,
            BlockPos pos
    ) {
        return Shapes.empty();
    }

    @Override
    public int getLightBlock(
            BlockState state,
            BlockGetter world,
            BlockPos pos
    ) {
        return 0;
    }

    @Override
    public boolean propagatesSkylightDown(
            BlockState state,
            BlockGetter world,
            BlockPos pos
    ) {
        return true;
    }

    @Override
    public AABB getItemBoundingBox() {
        return new AABB(0, 0, 0, 1, 0.0625, 1);
    }

    @Override
    public String getDisplayName(ItemStack itemStack) {
        DesignBlock block = DesignHelper.getDesignBlock(
                getDesignSystem(),
                TileEntityMetadata.getItemDamage(itemStack)
        );

        return Translator.translateToLocalFormatted(
                "extratrees.block.woodenpanel.name",
                block.getDesign().getName()
        );
    }

    @Override
    public DesignBlock getCarpentryBlock(
            BlockGetter world,
            BlockPos pos
    ) {
        return ModuleCarpentry.getCarpentryPanel(
                getDesignSystem(),
                TileEntityMetadata.getTileMetadata(world, pos)
        );
    }

    @Override
    public int getPlacedMeta(
            ItemStack item,
            Level world,
            BlockPos pos,
            Direction clickedBlock
    ) {
        DesignBlock block = ModuleCarpentry.getCarpentryPanel(
                getDesignSystem(),
                TileEntityMetadata.getItemDamage(item)
        );

        Direction facing = clickedBlock;

        if (!DesignHelper.isValidPanelPlacement(world, pos, facing)) {
            facing = null;

            for (Direction direction : Direction.values()) {
                if (DesignHelper.isValidPanelPlacement(
                        world,
                        pos,
                        direction
                )) {
                    facing = direction;
                    break;
                }
            }
        }

        if (facing == null) {
            return -1;
        }

        block.setFacing(facing);

        return block.getBlockMetadata(getDesignSystem());
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level world,
            BlockPos pos,
            Block neighborBlock,
            BlockPos neighborPos,
            boolean movedByPiston
    ) {
        super.neighborChanged(
                state,
                world,
                pos,
                neighborBlock,
                neighborPos,
                movedByPiston
        );

        if (world.isClientSide) {
            return;
        }

        DesignBlock block = getCarpentryBlock(world, pos);

        if (!DesignHelper.isValidPanelPlacement(
                world,
                pos,
                block.getFacing()
        )) {
            NonNullList<ItemStack> drops = NonNullList.create();

            BlockMetadata.getDrops(drops, this, world, pos);

            for (ItemStack stack : drops) {
                Block.popResource(world, pos, stack);
            }

            world.removeBlock(pos, false);
        }
    }
}
