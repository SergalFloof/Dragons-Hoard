
package dragonshoard.forestry.genetics.item;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.genetics.IGene;
import dragonshoard.forestry.api.core.genetics.IItemAnalysable;
import dragonshoard.forestry.api.genetics.IItemChargeable;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.genetics.genetics.GeneItem;
import dragonshoard.forestry.genetics.genetics.SequencerItem;
import dragonshoard.forestry.genetics.modules.ModuleCore;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ItemSequence extends Item implements IItemAnalysable, IItemChargeable, IItemModelRegister {

    public ItemSequence() {
        super(new Item.Properties().durability(5));
    }

    public static ItemStack create(IGene gene) {
        return create(gene, false);
    }

    public static ItemStack create(IGene gene, boolean sequenced) {
        ItemStack item = new ItemStack(ModuleCore.itemSequencer);

        item.setDamageValue(sequenced ? 0 : item.getMaxDamage());

        SequencerItem sequencerItem = new SequencerItem(gene);
        sequencerItem.writeToItem(item);

        return item;
    }

    @Override
    public Component getName(ItemStack itemStack) {
        GeneItem gene = GeneItem.create(itemStack);

        if (gene == null) {
            return Component.literal(
                    Translator.translateToLocal("genetics.item.sequence.corrupted.name")
            );
        }

        return Component.literal(
                gene.getBreedingSystem().getDescriptor()
                        + " "
                        + Translator.translateToLocal("genetics.item.sequence.name")
        );
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(
            ItemStack itemStack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        int damage = itemStack.getDamageValue();

        tooltip.add(Component.literal(
                Translator.translateToLocal(
                        "genetics.item.sequence." + (5 - damage % 6)
                )
        ));

        SequencerItem gene = SequencerItem.create(itemStack);

        if (gene != null) {
            if (gene.isAnalysed()) {
                List<String> geneInfo = new ArrayList<>();
                gene.getInfo(geneInfo);

                for (String line : geneInfo) {
                    tooltip.add(Component.literal(line));
                }
            } else {
                tooltip.add(Component.literal(
                        "<" + Translator.translateToLocal(
                                "genetics.item.sequence.unknown"
                        ) + ">"
                ));
            }

            int sequenceProgress = gene.getSequenced();

            if (sequenceProgress == 0) {
                tooltip.add(Component.literal(
                        Translator.translateToLocal(
                                "genetics.item.sequence.unsequenced"
                        )
                ));
            } else if (sequenceProgress < 100) {
                String percentage = Translator.getPercentFormat()
                        .format(sequenceProgress / 100.0);

                tooltip.add(Component.literal(
                        Translator.translateToLocalFormatted(
                                "genetics.item.sequence.partially",
                                percentage
                        )
                ));
            } else {
                tooltip.add(Component.literal(
                        Translator.translateToLocal(
                                "genetics.item.sequence.sequenced"
                        )
                ));
            }
        }
    }

    @Override
    public boolean isAnalysed(ItemStack stack) {
        SequencerItem sequencerItem = SequencerItem.create(stack);
        return sequencerItem != null && sequencerItem.isAnalysed();
    }

    @Override
    public ItemStack analyse(ItemStack stack) {
        SequencerItem sequencerItem = SequencerItem.create(stack);

        if (sequencerItem == null) {
            return stack;
        }

        sequencerItem.setAnalysed(true);
        sequencerItem.writeToItem(stack);

        return stack;
    }

    @Override
    public float getAnalyseTimeMult(ItemStack stack) {
        return 1.0F;
    }

    @Override
    public int getCharges(ItemStack stack) {
        return stack.getMaxDamage() - stack.getDamageValue();
    }

    @Override
    public int getMaxCharges(ItemStack stack) {
        return stack.getMaxDamage();
    }

    @Nullable
    @Override
    public ISpeciesRoot getSpeciesRoot(ItemStack stack) {
        SequencerItem sequencerItem = SequencerItem.create(stack);

        if (sequencerItem == null) {
            return null;
        }

        return sequencerItem.getSpeciesRoot();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
    	manager.registerItemModel(
    	        item,
    	        0,
    	        Constants.GENETICS_MOD_ID,
    	        BuiltInRegistries.ITEM.getKey(item).getPath()
    	);
    }
}
