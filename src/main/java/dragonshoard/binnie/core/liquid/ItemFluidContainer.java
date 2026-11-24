package dragonshoard.binnie.core.liquid;
/*
import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.fluids.AlcoholEffect;
import dragonshoard.forestry.core.fluids.DrinkManager;
import dragonshoard.forestry.core.fluids.FluidType;
import dragonshoard.forestry.core.fluids.IDrinkLiquid;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import javax.annotation.Nullable;
import java.util.List;

public class ItemFluidContainer extends Item implements IItemModelRegister {

    private final FluidContainerType container;

    public ItemFluidContainer(FluidContainerType container) {
        super(new Item.Properties()
                .stacksTo(container.getMaxStackSize()));

        this.container = container;
        container.setItem(this);
    }

    @Override
    public Component getName(ItemStack stack) {
        FluidStack fluid = getContained(stack);

        if (fluid == null || fluid.isEmpty()) {
            return Component.literal("Empty " + container.getDisplayName());
        }

        return Component.literal(
                fluid.getDisplayName().getString() + " " + container.getDisplayName()
        );
    }

    @Override
    public void fillItemCategory(
            CreativeModeTab tab,
            NonNullList<ItemStack> items
    ) {
        // Creative variants are registered through BuildCreativeModeTabContentsEvent.
    }

    public void addCreativeVariants(List<ItemStack> items) {
        for (FluidType type : Binnie.LIQUID.getFluids().values()) {
            if (type.canPlaceIn(container) && type.showInCreative(container)) {
                items.add(getContainer(type));
            }
        }
    }

    @Nullable
    protected FluidStack getContained(ItemStack itemStack) {
        ItemStack singleStack = itemStack.copy();
        singleStack.setCount(1);

        IFluidHandler fluidHandler = new FluidHandlerItemBinnie(singleStack, container);
        return fluidHandler.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.SIMULATE);
    }

    public ItemStack getContainer(FluidType type) {
        ItemStack itemStack = new ItemStack(this);
        IFluidHandler fluidHandler = new FluidHandlerItemBinnie(itemStack, container);

        FluidStack fluidStack = type.get();

        if (fluidStack == null || fluidStack.isEmpty()) {
            return container.getEmpty();
        }

        if (fluidHandler.fill(fluidStack, IFluidHandler.FluidAction.EXECUTE)
                == net.minecraftforge.fluids.FluidType.BUCKET_VOLUME) {
            return itemStack;
        }

        return container.getEmpty();
    }

    @Override
    public ItemStack finishUsingItem(
            ItemStack stack,
            Level level,
            LivingEntity entity
    ) {
        if (entity instanceof Player player) {
            if (!level.isClientSide) {
                FluidStack fluid = getContained(stack);

                if (fluid != null && !fluid.isEmpty()) {
                    IDrinkLiquid liquid = DrinkManager.getLiquid(fluid);

                    if (liquid != null) {
                        AlcoholEffect.makeDrunk(player, liquid.getABV() * fluid.getAmount());
                    }
                }
            }

            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.PLAYER_BURP,
                    SoundSource.PLAYERS,
                    0.5F,
                    level.random.nextFloat() * 0.1F + 0.9F
            );

            ItemStack emptyContainer = container.getEmpty();

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);

                if (!player.getInventory().add(emptyContainer)) {
                    player.drop(emptyContainer, false);
                }
            }
        }

        return stack;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return isDrinkable(stack) ? UseAnim.DRINK : UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return isDrinkable(stack) ? 32 : 0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (isDrinkable(stack) && player.canEat(false)) {
            return ItemUtils.startUsingInstantly(level, player, hand);
        }

        return InteractionResultHolder.pass(stack);
    }

    @Override
    public boolean isEdible() {
        return false;
    }

    private boolean isDrinkable(ItemStack stack) {
        FluidStack fluid = getContained(stack);

        if (fluid == null || fluid.isEmpty()) {
            return false;
        }

        IDrinkLiquid liquid = DrinkManager.getLiquid(fluid);
        return liquid != null && liquid.isConsumable();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        // The empty and filled appearances are selected by item model overrides.
        manager.registerItemModel(item, 0);
    }
}*/