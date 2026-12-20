
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.Collection;
import java.util.Collections;

import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;
import dragonshoard.arboretum.api.arboriculture.WoodBlockKind;
import dragonshoard.arboretum.arboriculture.IWoodTyped;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;

public class BlockArbDoor extends DoorBlock implements IWoodTyped {

    private final EnumForestryWoodType woodType;

    public BlockArbDoor(EnumForestryWoodType woodType) {
        super(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.WOOD)
                        .strength(woodType.getHardness(), 6.0F)
                        .sound(SoundType.WOOD)
                        .noOcclusion(),
                        BlockSetType.OAK
        );

        this.woodType = woodType;
    }

    @Override
    public WoodBlockKind getBlockKind() {
        return WoodBlockKind.DOOR;
    }

    @Override
    public boolean isFireproof() {
        return false;
    }

    @Override
    public EnumForestryWoodType getWoodType(int meta) {
        return woodType;
    }

    @Override
    public Collection<EnumForestryWoodType> getWoodTypes() {
        return Collections.singleton(woodType);
    }
}
