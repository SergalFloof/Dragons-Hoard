
package dragonshoard.forestry.apiculture;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.apiculture.FlowerManager;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.core.IBlockPosPredicate;
import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.api.genetics.IFlowerProvider;
import dragonshoard.forestry.core.utils.TickHelper;

public class HasFlowersCache implements INbtWritable, INbtReadable {

    private static final String NBT_KEY = "hasFlowerCache";
    private static final String NBT_KEY_FLOWERS = "flowers";

    private final int flowerCheckInterval;
    private final TickHelper tickHelper = new TickHelper();

    @Nullable
    private FlowerData flowerData;

    private final ArrayList<BlockPos> flowerCoords = new ArrayList<>();
    private final List<BlockState> flowers = new ArrayList<>();

    private boolean needsSync;

    public HasFlowersCache() {
        this(200);
    }

    public HasFlowersCache(int checkInterval) {
        this.flowerCheckInterval = checkInterval;
    }

    private static class FlowerData {

        private final String flowerType;
        private final Vec3i territory;
        private final IBlockPosPredicate flowerPredicate;

        private Iterator<BlockPos.MutableBlockPos> areaIterator;

        private FlowerData(IBee queen, IBeeHousing beeHousing) {
            IFlowerProvider flowerProvider =
                    queen.getGenome().getFlowerProvider();

            this.flowerType = flowerProvider.getFlowerType();
            this.territory = queen.getGenome().getTerritory();

            this.flowerPredicate =
                    FlowerManager.flowerRegistry
                            .createAcceptedFlowerPredicate(flowerType);

            this.areaIterator =
                    FlowerManager.flowerRegistry
                            .getAreaIterator(beeHousing, queen);
        }

        private void resetIterator(IBee queen, IBeeHousing beeHousing) {
            this.areaIterator =
                    FlowerManager.flowerRegistry
                            .getAreaIterator(beeHousing, queen);
        }
    }

    public void update(IBee queen, IBeeHousing beeHousing) {
        if (flowerData == null) {
            flowerData = new FlowerData(queen, beeHousing);
            flowerCoords.clear();
            flowers.clear();
        }

        Level level = beeHousing.getWorldObj();

        if (level == null) {
            return;
        }

        tickHelper.onTick();

        if (!flowerCoords.isEmpty()
                && tickHelper.updateOnInterval(flowerCheckInterval)) {

            Iterator<BlockPos> iterator = flowerCoords.iterator();

            while (iterator.hasNext()) {
                BlockPos flowerPos = iterator.next();

                if (level.isLoaded(flowerPos)
                        && !flowerData.flowerPredicate.test(level, flowerPos)) {
                    iterator.remove();
                    flowers.clear();
                    needsSync = true;
                }
            }
        }

        int flowerCount = flowerCoords.size();
        int ticksPerCheck = 1 + (flowerCount * flowerCount);

        if (tickHelper.updateOnInterval(ticksPerCheck)) {
            if (flowerData.areaIterator.hasNext()) {
                BlockPos.MutableBlockPos blockPos =
                        flowerData.areaIterator.next();

                if (flowerData.flowerPredicate.test(level, blockPos)) {
                    addFlowerPos(blockPos.immutable());
                }
            } else {
                flowerData.resetIterator(queen, beeHousing);
            }
        }
    }

    public boolean hasFlowers() {
        return !flowerCoords.isEmpty();
    }

    public boolean needsSync() {
        boolean result = needsSync;
        needsSync = false;
        return result;
    }

    public void onNewQueen(IBee queen, IBeeHousing housing) {
        if (flowerData != null) {
            IBeeGenome genome = queen.getGenome();

            String flowerType =
                    genome.getFlowerProvider().getFlowerType();

            if (!flowerData.flowerType.equals(flowerType)
                    || !flowerData.territory.equals(genome.getTerritory())) {

                flowerData = new FlowerData(queen, housing);
                flowerCoords.clear();
                flowers.clear();
                needsSync = true;
            }
        }
    }

    public List<BlockPos> getFlowerCoords() {
        return Collections.unmodifiableList(flowerCoords);
    }

    public List<BlockState> getFlowers(Level level) {
        if (flowers.isEmpty() && !flowerCoords.isEmpty()) {
            for (BlockPos flowerCoord : flowerCoords) {
                flowers.add(level.getBlockState(flowerCoord));
            }
        }

        return Collections.unmodifiableList(flowers);
    }

    public void addFlowerPos(BlockPos blockPos) {
        flowerCoords.add(blockPos);
        flowers.clear();
        needsSync = true;
    }

    public void forceLookForFlowers(IBee queen, IBeeHousing housing) {
        if (flowerData != null) {
            flowerCoords.clear();
            flowers.clear();

            flowerData.resetIterator(queen, housing);

            Level level = housing.getWorldObj();

            if (level == null) {
                return;
            }

            while (flowerData.areaIterator.hasNext()) {
                BlockPos.MutableBlockPos blockPos =
                        flowerData.areaIterator.next();

                if (flowerData.flowerPredicate.test(level, blockPos)) {
                    addFlowerPos(blockPos.immutable());
                }
            }
        }
    }

    @Override
    public void readFromNBT(CompoundTag tag) {
        if (!tag.contains(NBT_KEY, CompoundTag.TAG_COMPOUND)) {
            return;
        }

        CompoundTag cacheTag = tag.getCompound(NBT_KEY);

        flowerCoords.clear();

        if (cacheTag.contains(NBT_KEY_FLOWERS, CompoundTag.TAG_INT_ARRAY)) {
            int[] flowersList = cacheTag.getIntArray(NBT_KEY_FLOWERS);

            if (flowersList.length % 3 == 0) {
                int flowerCount = flowersList.length / 3;

                flowerCoords.ensureCapacity(flowerCount);

                for (int i = 0; i < flowerCount; i++) {
                    int index = i * 3;

                    BlockPos flowerPos = new BlockPos(
                            flowersList[index],
                            flowersList[index + 1],
                            flowersList[index + 2]
                    );

                    flowerCoords.add(flowerPos);
                }

                needsSync = true;
            }
        }

        flowers.clear();
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        CompoundTag cacheTag = new CompoundTag();

        if (!flowerCoords.isEmpty()) {
            int[] flowersList = new int[flowerCoords.size() * 3];

            int i = 0;

            for (BlockPos flowerPos : flowerCoords) {
                flowersList[i] = flowerPos.getX();
                flowersList[i + 1] = flowerPos.getY();
                flowersList[i + 2] = flowerPos.getZ();

                i += 3;
            }

            cacheTag.putIntArray(NBT_KEY_FLOWERS, flowersList);
        }

        tag.put(NBT_KEY, cacheTag);

        return tag;
    }

    public void writeData(FriendlyByteBuf data) {
        int size = flowerCoords.size();

        data.writeVarInt(size);

        for (BlockPos pos : flowerCoords) {
            data.writeVarInt(pos.getX());
            data.writeVarInt(pos.getY());
            data.writeVarInt(pos.getZ());
        }
    }

    public void readData(FriendlyByteBuf data) {
        flowerCoords.clear();
        flowers.clear();

        int size = data.readVarInt();

        for (int i = 0; i < size; i++) {
            BlockPos pos = new BlockPos(
                    data.readVarInt(),
                    data.readVarInt(),
                    data.readVarInt()
            );

            flowerCoords.add(pos);
        }

        needsSync = false;
    }
}
