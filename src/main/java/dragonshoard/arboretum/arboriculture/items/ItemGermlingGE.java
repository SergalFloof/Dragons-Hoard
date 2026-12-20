
package dragonshoard.arboretum.arboriculture.items;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.arboriculture.EnumGermlingType;
import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.ICheckPollinatable;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IPollinatable;
import dragonshoard.arboretum.api.recipes.IVariableFermentable;
import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;
import dragonshoard.arboretum.arboriculture.genetics.TreeGenome;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.genetics.ItemGE;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.arboretum.core.network.packets.PacketFXSignal;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.util.Translator;

public class ItemGermlingGE extends ItemGE
        implements IVariableFermentable, IColoredItem {

    private final EnumGermlingType type;

    public ItemGermlingGE(EnumGermlingType type) {
        super();
        this.type = type;
    }

    @Override
    @Nullable
    public ITree getIndividual(ItemStack stack) {
        return TreeManager.treeRoot.getMember(stack);
    }

    @Override
    protected IAlleleTreeSpecies getSpecies(ItemStack stack) {
        return TreeGenome.getSpecies(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        if (!stack.hasTag()) {
            return Component.literal("Unknown");
        }

        IAlleleSpecies species = getSpecies(stack);

        String customTreeKey = "for.trees.custom."
                + type.getName()
                + "."
                + species.getUnlocalizedName()
                        .replace("for.trees.species.", "");

        if (Translator.canTranslateToLocal(customTreeKey)) {
            return Component.translatable(customTreeKey);
        }

        String typeString = Translator.translateToLocal(
                "for.trees.grammar." + type.getName() + ".type"
        );

        String grammar = Translator.translateToLocalUnformatted(
                "for.trees.grammar." + type.getName()
        );

        String displayName = grammar
                .replace("%SPECIES", species.getAlleleName())
                .replace("%TYPE", typeString);

        return Component.literal(displayName);
    }

    /**
     * Adds the tree species to the creative inventory list.
     *
     * Call this from the modern creative-tab population event.
     */
    public void addCreativeItems(
            NonNullList<ItemStack> subItems,
            boolean hideSecrets) {

        for (IIndividual individual
                : TreeManager.treeRoot.getIndividualTemplates()) {

            if (hideSecrets
                    && individual.isSecret()
                    && !Config.isDebug) {
                continue;
            }

            subItems.add(
                    TreeManager.treeRoot.getMemberStack(individual, type)
            );
        }
    }

    @Override
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        if (!stack.hasTag()) {
            return TreeDefinition.Oak
                    .getGenome()
                    .getPrimary()
                    .getGermlingColour(type, tintIndex);
        }

        return getSpecies(stack).getGermlingColour(type, tintIndex);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        // This item uses right-click ray tracing rather than ordinary
        // block placement. Its main interaction is handled in use().
        return InteractionResult.PASS;
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand) {

        ItemStack stack = player.getItemInHand(hand);

        HitResult hitResult = player.pick(5.0D, 0.0F, false);

        if (!(hitResult instanceof BlockHitResult blockHit)) {
            return net.minecraft.world.InteractionResultHolder.pass(stack);
        }

        BlockPos pos = blockHit.getBlockPos();

        ITree tree = TreeManager.treeRoot.getMember(stack);

        if (tree == null) {
            return net.minecraft.world.InteractionResultHolder.pass(stack);
        }

        InteractionResult result;

        if (type == EnumGermlingType.SAPLING) {
            result = onUseSapling(stack, level, player, pos, tree);
        } else if (type == EnumGermlingType.POLLEN) {
            result = onUsePollen(stack, level, player, pos, tree);
        } else {
            result = InteractionResult.PASS;
        }

        return new net.minecraft.world.InteractionResultHolder<>(
                result,
                stack
        );
    }

    private static InteractionResult onUsePollen(
            ItemStack stack,
            Level level,
            Player player,
            BlockPos pos,
            ITree tree) {

        ICheckPollinatable checkPollinatable =
                GeneticsUtil.getCheckPollinatable(level, pos);

        if (checkPollinatable == null
                || !checkPollinatable.canMateWith(tree)) {
            return InteractionResult.FAIL;
        }

        IPollinatable pollinatable =
                GeneticsUtil.getOrCreatePollinatable(
                        player.getGameProfile(),
                        level,
                        pos,
                        true
                );

        if (pollinatable == null
                || !pollinatable.canMateWith(tree)) {
            return InteractionResult.FAIL;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        pollinatable.mateWith(tree);

        BlockState blockState = level.getBlockState(pos);

        PacketFXSignal packet = new PacketFXSignal(
                PacketFXSignal.VisualFXType.BLOCK_BREAK,
                PacketFXSignal.SoundFXType.BLOCK_BREAK,
                pos,
                blockState
        );

        NetworkUtil.sendNetworkPacket(packet, pos, level);

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    private static InteractionResult onUseSapling(
            ItemStack stack,
            Level level,
            Player player,
            BlockPos pos,
            ITree tree) {

        BlockState hitState = level.getBlockState(pos);

        if (!hitState.canBeReplaced()) {
            pos = pos.above();

            if (!level.isEmptyBlock(pos)) {
                return InteractionResult.FAIL;
            }
        }

        if (!tree.canStay(level, pos)) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            boolean planted = TreeManager.treeRoot.plantSapling(
                    level,
                    tree,
                    player.getGameProfile(),
                    pos
            );

            if (!planted) {
                return InteractionResult.FAIL;
            }

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public float getFermentationModifier(ItemStack stack) {
        ItemStack equivalent =
                GeneticsUtil.convertToGeneticEquivalent(stack);

        ITree tree = TreeManager.treeRoot.getMember(equivalent);

        if (tree == null) {
            return 1.0F;
        }

        return tree.getGenome().getSappiness() * 10.0F;
    }

    /**
     * Forestry fuel value. Register this value through the modern
     * furnace fuel event; Item does not provide the old burn-time hook.
     */
    public int getBurnTime(ItemStack stack) {
        return 100;
    }
}
