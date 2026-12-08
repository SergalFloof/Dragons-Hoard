package dragonshoard.forestry.arboriculture.gui.database;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.database.PageAbstract;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.database.ControlSpeciesBox;
import dragonshoard.forestry.core.gui.database.DatabaseTab;
import dragonshoard.forestry.core.gui.database.WindowAbstractDatabase;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.Window;

import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.ITreeBreedingSystem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Collection;

@OnlyIn(Dist.CLIENT)
public class PageWood extends PageAbstract<ItemStack> {
	public PageWood(final IWidget parent, final DatabaseTab tab) {
		super(parent, tab);
	}

	@Override
	public void onValueChanged(final ItemStack species) {
		this.deleteAllChildren();
		final WindowAbstractDatabase database = Window.get(this);
		new ControlText(this, new Area(0, 0, this.getSize().xPos(), 24), this.getValue().toString(), TextJustification.MIDDLE_CENTER);
		ITreeBreedingSystem breedingSystem = (ITreeBreedingSystem) database.getBreedingSystem();
		final Collection<IAlleleSpecies> trees = breedingSystem.getTreesThatHaveWood(species, database.isMaster(), database.getWorld(), database.getUsername());
		new ControlSpeciesBox(this, 4, 24, this.getSize().xPos() - 8, this.getSize().yPos() - 4 - 24).setOptions(trees);
	}
}
