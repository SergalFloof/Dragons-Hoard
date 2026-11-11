
package dragonshoard.forestry.core.genetics.mutations;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.climate.IClimateProvider;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IGenome;
import dragonshoard.forestry.api.genetics.IMutationCondition;
import dragonshoard.forestry.core.utils.Translator;

public class MutationConditionRequiresResource implements IMutationCondition {

    private final Set<BlockState> acceptedBlockStates = new HashSet<>();
    private final String displayName;

    /**
     * Legacy constructor retained for compatibility.
     *
     * Ore dictionary names are no longer supported in modern Minecraft.
     * Use the BlockState constructor or a block-tag-based condition instead.
     */
    @Deprecated
    public MutationConditionRequiresResource(String oreDictName) {
        this.displayName = oreDictName;
    }

    public MutationConditionRequiresResource(BlockState... acceptedBlockStates) {
        Collections.addAll(this.acceptedBlockStates, acceptedBlockStates);

        if (acceptedBlockStates.length == 0) {
            this.displayName = "";
        } else {
            this.displayName = acceptedBlockStates[0]
                    .getBlock()
                    .getName()
                    .getString();
        }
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

        BlockEntity tile;

        do {
            pos = pos.below();
            tile = world.getBlockEntity(pos);
        } while (tile instanceof IBeeHousing);

        BlockState blockState = world.getBlockState(pos);

        return acceptedBlockStates.contains(blockState) ? 1 : 0;
    }

    @Override
    public String getDescription() {
        return Translator.translateToLocalFormatted(
                "for.mutation.condition.resource",
                displayName
        );
    }
}
