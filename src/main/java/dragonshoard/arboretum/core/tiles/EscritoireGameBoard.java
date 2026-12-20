
package dragonshoard.arboretum.core.tiles;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public class EscritoireGameBoard implements INbtWritable, IStreamable {
	private static final Random rand = new Random();
	private static final int TOKEN_COUNT_MAX = 22;
	private static final int TOKEN_COUNT_MIN = 6;

	private final List<EscritoireGameToken> gameTokens = new ArrayList<>(TOKEN_COUNT_MAX);
	private int tokenCount;

	public EscritoireGameBoard() {
	}

	public EscritoireGameBoard(CompoundTag nbt) {
		tokenCount = nbt.getInt("TokenCount");

		if (tokenCount > 0) {
			EscritoireGameToken[] tokens = new EscritoireGameToken[tokenCount];
			ListTag tagList = nbt.getList("GameTokens", 10);

			for (int j = 0; j < tagList.size(); j++) {
				CompoundTag tokenTag = tagList.getCompound(j);
				int index = tokenTag.getByte("Slot") & 0xFF;

				if (index < tokens.length) {
					tokens[index] = new EscritoireGameToken(tokenTag);
				}
			}

			Collections.addAll(gameTokens, tokens);
		}
	}

	public boolean initialize(ItemStack specimen) {
		IIndividual individual = AlleleManager.alleleRegistry.getIndividual(specimen);
		if (individual == null) {
			return false;
		}

		IGenome genome = individual.getGenome();
		ISpeciesRoot root = genome.getPrimary().getRoot();

		tokenCount = getTokenCount(genome);
		gameTokens.clear();

		for (int i = 0; i < tokenCount / 2; i++) {
			IAllele[] randomTemplate = root.getRandomTemplate(rand);
			String speciesUid =
					randomTemplate[root.getSpeciesChromosomeType().ordinal()].getUID();

			gameTokens.add(new EscritoireGameToken(speciesUid));
			gameTokens.add(new EscritoireGameToken(speciesUid));
		}

		Collections.shuffle(gameTokens);
		return true;
	}

	@Nullable
	public EscritoireGameToken getToken(int index) {
		if (index < 0 || index >= tokenCount || index >= gameTokens.size()) {
			return null;
		}

		return gameTokens.get(index);
	}

	public int getTokenCount() {
		return tokenCount;
	}

	public void hideProbedTokens() {
		for (EscritoireGameToken token : gameTokens) {
			if (token.isProbed()) {
				token.setProbed(false);
			}
		}
	}

	private List<EscritoireGameToken> getUnrevealedTokens() {
		List<EscritoireGameToken> unrevealed = new ArrayList<>();

		for (EscritoireGameToken token : gameTokens) {
			if (!token.isVisible()) {
				unrevealed.add(token);
			}
		}

		return unrevealed;
	}

	@Nullable
	private EscritoireGameToken getSelected() {
		for (EscritoireGameToken token : gameTokens) {
			if (token.isSelected()) {
				return token;
			}
		}

		return null;
	}

	private boolean isBoardCleared() {
		for (EscritoireGameToken token : gameTokens) {
			if (!token.isMatched()) {
				return false;
			}
		}

		return true;
	}

	public void probe() {
		List<EscritoireGameToken> tokens = getUnrevealedTokens();

		if (tokens.isEmpty()) {
			return;
		}

		int index = rand.nextInt(tokens.size());
		tokens.get(index).setProbed(true);
	}

	public EscritoireGame.Status choose(EscritoireGameToken token) {
		EscritoireGame.Status status = EscritoireGame.Status.PLAYING;

		if (token.isMatched() || token.isSelected()) {
			return status;
		}

		EscritoireGameToken selected = getSelected();

		if (selected == null) {
			token.setSelected();
			hideProbedTokens();
		} else if (token.matches(selected)) {
			selected.setMatched();
			token.setMatched();

			if (isBoardCleared()) {
				status = EscritoireGame.Status.SUCCESS;
			}

			hideProbedTokens();
		} else {
			token.setFailed();
			selected.setFailed();
			status = EscritoireGame.Status.FAILURE;
		}

		return status;
	}

	public void reset() {
		gameTokens.clear();
		tokenCount = 0;
	}

	private static int getTokenCount(IGenome genome) {
		IAlleleSpecies species1 = genome.getPrimary();
		IAlleleSpecies species2 = genome.getSecondary();

		int count = species1.getComplexity() + species2.getComplexity();

		if (count % 2 != 0) {
			count = Math.round((float) count / 2) * 2;
		}

		if (count > TOKEN_COUNT_MAX) {
			count = TOKEN_COUNT_MAX;
		} else if (count < TOKEN_COUNT_MIN) {
			count = TOKEN_COUNT_MIN;
		}

		return count;
	}

	@Override
	public CompoundTag writeToNBT(CompoundTag tag) {
		tag.putInt("TokenCount", tokenCount);
		ListTag tagList = new ListTag();

		for (int i = 0; i < tokenCount && i < gameTokens.size(); i++) {
			EscritoireGameToken token = gameTokens.get(i);
			if (token == null) {
				continue;
			}

			CompoundTag tokenTag = new CompoundTag();
			tokenTag.putByte("Slot", (byte) i);
			token.writeToNBT(tokenTag);
			tagList.add(tokenTag);
		}

		tag.put("GameTokens", tagList);
		return tag;
	}

	/* IStreamable */
	@Override
	public void writeData(PacketBufferForestry data) {
		data.writeVarInt(tokenCount);
		data.writeStreamables(gameTokens);
	}



	@Override
	public void readData(PacketBufferForestry data) throws IOException {
		tokenCount = data.readVarInt();
		gameTokens.clear();

		data.readStreamables(
				gameTokens,
				(PacketBufferForestry.IStreamableFactory<EscritoireGameToken>)
				EscritoireGameToken::new
				);
	}


}
