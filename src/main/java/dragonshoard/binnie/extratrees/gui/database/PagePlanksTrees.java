package dragonshoard.binnie.extratrees.gui.database;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.api.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.database.PageAbstract;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.database.ControlSpeciesBox;
import dragonshoard.forestry.core.gui.database.DatabaseTab;
import dragonshoard.forestry.core.gui.database.WindowAbstractDatabase;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.binnie.extratrees.machines.lumbermill.recipes.LumbermillRecipeManager;
import com.mojang.authlib.GameProfile;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.ITreeRoot;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@SideOnly(Side.CLIENT)
public class PagePlanksTrees extends PageAbstract<ItemStack> {
	public PagePlanksTrees(final IWidget parent, final DatabaseTab tab) {
		super(parent, tab);
	}

	@Override
	public void onValueChanged(final ItemStack species) {
		this.deleteAllChildren();
		final WindowAbstractDatabase database = Window.get(this);
		new ControlText(this, new Area(0, 0, this.getSize().xPos(), 24), species.getDisplayName(), TextJustification.MIDDLE_CENTER);
		final Collection<IAlleleSpecies> trees = getTreesThatMakePlanks(species, database.isMaster(), database.getWorld(), database.getUsername());
		new ControlSpeciesBox(this, 4, 24, this.getSize().xPos() - 8, this.getSize().yPos() - 4 - 24).setOptions(trees);
	}

	private static Collection<IAlleleSpecies> getTreesThatMakePlanks(ItemStack fruit, boolean master, World world, GameProfile player) {
		if (fruit == null) {
			return new ArrayList<>();
		}
		ITreeRoot treeRoot = TreeManager.treeRoot;
		IBreedingSystem system = dragonshoard.binnie.GENETICS.getSystem(treeRoot);
		final Collection<IAlleleSpecies> set = master ? system.getAllSpecies() : system.getDiscoveredSpecies(world, player);
		final List<IAlleleSpecies> found = new ArrayList<>();
		for (final IAlleleSpecies species : set) {
			final IAlleleTreeSpecies tSpecies = (IAlleleTreeSpecies) species;
			ITreeGenome genome = treeRoot.templateAsGenome(treeRoot.getTemplate(tSpecies));
			IAlleleTreeSpecies treeSpecies = genome.getPrimary();
			final ItemStack woodStack = treeSpecies.getWoodProvider().getWoodStack();
			ItemStack plankProduct = LumbermillRecipeManager.getPlankProduct(woodStack, world);
			if (!plankProduct.isEmpty() && fruit.isItemEqual(plankProduct)) {
				found.add(species);
			}
		}
		return found;
	}
}
