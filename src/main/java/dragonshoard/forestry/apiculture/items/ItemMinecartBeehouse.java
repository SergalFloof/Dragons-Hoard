package dragonshoard.forestry.apiculture.items;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.registries.ForgeRegistries;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.apiculture.entities.EntityMinecartApiary;
import dragonshoard.forestry.apiculture.entities.EntityMinecartBeeHousingBase;
import dragonshoard.forestry.apiculture.entities.EntityMinecartBeehouse;
import dragonshoard.forestry.registration.EntityRegistration;

public class ItemMinecartBeehouse extends Item implements IItemModelRegister {

    private static final String VARIANT_TAG = "BeehouseMinecartVariant";

    private static final String[] definition = {
            "cart.beehouse",
            "cart.apiary"
    };

    public ItemMinecartBeehouse() {
        super(new Item.Properties().stacksTo(1));

        DispenserBlock.registerBehavior(this, DispenseItemBehavior.NOOP);
    }

    private static int getVariant(ItemStack stack) {
        CompoundTag tag = stack.getTag();

        if (tag == null) {
            return 0;
        }

        return Math.max(0, Math.min(
                definition.length - 1,
                tag.getInt(VARIANT_TAG)
        ));
    }

    private static ItemStack createStack(Item item, int variant) {
        ItemStack stack = new ItemStack(item);

        if (variant != 0) {
            CompoundTag tag = stack.getOrCreateTag();
            tag.putInt(VARIANT_TAG, variant);
        }

        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (!(state.getBlock() instanceof BaseRailBlock)) {
            return InteractionResult.PASS;
        }

        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (!level.isClientSide) {
            EntityMinecartBeeHousingBase minecart;

            if (getVariant(stack) == 0) {
                minecart = new EntityMinecartBeehouse(
                        EntityRegistration.BEEHOUSE_MINECART.get(),
                        level
                );
            } else {
                minecart = new EntityMinecartApiary(
                        EntityRegistration.APIARY_MINECART.get(),
                        level
                );
            }

            minecart.setPos(
                    pos.getX() + 0.5D,
                    pos.getY() + 0.5D,
                    pos.getZ() + 0.5D
            );

            if (player != null) {
                minecart.getOwnerHandler().setOwner(player.getGameProfile());
            }

            if (stack.hasCustomHoverName()) {
                minecart.setCustomName(stack.getHoverName());
            }

            level.addFreshEntity(minecart);
        }

        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Component getName(ItemStack stack) {
        int variant = getVariant(stack);

        if (variant >= definition.length) {
            return Component.translatable("item.dragonshoard.forestry.unknown");
        }

        return Component.translatable("item.dragonshoard.forestry." + definition[variant]);
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        for (int i = 0; i < definition.length; i++) {
            manager.registerItemModel(item, i, definition[i]);
        }
    }

    public ItemStack getBeeHouseMinecart() {
        return createStack(this, 0);
    }

    public ItemStack getApiaryMinecart() {
        return createStack(this, 1);
    }
}