package dragonshoard.arboretum.botany.items;


import dragonshoard.arboretum.api.botany.BotanyAPI;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerStage;
import dragonshoard.arboretum.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.botany.genetics.IFlowerGenome;
import dragonshoard.arboretum.api.botany.genetics.IFlowerType;
import dragonshoard.arboretum.api.core.IItemModelRegister;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IPollinatable;
import dragonshoard.arboretum.botany.blocks.BlockFlower;
import dragonshoard.arboretum.botany.core.BotanyCore;
import dragonshoard.arboretum.botany.genetics.Flower;
import dragonshoard.arboretum.botany.modules.ModuleFlowers;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;
import java.util.List;

public class ItemFlowerGE extends Item implements IColoredItem, IItemModelRegister {

    private final EnumFlowerStage type;
    private final String tag;

    public ItemFlowerGE(String name, EnumFlowerStage type, String tag) {
        super(new Item.Properties().stacksTo(64));

        this.type = type;
        this.tag = tag;
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        IIndividual individual = getIndividual(stack);
        return individual != null && individual.hasEffect();
    }

    @Nullable
    protected IIndividual getIndividual(ItemStack stack) {
        if (!stack.hasTag()) {
            return null;
        }

        return new Flower(stack.getTag());
    }

    private IAlleleFlowerSpecies getPrimarySpecies(ItemStack stack) {
        IFlower flower = BotanyCore.getFlowerRoot().getMember(stack);

        if (flower == null) {
            return (IAlleleFlowerSpecies) BotanyCore.getFlowerRoot()
                .getDefaultTemplate()[EnumFlowerChromosome.SPECIES.ordinal()];
        }

        return flower.getGenome().getPrimary();
    }

    @Override
    public Component getName(ItemStack stack) {
        if (!stack.hasTag()) {
            return Component.literal(Translator.translateToLocal("item.botany.flower.corrupted.name"));
        }

        IIndividual individual = getIndividual(stack);

        if (individual != null) {
            String name = individual.getDisplayName();

            if (!tag.isEmpty()) {
                name += " " + Translator.translateToLocal("item.botany." + tag + ".name");
            }

            return Component.literal(name);
        }

        return Component.literal(Translator.translateToLocal("item.botany.flower.corrupted.name"));
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltip,
        net.minecraft.world.item.TooltipFlag flag
    ) {
        IIndividual individual = getIndividual(stack);

        if (!(individual instanceof IFlower flower)) {
            tooltip.add(Component.literal(
            		Translator.translateToLocal("item.botany.flower.destroy")
            ).withStyle(ChatFormatting.DARK_RED));
            return;
        }

        IFlowerGenome genome = flower.getGenome();

        String primaryColor = genome.getPrimaryColor().getColorName();
        String secondaryColor = genome.getSecondaryColor().getColorName();
        String stemColor = genome.getStemColor().getColorName();

        String colorInfo;

        if (!primaryColor.equals(secondaryColor)) {
            colorInfo = Translator.translateToLocalFormatted(
                "item.botany.grammar.flower.secondary",
                primaryColor,
                secondaryColor,
                stemColor
            );
        } else {
            colorInfo = Translator.translateToLocalFormatted(
                "item.botany.grammar.flower",
                primaryColor,
                stemColor
            );
        }

        tooltip.add(Component.literal(colorInfo).withStyle(ChatFormatting.YELLOW));

        if (individual.isAnalyzed()) {
            if (Screen.hasShiftDown()) {
                List<String> information = new java.util.ArrayList<>();
                individual.addTooltip(information);

                for (String line : information) {
                    tooltip.add(Component.literal(line));
                }
            } else {
                tooltip.add(Component.literal(
                    "<" + Translator.translateToLocal("for.gui.tooltip.tmi") + ">"
                ).withStyle(ChatFormatting.ITALIC));
            }
        } else {
            tooltip.add(Component.literal(
                "<" + Translator.translateToLocal("for.gui.unknown") + ">"
            ));
        }
    }

    @Nullable
    @Override
    public String getCreatorModId(ItemStack stack) {
        IIndividual individual = getIndividual(stack);

        if (individual != null) {
            IAlleleSpecies species = individual.getGenome().getPrimary();
            return species.getModID();
        }

        return super.getCreatorModId(stack);
    }

    public void addCreativeItems(NonNullList<ItemStack> items, boolean hideSecrets) {
        for (IIndividual individual : BotanyCore.getFlowerRoot().getIndividualTemplates()) {
            if (hideSecrets && individual.isSecret() && !Config.isDebug) {
                continue;
            }

            items.add(
                BotanyCore.getFlowerRoot().getMemberStack(individual.copy(), type)
            );
        }
    }

    @Override
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        IFlower flower = BotanyCore.getFlowerRoot().getMember(stack);

        if (flower == null) {
            return 0xFFFFFF;
        }

        if (tintIndex == 0) {
            return flower.getGenome().getStemColor().getColor(flower.isWilted());
        }

        if (tintIndex == 1) {
            return flower.getGenome().getPrimaryColor().getColor(flower.isWilted());
        }

        return flower.getGenome().getSecondaryColor().getColor(flower.isWilted());
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        for (Object value : BlockFlower.FLOWER.getPossibleValues()) {
            IFlowerType flowerType = (IFlowerType) value;
            flowerType.registerModels(item, manager, type);
        }

        manager.registerItemModel(
                item,
                0,
                Constants.ASSETS,
                BuiltInRegistries.ITEM.getKey(item).getPath()
        );
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        Level level = context.getLevel();

        if (type == EnumFlowerStage.POLLEN) {
            return pollinateFlower(context, stack);
        }

        return placeFlower(context, stack);
    }

    private InteractionResult pollinateFlower(UseOnContext context, ItemStack stack) {
        Level level = context.getLevel();
        BlockEntity target = level.getBlockEntity(context.getClickedPos());

        IFlower flower = BotanyAPI.flowerRoot.getMember(stack);

        if (flower == null || !(target instanceof IPollinatable pollinatable)) {
            return InteractionResult.PASS;
        }

        if (!pollinatable.canMateWith(flower)) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            pollinatable.mateWith(flower);

            if (!context.getPlayer().getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private InteractionResult placeFlower(UseOnContext context, ItemStack stack) {
        Level level = context.getLevel();

        BlockPos pos = context.getClickedPos();
        BlockState clickedState = level.getBlockState(pos);

        if (!clickedState.canBeReplaced(new BlockPlaceContext(context))) {
            pos = pos.relative(context.getClickedFace());
        }

        BlockPlaceContext placeContext = new BlockPlaceContext(
            level,
            context.getPlayer(),
            context.getHand(),
            stack,
            new BlockHitResult(
                context.getClickLocation(),
                context.getClickedFace(),
                pos,
                context.isInside()
            )
        );

        if (stack.isEmpty()
            || !level.getBlockState(pos).canBeReplaced(placeContext)
            || !ModuleFlowers.flower.canSurvive(
                ModuleFlowers.flower.defaultBlockState(),
                level,
                pos
            )) {
            return InteractionResult.FAIL;
        }

        BlockState placementState = ModuleFlowers.flower.getStateForPlacement(placeContext);

        if (placementState == null) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            if (!level.setBlock(pos, placementState, Block.UPDATE_ALL)) {
                return InteractionResult.FAIL;
            }

            BlockState placedState = level.getBlockState(pos);

            if (placedState.getBlock() == ModuleFlowers.flower) {
                BlockItem.updateCustomBlockEntityTag(level, context.getPlayer(), pos, stack);
                ModuleFlowers.flower.setPlacedBy(
                    level,
                    pos,
                    placedState,
                    context.getPlayer(),
                    stack
                );
            }

            SoundType soundType = placedState.getSoundType(level, pos, context.getPlayer());

            level.playSound(
                null,
                pos,
                soundType.getPlaceSound(),
                net.minecraft.sounds.SoundSource.BLOCKS,
                (soundType.getVolume() + 1.0F) / 2.0F,
                soundType.getPitch() * 0.8F
            );

            if (context.getPlayer() == null
                || !context.getPlayer().getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    
    public EnumFlowerStage getFlowerStage() {
        return type;
    }
}