
package dragonshoard.binnie.extrabees.blocks;

import dragonshoard.binnie.extrabees.blocks.type.EnumHiveType;
import dragonshoard.binnie.extrabees.registration.ExtraBeesBlockEntityRegistration;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IHiveDrop;
import dragonshoard.forestry.api.apiculture.IHiveTile;
import dragonshoard.forestry.apiculture.tiles.TileHive;
import dragonshoard.forestry.core.tiles.TileUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BlockExtraBeeHives extends BaseEntityBlock {

    public static final EnumProperty<EnumHiveType> HIVE_TYPE =
            EnumProperty.create("type", EnumHiveType.class);

    public BlockExtraBeeHives() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(1.0F)
                .requiresCorrectToolForDrops()
                .randomTicks()
                .lightLevel(state -> 3));

        registerDefaultState(
                defaultBlockState().setValue(HIVE_TYPE, EnumHiveType.ROCK)
        );
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder
    ) {
        builder.add(HIVE_TYPE);
    }

    public static EnumHiveType getHiveType(final BlockState state) {
        return state.getValue(HIVE_TYPE);
    }

    public BlockState getStateForType(final EnumHiveType type) {
        return defaultBlockState().setValue(HIVE_TYPE, type);
    }

    @Override
    public void attack(
            final BlockState state,
            final Level level,
            final BlockPos pos,
            final Player player
    ) {
        super.attack(state, level, pos, player);

        TileUtil.actOnTile(
                level,
                pos,
                IHiveTile.class,
                tile -> tile.onAttack(level, pos, player)
        );
    }

    @Override
    public void playerWillDestroy(
            final Level level,
            final BlockPos pos,
            final BlockState state,
            final Player player
    ) {
        boolean canHarvest = player.hasCorrectToolForDrops(state);

        TileUtil.actOnTile(
                level,
                pos,
                IHiveTile.class,
                tile -> tile.onBroken(level, pos, player, canHarvest)
        );

        super.playerWillDestroy(level, pos, state, player);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(
            final BlockPos pos,
            final BlockState state
    ) {
        return new TileHive(
        		ExtraBeesBlockEntityRegistration.EXTRA_BEE_HIVE.get(),
                pos,
                state
        );
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            final Level level,
            final BlockState state,
            final BlockEntityType<T> type
    ) {
        if (type == ExtraBeesBlockEntityRegistration.EXTRA_BEE_HIVE.get()) {
            return (tickLevel, pos, blockState, blockEntity) ->
                    ((TileHive) blockEntity).tick();
        }

        return null;
    }

    @Override
    public List<ItemStack> getDrops(
            final BlockState state,
            final LootParams.Builder builder
    ) {
        Level level = builder.getLevel();

        BlockPos pos = BlockPos.containing(
                builder.getParameter(LootContextParams.ORIGIN)
        );

        int fortune = 0;
        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);

        if (tool != null) {
            fortune = net.minecraft.world.item.enchantment.EnchantmentHelper
                    .getItemEnchantmentLevel(
                            net.minecraft.world.item.enchantment.Enchantments.BLOCK_FORTUNE,
                            tool
                    );
        }

        List<IHiveDrop> hiveDrops = new ArrayList<>(
                getHiveType(state).getDrops()
        );

        if (hiveDrops.isEmpty()) {
            return Collections.emptyList();
        }

        Collections.shuffle(hiveDrops);

        List<ItemStack> drops = new ArrayList<>();

        // Grab a princess.
        int tries = 0;
        boolean hasPrincess = false;

        while (tries <= 10 && !hasPrincess) {
            tries++;

            for (IHiveDrop drop : hiveDrops) {
                if (level.getRandom().nextDouble()
                        < drop.getChance(level, pos, fortune)) {

                    IBee bee = drop.getBeeType(level, pos);

                    if (level.getRandom().nextFloat()
                            < drop.getIgnobleChance(level, pos, fortune)) {
                        bee.setIsNatural(false);
                    }

                    ItemStack princess = BeeManager.beeRoot.getMemberStack(
                            bee,
                            EnumBeeType.PRINCESS
                    );

                    drops.add(princess);
                    hasPrincess = true;
                    break;
                }
            }
        }

        // Grab drones.
        for (IHiveDrop drop : hiveDrops) {
            if (level.getRandom().nextDouble()
                    < drop.getChance(level, pos, fortune)) {

                IBee bee = drop.getBeeType(level, pos);

                ItemStack drone = BeeManager.beeRoot.getMemberStack(
                        bee,
                        EnumBeeType.DRONE
                );

                drops.add(drone);
                break;
            }
        }

        // Grab anything else on offer.
        for (IHiveDrop drop : hiveDrops) {
            if (level.getRandom().nextDouble()
                    < drop.getChance(level, pos, fortune)) {

                drops.addAll(drop.getExtraItems(level, pos, fortune));
                break;
            }
        }

        return drops;
    }

    @Override
    public ItemStack getCloneItemStack(
            final BlockGetter level,
            final BlockPos pos,
            final BlockState state
    ) {
        ItemStack stack = new ItemStack(this);

        net.minecraft.nbt.CompoundTag blockStateTag =
                new net.minecraft.nbt.CompoundTag();

        blockStateTag.putString(
                HIVE_TYPE.getName(),
                HIVE_TYPE.getName(state.getValue(HIVE_TYPE))
        );

        stack.getOrCreateTag().put("BlockStateTag", blockStateTag);

        return stack;
    }
}
