
package dragonshoard.forestry.arboriculture.blocks;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.mojang.authlib.GameProfile;

import net.minecraftforge.common.IForgeShearable;
import net.minecraftforge.common.ToolActions;

import dragonshoard.forestry.api.arboriculture.IToolGrafter;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.arboriculture.LeafDecayHelper;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.core.blocks.IColoredBlock;
import dragonshoard.forestry.core.proxy.Proxies;

public abstract class BlockAbstractLeaves extends Block
        implements IItemModelRegister, IColoredBlock, IForgeShearable {

    public static final int FOLIAGE_COLOR_INDEX = 0;
    public static final int FRUIT_COLOR_INDEX = 2;

    public static final BooleanProperty DECAYABLE =
            BooleanProperty.create("decayable");

    public static final BooleanProperty CHECK_DECAY =
            BooleanProperty.create("check_decay");

    protected BlockAbstractLeaves() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .strength(0.2F)
                .sound(SoundType.GRASS)
                .isSuffocating((state, level, pos) ->
                        !Proxies.render.fancyGraphicsEnabled())
                .isViewBlocking((state, level, pos) ->
                        !Proxies.render.fancyGraphicsEnabled())
                .randomTicks());

        registerDefaultState(defaultBlockState()
                .setValue(DECAYABLE, true)
                .setValue(CHECK_DECAY, false));
    }

    @Nullable
    protected abstract ITree getTree(BlockGetter world, BlockPos pos);

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DECAYABLE, CHECK_DECAY);
    }

    /* LEAF DECAY */

    @Override
    public void randomTick(
            BlockState state,
            net.minecraft.server.level.ServerLevel level,
            BlockPos pos,
            net.minecraft.util.RandomSource random) {

        LeafDecayHelper.leafDecay(this, level, pos);
    }

    /* TREE INFORMATION */

    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            net.minecraft.world.phys.HitResult target,
            BlockGetter world,
            BlockPos pos,
            Player player) {

        ITree tree = getTree(world, pos);

        if (tree == null) {
            return ItemStack.EMPTY;
        }

        return tree.getGenome().getDecorativeLeaves().copy();
    }

    /* SHEARING */

    @Override
    public boolean isShearable(
            ItemStack item,
            Level level,
            BlockPos pos) {
        return true;
    }

    @Override
    public List<ItemStack> onSheared(
            @Nullable Player player,
            ItemStack item,
            Level level,
            BlockPos pos,
            int fortune) {

        ItemStack shearedLeaves = getShearedLeaves(level.getBlockState(pos), level, pos);
        return shearedLeaves.isEmpty()
                ? Collections.emptyList()
                : Collections.singletonList(shearedLeaves);
    }


    private ItemStack getShearedLeaves(
            BlockState state,
            Level level,
            BlockPos pos) {
        ITree tree = getTree(level, pos);

        // The block may already have been removed by the time getDrops runs.
        // Resolve world-generation leaves from the supplied pre-break state.
        if (state.getBlock() instanceof BlockDefaultLeaves leavesBlock) {
            TreeDefinition definition = leavesBlock.getTreeDefinition(state);
            if (definition != null) {
                tree = definition.getIndividual();
            }
        } else if (state.getBlock() instanceof BlockDefaultLeavesFruit fruitLeaves) {
            PropertyTreeTypeFruit.LeafVariant variant = fruitLeaves.getLeafVariant(state);
            if (variant != null) {
                tree = variant.definition.getIndividual();
            }
        }

        if (tree == null) {
            tree = TreeDefinition.Oak.getIndividual();
        }

        ItemStack decorativeLeaves =
                tree.getGenome().getDecorativeLeaves();

        if (!decorativeLeaves.isEmpty()) {
            return decorativeLeaves.copy();
        }

        // Keep shearing useful even if the decorative-leaf lookup has not
        // been populated for this species. The default worldgen leaf
        // block still carries the correct species variant.
        BlockState defaultLeaves =
                BlockRegistration.getDefaultLeaves(tree.getIdent());

        if (defaultLeaves == null) {
            return ItemStack.EMPTY;
        }

        ItemStack fallbackLeaves = new ItemStack(defaultLeaves.getBlock());

        if (defaultLeaves.getBlock() instanceof BlockDefaultLeaves leavesBlock) {
            TreeDefinition definition =
                    leavesBlock.getTreeDefinition(defaultLeaves);

            if (definition != null) {
                fallbackLeaves.setDamageValue(definition.getMetadata() % 4);
            }
        }

        return fallbackLeaves;
    }

    /* COLLISION */

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter world,
            BlockPos pos,
            CollisionContext context) {

        ITree tree = getTree(world, pos);

        if (tree != null
                && TreeDefinition.Willow.getUID().equals(tree.getIdent())) {
            return Shapes.empty();
        }

        return super.getCollisionShape(state, world, pos, context);
    }

    /**
     * Used for walking through willow leaves.
     */
    @Override
    public void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity) {

        super.entityInside(state, level, pos, entity);

        entity.setDeltaMovement(
                entity.getDeltaMovement().multiply(0.4D, 1.0D, 0.4D));
    }

    /* RENDERING */

    /* RENDERING */

    @Override
    public VoxelShape getOcclusionShape(
            BlockState state,
            BlockGetter world,
            BlockPos pos) {

        if (Proxies.render.fancyGraphicsEnabled()) {
            return Shapes.empty();
        }

        return Shapes.block();
    }

    @Override
    public int getLightBlock(
            BlockState state,
            BlockGetter world,
            BlockPos pos) {
        return 1;
    }

    @Override
    public boolean skipRendering(
            BlockState state,
            BlockState adjacentState,
            Direction direction) {

        return adjacentState.is(this)
                && !Proxies.render.fancyGraphicsEnabled();
    }
    /* FIRE PROPERTIES */

    @Override
    public int getFlammability(
            BlockState state,
            BlockGetter world,
            BlockPos pos,
            Direction direction) {
        return 60;
    }

    @Override
    public int getFireSpreadSpeed(
            BlockState state,
            BlockGetter world,
            BlockPos pos,
            Direction direction) {

        if (direction == Direction.DOWN) {
            return 20;
        } else if (direction != Direction.UP) {
            return 10;
        }

        return 5;
    }

    /* DROP HANDLING */

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder) {

        Level level = builder.getLevel();

        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
        if (tool != null && tool.canPerformAction(ToolActions.SHEARS_DIG)) {
            ItemStack shearedLeaves = getShearedLeaves(state, level,
                    builder.getOptionalParameter(LootContextParams.ORIGIN) != null
                            ? BlockPos.containing(builder.getOptionalParameter(LootContextParams.ORIGIN))
                            : BlockPos.ZERO);
            return shearedLeaves.isEmpty()
                    ? Collections.emptyList()
                    : Collections.singletonList(shearedLeaves);
        }

        Entity entity = builder.getOptionalParameter(
                LootContextParams.THIS_ENTITY);

        Player player = entity instanceof Player
                ? (Player) entity
                : null;

        int fortune = 0;
        float saplingModifier = 1.0F;

        GameProfile playerProfile = null;

        if (player != null) {
            playerProfile = player.getGameProfile();
        }

        if (tool != null && !tool.isEmpty()) {
            fortune = net.minecraft.world.item.enchantment.EnchantmentHelper
                    .getItemEnchantmentLevel(
                            net.minecraft.world.item.enchantment.Enchantments.BLOCK_FORTUNE,
                            tool);

            if (player != null
                    && tool.getItem() instanceof IToolGrafter grafter) {

                saplingModifier = grafter.getSaplingModifier(
                        tool, level, player, player.blockPosition());

                tool.hurtAndBreak(
                        1,
                        player,
                        brokenPlayer -> brokenPlayer.broadcastBreakEvent(
                                player.getUsedItemHand()));
            }
        }

        NonNullList<ItemStack> drops = NonNullList.create();

        getLeafDrop(
                drops,
                level,
                playerProfile,
                builder.getOptionalParameter(LootContextParams.ORIGIN) != null
                        ? BlockPos.containing(
                                builder.getOptionalParameter(LootContextParams.ORIGIN))
                        : BlockPos.ZERO,
                saplingModifier,
                fortune);

        return drops;
    }

    protected abstract void getLeafDrop(
            NonNullList<ItemStack> drops,
            Level level,
            @Nullable GameProfile playerProfile,
            BlockPos pos,
            float saplingModifier,
            int fortune);
}
