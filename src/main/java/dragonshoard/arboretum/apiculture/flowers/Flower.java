package dragonshoard.arboretum.apiculture.flowers;

import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;

import net.minecraft.world.level.block.state.BlockState;

public final class Flower {

    private final BlockState blockState;
    private Double weight;

    public Flower(BlockState blockState, double weight) {
        this.blockState = blockState;
        this.weight = weight;
    }

    public boolean isPlantable() {
        return this.weight != 0.0;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Flower)) {
            return false;
        }

        Flower flower = (Flower) obj;

        return this.blockState == flower.getBlockState();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.blockState);
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    public double getWeight() {
        return this.weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("blockState", this.blockState)
                .add("weight", this.weight)
                .toString();
    }
}