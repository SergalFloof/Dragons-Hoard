
package dragonshoard.arboretum.core.tiles;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;

import java.io.IOException;
import java.util.Random;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

public class EscritoireGame implements INbtWritable, INbtReadable, IStreamable {
    private static final Random rand = new Random();
    public static final int BOUNTY_MAX = 16;

    public enum Status {
        EMPTY, PLAYING, FAILURE, SUCCESS;

        public static final Status[] VALUES = values();
    }

    private EscritoireGameBoard gameBoard;
    private long lastUpdate;
    private int bountyLevel;
    private Status status = Status.EMPTY;

    public EscritoireGame() {
        gameBoard = new EscritoireGameBoard();
    }

    @Nullable
    public EscritoireGameToken getToken(int index) {
        return gameBoard.getToken(index);
    }

    public Status getStatus() {
        return status;
    }

    public long getLastUpdate() {
        return lastUpdate;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putInt("bountyLevel", bountyLevel);
        tag.putLong("lastUpdate", lastUpdate);
        gameBoard.writeToNBT(tag);
        tag.putInt("Status", status.ordinal());
        return tag;
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        bountyLevel = nbt.getInt("bountyLevel");
        lastUpdate = nbt.getLong("lastUpdate");
        gameBoard = new EscritoireGameBoard(nbt);

        if (nbt.contains("Status")) {
            int statusOrdinal = nbt.getInt("Status");
            if (statusOrdinal >= 0 && statusOrdinal < Status.VALUES.length) {
                status = Status.VALUES[statusOrdinal];
            }
        }

        lastUpdate = System.currentTimeMillis();
    }

    /* NETWORK */
    @Override
    public void writeData(PacketBufferForestry data) {
        data.writeInt(bountyLevel);
        gameBoard.writeData(data);
        data.writeEnum(status, Status.VALUES);
    }

    @Override
    public void readData(PacketBufferForestry data) throws IOException {
        bountyLevel = data.readInt();
        gameBoard.readData(data);
        status = data.readEnum(Status.VALUES);
    }

    /* INTERACTION */
    public void initialize(ItemStack specimen) {
        reset();

        if (gameBoard.initialize(specimen)) {
            status = Status.PLAYING;
            bountyLevel = BOUNTY_MAX;
            lastUpdate = System.currentTimeMillis();
        }
    }

    public void probe(ItemStack specimen, Container inventory, int startSlot, int slotCount) {
        if (status != Status.PLAYING) {
            return;
        }

        IIndividual individual = AlleleManager.alleleRegistry.getIndividual(specimen);
        if (individual == null) {
            return;
        }

        if (bountyLevel > 1) {
            bountyLevel--;
        }

        IAlleleSpecies species = individual.getGenome().getPrimary();
        gameBoard.hideProbedTokens();

        int revealCount = getSampleSize(slotCount);
        for (int i = 0; i < revealCount; i++) {
            ItemStack sample = inventory.removeItem(startSlot + i, 1);

            if (!sample.isEmpty()
                    && rand.nextFloat() < species.getResearchSuitability(sample)) {
                gameBoard.probe();
            }
        }

        lastUpdate = System.currentTimeMillis();
    }

    public void reset() {
        bountyLevel = BOUNTY_MAX;
        gameBoard.reset();
        status = Status.EMPTY;
        lastUpdate = System.currentTimeMillis();
    }

    public void choose(int tokenIndex) {
        if (getStatus() != Status.PLAYING) {
            return;
        }

        EscritoireGameToken token = gameBoard.getToken(tokenIndex);
        if (token != null) {
            status = gameBoard.choose(token);
            lastUpdate = System.currentTimeMillis();
        }
    }

    public int getBountyLevel() {
        return bountyLevel;
    }

    /* RETRIEVAL */
    public int getSampleSize(int slotCount) {
        if (status == Status.EMPTY) {
            return 0;
        }

        int samples = gameBoard.getTokenCount() / 4;
        samples = Math.max(samples, 2);
        return Math.min(samples, slotCount);
    }
}
