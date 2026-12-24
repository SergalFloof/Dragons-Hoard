
package dragonshoard.api.enums;

import java.util.Locale;
import java.util.function.Supplier;

import dragonshoard.api.properties.BuildCraftProperties;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public enum EnumSpring implements StringRepresentable {

    WATER(5, -1, Blocks.WATER.defaultBlockState()),
    OIL(6000, 8, null);

    public static final EnumSpring[] VALUES = values();

    public boolean canGen = true;

    private final String lowerCaseName = name().toLowerCase(Locale.ROOT);

    public final int tickRate;
    public final int chance;

    public BlockState liquidBlock;
    public Supplier<BlockEntity> tileConstructor;

    EnumSpring(int tickRate, int chance, BlockState liquidBlock) {
        this.tickRate = tickRate;
        this.chance = chance;
        this.liquidBlock = liquidBlock;
    }

    public static EnumSpring fromState(BlockState state) {
        return state.getValue(BuildCraftProperties.SPRING_TYPE);
    }

    @Override
    public String getSerializedName() {
        return this.lowerCaseName;
    }
}
