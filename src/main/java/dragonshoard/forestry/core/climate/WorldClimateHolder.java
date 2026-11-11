
package dragonshoard.forestry.core.climate;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.Mth;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.api.climate.IClimateTransformer;
import dragonshoard.forestry.api.climate.IWorldClimateHolder;
import dragonshoard.forestry.api.climate.Position2D;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.core.utils.NBTUtilForestry;

import it.unimi.dsi.fastutil.longs.Long2LongArrayMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public class WorldClimateHolder extends SavedData implements IWorldClimateHolder {

	private static final TransformerData DEFAULT_DATA = new TransformerData(
			0L, ClimateStateHelper.INSTANCE.absent(), 0, false, new long[0]
			);

	static final String NAME = "forestry_climate";

	private static final String TRANSFORMERS_KEY = "Transformers";
	private static final String CHUNK_KEY = "Chunk";
	private static final String TRANSFORMERS_DATA_KEY = "Data";
	private static final String STATE_DATA_KEY = "Data";
	private static final String POS_KEY = "Pos";
	private static final String RANGE_KEY = "Range";
	private static final String CIRCULAR_KEY = "circular";
	private static final String CHUNKS_KEY = "Chunks";

	private final Long2ObjectMap<TransformerData> transformers = new Long2ObjectOpenHashMap<>();
	private final Long2ObjectMap<long[]> transformersByChunk = new Long2ObjectOpenHashMap<>();
	private final Long2LongMap chunkUpdates = new Long2LongArrayMap();

	@Nullable
	private Level level;


	public WorldClimateHolder() {
	}

	public static WorldClimateHolder load(CompoundTag tag) {
		WorldClimateHolder holder = new WorldClimateHolder();
		holder.loadData(tag);
		return holder;
	}


	private void loadData(CompoundTag nbt) {
		transformers.clear();
		transformersByChunk.clear();
		chunkUpdates.clear();

		ListTag transformerData = nbt.getList(TRANSFORMERS_KEY, Tag.TAG_COMPOUND);
		for (int i = 0; i < transformerData.size(); i++) {
			TransformerData data = new TransformerData(transformerData.getCompound(i));
			transformers.put(data.position, data);
		}

		ListTag chunkData = nbt.getList(CHUNK_KEY, Tag.TAG_COMPOUND);
		for (int i = 0; i < chunkData.size(); i++) {
			CompoundTag tag = chunkData.getCompound(i);
			long pos = tag.getLong(POS_KEY);
			long[] chunkTransformers = NBTUtilForestry.getLongArray(tag.get(TRANSFORMERS_DATA_KEY));
			transformersByChunk.put(pos, chunkTransformers);
		}
	}

	public void setWorld(@Nullable Level level) {
		this.level = level;
	}

	@Override
	public CompoundTag save(CompoundTag compound) {
		ListTag transformerData = new ListTag();

		for (Map.Entry<Long, TransformerData> entry : transformers.entrySet()) {
			transformerData.add(entry.getValue().writeToNBT(new CompoundTag()));
		}

		compound.put(TRANSFORMERS_KEY, transformerData);

		ListTag chunkData = new ListTag();
		for (Map.Entry<Long, long[]> entry : transformersByChunk.entrySet()) {
			CompoundTag tag = new CompoundTag();
			tag.putLong(POS_KEY, entry.getKey());
			tag.put(TRANSFORMERS_DATA_KEY, new LongArrayTag(entry.getValue()));
			chunkData.add(tag);
		}

		compound.put(CHUNK_KEY, chunkData);
		return compound;
	}

	@Override
	public IClimateState getClimate(long position) {
		return transformers.getOrDefault(position, DEFAULT_DATA).climateState;
	}

	@Override
	public void addTransformer(long chunkPos, long transformerPos) {
		long[] oldData = transformersByChunk.get(chunkPos);
		long[] newData;

		if (oldData != null) {
			for (long pos : oldData) {
				if (pos == transformerPos) {
					return;
				}
			}
			newData = Arrays.copyOf(oldData, oldData.length + 1);
		} else {
			newData = new long[1];
		}

		newData[newData.length - 1] = transformerPos;
		transformersByChunk.put(chunkPos, newData);
		setDirty();
		markChunkUpdate(chunkPos);
	}

	@Override
	public void removeTransformer(long chunkPos, long transformerPos) {
		long[] oldData = transformersByChunk.get(chunkPos);
		if (oldData == null) {
			return;
		}

		for (int i = 0; i < oldData.length; i++) {
			if (oldData[i] == transformerPos) {
				if (oldData.length == 1) {
					transformersByChunk.remove(chunkPos);
					chunkUpdates.remove(chunkPos);
				} else {
					long[] newData = new long[oldData.length - 1];
					System.arraycopy(oldData, 0, newData, 0, i);
					System.arraycopy(oldData, i + 1, newData, i, oldData.length - i - 1);
					transformersByChunk.put(chunkPos, newData);
				}

				setDirty();
				markChunkUpdate(chunkPos);
				return;
			}
		}
	}

	private void markChunkUpdate(long chunkPos) {
		if (level != null) {
			chunkUpdates.put(chunkPos, level.getGameTime());
		}
	}

	@Override
	public void updateTransformer(IClimateTransformer transformer) {
		BlockPos position = transformer.getCoordinates();
		long longPos = position.asLong();
		TransformerData data = transformers.get(longPos);

		if (data != null) {
			boolean needChunkUpdate =
					data.range != transformer.getRange()
					|| data.circular != transformer.isCircular()
					|| data.chunks.length == 0;

			boolean needClimateUpdate = !data.climateState.equals(transformer.getCurrent());
			data.climateState = transformer.getCurrent().toImmutable();

			if (needChunkUpdate) {
				data.circular = transformer.isCircular();
				data.range = transformer.getRange();
				data.chunks = updateTransformerChunks(transformer, needClimateUpdate);
			} else if (needClimateUpdate) {
				for (long chunkPos : data.chunks) {
					markChunkUpdate(chunkPos);
				}
			}
		} else {
			long[] transformerChunks = updateTransformerChunks(transformer, false);
			transformers.put(
					longPos,
					new TransformerData(
							longPos,
							transformer.getCurrent().toImmutable(),
							transformer.getRange(),
							transformer.isCircular(),
							transformerChunks
							)
					);
		}

		setDirty();
	}

	private long[] updateTransformerChunks(IClimateTransformer transformer, boolean forceDirty) {
		BlockPos transformerPos = transformer.getCoordinates();
		long longPos = transformerPos.asLong();
		int range = transformer.getRange();
		Set<Long> chunkSet = new HashSet<>();

		for (int x = transformerPos.getX() - range; x <= transformerPos.getX() + range; x += 16) {
			for (int z = transformerPos.getZ() - range; z <= transformerPos.getZ() + range; z += 16) {
				long chunkPos = ChunkPos.asLong(x >> 4, z >> 4);
				addTransformer(chunkPos, longPos);
				chunkSet.add(chunkPos);

				if (forceDirty) {
					markChunkUpdate(chunkPos);
				}
			}
		}

		return chunkSet.stream().mapToLong(Long::longValue).toArray();
	}

	@Override
	public void removeTransformer(IClimateTransformer transformer) {
		removeTransformerChunks(transformer);
		transformers.remove(transformer.getCoordinates().asLong());
		setDirty();
	}

	private void removeTransformerChunks(IClimateTransformer transformer) {
		TransformerData data = transformers.get(transformer.getCoordinates().asLong());
		if (data == null) {
			return;
		}

		for (long chunkPos : data.chunks) {
			removeTransformer(chunkPos, data.position);
		}
	}

	@Override
	public int getRange(long position) {
		return transformers.getOrDefault(position, DEFAULT_DATA).range;
	}

	@Override
	public boolean isCircular(long position) {
		return transformers.getOrDefault(position, DEFAULT_DATA).circular;
	}

	@Override
	public boolean isPositionInTransformerRange(long position, Position2D blockPos) {
		BlockPos pos = BlockPos.of(position);
		int range = getRange(position);

		if (isCircular(position)) {
			double distance = Math.round(blockPos.getDistance(pos));
			return range > 0 && distance <= range;
		}

		return Mth.abs(blockPos.getX() - pos.getX()) <= range
				&& Mth.abs(blockPos.getZ() - pos.getZ()) <= range;
	}

	@Override
	public IClimateState getState(BlockPos pos) {
		long chunkPos = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);

		if (!transformersByChunk.containsKey(chunkPos)) {
			return ClimateStateHelper.INSTANCE.absent();
		}

		double transformerCount = 0;
		IClimateState state = ClimateStateHelper.INSTANCE.mutableZero();

		for (long transformerPos : transformersByChunk.get(chunkPos)) {
			if (isPositionInTransformerRange(transformerPos, new Position2D(pos))) {
				state = state.add(getClimate(transformerPos));
				transformerCount++;
			}
		}

		return transformerCount > 0
				? state.multiply(1.0D / transformerCount).toImmutable()
						: ClimateStateHelper.INSTANCE.absent();
	}

	@Override
	public boolean hasTransformers(BlockPos pos) {
		return transformersByChunk.containsKey(
				ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4)
				);
	}

	@Override
	public long getLastUpdate(BlockPos pos) {
		return getLastUpdate(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
	}

	@Override
	public long getLastUpdate(long chunkPos) {
		return chunkUpdates.get(chunkPos);
	}

	private static class TransformerData implements INbtWritable {
		private IClimateState climateState = ClimateStateHelper.INSTANCE.absent();
		private int range;
		private boolean circular;
		private long position;
		private long[] chunks = new long[0];

		private TransformerData(
				long position,
				IClimateState climateState,
				int range,
				boolean circular,
				long[] chunks
				) {
			this.position = position;
			this.climateState = climateState;
			this.range = range;
			this.circular = circular;
			this.chunks = chunks;
		}

		private TransformerData(CompoundTag nbt) {
			position = nbt.getLong(POS_KEY);
			range = nbt.getInt(RANGE_KEY);
			climateState = ClimateStateHelper.INSTANCE.create(nbt.getCompound(STATE_DATA_KEY));
			circular = nbt.getBoolean(CIRCULAR_KEY);
			chunks = NBTUtilForestry.getLongArray(nbt.get(CHUNKS_KEY));
		}

		@Override
		public CompoundTag writeToNBT(CompoundTag nbt) {
			nbt.putLong(POS_KEY, position);
			nbt.put(STATE_DATA_KEY, ClimateStateHelper.INSTANCE.writeToNBT(new CompoundTag(), climateState));
			nbt.putInt(RANGE_KEY, range);
			nbt.putBoolean(CIRCULAR_KEY, circular);
			nbt.put(CHUNKS_KEY, new LongArrayTag(chunks));
			return nbt;
		}
	}
}
