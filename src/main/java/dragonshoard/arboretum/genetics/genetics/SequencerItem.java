
package dragonshoard.arboretum.genetics.genetics;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.genetics.IGene;
import dragonshoard.arboretum.core.genetics.Gene;

public class SequencerItem extends GeneItem {

    private int sequenced;
    private boolean analysed;

    public SequencerItem(IGene gene) {
        super(gene);
        sequenced = 0;
        analysed = false;
    }

    @Nullable
    public static SequencerItem create(ItemStack itemStack) {
        CompoundTag nbt = itemStack.getTag();

        if (nbt != null
            && nbt.contains("gene", Tag.TAG_COMPOUND)
            && nbt.contains("seq", Tag.TAG_BYTE)
            && nbt.contains("ana")) {

            CompoundTag geneNbt = nbt.getCompound("gene");
            Gene gene = Gene.create(geneNbt);

            SequencerItem sequencerItem = new SequencerItem(gene);
            sequencerItem.sequenced = nbt.getByte("seq");
            sequencerItem.analysed = nbt.getBoolean("ana");

            return sequencerItem;
        }

        return null;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        CompoundTag result = super.writeToNBT(nbt);
        result.putByte("seq", (byte) sequenced);
        result.putBoolean("ana", analysed);
        return result;
    }

    public int getSequenced() {
        return sequenced;
    }

    public void setSequenced(int sequenced) {
        this.sequenced = sequenced;
    }

    public boolean isAnalysed() {
        return analysed;
    }

    public void setAnalysed(boolean analysed) {
        this.analysed = analysed;
    }
}
