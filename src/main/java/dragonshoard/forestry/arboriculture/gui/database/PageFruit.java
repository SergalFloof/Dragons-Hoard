
package dragonshoard.forestry.arboriculture.gui.database;

import dragonshoard.forestry.core.config.Constants;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.ITreeBreedingSystem;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.database.ControlSpeciesBox;
import dragonshoard.forestry.core.gui.database.DatabaseTab;
import dragonshoard.forestry.core.gui.database.PageAbstract;
import dragonshoard.forestry.core.gui.database.WindowAbstractDatabase;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Collection;

@OnlyIn(Dist.CLIENT)
public class PageFruit extends PageAbstract<ItemStack> {

    private final boolean treesThatBearFruit;

    public PageFruit(
            final IWidget parent,
            final DatabaseTab tab,
            final boolean treesThatBearFruit
    ) {
        super(parent, tab);
        this.treesThatBearFruit = treesThatBearFruit;
    }

    @Override
    public void onValueChanged(final ItemStack species) {
        this.deleteAllChildren();

        final WindowAbstractDatabase database = Window.get(this);

        new ControlText(
                this,
                new Area(0, 0, this.getSize().xPos(), 24),
                Translator.translateToLocal(
                        Constants.FORESTRY_LANG_PREFIX + ".gui.database.tab.fruit."
                                + (this.treesThatBearFruit ? "natural" : "potential")
                ),
                TextJustification.MIDDLE_CENTER
        );

        final ITreeBreedingSystem breedingSystem =
                (ITreeBreedingSystem) database.getBreedingSystem();

        final Collection<IAlleleSpecies> trees;

        if (this.treesThatBearFruit) {
            trees = breedingSystem.getTreesThatBearFruit(
                    species,
                    database.isMaster(),
                    database.getWorld(),
                    database.getUsername()
            );
        } else {
            trees = breedingSystem.getTreesThatCanBearFruit(
                    species,
                    database.isMaster(),
                    database.getWorld(),
                    database.getUsername()
            );
        }

        new ControlSpeciesBox(
                this,
                4,
                24,
                this.getSize().xPos() - 8,
                this.getSize().yPos() - 4 - 24
        ).setOptions(trees);
    }
}
