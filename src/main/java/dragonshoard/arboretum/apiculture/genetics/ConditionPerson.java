package dragonshoard.arboretum.apiculture.genetics;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.climate.IClimateProvider;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IMutationCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ConditionPerson implements IMutationCondition {

    private final String name;

    public ConditionPerson(String name) {
        this.name = name;
    }

    @Override
    public String getDescription() {
        return "Can only be bred by " + this.name;
    }

    @Override
    public float getChance(
            Level world,
            BlockPos pos,
            IAllele allele0,
            IAllele allele1,
            IGenome genome0,
            IGenome genome1,
            IClimateProvider climate
    ) {
        BlockEntity blockEntity = world.getBlockEntity(pos);

        if (blockEntity instanceof IBeeHousing housing) {
            GameProfile owner = housing.getOwner();

            if (owner != null
                    && owner.getName() != null
                    && owner.getName().equals(this.name)) {
                return 1.0F;
            }
        }

        return 0.0F;
    }
}