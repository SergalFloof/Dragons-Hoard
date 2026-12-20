
package dragonshoard.arboretum.core.items;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.fluids.AlcoholEffect;
import dragonshoard.arboretum.core.fluids.DrinkManager;
import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.core.fluids.IDrinkLiquid;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;

public class ItemFluidContainerForestry extends ItemForestry {

    private final EnumContainerType type;

    public ItemFluidContainerForestry(EnumContainerType type) {
        super();
        this.type = type;
        type.setItem(this);
    }

    public EnumContainerType getType() {
        return type;
    }

    @Nullable
    protected FluidStack getContained(ItemStack itemStack) {
        ItemStack singleStack = itemStack;

        if (itemStack.getCount() != 1) {
            singleStack = itemStack.copy();
            singleStack.setCount(1);
        }

        IFluidHandler fluidHandler =
                new FluidHandlerItemForestry(singleStack, type);

        FluidStack contained = fluidHandler.drain(
                Integer.MAX_VALUE,
                FluidAction.SIMULATE
        );

        return contained.isEmpty() ? null : contained;
    }
    
    public ItemStack getContainer(
            dragonshoard.arboretum.core.fluids.FluidType fluidType) {

        ItemStack stack = new ItemStack(this);

        IFluidHandler handler =
                new FluidHandlerItemForestry(stack, type);

        FluidStack fluid = fluidType.get();

        if (fluid.isEmpty()) {
            return type.getEmpty();
        }

        int filled = handler.fill(
                fluid,
                IFluidHandler.FluidAction.EXECUTE
        );

        return filled > 0 ? stack : type.getEmpty();
    }

    @Override
    public Component getName(ItemStack stack) {
        FluidStack fluid = getContained(stack);

        if (fluid == null) {
            return Component.translatable(
                    "item.dragonshoard.arboretum." + type.getName() + ".empty"
            );
        }

        String fluidName = ForgeRegistries.FLUIDS
                .getKey(fluid.getFluid())
                .getPath();

        String exactTranslationKey =
                "item.dragonshoard.arboretum." + type.getName() + '.' + fluidName;

        String grammarKey =
                "item.dragonshoard.arboretum." + type.getName() + ".grammar";

        // The exact fluid-specific translation takes precedence.
        if (net.minecraft.locale.Language.getInstance()
                .has(exactTranslationKey)) {
            return Component.translatable(exactTranslationKey);
        }

        return Component.translatable(grammarKey, fluid.getDisplayName());
    }

    /**
     * Returns the drink properties for the fluid currently inside the item.
     */
    @Nullable
    protected DrinkProperties getDrinkProperties(ItemStack itemStack) {
        FluidStack contained = getContained(itemStack);

        if (contained == null) {
            return null;
        }

        Fluids definition = Fluids.getFluidDefinition(contained);

        return definition == null ? null : definition.getDrinkProperties();
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        DrinkProperties drinkProperties = getDrinkProperties(stack);

        return drinkProperties != null
                ? drinkProperties.getMaxItemUseDuration()
                : 0;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return getDrinkProperties(stack) != null
                ? UseAnim.DRINK
                : UseAnim.NONE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack heldItem = player.getItemInHand(hand);
        DrinkProperties drinkProperties = getDrinkProperties(heldItem);

        if (drinkProperties != null) {
            if (player.canEat(false)) {
                player.startUsingItem(hand);
                return InteractionResultHolder.success(heldItem);
            }

            return InteractionResultHolder.fail(heldItem);
        }

        if (Config.CapsuleFluidPickup) {
            HitResult hitResult = player.pick(5.0D, 0.0F, false);

            if (hitResult.getType() != HitResult.Type.BLOCK
                    || !(hitResult instanceof BlockHitResult blockHit)) {
                return InteractionResultHolder.pass(heldItem);
            }

            ItemStack singleContainer = heldItem.copy();
            singleContainer.setCount(1);

            FluidActionResult result = FluidUtil.tryPickUpFluid(
                    singleContainer,
                    player,
                    level,
                    blockHit.getBlockPos(),
                    blockHit.getDirection()
            );

            if (result.isSuccess()) {
                ItemHandlerHelper.giveItemToPlayer(
                        player,
                        result.getResult()
                );

                if (!player.getAbilities().instabuild) {
                    heldItem.shrink(1);
                }

                return InteractionResultHolder.success(heldItem);
            }
        }

        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(
            ItemStack stack,
            Level level,
            LivingEntity entity
    ) {
        DrinkProperties drinkProperties = getDrinkProperties(stack);

        if (drinkProperties == null || !(entity instanceof Player player)) {
            return stack;
        }
        
        FluidStack contained = getContained(stack);

        if (contained != null && !contained.isEmpty()) {
            IDrinkLiquid liquid = DrinkManager.getLiquid(contained);

            if (liquid != null && !level.isClientSide) {
                AlcoholEffect.makeDrunk(
                        player,
                        liquid.getABV() * contained.getAmount()
                );
            }
        }

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        if (!level.isClientSide) {
            FoodData foodData = player.getFoodData();

            foodData.eat(
                    drinkProperties.getHealAmount(),
                    drinkProperties.getSaturationModifier()
            );

            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    net.minecraft.sounds.SoundEvents.PLAYER_BURP,
                    net.minecraft.sounds.SoundSource.PLAYERS,
                    0.5F,
                    level.random.nextFloat() * 0.1F + 0.9F
            );

            player.awardStat(Stats.ITEM_USED.get(this));
        }

        return stack;
    }

    @Override
    public net.minecraftforge.common.capabilities.ICapabilityProvider initCapabilities(
            ItemStack stack,
            @Nullable net.minecraft.nbt.CompoundTag nbt
    ) {
        return new FluidHandlerItemForestry(stack, type);
    }
}
