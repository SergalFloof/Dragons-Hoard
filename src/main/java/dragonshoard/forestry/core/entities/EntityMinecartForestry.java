
package dragonshoard.forestry.core.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.core.gui.GuiHandler;
import dragonshoard.forestry.core.gui.IGuiHandlerEntity;
import dragonshoard.forestry.core.tiles.ITitled;
import dragonshoard.forestry.core.utils.Translator;

public abstract class EntityMinecartForestry extends AbstractMinecart
implements ITitled, IGuiHandlerEntity, MenuProvider {

    protected EntityMinecartForestry(EntityType<?> entityType, Level level) {
        super(entityType, level);
        setDisplayBlockState(getDisplayTile());
        setCustomDisplay(true);
    }

    @Override
    public InteractionResult interact(
            net.minecraft.world.entity.player.Player player,
            InteractionHand hand) {

        

        if (!level().isClientSide && player instanceof ServerPlayer serverPlayer) {
        	//GuiHandler.openGui(serverPlayer, this);
        }

        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public AbstractMinecart.Type getMinecartType() {
        return AbstractMinecart.Type.CHEST;
    }

    @Override
    public boolean canBeRidden() {
        return false;
    }

    @Override
    public boolean isPoweredCart() {
        return false;
    }

    public abstract BlockState getDisplayTile();

    public abstract ItemStack getCartItem();

    @Override
    public void destroy(net.minecraft.world.damagesource.DamageSource damageSource) {
        super.destroy(damageSource);

        if (level().getGameRules().getBoolean(
                net.minecraft.world.level.GameRules.RULE_DOENTITYDROPS)) {
            BlockState displayState = getDisplayTile();
            if (!displayState.isAir()) {
                spawnAtLocation(displayState.getBlock());
            }
        }
    }

    @Override
    public float getVisualRotationYInDegrees() {
        return super.getVisualRotationYInDegrees();
    }

    @Override
    public Component getName() {
        return Component.translatable(getUnlocalizedTitle());
    }

    @Override
    public String getUnlocalizedTitle() {
        ItemStack cartItem = getCartItem();
        return cartItem.getDescriptionId() + ".name";
    }

    @Override
    public int getIdOfEntity() {
        return getId();
    }
}
