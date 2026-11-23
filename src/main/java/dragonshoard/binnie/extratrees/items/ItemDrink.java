
package dragonshoard.binnie.extratrees.items;

import dragonshoard.binnie.extratrees.alcohol.GlasswareType;
import dragonshoard.binnie.extratrees.alcohol.drink.FluidHandlerItemGlassware;
import dragonshoard.binnie.extratrees.liquid.Alcohol;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.fluids.AlcoholEffect;
import dragonshoard.forestry.core.fluids.DrinkManager;
import dragonshoard.forestry.core.fluids.IDrinkLiquid;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler;

import javax.annotation.Nullable;
import java.util.List;

import static net.minecraftforge.fluids.capability.templates.FluidHandlerItemStackSimple.FLUID_NBT_KEY;

public class ItemDrink extends Item implements IItemModelRegister {

    public static final String TYPE_NBT_KEY = "glassware";

    public ItemDrink() {
        super(new Item.Properties().stacksTo(1));
    }

    public GlasswareType getGlassware(ItemStack container) {
        CompoundTag nbt = container.getTag();

        if (nbt == null || !nbt.contains(TYPE_NBT_KEY)) {
            return GlasswareType.BEER_MUG;
        }

        int ordinal = nbt.getShort(TYPE_NBT_KEY);
        GlasswareType[] types = GlasswareType.values();

        if (ordinal < 0 || ordinal >= types.length) {
            return GlasswareType.BEER_MUG;
        }

        return types[ordinal];
    }

    public ItemStack getStack(
            GlasswareType glass,
            @Nullable FluidStack fluid,
            int amount
    ) {
        ItemStack stack = new ItemStack(this, amount);
        saveGlassware(glass, stack);
        saveFluid(fluid, stack);
        return stack;
    }

    public ItemStack getStack(
            GlasswareType glass,
            @Nullable FluidStack fluid
    ) {
        return getStack(glass, fluid, 1);
    }

    public void saveGlassware(
            GlasswareType container,
            ItemStack stack
    ) {
        stack.getOrCreateTag().putShort(
                TYPE_NBT_KEY,
                (short) container.ordinal()
        );
    }

    public void saveFluid(
            @Nullable FluidStack fluid,
            ItemStack stack
    ) {
        CompoundTag nbt = stack.getOrCreateTag();

        if (fluid == null || fluid.isEmpty()) {
            nbt.remove(FLUID_NBT_KEY);
            return;
        }

        IFluidHandler handler = stack.getCapability(
        		ForgeCapabilities.FLUID_HANDLER_ITEM,
                null
        ).orElse(null);

        if (handler != null) {
            handler.fill(
                    fluid,
                    IFluidHandler.FluidAction.EXECUTE
            );
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        for (GlasswareType glasswareType : GlasswareType.values()) {
            manager.registerItemModel(
                    item,
                    0,
                    "glassware/" + glasswareType.getName()
            );
        }

        manager.registerItemModel(item, 0);
    }

    @Override
    public ICapabilityProvider initCapabilities(
            ItemStack stack,
            @Nullable CompoundTag nbt
    ) {
        return new FluidHandlerItemGlassware(
                stack,
                getGlassware(stack)
        );
    }


    public void fillItemCategory(
            CreativeModeTab tab,
            NonNullList<ItemStack> items
    ) {
        // Creative variants are added through the modern creative-tab event.
    }

    public void addCreativeVariants(List<ItemStack> items)  {
        for (GlasswareType glasswareType : GlasswareType.values()) {
            items.add(getStack(glasswareType, null));
        }

        items.add(
                getStack(
                        GlasswareType.WINE,
                        Alcohol.RedWine.get(
                                GlasswareType.WINE.getCapacity()
                        )
                )
        );
    }

    @Override
    public Component getName(ItemStack stack) {
        FluidStack fluid = FluidUtil.getFluidContained(stack).orElse(null);

        IDrinkLiquid liquid = fluid == null
                ? null
                : DrinkManager.getLiquid(fluid.getFluid());

        String liquidName = liquid == null
                ? null
                : liquid.getName();

        return Component.literal(
                getGlassware(stack).getName(liquidName)
        );
    }

    @Override
    public ItemStack finishUsingItem(
            ItemStack stack,
            Level level,
            LivingEntity entity
    ) {
        IFluidHandler handler = stack.getCapability(
        		ForgeCapabilities.FLUID_HANDLER_ITEM,
                null
        ).orElse(null);

        if (handler == null || !(entity instanceof Player player)) {
            return super.finishUsingItem(stack, level, entity);
        }

        if (!level.isClientSide) {
            handler.drain(
                    Integer.MAX_VALUE,
                    IFluidHandler.FluidAction.EXECUTE
            );

            player.awardStat(Stats.ITEM_USED.get(this));

            if (player instanceof ServerPlayer serverPlayer) {
                net.minecraft.advancements.CriteriaTriggers.CONSUME_ITEM
                        .trigger(serverPlayer, stack);
            }

            onDrinkConsumed(stack, level, player);
        }

        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.GENERIC_DRINK,
                SoundSource.PLAYERS,
                0.5F,
                level.random.nextFloat() * 0.1F + 0.9F
        );

        return stack;
    }

    protected void onDrinkConsumed(
            ItemStack stack,
            Level level,
            Player player
    ) {
        FluidStack fluid = FluidUtil.getFluidContained(stack).orElse(null);

        IDrinkLiquid liquid = fluid == null
                ? null
                : DrinkManager.getLiquid(fluid.getFluid());

        float strength = liquid == null
                ? 0.0F
                : liquid.getABV();

        if (strength > 0.0F) {
            AlcoholEffect.makeDrunk(player, strength);
        }
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return FluidUtil.getFluidContained(stack).isPresent()
                ? UseAnim.DRINK
                : UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 16;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (FluidUtil.getFluidContained(stack).isEmpty()) {
            return InteractionResultHolder.pass(stack);
        }

        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }
}
