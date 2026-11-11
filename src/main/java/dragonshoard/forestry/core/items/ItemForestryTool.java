package dragonshoard.forestry.core.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.registration.ItemRegistration;

public class ItemForestryTool extends ItemForestry {

    private final ItemStack remnants;
    private float efficiencyOnProperMaterial = 6.0F;


    public ItemForestryTool(ItemStack remnants) {
        this(remnants, new Item.Properties()
                .stacksTo(1)
                .durability(200));
    }

    protected ItemForestryTool(ItemStack remnants, Item.Properties properties) {
        super(properties);
        this.remnants = remnants.copy();

        if (!this.remnants.isEmpty()) {
            MinecraftForge.EVENT_BUS.register(this);
        }
    }

    public void setEfficiencyOnProperMaterial(float efficiency) {
        this.efficiencyOnProperMaterial = efficiency;
    }

    private boolean isBronzePickaxe() {
        return this == ItemRegistration.BRONZE_PICKAXE.get();
    }

    private boolean isBronzeShovel() {
        return this == ItemRegistration.BRONZE_SHOVEL.get();
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isBronzePickaxe()) {
            if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                    || state.is(Blocks.ANVIL)
                    || state.is(Blocks.CHIPPED_ANVIL)
                    || state.is(Blocks.DAMAGED_ANVIL)) {
                return efficiencyOnProperMaterial;
            }
        } else if (isBronzeShovel()) {
            if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
                return efficiencyOnProperMaterial;
            }
        }

        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        if (isBronzePickaxe()) {
            return state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                    || state.is(Blocks.ANVIL)
                    || state.is(Blocks.CHIPPED_ANVIL)
                    || state.is(Blocks.DAMAGED_ANVIL);
        }

        if (isBronzeShovel()) {
            return state.is(BlockTags.MINEABLE_WITH_SHOVEL);
        }

        return super.isCorrectToolForDrops(state);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!isBronzeShovel()) {
            return InteractionResult.PASS;
        }

        Direction face = context.getClickedFace();

        if (face == Direction.DOWN) {
            return InteractionResult.PASS;
        }

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockPos above = pos.above();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (player != null && !player.mayUseItemAt(above, face, stack)) {
            return InteractionResult.FAIL;
        }

        BlockState state = level.getBlockState(pos);

        if (!state.is(Blocks.GRASS_BLOCK) || !level.getBlockState(above).isAir()) {
            return InteractionResult.PASS;
        }

        level.playSound(
                player,
                pos,
                SoundEvents.SHOVEL_FLATTEN,
                SoundSource.BLOCKS,
                1.0F,
                1.0F
        );

        if (!level.isClientSide) {
            level.setBlock(pos, Blocks.DIRT_PATH.defaultBlockState(), 11);

            if (player != null) {
                stack.hurtAndBreak(
                        1,
                        player,
                        entity -> entity.broadcastBreakEvent(context.getHand())
                );
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @SubscribeEvent
    public void onDestroyCurrentItem(PlayerDestroyItemEvent event) {
        ItemStack original = event.getOriginal();

        if (original.isEmpty() || original.getItem() != this) {
            return;
        }

        Player player = event.getEntity();
        Level level = player.level();

        if (!level.isClientSide && !remnants.isEmpty()) {
            ItemStackUtil.dropItemStackAsEntity(
                    remnants.copy(),
                    level,
                    player.getX(),
                    player.getY(),
                    player.getZ()
            );
        }
    }

    @Override
    public boolean mineBlock(
            ItemStack stack,
            Level level,
            BlockState state,
            BlockPos pos,
            LivingEntity entity) {

        if (state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(1, entity, livingEntity ->
                    livingEntity.broadcastBreakEvent(
                            livingEntity.getUsedItemHand()
                    )
            );
        }

        return true;
    }
}