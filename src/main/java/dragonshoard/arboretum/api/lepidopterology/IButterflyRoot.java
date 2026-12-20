package dragonshoard.arboretum.api.lepidopterology;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;

public interface IButterflyRoot extends ISpeciesRoot {

	@Override
	boolean isMember(ItemStack stack);

	@Override
	@Nullable
	IButterfly getMember(ItemStack stack);

	@Override
	IButterfly getMember(CompoundTag compound);

	/* GENOME CONVERSION */

	@Override
	IButterfly templateAsIndividual(IAllele[] template);

	@Override
	IButterfly templateAsIndividual(IAllele[] templateActive, IAllele[] templateInactive);

	@Override
	IButterflyGenome templateAsGenome(IAllele[] template);

	@Override
	IButterflyGenome templateAsGenome(IAllele[] templateActive, IAllele[] templateInactive);

	/* BUTTERFLY SPECIFIC */

	@Override
	ILepidopteristTracker getBreedingTracker(Level level, @Nullable GameProfile player);

	/**
	 * Spawns the given butterfly in the world.
	 *
	 * @return The butterfly entity on success, or {@code null} otherwise.
	 */
	Entity spawnButterflyInWorld(Level level, IButterfly butterfly, double x, double y, double z);

	BlockPos plantCocoon(
			Level level,
			BlockPos pos,
			@Nullable IButterfly caterpillar,
			GameProfile owner,
			int age,
			boolean createNursery);

	/**
	 * @return {@code true} if the passed item is mated.
	 */
	boolean isMated(ItemStack stack);

	/* TEMPLATES */

	@Override
	List<IButterfly> getIndividualTemplates();

	/* MUTATIONS */

	@Override
	List<IButterflyMutation> getMutations(boolean shuffle);

	@Nullable
	@Override
	EnumFlutterType getType(ItemStack stack);
}