
package dragonshoard.binnie.extrabees.genetics;

import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.climate.IClimateProvider;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IGenome;
import dragonshoard.forestry.api.genetics.IMutationCondition;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ConditionPerson implements IMutationCondition {

    private final String name;

    public ConditionPerson(final String name) {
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
            IClimateProvider climate) {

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
