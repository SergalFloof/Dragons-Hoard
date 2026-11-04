package dragonshoard.ae2.block;

import appeng.block.AEBaseEntityBlock;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.util.InteractionUtil;
import dragonshoard.ae2.entity.BEAdvancedInscriber;
import dragonshoard.ae2.gui.advancedInscriber.AdvancedInscriberMenu;
import dragonshoard.registry.AE2;
import appeng.api.orientation.IOrientationStrategy;
import appeng.api.orientation.OrientationStrategies;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class BlockAdvancedInscriber extends AEBaseEntityBlock<BEAdvancedInscriber> {

    public BlockAdvancedInscriber(Properties settings) {
        super(settings);
        settings.requiresCorrectToolForDrops();
        this.registerDefaultState(this.defaultBlockState().setValue(WORKING, false));
       
    }

    public static final BooleanProperty WORKING = BooleanProperty.create("working");

    @Override
    protected BlockState updateBlockStateFromBlockEntity(BlockState currentState, BEAdvancedInscriber be) {
        return currentState.setValue(WORKING, be.isWorking());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WORKING);
    }
    
    @Override
    public IOrientationStrategy getOrientationStrategy() {
        return OrientationStrategies.full();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return AE2.ADVANCED_INSCRIBER_BE.get().create(pos, state);
    }

    @Override
    public InteractionResult onActivated(
            final Level level,
            final BlockPos pos,
            final Player p,
            final InteractionHand hand,
            final @Nullable ItemStack heldItem,
            final BlockHitResult hit) {

        System.out.println("[AE2Things] Advanced Inscriber right-clicked at " + pos);

        if (!InteractionUtil.isInAlternateUseMode(p)) {
            System.out.println("[AE2Things] Alternate-use mode is false");

            final BlockEntity blockEntity = level.getBlockEntity(pos);

            System.out.println("[AE2Things] Block entity: " + blockEntity);

            if (blockEntity instanceof BEAdvancedInscriber ai) {
                if (!level.isClientSide()) {
                    System.out.println("[AE2Things] Opening Advanced Inscriber menu");

                    MenuOpener.open(
                            AE2.ADVANCED_INSCRIBER_MENU.get(),
                            p,
                            MenuLocators.forBlockEntity(ai)
                    );
                }

                return InteractionResult.sidedSuccess(level.isClientSide());
            }

            System.out.println("[AE2Things] Block entity is missing or has the wrong type");
        } else {
            System.out.println("[AE2Things] Alternate-use mode is true");
        }

        return InteractionResult.PASS;
    }

}
