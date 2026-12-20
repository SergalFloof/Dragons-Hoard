
package dragonshoard.arboretum.farming.logic.farmables;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.ITreeRoot;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.arboriculture.ModuleArboriculture;
import dragonshoard.arboretum.core.utils.datastructures.ItemStackMap;
import dragonshoard.arboretum.farming.logic.crops.CropDestroy;
import dragonshoard.arboretum.registration.BlockRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class FarmableGE implements IFarmable {

    // ItemStackMap allows windfall matching without relying on stack object identity.
    private final Set<ItemStack> windfall =
            Collections.newSetFromMap(new ItemStackMap<>());

    public FarmableGE() {
        windfall.addAll(
                AlleleManager.alleleRegistry.getRegisteredFruitFamilies()
                        .values()
                        .stream()
                        .map(TreeManager.treeRoot::getFruitProvidersForFruitFamily)
                        .flatMap(Collection::stream)
                        .flatMap(provider ->
                                java.util.stream.Stream.concat(
                                        provider.getProducts().keySet().stream(),
                                        provider.getSpecialty().keySet().stream()
                                ))
                        .collect(Collectors.toSet())
        );
    }

    @Override
    public boolean isSaplingAt(
            Level level,
            BlockPos pos,
            BlockState blockState) {
    	return blockState.is(BlockRegistration.SAPLING_GE.get());
       
    }

    @Nullable
    @Override
    public ICrop getCropAt(
            Level level,
            BlockPos pos,
            BlockState blockState) {

        if (!blockState.is(BlockTags.LOGS)) {
            return null;
        }

        return new CropDestroy(level, blockState, pos);
    }

    @Override
    public boolean plantSaplingAt(
            Player player,
            ItemStack germling,
            Level level,
            BlockPos pos) {

        ITreeRoot treeRoot = TreeManager.treeRoot;

        if (treeRoot == null) {
            return false;
        }

        ITree tree = treeRoot.getMember(germling);

        return tree != null
                && treeRoot.plantSapling(
                        level,
                        tree,
                        player.getGameProfile(),
                        pos
                );
    }

    @Override
    public boolean isGermling(ItemStack itemstack) {
        ITreeRoot treeRoot = TreeManager.treeRoot;
        return treeRoot != null && treeRoot.isMember(itemstack);
    }

    @Override
    public boolean isWindfall(ItemStack itemstack) {
        return windfall.contains(itemstack);
    }
}
