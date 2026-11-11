
package dragonshoard.forestry.core.tiles;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.network.IStreamable;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.utils.ColourUtil;
import dragonshoard.forestry.core.utils.Translator;

public class EscritoireGameToken implements INbtWritable, IStreamable {

    private enum State {
        UNREVEALED,
        PROBED,
        SELECTED,
        MATCHED,
        FAILED;

        public static final State[] VALUES = values();
    }

    private static final String[] OVERLAY_NONE = new String[0];
    private static final String[] OVERLAY_FAILED = {"errors/errored"};
    private static final String[] OVERLAY_SELECTED = {"errors/unknown"};

    @Nullable
    private IIndividual tokenIndividual;

    private ItemStack tokenStack = ItemStack.EMPTY;
    private State state = State.UNREVEALED;

    public EscritoireGameToken(PacketBufferForestry data) {
        readData(data);
    }

    public EscritoireGameToken(String speciesUid) {
        setTokenSpecies(speciesUid);
    }

    public EscritoireGameToken(CompoundTag tag) {
        if (tag.contains("state")) {
            int stateOrdinal = tag.getInt("state");

            if (stateOrdinal >= 0 && stateOrdinal < State.VALUES.length) {
                state = State.VALUES[stateOrdinal];
            }
        }

        if (tag.contains("tokenSpecies")) {
            setTokenSpecies(tag.getString("tokenSpecies"));
        }
    }

    private void setTokenSpecies(String speciesUid) {
        IAllele allele = AlleleManager.alleleRegistry.getAllele(speciesUid);

        if (allele instanceof IAlleleSpecies species) {
            ISpeciesRoot root = species.getRoot();
            IAllele[] template = root.getTemplate(species);
            this.tokenIndividual = root.templateAsIndividual(template);
            this.tokenStack = root.getMemberStack(tokenIndividual, root.getIconType());
        }
    }

    public ItemStack getTokenStack() {
        return tokenStack;
    }

    public boolean isVisible() {
        return state != State.UNREVEALED;
    }

    public boolean isProbed() {
        return state == State.PROBED;
    }

    public boolean isMatched() {
        return state == State.MATCHED;
    }

    public boolean isSelected() {
        return state == State.SELECTED;
    }

    public void setFailed() {
        state = State.FAILED;
    }

    public void setProbed(boolean probed) {
        state = probed ? State.PROBED : State.UNREVEALED;
    }

    public void setSelected() {
        state = State.SELECTED;
    }

    public void setMatched() {
        state = State.MATCHED;
    }

    public int getTokenColour() {
        if (tokenIndividual == null || !isVisible()) {
            return 0xFFFFFF;
        }

        int iconColor = tokenIndividual.getGenome().getPrimary().getSpriteColour(0);

        if (state == State.MATCHED) {
            return ColourUtil.multiplyRGBComponents(iconColor, 0.7f);
        }

        return iconColor;
    }

    public String getTooltip() {
        return !tokenStack.isEmpty()
                ? tokenStack.getHoverName().getString()
                : Translator.translateToLocal("for.gui.unknown");
    }

    public String[] getOverlayIcons() {
        return switch (state) {
            case FAILED -> OVERLAY_FAILED;
            case SELECTED -> OVERLAY_SELECTED;
            default -> OVERLAY_NONE;
        };
    }

    public boolean matches(EscritoireGameToken other) {
        return ItemStack.isSameItemSameTags(tokenStack, other.getTokenStack());
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putInt("state", state.ordinal());

        if (tokenIndividual != null) {
            tag.putString(
                    "tokenSpecies",
                    tokenIndividual.getGenome().getPrimary().getUID()
            );
        }

        return tag;
    }

    /* IStreamable */
    @Override
    public void writeData(PacketBufferForestry data) {
        data.writeEnum(state, State.VALUES);

        if (tokenIndividual != null) {
            data.writeBoolean(true);
            data.writeUtf(tokenIndividual.getGenome().getPrimary().getUID());
        } else {
            data.writeBoolean(false);
        }
    }

    @Override
    public void readData(PacketBufferForestry data) {
        state = data.readEnum(State.VALUES);

        if (data.readBoolean()) {
            setTokenSpecies(data.readString());
        } else {
            tokenIndividual = null;
            tokenStack = ItemStack.EMPTY;
        }
    }
}
