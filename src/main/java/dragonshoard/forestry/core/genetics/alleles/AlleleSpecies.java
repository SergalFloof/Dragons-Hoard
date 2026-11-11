package dragonshoard.forestry.core.genetics.alleles;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;



import com.mojang.authlib.GameProfile;

import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IAlleleSpeciesBuilder;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IClassification;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.apiculture.ModuleApiculture;
import dragonshoard.forestry.core.utils.GeneticsUtil;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;
import dragonshoard.forestry.registration.ItemRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class AlleleSpecies extends Allele implements IAlleleSpeciesBuilder, IAlleleSpecies {
	private final String binomial;
	private final String authority;
	private final String description;
	private final IClassification branch;

	private boolean hasEffect = false;
	private boolean isSecret = false;
	private boolean isCounted = true;
	private EnumTemperature climate = EnumTemperature.NORMAL;
	private EnumHumidity humidity = EnumHumidity.NORMAL;
	@Nullable
	private Integer complexityOverride = null;

	protected AlleleSpecies(String modId,
		String uid,
		String unlocalizedName,
		String authority,
		String unlocalizedDescription,
		boolean isDominant,
		IClassification branch,
		String binomial) {
		super(modId, uid, unlocalizedName, isDominant);

		this.branch = branch;
		this.binomial = binomial;
		this.description = Translator.translateToLocal(unlocalizedDescription);
		this.authority = authority;
	}

	@Override
	public String getDescription() {
		return description;
	}

	@Override
	public float getResearchSuitability(ItemStack itemstack) {
		if (itemstack.isEmpty()) {
			return 0f;
		}

		if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
			ItemRegistration beeItems = ModuleApiculture.getItems();
			Item item = itemstack.getItem();
			if (beeItems.HONEY_DROP.get() == item) {
				return 0.5f;
			} else if (beeItems.HONEYDEW.get() == item) {
				return 0.7f;
			} else if (beeItems.BEE_COMBS.get() == item) {
				return 0.4f;
			}
		}

		if (getRoot().isMember(itemstack)) {
			return 1.0f;
		}

		for (Map.Entry<ItemStack, Float> entry : getRoot().getResearchCatalysts().entrySet()) {
			if (ItemStackUtil.isIdenticalItem(entry.getKey(), itemstack)) {
				return entry.getValue();
			}
		}

		return 0f;
	}

	@Override
	public int getComplexity() {
		if (complexityOverride != null) {
			return complexityOverride;
		}
		return GeneticsUtil.getResearchComplexity(this, getRoot().getSpeciesChromosomeType());
	}

	@Override
	public void setComplexity(int complexity) {
		this.complexityOverride = complexity;
	}

	@Override
	public NonNullList<ItemStack> getResearchBounty(
	        Level level,
	        GameProfile researcher,
	        IIndividual individual,
	        int bountyLevel) {

	    if (level.random.nextFloat() < bountyLevel / 16.0f) {
	        List<? extends IMutation> allMutations = getRoot().getCombinations(this);

	        if (!allMutations.isEmpty()) {
	            List<IMutation> unresearchedMutations = new ArrayList<>();

	            IBreedingTracker tracker = individual.getGenome()
	                    .getSpeciesRoot()
	                    .getBreedingTracker(level, researcher);

	            for (IMutation mutation : allMutations) {
	                if (!tracker.isResearched(mutation)) {
	                    unresearchedMutations.add(mutation);
	                }
	            }

	            IMutation chosenMutation;

	            if (!unresearchedMutations.isEmpty()) {
	                chosenMutation = unresearchedMutations.get(
	                        level.random.nextInt(unresearchedMutations.size()));
	            } else {
	                chosenMutation = allMutations.get(
	                        level.random.nextInt(allMutations.size()));
	            }

	            ItemStack researchNote = AlleleManager.alleleRegistry
	                    .getMutationNoteStack(researcher, chosenMutation);

	            NonNullList<ItemStack> bounty = NonNullList.create();
	            bounty.add(researchNote);
	            return bounty;
	        }
	    }

	    return NonNullList.create();
	}

	@Override
	public EnumTemperature getTemperature() {
		return climate;
	}

	@Override
	public EnumHumidity getHumidity() {
		return humidity;
	}

	@Override
	public boolean hasEffect() {
		return hasEffect;
	}

	@Override
	public boolean isSecret() {
		return isSecret;
	}

	@Override
	public boolean isCounted() {
		return isCounted;
	}

	@Override
	public String getBinomial() {
		return binomial;
	}

	@Override
	public String getAuthority() {
		return authority;
	}

	@Override
	public IClassification getBranch() {
		return this.branch;
	}

	@Override
	public IAlleleSpeciesBuilder setTemperature(EnumTemperature temperature) {
		climate = temperature;
		return this;
	}

	@Override
	public IAlleleSpeciesBuilder setHumidity(EnumHumidity humidity) {
		this.humidity = humidity;
		return this;
	}

	@Override
	public IAlleleSpeciesBuilder setHasEffect() {
		hasEffect = true;
		return this;
	}

	@Override
	public IAlleleSpeciesBuilder setIsSecret() {
		isSecret = true;
		return this;
	}

	@Override
	public IAlleleSpeciesBuilder setIsNotCounted() {
		isCounted = false;
		return this;
	}
}
