
package dragonshoard.core.util.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import dragonshoard.api.core.IAreaProvider;
import dragonshoard.api.core.IBox;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Box implements IBox {

    private BlockPos min;
    private BlockPos max;

    public Box() {
        reset();
    }

    public Box(BlockPos min, BlockPos max) {
        this();
        this.min = min(min, max);
        this.max = max(min, max);
    }

    public Box(BlockEntity blockEntity) {
        this(blockEntity.getBlockPos(), blockEntity.getBlockPos());
    }

    public void reset() {
        min = null;
        max = null;
    }

    public boolean isInitialized() {
        return min != null && max != null;
    }

    public void extendToEncompassBoth(BlockPos newMin, BlockPos newMax) {
        min = min(min, newMin, newMax);
        max = max(max, newMin, newMax);
    }

    public void setMin(BlockPos min) {
        if (min == null) {
            return;
        }

        this.min = min;
        max = max(min, max);
    }

    public void setMax(BlockPos max) {
        if (max == null) {
            return;
        }

        min = min(min, max);
        this.max = max;
    }

    public void initialize(IBox box) {
        reset();

        if (box != null) {
            extendToEncompassBoth(box.min(), box.max());
        }
    }

    public void initialize(IAreaProvider areaProvider) {
        reset();

        if (areaProvider != null) {
            extendToEncompassBoth(areaProvider.min(), areaProvider.max());
        }
    }

    public void initialize(CompoundTag tag) {
        reset();

        if (tag.contains("xMin")) {
            min = new BlockPos(
                    tag.getInt("xMin"),
                    tag.getInt("yMin"),
                    tag.getInt("zMin")
            );

            max = new BlockPos(
                    tag.getInt("xMax"),
                    tag.getInt("yMax"),
                    tag.getInt("zMax")
            );
        } else {
            min = readBlockPos(tag, "min");
            max = readBlockPos(tag, "max");
        }

        if (min != null && max != null) {
            extendToEncompassBoth(min, max);
        } else {
            reset();
        }
    }

    public void writeToNBT(CompoundTag tag) {
        if (min != null) {
            writeBlockPos(tag, "min", min);
        }

        if (max != null) {
            writeBlockPos(tag, "max", max);
        }
    }

    public CompoundTag writeToNBT() {
        CompoundTag tag = new CompoundTag();
        writeToNBT(tag);
        return tag;
    }

    public void initializeCenter(BlockPos center, int size) {
        initializeCenter(center, new Vec3i(size, size, size));
    }

    public void initializeCenter(BlockPos center, Vec3i size) {
        extendToEncompassBoth(
                center.subtract(size),
                center.offset(size)
        );
    }

    public List<BlockPos> getBlocksInArea() {
        List<BlockPos> blocks = new ArrayList<>();

        if (!isInitialized()) {
            return blocks;
        }

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            blocks.add(pos.immutable());
        }

        return blocks;
    }

    public List<BlockPos> getBlocksOnEdge() {
        List<BlockPos> blocks = new ArrayList<>();

        if (!isInitialized()) {
            return blocks;
        }

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (isOnEdge(pos)) {
                blocks.add(pos.immutable());
            }
        }

        return blocks;
    }

    @Override
    public Box expand(int amount) {
        if (!isInitialized()) {
            return this;
        }

        BlockPos offset = new BlockPos(amount, amount, amount);

        setMin(min.subtract(offset));
        setMax(max.offset(offset));

        return this;
    }

    @Override
    public Box contract(int amount) {
        return expand(-amount);
    }

    @Override
    public boolean contains(Vec3 pos) {
        if (!isInitialized()) {
            return false;
        }

        AABB bounds = getBoundingBox();

        return pos.x >= bounds.minX
                && pos.x < bounds.maxX
                && pos.y >= bounds.minY
                && pos.y < bounds.maxY
                && pos.z >= bounds.minZ
                && pos.z < bounds.maxZ;
    }

    public boolean contains(BlockPos pos) {
        return contains(Vec3.atLowerCornerOf(pos));
    }

    @Override
    public BlockPos min() {
        return min;
    }

    @Override
    public BlockPos max() {
        return max;
    }

    @Override
    public BlockPos size() {
        if (!isInitialized()) {
            return BlockPos.ZERO;
        }

        return max.subtract(min).offset(1, 1, 1);
    }

    public BlockPos center() {
        if (!isInitialized()) {
            return BlockPos.ZERO;
        }

        return BlockPos.containing(centerExact());
    }

    public Vec3 centerExact() {
        if (!isInitialized()) {
            return Vec3.ZERO;
        }

        return Vec3.atLowerCornerOf(size())
                .scale(0.5)
                .add(Vec3.atLowerCornerOf(min));
    }

    @Override
    public String toString() {
        return "Box[min = " + min + ", max = " + max + "]";
    }

    public Box extendToEncompass(IBox box) {
        if (box != null) {
            extendToEncompassBoth(box.min(), box.max());
        }

        return this;
    }

    public AABB getBoundingBox() {
        if (!isInitialized()) {
            return new AABB(0, 0, 0, 0, 0, 0);
        }

        return new AABB(
                min.getX(),
                min.getY(),
                min.getZ(),
                max.getX() + 1,
                max.getY() + 1,
                max.getZ() + 1
        );
    }

    public Box extendToEncompass(Vec3 pos) {
        if (pos == null) {
            return this;
        }

        setMin(min(min, BlockPos.containing(
                Math.floor(pos.x),
                Math.floor(pos.y),
                Math.floor(pos.z)
        )));

        setMax(max(max, BlockPos.containing(
                Math.ceil(pos.x),
                Math.ceil(pos.y),
                Math.ceil(pos.z)
        )));

        return this;
    }

    public Box extendToEncompass(BlockPos pos) {
        if (pos != null) {
            setMin(min(min, pos));
            setMax(max(max, pos));
        }

        return this;
    }

    @Override
    public double distanceTo(BlockPos pos) {
        return Math.sqrt(distanceToSquared(pos));
    }

    @Override
    public double distanceToSquared(BlockPos pos) {
        if (!isInitialized()) {
            return Double.POSITIVE_INFINITY;
        }

        return closestInsideTo(pos).distSqr(pos);
    }

    public BlockPos closestInsideTo(BlockPos pos) {
        return new BlockPos(
                clamp(pos.getX(), min.getX(), max.getX()),
                clamp(pos.getY(), min.getY(), max.getY()),
                clamp(pos.getZ(), min.getZ(), max.getZ())
        );
    }

    @Override
    public BlockPos getRandomBlockPos(Random random) {
        if (!isInitialized()) {
            return BlockPos.ZERO;
        }

        return new BlockPos(
                random.nextInt(min.getX(), max.getX() + 1),
                random.nextInt(min.getY(), max.getY() + 1),
                random.nextInt(min.getZ(), max.getZ() + 1)
        );
    }

    public boolean isCorner(BlockPos pos) {
        return getBoxAxisCount(pos) == 3;
    }

    public boolean isOnEdge(BlockPos pos) {
        return getBoxAxisCount(pos) >= 2;
    }

    public boolean isOnFace(BlockPos pos) {
        return getBoxAxisCount(pos) >= 1;
    }

    private int getBoxAxisCount(BlockPos pos) {
        if (!isInitialized() || pos == null) {
            return 0;
        }

        int same = 0;

        if (pos.getX() == min.getX() || pos.getX() == max.getX()) {
            same++;
        } else if (pos.getX() < min.getX() || pos.getX() > max.getX()) {
            return 0;
        }

        if (pos.getY() == min.getY() || pos.getY() == max.getY()) {
            same++;
        } else if (pos.getY() < min.getY() || pos.getY() > max.getY()) {
            return 0;
        }

        if (pos.getZ() == min.getZ() || pos.getZ() == max.getZ()) {
            same++;
        } else if (pos.getZ() < min.getZ() || pos.getZ() > max.getZ()) {
            return 0;
        }

        return same;
    }

    public boolean doesIntersectWith(Box box) {
        if (!isInitialized() || box == null || !box.isInitialized()) {
            return false;
        }

        return min.getX() <= box.max.getX()
                && max.getX() >= box.min.getX()
                && min.getY() <= box.max.getY()
                && max.getY() >= box.min.getY()
                && min.getZ() <= box.max.getZ()
                && max.getZ() >= box.min.getZ();
    }

    public Box getIntersect(Box box) {
        if (!doesIntersectWith(box)) {
            return null;
        }

        return new Box(
                max(min, box.min),
                min(max, box.max)
        );
    }

    public int getBlocksOnEdgeCount() {
        return getBlocksOnEdge().size();
    }

    public void readData(FriendlyByteBuf buffer) {
        if (buffer.readBoolean()) {
            min = buffer.readBlockPos();
            max = buffer.readBlockPos();
        } else {
            reset();
        }
    }

    public void writeData(FriendlyByteBuf buffer) {
        boolean valid = isInitialized();

        buffer.writeBoolean(valid);

        if (valid) {
            buffer.writeBlockPos(min);
            buffer.writeBlockPos(max);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }

        if (obj == null || obj.getClass() != getClass()) {
            return false;
        }

        Box box = (Box) obj;

        return Objects.equals(min, box.min)
                && Objects.equals(max, box.max);
    }

    @Override
    public int hashCode() {
        return Objects.hash(min, max);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static BlockPos min(BlockPos a, BlockPos b) {
        if (a == null) {
            return b;
        }

        if (b == null) {
            return a;
        }

        return new BlockPos(
                Math.min(a.getX(), b.getX()),
                Math.min(a.getY(), b.getY()),
                Math.min(a.getZ(), b.getZ())
        );
    }

    private static BlockPos min(BlockPos a, BlockPos b, BlockPos c) {
        return min(min(a, b), c);
    }

    private static BlockPos max(BlockPos a, BlockPos b) {
        if (a == null) {
            return b;
        }

        if (b == null) {
            return a;
        }

        return new BlockPos(
                Math.max(a.getX(), b.getX()),
                Math.max(a.getY(), b.getY()),
                Math.max(a.getZ(), b.getZ())
        );
    }

    private static BlockPos max(BlockPos a, BlockPos b, BlockPos c) {
        return max(max(a, b), c);
    }

    private static BlockPos readBlockPos(CompoundTag tag, String key) {
        if (!tag.contains(key)) {
            return null;
        }

        int[] values = tag.getIntArray(key);

        if (values.length == 3) {
            return new BlockPos(values[0], values[1], values[2]);
        }

        CompoundTag position = tag.getCompound(key);

        if (position.contains("x") && position.contains("y") && position.contains("z")) {
            return new BlockPos(
                    position.getInt("x"),
                    position.getInt("y"),
                    position.getInt("z")
            );
        }

        return null;
    }

    private static void writeBlockPos(CompoundTag tag, String key, BlockPos pos) {
        tag.putIntArray(key, new int[] {
                pos.getX(),
                pos.getY(),
                pos.getZ()
        });
    }
}
