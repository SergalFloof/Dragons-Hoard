package dragonshoard.binnie.extrabees.utils;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class MaterialBeehive {

    private MaterialBeehive() {
    }

    public static BlockBehaviour.Properties create() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(-1.0F, 3_600_000.0F)
                .requiresCorrectToolForDrops()
                .noLootTable();
    }
}