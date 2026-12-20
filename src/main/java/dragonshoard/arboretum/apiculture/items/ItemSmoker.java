
package dragonshoard.arboretum.apiculture.items;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import dragonshoard.arboretum.api.apiculture.ApicultureCapabilities;
import dragonshoard.arboretum.api.apiculture.IHiveTile;
import dragonshoard.arboretum.apiculture.capabilities.ArmorApiarist;
import dragonshoard.arboretum.core.items.ItemForestry;
import dragonshoard.arboretum.core.render.ParticleRender;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class ItemSmoker extends ItemForestry {

    public ItemSmoker() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void inventoryTick(
            ItemStack stack,
            Level level,
            Entity entity,
            int slot,
            boolean selected
    ) {
        super.inventoryTick(stack, level, entity, slot, selected);

        if (level.isClientSide && selected && level.random.nextInt(40) == 0) {
            addSmoke(stack, level, entity, 1);
        }
    }

    @Override
    public void onUseTick(
            Level level,
            LivingEntity entity,
            ItemStack stack,
            int remainingUseDuration
    ) {
        super.onUseTick(level, entity, stack, remainingUseDuration);
        addSmoke(stack, level, entity, (remainingUseDuration % 5) + 1);
    }

    private static HumanoidArm getHandSide(ItemStack stack, Entity entity) {
        if (entity instanceof LivingEntity livingEntity) {
            HumanoidArm primaryArm = livingEntity.getMainArm();

            if (livingEntity.isUsingItem()
                    && livingEntity.getUseItem() == stack
                    && livingEntity.getUsedItemHand() == InteractionHand.OFF_HAND) {
                return primaryArm == HumanoidArm.LEFT
                        ? HumanoidArm.RIGHT
                        : HumanoidArm.LEFT;
            }

            return primaryArm;
        }

        return HumanoidArm.RIGHT;
    }

    private static void addSmoke(
            ItemStack stack,
            Level level,
            Entity entity,
            int distance
    ) {
        if (distance <= 0) {
            return;
        }

        Vec3 look = entity.getLookAngle();
        HumanoidArm handSide = getHandSide(stack, entity);

        Vec3 handOffset = handSide == HumanoidArm.RIGHT
                ? look.cross(new Vec3(0, 1, 0))
                : look.cross(new Vec3(0, -1, 0));

        Vec3 lookDistance = look.scale(distance);
        Vec3 scaledOffset = handOffset.scale(1.0D / distance);

        Vec3 smokePos = lookDistance
                .add(entity.position())
                .add(scaledOffset);

        if (level.isClientSide) {
            ParticleRender.addEntitySmokeFX(
                    level,
                    smokePos.x,
                    smokePos.y + 1.0D,
                    smokePos.z
            );
        }

        BlockPos blockPos = BlockPos.containing(
                smokePos.x,
                smokePos.y + 1.0D,
                smokePos.z
        );

        CoreBlockEntityUtil.actOnTile(
                level,
                blockPos,
                IHiveTile.class,
                IHiveTile::calmBees
        );
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
    	CoreBlockEntityUtil.actOnTile(
                context.getLevel(),
                context.getClickedPos(),
                IHiveTile.class,
                IHiveTile::calmBees
        );

        return InteractionResult.PASS;
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        player.startUsingItem(hand);

        return net.minecraft.world.InteractionResultHolder.sidedSuccess(
                player.getItemInHand(hand),
                level.isClientSide
        );
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public ICapabilityProvider initCapabilities(
            ItemStack stack,
            @Nullable CompoundTag nbt
    ) {
        return new ICapabilityProvider() {

            private final LazyOptional<dragonshoard.arboretum.api.apiculture.IArmorApiarist>
                    apiarist = LazyOptional.of(() -> ArmorApiarist.INSTANCE);

            @Override
            public <T> LazyOptional<T> getCapability(
                    Capability<T> capability,
                    @Nullable Direction side
            ) {
                if (capability == ApicultureCapabilities.ARMOR_APIARIST) {
                    return apiarist.cast();
                }

                return LazyOptional.empty();
            }
        };
    }
}
