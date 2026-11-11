
package dragonshoard.forestry.lepidopterology.items;

import java.util.List;
import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.ISpriteRegister;
import dragonshoard.forestry.api.core.ITextureManager;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.forestry.api.lepidopterology.EnumFlutterType;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflyCocoon;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.api.lepidopterology.IButterflyGenome;
import dragonshoard.forestry.api.lepidopterology.IButterflyNursery;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.genetics.ItemGE;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.network.packets.PacketFXSignal;
import dragonshoard.forestry.core.utils.EntityUtil;
import dragonshoard.forestry.core.utils.GeneticsUtil;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.lepidopterology.ModuleLepidopterology;
import dragonshoard.forestry.lepidopterology.entities.EntityButterfly;
import dragonshoard.forestry.lepidopterology.genetics.ButterflyDefinition;
import dragonshoard.forestry.lepidopterology.genetics.ButterflyGenome;

public class ItemButterflyGE extends ItemGE implements ISpriteRegister, IColoredItem {

    private static final Random RANDOM = new Random();

    public static final String NBT_AGE = "Age";

    private final EnumFlutterType type;

    public ItemButterflyGE(EnumFlutterType type) {
        super();
        this.type = type;
    }

    @Nullable
    @Override
    public IButterfly getIndividual(ItemStack itemStack) {
        return ButterflyManager.butterflyRoot.getMember(itemStack);
    }

    @Override
    protected IAlleleSpecies getSpecies(ItemStack itemStack) {
        return ButterflyGenome.getSpecies(itemStack);
    }

    /* CREATIVE ITEMS */

    public void addCreativeItems(
            NonNullList<ItemStack> subItems,
            boolean hideSecrets) {

        if (type == EnumFlutterType.COCOON) {
            for (int age = 0; age < 3; age++) {
                for (IIndividual individual :
                        ButterflyManager.butterflyRoot.getIndividualTemplates()) {

                    if (hideSecrets
                            && individual.isSecret()
                            && !Config.isDebug) {
                        continue;
                    }

                    ItemStack cocoon =
                            ButterflyManager.butterflyRoot.getMemberStack(
                                    individual,
                                    type
                            );

                    setAge(cocoon, age);
                    subItems.add(cocoon);
                }
            }
        } else {
            for (IIndividual individual :
                    ButterflyManager.butterflyRoot.getIndividualTemplates()) {

                if (hideSecrets
                        && individual.isSecret()
                        && !Config.isDebug) {
                    continue;
                }

                subItems.add(
                        ButterflyManager.butterflyRoot.getMemberStack(
                                individual,
                                type
                        )
                );
            }
        }
    }

    /* DROPPED BUTTERFLY ITEMS */

    @Override
    public boolean onEntityItemUpdate(
            ItemStack stack,
            ItemEntity entity) {

        if (type != EnumFlutterType.BUTTERFLY) {
            return false;
        }

        Level level = entity.level();

        if (level.isClientSide || entity.tickCount < 80) {
            return false;
        }

        if (RANDOM.nextInt(24) != 0) {
            return false;
        }

        IButterfly butterfly =
                ButterflyManager.butterflyRoot.getMember(stack);

        if (butterfly == null) {
            return false;
        }

        if (!butterfly.canTakeFlight(
                level,
                entity.getX(),
                entity.getY(),
                entity.getZ())) {
            return false;
        }

        if (level instanceof ServerLevel serverLevel) {
            AABB worldBounds = new AABB(
                    serverLevel.getWorldBorder().getMinX(),
                    serverLevel.getMinBuildHeight(),
                    serverLevel.getWorldBorder().getMinZ(),
                    serverLevel.getWorldBorder().getMaxX(),
                    serverLevel.getMaxBuildHeight(),
                    serverLevel.getWorldBorder().getMaxZ()
            );

            if (serverLevel.getEntitiesOfClass(
                    EntityButterfly.class,
                    worldBounds
            ).size() > ModuleLepidopterology.entityConstraint) {
                return false;
            }

            ButterflyManager.butterflyRoot.spawnButterflyInWorld(
                    serverLevel,
                    butterfly,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ()
            );
        }

        stack.shrink(1);

        if (stack.isEmpty()) {
            entity.discard();
        }

        return true;
    }

    /* MODELS */
/*
    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        switch (type) {
            case CATERPILLAR:
                manager.registerItemModel(item, 0, "caterpillar");
                break;

            case BUTTERFLY:
                manager.registerItemModel(item, 0, "butterflyGE");
                break;

            case COCOON:
                manager.registerItemModel(item, 0, "cocoon_late");
                break;

            default:
                manager.registerItemModel(item, 0, "liquids/jar");
                break;
        }
    }*/

    /* COCOON AGE */

    public static void setAge(ItemStack cocoon, int age) {
        if (cocoon.isEmpty()) {
            return;
        }

        if (ButterflyManager.butterflyRoot.getType(cocoon)
                != EnumFlutterType.COCOON) {
            return;
        }

        CompoundTag tag = cocoon.getOrCreateTag();
        tag.putInt(NBT_AGE, age);
    }

    public static int getAge(ItemStack cocoon) {
        if (cocoon.isEmpty()) {
            return 0;
        }

        if (ButterflyManager.butterflyRoot.getType(cocoon)
                != EnumFlutterType.COCOON) {
            return 0;
        }

        return cocoon.getOrCreateTag().getInt(NBT_AGE);
    }

    /* ITEM USE */

    @Override
    public InteractionResult useOn(
            net.minecraft.world.item.context.UseOnContext context) {

        Level level = context.getLevel();

        if (level.isClientSide) {
            return InteractionResult.PASS;
        }

        Player player = context.getPlayer();

        if (player == null) {
            return InteractionResult.PASS;
        }

        ItemStack stack = context.getItemInHand();

        IButterfly butterfly =
                ButterflyManager.butterflyRoot.getMember(stack);

        BlockPos pos = context.getClickedPos();
        BlockState blockState = level.getBlockState(pos);

        if (type == EnumFlutterType.COCOON) {
            BlockPos cocoonPos =
                    ButterflyManager.butterflyRoot.plantCocoon(
                            level,
                            pos,
                            butterfly,
                            player.getGameProfile(),
                            getAge(stack),
                            true
                    );

            if (cocoonPos.equals(BlockPos.ZERO)) {
                return InteractionResult.PASS;
            }

            PacketFXSignal packet = new PacketFXSignal(
                    PacketFXSignal.SoundFXType.BLOCK_PLACE,
                    cocoonPos,
                    blockState
            );

            NetworkUtil.sendNetworkPacket(packet, cocoonPos, level);

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }

            return InteractionResult.SUCCESS;
        }

        if (type == EnumFlutterType.CATERPILLAR) {
            IButterflyNursery nursery =
                    GeneticsUtil.getOrCreateNursery(
                            player.getGameProfile(),
                            level,
                            pos,
                            true
                    );

            if (nursery == null || !nursery.canNurse(butterfly)) {
                return InteractionResult.PASS;
            }

            nursery.setCaterpillar(butterfly);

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

        return InteractionResult.PASS;
    }

    /* SPRITES */

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerSprites(ITextureManager manager) {
        for (IAllele allele :
                AlleleManager.alleleRegistry.getRegisteredAlleles(
                        EnumButterflyChromosome.SPECIES
                )) {

            if (allele instanceof IAlleleButterflySpecies butterflySpecies) {
                butterflySpecies.registerSprites();
            }
        }
    }

    /* DISPLAY NAME */

    @Override
    public Component getName(ItemStack itemStack) {
        if (!itemStack.hasTag()) {
            return super.getName(itemStack);
        }

        IButterfly individual =
                ButterflyManager.butterflyRoot.getMember(itemStack);

        if (individual == null) {
            return super.getName(itemStack);
        }

        String customKey =
                "for.butterflies.custom."
                        + type.getName()
                        + "."
                        + individual.getGenome()
                                .getPrimary()
                                .getUnlocalizedName()
                                .replace(
                                        "for.butterflies.species.",
                                        ""
                                );

        if (Translator.canTranslateToLocal(customKey)) {
            return Component.literal(
                    Translator.translateToLocal(customKey)
            );
        }

        String grammar = Translator.translateToLocal(
                "for.butterflies.grammar." + type.getName()
        );

        String speciesString = individual.getDisplayName();

        String typeString = Translator.translateToLocal(
                "for.butterflies.grammar."
                        + type.getName()
                        + ".type"
        );

        return Component.literal(
                grammar.replace("%SPECIES", speciesString)
                        .replace("%TYPE", typeString)
        );
    }

    /* ITEM COLOR */

    @Override
    public int getColorFromItemstack(
            ItemStack stack,
            int tintIndex) {

        if (stack.hasTag()) {
            IIndividual individual =
                    AlleleManager.alleleRegistry.getIndividual(stack);

            if (individual != null) {
                IAlleleSpecies species =
                        individual.getGenome().getPrimary();

                return species.getSpriteColour(tintIndex);
            }
        }

        return 0xFFFFFF;
    }
}
