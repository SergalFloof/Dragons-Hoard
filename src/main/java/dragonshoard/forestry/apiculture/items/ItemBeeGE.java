package dragonshoard.forestry.apiculture.items;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.apiculture.genetics.BeeDefinition;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.genetics.ItemGE;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.utils.Translator;

public class ItemBeeGE extends ItemGE implements IColoredItem {

    private final EnumBeeType type;

    public ItemBeeGE(EnumBeeType type) {
        super();
        this.type = type;

        if (type != EnumBeeType.DRONE) {
            // Non-drone bee items are limited to one per stack.
            // The actual Item.Properties configuration is supplied by ItemGE.
        }
    }

    @Nullable
    @Override
    public IBee getIndividual(ItemStack itemStack) {
        IBee individual = BeeManager.beeRoot.getMember(itemStack);

        if (individual == null) {
            individual = BeeDefinition.FOREST.getIndividual();
        }

        return individual;
    }

    @Override
    protected IAlleleBeeSpecies getSpecies(ItemStack itemStack) {
        IBee individual = getIndividual(itemStack);

        return individual == null
                ? null
                : individual.getGenome().getPrimary();
    }

    @Override
    public Component getName(ItemStack itemStack) {
        if (!itemStack.hasTag()) {
            return super.getName(itemStack);
        }

        IBee individual = getIndividual(itemStack);

        if (individual == null) {
            return super.getName(itemStack);
        }

        String customBeeKey = "for.bees.custom."
                + type.getName()
                + "."
                + individual.getGenome()
                        .getPrimary()
                        .getUnlocalizedName()
                        .replace("for.bees.species.", "");

        if (Translator.canTranslateToLocal(customBeeKey)) {
            return Component.translatable(customBeeKey);
        }

        String beeGrammar = Translator.translateToLocalUnformatted(
                "for.bees.grammar." + type.getName()
        );

        String beeSpecies = individual.getDisplayName();

        String beeType = Translator.translateToLocal(
                "for.bees.grammar." + type.getName() + ".type"
        );

        return Component.literal(
                beeGrammar
                        .replace("%SPECIES", beeSpecies)
                        .replace("%TYPE", beeType)
        );
    }

    @Override
    public void appendHoverText(
            ItemStack itemStack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        if (!itemStack.hasTag()) {
            return;
        }

        if (type != EnumBeeType.DRONE) {
            IBee individual = getIndividual(itemStack);

            if (individual != null) {
                if (individual.isNatural()) {
                    tooltip.add(Component.literal(
                            Translator.translateToLocal(
                                    "for.bees.stock.pristine"
                            )
                    ).withStyle(ChatFormatting.YELLOW, ChatFormatting.ITALIC));
                } else {
                    tooltip.add(Component.literal(
                            Translator.translateToLocal(
                                    "for.bees.stock.ignoble"
                            )
                    ).withStyle(ChatFormatting.YELLOW));
                }
            }
        }

        super.appendHoverText(itemStack, level, tooltip, flag);
    }

    /**
     * Adds bee templates to a creative inventory collection.
     *
     * The modern creative-tab event registration must call this method.
     */
    public void addCreativeItems(
            List<ItemStack> subItems,
            boolean hideSecrets
    ) {
        for (IBee bee : BeeManager.beeRoot.getIndividualTemplates()) {
            if (hideSecrets && bee.isSecret() && !Config.isDebug) {
                continue;
            }

            ItemStack beeStack =
                    BeeManager.beeRoot.getMemberStack(bee, type);

            if (!beeStack.isEmpty()) {
                subItems.add(beeStack);
            }
        }
    }

    @Override
    public int getColorFromItemstack(ItemStack itemStack, int tintIndex) {
        if (!itemStack.hasTag()) {
            return tintIndex == 1 ? 0xffdc16 : 0xffffff;
        }

        IAlleleBeeSpecies species = getSpecies(itemStack);

        if (species == null) {
            return 0xffffff;
        }

        /*
         * The generated bee item models have three layers:
         *   0 = outline (untinted)
         *   1 = primary body colour
         *   2 = secondary body colour
         *
         * Bee species colour providers use the legacy two-pass indices
         * 0 = primary and 1 = secondary, so translate the model tint
         * indices instead of passing them through directly.
         */
        return switch (tintIndex) {
            case 1 -> species.getSpriteColour(0);
            case 2 -> species.getSpriteColour(1);
            default -> 0xffffff;
        };
    }

    public EnumBeeType getType() {
        return type;
    }
}