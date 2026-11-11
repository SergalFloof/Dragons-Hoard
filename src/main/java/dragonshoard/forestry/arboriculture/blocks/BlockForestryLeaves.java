package dragonshoard.forestry.arboriculture.blocks;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;

import com.mojang.authlib.GameProfile;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.items.ItemHandlerHelper;

import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.IToolScoop;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.lepidopterology.EnumFlutterType;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;
import dragonshoard.forestry.arboriculture.tiles.TileLeaves;
import dragonshoard.forestry.core.network.packets.PacketFXSignal;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.core.utils.NetworkUtil;

public class BlockForestryLeaves extends BlockAbstractLeaves
        implements EntityBlock, BonemealableBlock {

    private final Supplier<BlockEntityType<TileLeaves>> tileType;

    public BlockForestryLeaves(
            Supplier<BlockEntityType<TileLeaves>> tileType) {
        this.tileType = tileType;
    }

    /* BLOCK ENTITY */

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileLeaves(tileType.get(), pos, state);
    }

    /* TREE */

    @Override
    @Nullable
    protected ITree getTree(BlockGetter level, BlockPos pos) {
        TileLeaves leaves = TileUtil.getTile(level, pos, TileLeaves.class);
        return leaves == null ? null : leaves.getTree();
    }

    /* LEAF TICKING */

    @Override
    public void randomTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        super.randomTick(state, level, pos, random);

        TileLeaves leaves = TileUtil.getTile(level, pos, TileLeaves.class);

        if (leaves != null && !leaves.isRemoved()
                && random.nextFloat() <= 0.1F) {
            leaves.onBlockTick(
                    level,
                    pos,
                    state,
                    new Random(random.nextLong())
            );
        }
    }

    /* LEAF DROPS */

    @Override
    protected void getLeafDrop(
            NonNullList<ItemStack> drops,
            Level level,
            @Nullable GameProfile playerProfile,
            BlockPos pos,
            float saplingModifier,
            int fortune) {

        TileLeaves leaves = TileUtil.getTile(level, pos, TileLeaves.class);

        if (leaves == null) {
            return;
        }

        ITree tree = leaves.getTree();

        if (tree == null) {
            return;
        }

        List<ITree> saplings = tree.getSaplings(
                level,
                playerProfile,
                pos,
                saplingModifier
        );

        for (ITree sapling : saplings) {
            if (sapling != null) {
                drops.add(TreeManager.treeRoot.getMemberStack(
                        sapling,
                        EnumGermlingType.SAPLING
                ));
            }
        }

        if (leaves.hasFruit()) {
            drops.addAll(tree.produceStacks(
                    level,
                    pos,
                    leaves.getRipeningTime()
            ));
        }
    }

    /* MODELS */

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(
            net.minecraft.world.item.Item item,
            IModelManager manager) {
        manager.registerItemModel(item, 0, "leaves");
    }

    /* INTERACTION */

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {

        TileLeaves leaves = TileUtil.getTile(level, pos, TileLeaves.class);

        if (leaves == null) {
            return InteractionResult.PASS;
        }

        IButterfly caterpillar = leaves.getCaterpillar();
        ItemStack heldItem = player.getItemInHand(hand);
        ItemStack otherHand = player.getItemInHand(
                hand == InteractionHand.MAIN_HAND
                        ? InteractionHand.OFF_HAND
                        : InteractionHand.MAIN_HAND
        );

        if (heldItem.isEmpty() && otherHand.isEmpty()) {
            if (leaves.hasFruit() && leaves.getRipeness() >= 0.9F) {
                if (!level.isClientSide) {
                    PacketFXSignal packet = new PacketFXSignal(
                            PacketFXSignal.VisualFXType.BLOCK_BREAK,
                            PacketFXSignal.SoundFXType.BLOCK_BREAK,
                            pos,
                            state
                    );

                    NetworkUtil.sendNetworkPacket(packet, pos, level);

                    for (ItemStack fruit : leaves.pickFruit(ItemStack.EMPTY)) {
                        ItemHandlerHelper.giveItemToPlayer(player, fruit);
                    }
                }

                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        } else if (heldItem.getItem() instanceof IToolScoop
                && caterpillar != null) {

            if (!level.isClientSide) {
                ItemStack butterfly =
                        ButterflyManager.butterflyRoot.getMemberStack(
                                caterpillar,
                                EnumFlutterType.CATERPILLAR
                        );

                ItemStackUtil.dropItemStackAsEntity(butterfly, level, pos);
                leaves.setCaterpillar(null);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    /* BONEMEAL */

    @Override
    public boolean isValidBonemealTarget(
            LevelReader level,
            BlockPos pos,
            BlockState state,
            boolean isClient) {

        TileLeaves leaves = TileUtil.getTile(level, pos, TileLeaves.class);

        return leaves != null
                && leaves.hasFruit()
                && leaves.getRipeness() < 1.0F;
    }

    @Override
    public boolean isBonemealSuccess(
            Level level,
            RandomSource random,
            BlockPos pos,
            BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(
            ServerLevel level,
            RandomSource random,
            BlockPos pos,
            BlockState state) {

        TileLeaves leaves = TileUtil.getTile(level, pos, TileLeaves.class);

        if (leaves != null) {
            leaves.addRipeness(0.5F);
        }
    }

    /* COLOR */

    @Override
    @OnlyIn(Dist.CLIENT)
    public int colorMultiplier(
            BlockState state,
            @Nullable BlockAndTintGetter level,
            @Nullable BlockPos pos,
            int tintIndex) {

        if (level != null && pos != null) {
            TileLeaves leaves = TileUtil.getTile(level, pos, TileLeaves.class);

            if (leaves != null) {
                if (tintIndex == BlockAbstractLeaves.FRUIT_COLOR_INDEX) {
                    return leaves.getFruitColour();
                }

                Player player =
                        net.minecraft.client.Minecraft.getInstance().player;

                if (player != null) {
                    return leaves.getFoliageColour(player);
                }
            }
        }

        return TreeDefinition.Oak.getGenome()
                .getPrimary()
                .getLeafSpriteProvider()
                .getColor(false);
    }
}