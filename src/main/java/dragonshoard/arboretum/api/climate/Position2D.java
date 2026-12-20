package dragonshoard.arboretum.api.climate;

import com.google.common.base.MoreObjects;

import dragonshoard.arboretum.api.core.INbtWritable;

import javax.annotation.concurrent.Immutable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

@Immutable
public class Position2D implements Comparable<Position2D>, INbtWritable {
	public static final Position2D NULL_POSITION = new Position2D(0, 0);

	/** X coordinate */
	private final int x;

	/** Z coordinate */
	private final int z;

	public Position2D(Vec3i pos) {
		this(pos.getX(), pos.getZ());
	}

	public Position2D(Position2D pos) {
		this(pos.getX(), pos.getZ());
	}

	public Position2D(int xIn, int zIn) {
		this.x = xIn;
		this.z = zIn;
	}

	public Position2D(CompoundTag tag) {
		this.x = tag.getInt("xPosition");
		this.z = tag.getInt("zPosition");
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o instanceof Vec3i position) {
			return this.x == position.getX() && this.z == position.getZ();
		}
		if (!(o instanceof Position2D position)) {
			return false;
		}
		return this.x == position.getX() && this.z == position.getZ();
	}

	public Position2D clamp(Position2D min, Position2D max) {
		int x = Mth.clamp(this.x, min.getX(), max.getX());
		int z = Mth.clamp(this.z, min.getZ(), max.getZ());
		return new Position2D(x, z);
	}

	public Position2D add(int x, int z) {
		return x == 0 && z == 0 ? this : new Position2D(this.x + x, this.z + z);
	}

	@Override
	public int hashCode() {
		return this.z + this.x * 31;
	}

	@Override
	public int compareTo(Position2D other) {
		return this.z == other.z ? this.x - other.x : this.z - other.z;
	}

	@Override
	public CompoundTag writeToNBT(CompoundTag tag) {
		tag.putInt("xPosition", this.x);
		tag.putInt("zPosition", this.z);
		return tag;
	}

	/**
	 * Gets the X coordinate.
	 */
	public int getX() {
		return this.x;
	}

	/**
	 * Gets the Z coordinate.
	 */
	public int getZ() {
		return this.z;
	}

	public double getDistance(int xIn, int zIn) {
		double dx = this.x - xIn;
		double dz = this.z - zIn;
		return Math.sqrt(dx * dx + dz * dz);
	}

	public double getDistance(Position2D pos) {
		return getDistance(pos.getX(), pos.getZ());
	}

	public double getDistance(BlockPos pos) {
		return getDistance(pos.getX(), pos.getZ());
	}

	public double distanceSq(double toX, double toZ) {
		double dx = this.x - toX;
		double dz = this.z - toZ;
		return dx * dx + dz * dz;
	}

	public double distanceSqToCenter(double xIn, double zIn) {
		double dx = this.x + 0.5D - xIn;
		double dz = this.z + 0.5D - zIn;
		return dx * dx + dz * dz;
	}

	public double distanceSq(Position2D to) {
		return distanceSq(to.getX(), to.getZ());
	}

	public double distanceSq(BlockPos to) {
		return distanceSq(to.getX(), to.getZ());
	}

	@Override
	public String toString() {
		return MoreObjects.toStringHelper(this)
				.add("x", this.x)
				.add("z", this.z)
				.toString();
	}
}