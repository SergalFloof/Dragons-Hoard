
package dragonshoard.arboretum.factory.machines.nursery;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.api.lepidopterology.IButterflyNursery;
import dragonshoard.arboretum.core.machines.TileEntityMachine;

public class TileEntityNursery extends TileEntityMachine
        implements IButterflyNursery {

    public TileEntityNursery(
            final BlockEntityType<?> type,
            final BlockPos pos,
            final BlockState state
    ) {
        super(type, pos, state);
    }

    @Nullable
    private IButterflyNursery getNursery() {
        return this.getMachine() == null
                ? null
                : this.getMachine().getInterface(IButterflyNursery.class);
    }

    @Override
    public EnumTemperature getTemperature() {
        return EnumTemperature.NORMAL;
    }

    @Override
    public EnumHumidity getHumidity() {
        return EnumHumidity.NORMAL;
    }

    @Override
    @Nullable
    public IButterfly getCaterpillar() {
        final IButterflyNursery nursery = this.getNursery();

        return nursery != null
                ? nursery.getCaterpillar()
                : null;
    }

    @Override
    public void setCaterpillar(@Nullable final IButterfly butterfly) {
        final IButterflyNursery nursery = this.getNursery();

        if (nursery != null) {
            nursery.setCaterpillar(butterfly);
        }
    }

    @Override
    @Nullable
    public IIndividual getNanny() {
        return null;
    }

    @Override
    public boolean canNurse(final IButterfly butterfly) {
        return this.getCaterpillar() == null;
    }

    @Override
    public Biome getBiome() {
        final Level level = this.getLevel();

        return level != null
                ? level.getBiome(this.getBlockPos()).value()
                : null;
    }

    @Override
    public BlockPos getCoordinates() {
        return this.getBlockPos();
    }

    @Override
    public Level getWorldObj() {
        return this.getLevel();
    }
}
