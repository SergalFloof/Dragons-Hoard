package dragonshoard.arboretum.api.arboriculture;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosome;
import dragonshoard.arboretum.api.genetics.IFruitFamily;
import dragonshoard.arboretum.api.genetics.ISpeciesRootPollinatable;

public interface ITreeRoot extends ISpeciesRootPollinatable {

	@Override
	boolean isMember(ItemStack itemstack);

	@Override
	@Nullable
	ITree getMember(ItemStack itemstack);

	@Override
	ITree getMember(CompoundTag compound);

	@Override
	ITree templateAsIndividual(IAllele[] template);

	@Override
	ITree templateAsIndividual(IAllele[] templateActive, IAllele[] templateInactive);

	@Override
	ITreeGenome templateAsGenome(IAllele[] template);

	@Override
	ITreeGenome templateAsGenome(IAllele[] templateActive, IAllele[] templateInactive);

	/**
	 * @return {@link IArboristTracker} associated with the passed level.
	 */
	@Override
	IArboristTracker getBreedingTracker(Level level, @Nullable GameProfile player);

	/* TREE SPECIFIC */

	/**
	 * Register a leaf tick handler.
	 *
	 * @param handler the {@link ILeafTickHandler} to register.
	 */
	void registerLeafTickHandler(ILeafTickHandler handler);

	Collection<ILeafTickHandler> getLeafTickHandlers();

	/**
	 * @return Type of tree encoded on the item stack. EnumGermlingType.NONE if it isn't a tree.
	 */
	@Nullable
	@Override
	EnumGermlingType getType(ItemStack stack);

	@Nullable
	ITree getTree(Level level, BlockPos pos);

	ITree getTree(Level level, ITreeGenome genome);

	boolean plantSapling(Level level, ITree tree, GameProfile owner, BlockPos pos);

	@Override
	IChromosome[] templateAsChromosomes(IAllele[] template);

	@Override
	IChromosome[] templateAsChromosomes(IAllele[] templateActive, IAllele[] templateInactive);

	boolean setFruitBlock(Level level, ITreeGenome genome, IAlleleFruit allele, float yield, BlockPos pos);

	/* GAME MODE */

	List<ITreekeepingMode> getTreekeepingModes();

	ITreekeepingMode getTreekeepingMode(Level level);

	@Nullable
	ITreekeepingMode getTreekeepingMode(String name);

	void registerTreekeepingMode(ITreekeepingMode mode);

	void setTreekeepingMode(Level level, ITreekeepingMode mode);

	/* TEMPLATES */

	@Override
	List<ITree> getIndividualTemplates();

	/* MUTATIONS */

	@Override
	List<ITreeMutation> getMutations(boolean shuffle);

	Collection<IFruitProvider> getFruitProvidersForFruitFamily(IFruitFamily fruitFamily);
}