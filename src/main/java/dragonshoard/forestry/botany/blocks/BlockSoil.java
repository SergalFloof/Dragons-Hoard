package dragonshoard.forestry.botany.blocks;


import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.botany.gardening.EnumAcidity;
import dragonshoard.forestry.api.botany.gardening.EnumMoisture;
import dragonshoard.forestry.api.botany.gardening.EnumSoilType;
import dragonshoard.forestry.api.botany.gardening.IBlockSoil;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.botany.EnumHelper;
import dragonshoard.forestry.botany.core.BotanyCore;
import dragonshoard.forestry.botany.modules.ModuleFlowers;
import dragonshoard.forestry.botany.modules.ModuleGardening;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.IPlantable;

import java.util.List;
import java.util.Locale;

public class BlockSoil extends Block implements IBlockSoil, IItemModelRegister {

    public static final EnumProperty<EnumMoisture> MOISTURE =
        EnumProperty.create("moisture", EnumMoisture.class);

    public static final EnumProperty<EnumAcidity> ACIDITY =
        EnumProperty.create("acidity", EnumAcidity.class);

    public static final VoxelShape SOIL_BLOCK_SHAPE =
        Block.box(0.0D, 0.0D, 0.0D, 16.0D, 15.0D, 16.0D);

    private static final String TAG_ACIDITY = "Acidity";
    private static final String TAG_MOISTURE = "Moisture";

    private final boolean weedKilled;
    private final EnumSoilType type;

    public BlockSoil(EnumSoilType type, String blockName, boolean weedKilled) {
        super(BlockBehaviour.Properties.of()
            .mapColor(MapColor.DIRT)
            .strength(0.5F)
            .sound(SoundType.GRAVEL)
            .randomTicks()
            .noOcclusion()
        );

        this.type = type;
        this.weedKilled = weedKilled;

        registerDefaultState(
            stateDefinition.any()
                .setValue(MOISTURE, EnumMoisture.NORMAL)
                .setValue(ACIDITY, EnumAcidity.NEUTRAL)
        );
    }
    
    @Override
    public int getLightBlock(
        BlockState state,
        BlockGetter level,
        BlockPos pos
    ) {
        return 15;
    }

    /**
     * Retained as a packed variant index for code that still needs to identify
     * one of the nine soil combinations. It is no longer block metadata.
     */
    public static int getMeta(EnumAcidity acidity, EnumMoisture moisture) {
        return acidity.ordinal() * EnumMoisture.values().length + moisture.ordinal();
    }

    /**
     * Stores the soil variant in an ItemStack using modern item NBT.
     */
    public static void applySoilState(
        ItemStack stack,
        EnumAcidity acidity,
        EnumMoisture moisture
    ) {
        if (stack.isEmpty()) {
            return;
        }

        stack.getOrCreateTag().putString(TAG_ACIDITY, acidity.getSerializedName());
        stack.getOrCreateTag().putString(TAG_MOISTURE, moisture.getSerializedName());
    }

    public static EnumAcidity getStackAcidity(ItemStack stack) {
        if (!stack.hasTag()) {
            return EnumAcidity.NEUTRAL;
        }

        String value = stack.getTag().getString(TAG_ACIDITY);

        try {
            return EnumAcidity.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return EnumAcidity.NEUTRAL;
        }
    }

    public static EnumMoisture getStackMoisture(ItemStack stack) {
        if (!stack.hasTag()) {
            return EnumMoisture.NORMAL;
        }

        String value = stack.getTag().getString(TAG_MOISTURE);

        try {
            return EnumMoisture.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return EnumMoisture.NORMAL;
        }
    }

    public static String getPH(
        ItemStack stack,
        boolean withColor,
        boolean byNeutralNone
    ) {
        EnumAcidity acidity = getStackAcidity(stack);

        if (byNeutralNone && acidity == EnumAcidity.NEUTRAL) {
            return "";
        }

        return ChatFormatting.GRAY
            + I18N.localise("botany.ph")
            + ": "
            + EnumHelper.getLocalisedName(acidity, withColor);
    }

    public static String getMoisture(
        ItemStack stack,
        boolean withColor,
        boolean byNormalNone
    ) {
        EnumMoisture moisture = getStackMoisture(stack);

        if (byNormalNone && moisture == EnumMoisture.NORMAL) {
            return "";
        }

        return ChatFormatting.GRAY
            + I18N.localise("botany.moisture")
            + ": "
            + EnumHelper.getLocalisedName(moisture, withColor);
    }

    @Override
    public VoxelShape getShape(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        CollisionContext context
    ) {
        return SOIL_BLOCK_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        CollisionContext context
    ) {
        return SOIL_BLOCK_SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(
        StateDefinition.Builder<Block, BlockState> builder
    ) {
        builder.add(MOISTURE, ACIDITY);
    }

    @Override
    public List<ItemStack> getDrops(
        BlockState state,
        net.minecraft.world.level.storage.loot.LootParams.Builder builder
    ) {
        ItemStack stack = new ItemStack(this);
        applySoilState(
            stack,
            state.getValue(ACIDITY),
            state.getValue(MOISTURE)
        );

        return List.of(stack);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        for (EnumAcidity acidity : EnumAcidity.values()) {
            for (EnumMoisture moisture : EnumMoisture.values()) {
                String modelName = "";

                if (acidity != EnumAcidity.NEUTRAL) {
                    modelName += acidity.getSerializedName();
                }

                if (moisture != EnumMoisture.NORMAL) {
                    if (!modelName.isEmpty()) {
                        modelName += "_";
                    }
                    modelName += moisture.getSerializedName();
                }

                if (modelName.isEmpty()) {
                    modelName = "normal";
                }

                String identifier = weedKilled
                    ? type.getSerializedName() + "_no_weed/" + modelName
                    : type.getSerializedName() + "/" + modelName;

                manager.registerItemModel(
                    item,
                    getMeta(acidity, moisture),
                    identifier
                );
            }
        }
    }

    public EnumSoilType getType() {
        return type;
    }

    @Override
    public void randomTick(
        BlockState state,
        net.minecraft.server.level.ServerLevel level,
        BlockPos pos,
        RandomSource random
    ) {
        EnumMoisture moisture = state.getValue(MOISTURE);
        EnumMoisture desiredMoisture =
            BotanyCore.getGardening().getNaturalMoisture(level, pos);

        if (desiredMoisture.ordinal() > moisture.ordinal()) {
            moisture = moisture == EnumMoisture.DRY
                ? EnumMoisture.NORMAL
                : EnumMoisture.DAMP;
        } else if (desiredMoisture.ordinal() < moisture.ordinal()) {
            moisture = moisture == EnumMoisture.DAMP
                ? EnumMoisture.NORMAL
                : EnumMoisture.DRY;
        }

        BlockState updatedState = state.setValue(MOISTURE, moisture);

        if (!state.equals(updatedState)) {
            level.setBlock(pos, updatedState, 2);
        }

        if (!weedKilled) {
            if (random.nextInt(5 - type.ordinal()) != 0) {
                return;
            }

            BlockPos plantPos = pos.above();

            if (!level.isEmptyBlock(plantPos)) {
                return;
            }

            level.setBlock(
                plantPos,
                ModuleGardening.plant.defaultBlockState()
                    .setValue(BlockPlant.PLANT_TYPE, PlantType.WEEDS),
                2
            );
        }
    }

    @Override
    public BlockState updateShape(
        BlockState state,
        Direction direction,
        BlockState neighborState,
        LevelAccessor level,
        BlockPos pos,
        BlockPos neighborPos
    ) {
        if (direction == Direction.UP && neighborState.isSolid()) {
            return Blocks.DIRT.defaultBlockState();
        }

        return super.updateShape(
            state,
            direction,
            neighborState,
            level,
            pos,
            neighborPos
        );
    }

    @Override
    public EnumAcidity getPH(Level level, BlockPos pos) {
        return level.getBlockState(pos).getValue(ACIDITY);
    }

    @Override
    public EnumMoisture getMoisture(Level level, BlockPos pos) {
        return level.getBlockState(pos).getValue(MOISTURE);
    }

    @Override
    public EnumSoilType getType(Level level, BlockPos pos) {
        return type;
    }

    @Override
    public boolean fertilise(Level level, BlockPos pos, EnumSoilType maxLevel) {
        if (type.ordinal() >= maxLevel.ordinal()) {
            return false;
        }

        BlockState oldState = level.getBlockState(pos);

        BlockState newState = BotanyCore.getGardening().getSoil(
            maxLevel,
            weedKilled,
            oldState.getValue(MOISTURE),
            oldState.getValue(ACIDITY)
        );

        return level.setBlock(pos, newState, 2);
    }

    @Override
    public boolean degrade(Level level, BlockPos pos, EnumSoilType minLevel) {
        if (type.ordinal() <= minLevel.ordinal()) {
            return false;
        }

        BlockState oldState = level.getBlockState(pos);

        BlockState newState = BotanyCore.getGardening().getSoil(
            minLevel,
            weedKilled,
            oldState.getValue(MOISTURE),
            oldState.getValue(ACIDITY)
        );

        return level.setBlock(pos, newState, 2);
    }

    @Override
    public boolean setPH(Level level, BlockPos pos, EnumAcidity acidity) {
        BlockState state = level.getBlockState(pos);
        return level.setBlock(pos, state.setValue(ACIDITY, acidity), 2);
    }

    @Override
    public boolean setMoisture(Level level, BlockPos pos, EnumMoisture moisture) {
        BlockState state = level.getBlockState(pos);
        return level.setBlock(pos, state.setValue(MOISTURE, moisture), 2);
    }

    @Override
    public boolean resistsWeeds(Level level, BlockPos pos) {
        return weedKilled;
    }

    public boolean isWeedKilled() {
        return weedKilled;
    }

    /**
     * Forge plant-support hook. Allows Botany flowers and plants to grow
     * on Botany soil while retaining normal dirt support behavior.
     */
    public boolean canSustainPlant(
        BlockState state,
        LevelReader level,
        BlockPos pos,
        Direction direction,
        IPlantable plantable
    ) {
        BlockState plantState = plantable.getPlant(level, pos.above());

        if (plantState.is(ModuleFlowers.flower)) {
            return true;
        }

        if (plantState.is(ModuleGardening.plant)) {
            return !weedKilled || !BlockPlant.isWeed(level, pos);
        }

        return Blocks.DIRT.defaultBlockState().canSustainPlant(
            level,
            pos,
            direction,
            plantable
        );
    }
}