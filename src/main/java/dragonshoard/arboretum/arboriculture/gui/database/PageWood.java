package dragonshoard.arboretum.arboriculture.gui.database;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.ITreeBreedingSystem;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.database.ControlSpeciesBox;
import dragonshoard.arboretum.core.gui.database.DatabaseTab;
import dragonshoard.arboretum.core.gui.database.PageAbstract;
import dragonshoard.arboretum.core.gui.database.WindowAbstractDatabase;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.core.client.gui.TextJustification;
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
