
package dragonshoard.arboretum.farming.blocks;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import dragonshoard.arboretum.core.blocks.BlockStructure;
import dragonshoard.arboretum.farming.models.EnumFarmBlockTexture;
import dragonshoard.arboretum.farming.tiles.TileFarm;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class BlockFarm extends BlockStructure {

    public static final EnumProperty<EnumFarmBlockType> META =
            EnumProperty.create("meta", EnumFarmBlockType.class);

    public BlockFarm(Properties properties) {
        super(properties.strength(1.0F));
        registerDefaultState(
                stateDefinition.any().setValue(META, EnumFarmBlockType.PLAIN));
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(META);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (state.getValue(META)) {
            case PLAIN, BAND -> new dragonshoard.arboretum.farming.tiles.TileFarmPlain(
                    BlockEntityRegistration.FARM_PLAIN.get(), pos, state);
            case GEARBOX -> new dragonshoard.arboretum.farming.tiles.TileFarmGearbox(
                    BlockEntityRegistration.FARM_GEARBOX.get(), pos, state);
            case HATCH -> new dragonshoard.arboretum.farming.tiles.TileFarmHatch(
                    BlockEntityRegistration.FARM_HATCH.get(), pos, state);
            case VALVE -> new dragonshoard.arboretum.farming.tiles.TileFarmValve(
                    BlockEntityRegistration.FARM_VALVE.get(), pos, state);
            case CONTROL -> new dragonshoard.arboretum.farming.tiles.TileFarmControl(
                    BlockEntityRegistration.FARM_CONTROL.get(), pos, state);
        };
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            @Nullable LivingEntity placer,
            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (stack.hasTag()) {
            TileFarm farm = CoreBlockEntityUtil.getTile(level, pos, TileFarm.class);
            if (farm != null) {
                farm.setFarmBlockTexture(
                        EnumFarmBlockTexture.getFromCompound(stack.getTag())
                );
            }
        }
    }

    public static EnumFarmBlockType getFarmBlockType(BlockState state) {
        return state.getValue(META);
    }

    public static BlockState withFarmBlockType(
            BlockState state, EnumFarmBlockType type) {
        return state.setValue(META, type);
    }

    public static EnumFarmBlockType getTypeFromIndex(int index) {
        EnumFarmBlockType[] values = EnumFarmBlockType.values();
        if (index < 0 || index >= values.length) {
            return EnumFarmBlockType.PLAIN;
        }
        return values[index];
    }
    
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

}
