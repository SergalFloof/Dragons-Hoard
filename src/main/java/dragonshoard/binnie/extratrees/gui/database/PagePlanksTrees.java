
package dragonshoard.binnie.extratrees.gui.database;

import com.mojang.authlib.GameProfile;

import dragonshoard.binnie.extratrees.machines.lumbermill.recipes.LumbermillRecipeManager;

import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.ITreeRoot;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.database.ControlSpeciesBox;
import dragonshoard.forestry.core.gui.database.DatabaseTab;
import dragonshoard.forestry.core.gui.database.PageAbstract;
import dragonshoard.forestry.core.gui.database.WindowAbstractDatabase;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.api.core.gui.IWidget;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class PagePlanksTrees extends PageAbstract<ItemStack> {

    public PagePlanksTrees(final IWidget parent, final DatabaseTab tab) {
        super(parent, tab);
    }

    @Override
    public void onValueChanged(final ItemStack species) {
        this.deleteAllChildren();

        final WindowAbstractDatabase database = Window.get(this);

        new ControlText(
                this,
                new Area(0, 0, this.getSize().xPos(), 24),
                species.getHoverName().getString(),
                TextJustification.MIDDLE_CENTER
        );

        final Collection<IAlleleSpecies> trees = getTreesThatMakePlanks(
                species,
                database.isMaster(),
                database.getWorld(),
                database.getUsername()
        );

        new ControlSpeciesBox(
                this,
                4,
                24,
                this.getSize().xPos() - 8,
                this.getSize().yPos() - 4 - 24
        ).setOptions(trees);
    }

    private static Collection<IAlleleSpecies> getTreesThatMakePlanks(
            final ItemStack planks,
            final boolean master,
            final Level level,
            final GameProfile player
    ) {
        if (planks == null || planks.isEmpty()) {
            return new ArrayList<>();
        }

        final ITreeRoot treeRoot = TreeManager.treeRoot;

        final IBreedingSystem system =
                ForestryManagerBase.getManager(ManagerGenetics.class)
                        .getSystem(treeRoot);

        final Collection<IAlleleSpecies> speciesSet = master
                ? system.getAllSpecies()
                : system.getDiscoveredSpecies(level, player);

        final List<IAlleleSpecies> found = new ArrayList<>();

        for (final IAlleleSpecies species : speciesSet) {
            if (!(species instanceof IAlleleTreeSpecies treeSpecies)) {
                continue;
            }

            final ITreeGenome genome = treeRoot.templateAsGenome(
                    treeRoot.getTemplate(treeSpecies)
            );

            final IAlleleTreeSpecies primarySpecies = genome.getPrimary();
            final ItemStack woodStack =
                    primarySpecies.getWoodProvider().getWoodStack();

            final ItemStack plankProduct =
                    LumbermillRecipeManager.getPlankProduct(woodStack, level);

            if (!plankProduct.isEmpty()
                    && ItemStack.isSameItem(planks, plankProduct)) {
                found.add(species);
            }
        }

        return found;
    }
}
