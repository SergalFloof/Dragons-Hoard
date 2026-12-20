
package dragonshoard.arboretum.arboriculture.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.core.commands.SpeciesNotFoundException;
import dragonshoard.arboretum.core.worldgen.WorldGenBase;
import dragonshoard.core.util.CoreBlockUtil;

public final class TreeGenHelper {

    private TreeGenHelper() {
    }

    public static WorldGenBase getWorldGen(
            String treeName,
            ServerPlayer player,
            BlockPos pos
    ) throws CommandSyntaxException {

        Level level = player.level();
        ITreeGenome treeGenome = getTreeGenome(treeName);
        ITree tree = TreeManager.treeRoot.getTree(level, treeGenome);

        return tree.getTreeGenerator(level, pos, true);
    }

    private static ITreeGenome getTreeGenome(
            String speciesName
    ) throws CommandSyntaxException {

        IAlleleTreeSpecies species = null;

        IAllele allele = AlleleManager.alleleRegistry
                .getAllele(speciesName);

        if (allele instanceof IAlleleTreeSpecies treeSpecies) {
            species = treeSpecies;
        }

        if (species == null) {
            for (IAllele registeredAllele :
                    AlleleManager.alleleRegistry
                            .getRegisteredAlleles().values()) {

                if (registeredAllele instanceof IAlleleTreeSpecies treeSpecies
                        && registeredAllele.getAlleleName()
                                .replaceAll("\\s", "")
                                .equals(speciesName)) {

                    species = treeSpecies;
                    break;
                }
            }
        }

        if (species == null) {
            throw SpeciesNotFoundException.TYPE.create(speciesName);
        }

        IAllele[] template = TreeManager.treeRoot.getTemplate(species);

        return TreeManager.treeRoot.templateAsGenome(template);
    }
    
    public static boolean generateTree(
            WorldGenBase generator,
            ServerLevel level,
            BlockPos pos) {

        if (pos.getY() > level.getMinBuildHeight()
                && level.isEmptyBlock(pos.below())) {
            pos = CoreBlockUtil.getNextSolidDownPos(level, pos);
        } else {
            pos = CoreBlockUtil.getNextReplaceableUpPos(level, pos);
        }

        if (pos == null) {
            return false;
        }

        BlockState blockState = level.getBlockState(pos);

        if (CoreBlockUtil.canPlaceTree(blockState, level, pos)) {
            return generator.generate(
                    (Level) level,
                    level.getRandom(),
                    pos,
                    true
            );
        }

        return false;
    }
}
