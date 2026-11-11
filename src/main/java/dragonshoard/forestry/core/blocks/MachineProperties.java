package dragonshoard.forestry.core.blocks;

import java.util.function.Supplier;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.tiles.TileForestry;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.utils.BlockUtil;
import dragonshoard.forestry.core.utils.MigrationHelper;

public class MachineProperties<T extends TileForestry>
        implements IMachineProperties<T> {

    private final String name;
    private final Class<T> teClass;
    private final AABB boundingBox;

    @Nullable
    private Block block;

    @Nullable
    private Supplier<BlockEntityType<T>> blockEntityType;

    public MachineProperties(Class<T> teClass, String name) {
        this(teClass, name, new AABB(0, 0, 0, 1, 1, 1));
    }

    public MachineProperties(Class<T> teClass, String name, AABB boundingBox) {
        this.teClass = teClass;
        this.name = name;
        this.boundingBox = boundingBox;
    }

    public MachineProperties<T> setBlockEntityType(
            Supplier<BlockEntityType<T>> blockEntityType) {
        this.blockEntityType = blockEntityType;
        return this;
    }

    @Override
    public void setBlock(Block block) {
        this.block = block;
    }

    @Nullable
    @Override
    public Block getBlock() {
        return block;
    }

    @Override
    public AABB getBoundingBox(
            BlockGetter world,
            BlockPos pos,
            BlockState state) {
        return boundingBox;
    }

    @Nullable
    @Override
    public BlockHitResult collisionRayTrace(
            Level level,
            BlockPos pos,
            BlockState state,
            Vec3 startVec,
            Vec3 endVec) {
        return BlockUtil.collisionRayTrace(pos, startVec, endVec, boundingBox);
    }

    @Override
    public void registerTileEntity() {
        TileUtil.registerTile(teClass, name);
        MigrationHelper.addTileRemappingName(name, name);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        ResourceLocation registryName = BuiltInRegistries.ITEM.getKey(item);

        Preconditions.checkNotNull(
                registryName,
                "No registry name for item");

        manager.registerItemModel(item, 0, registryName.getPath());
    }

    @Nullable
    @Override
    public BlockEntity createTileEntity(BlockPos pos, BlockState state) {
        if (blockEntityType != null) {
            return blockEntityType.get().create(pos, state);
        }

        // Legacy tile classes still use the original two-argument constructor.
        try {
            return teClass
                    .getConstructor(BlockPos.class, BlockState.class)
                    .newInstance(pos, state);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(
                    "Failed to instantiate block entity of class " + teClass.getName(),
                    e);
        }
    }

    @Override
    public Class<T> getTeClass() {
        return teClass;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public boolean isFullCube(BlockState state) {
        return true;
    }
}
