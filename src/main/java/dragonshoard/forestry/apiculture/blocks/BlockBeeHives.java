
package dragonshoard.forestry.apiculture.blocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import net.minecraftforge.common.ToolAction;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IHiveDrop;
import dragonshoard.forestry.api.apiculture.IHiveTile;
import dragonshoard.forestry.api.apiculture.hives.IHiveRegistry.HiveType;
import dragonshoard.forestry.apiculture.ModuleApiculture;
import dragonshoard.forestry.core.blocks.IBlockWithMeta;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.tiles.TileUtil;

public class BlockBeeHives extends Block implements IBlockWithMeta {

    private static final EnumProperty<HiveType> HIVE_TYPES =
            EnumProperty.create("hive", HiveType.class);

    private static final float LIGHT_LEVEL = Config.hiveLightLevel;

    public BlockBeeHives() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(2.5F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.STONE)
                .lightLevel(state -> Math.round(LIGHT_LEVEL * 15.0F)));

        registerDefaultState(
                defaultBlockState().setValue(HIVE_TYPES, HiveType.FOREST)
        );
    }

    public static HiveType getHiveType(BlockState state) {
        return state.getValue(HIVE_TYPES);
    }

    public BlockState getStateForType(HiveType type) {
        return defaultBlockState().setValue(HIVE_TYPES, type);
    }

    @Override
    protected void createBlockStateDefinition(
            net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder
    ) {
        builder.add(HIVE_TYPES);
    }

    @Override
    public void attack(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player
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
            Level level,
            BlockPos pos,
            BlockState state,
            Player player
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

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder
    ) {
        Level level = builder.getLevel();
        BlockPos pos = BlockPos.containing(
                builder.getParameter(LootContextParams.ORIGIN)
        );

        int fortune = 0;
        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);

        if (tool != null) {
            fortune = EnchantmentHelper.getItemEnchantmentLevel(
                    Enchantments.BLOCK_FORTUNE,
                    tool
            );
        }

        List<IHiveDrop> hiveDrops = getDropsForHive(getHiveType(state));

        if (hiveDrops.isEmpty()) {
            return Collections.emptyList();
        }

        hiveDrops = new ArrayList<>(hiveDrops);

        RandomSource random = level.getRandom();
        Collections.shuffle(hiveDrops);

        List<ItemStack> drops = new ArrayList<>();

        // Grab a princess.
        int tries = 0;
        boolean hasPrincess = false;

        while (tries <= 10 && !hasPrincess) {
            tries++;

            for (IHiveDrop drop : hiveDrops) {
                if (random.nextDouble() < drop.getChance(level, pos, fortune)) {
                    IBee bee = drop.getBeeType(level, pos);

                    if (random.nextFloat()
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
            if (random.nextDouble() < drop.getChance(level, pos, fortune)) {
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
            if (random.nextDouble() < drop.getChance(level, pos, fortune)) {
                drops.addAll(drop.getExtraItems(level, pos, fortune));
                break;
            }
        }

        return drops;
    }

    private static List<IHiveDrop> getDropsForHive(HiveType hiveType) {
        if (hiveType == HiveType.SWARM) {
            return Collections.emptyList();
        }

        return ModuleApiculture.getHiveRegistry().getDrops(
                hiveType.getHiveUid()
        );
    }


    @Override
    public String getNameFromMeta(int meta) {
        if (meta < 0 || meta >= HiveType.VALUES.length) {
            meta = 0;
        }

        return HiveType.VALUES[meta].getSerializedName();
    }

    @Override
    public int getFlammability(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction
    ) {
        return 5;
    }

    @Override
    public int getFireSpreadSpeed(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction
    ) {
        return 5;
    }

    @Override
    public boolean isFlammable(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction
    ) {
        return true;
    }
}
