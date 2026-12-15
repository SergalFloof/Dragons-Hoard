package dragonshoard.forestry.climatology.items;

import javax.annotation.Nullable;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.core.util.StringUtil;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.api.climate.IClimateHousing;
import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.api.climate.IClimateTransformer;
import dragonshoard.forestry.core.climate.ClimateRoot;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.items.ItemForestry;
import dragonshoard.forestry.core.utils.Translator;

public class ItemHabitatScreen extends ItemForestry implements IColoredItem {

    public static final String POSITION_KEY = "greenhouse";
    public static final String DIMENSION_KEY = "dimension";
    public static final String PREVIEW_KEY = "preview";

    public static boolean isPreviewModeActive(ItemStack itemStack) {
        CompoundTag tag = itemStack.getTag();

        return tag != null && tag.getBoolean(PREVIEW_KEY);
    }

    public static void setPreviewMode(ItemStack itemStack, boolean preview) {
        itemStack.getOrCreateTag().putBoolean(PREVIEW_KEY, preview);
    }

    @Nullable
    public static BlockPos getPosition(ItemStack itemStack) {
        CompoundTag tag = itemStack.getTag();

        if (tag == null || !tag.contains(POSITION_KEY, CompoundTag.TAG_COMPOUND)) {
            return null;
        }

        CompoundTag positionTag = tag.getCompound(POSITION_KEY);

        if (positionTag.isEmpty()) {
            return null;
        }

        return NbtUtils.readBlockPos(positionTag);
    }

    public static String getDimension(ItemStack itemStack) {
        CompoundTag tag = itemStack.getTag();

        if (tag == null || !tag.contains(DIMENSION_KEY)) {
            return "";
        }

        return tag.getString(DIMENSION_KEY);
    }

    public static boolean isValid(ItemStack stack, @Nullable Level level) {
        BlockPos pos = getPosition(stack);
        String dimension = getDimension(stack);

        if (pos == null
                || level == null
                || dimension.isEmpty()
                || !dimension.equals(level.dimension().location().toString())
                || !level.hasChunkAt(pos)) {
            return false;
        }

        return CoreBlockEntityUtil.getTile(level, pos, IClimateHousing.class) != null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            net.minecraft.world.InteractionHand hand) {

        ItemStack itemStack = player.getItemInHand(hand);

        if (!player.isShiftKeyDown()) {
            boolean previewModeActive = isPreviewModeActive(itemStack);
            setPreviewMode(itemStack, !previewModeActive);

            if (!level.isClientSide) {
                String text = !previewModeActive
                        ? "for.habitat_screen.mode.active"
                        : "for.habitat_screen.mode.inactive";

                player.displayClientMessage(Component.translatable(text), true);
            }
        }

        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();

        if (player == null) {
            return InteractionResult.PASS;
        }

        if (player.isShiftKeyDown()) {
            IClimateHousing housing =
            		CoreBlockEntityUtil.getTile(level, pos, IClimateHousing.class);

            if (housing != null) {
                stack.getOrCreateTag().put(
                        POSITION_KEY,
                        NbtUtils.writeBlockPos(pos)
                );

                stack.getOrCreateTag().putString(
                        DIMENSION_KEY,
                        level.dimension().location().toString()
                );
            }
        }

        if (!level.isClientSide) {
            IClimateState state = ClimateRoot.getInstance().getState(level, pos);

            if (!state.isPresent()) {
                state = ClimateRoot.getInstance().getBiomeState(level, pos);
            }

            if (state.isPresent()) {
                player.displayClientMessage(
                        Component.translatable(
                                "for.habitat_screen.status.state",
                                ChatFormatting.GOLD + StringUtil.floatAsPercent(state.getTemperature()),
                                ChatFormatting.BLUE + StringUtil.floatAsPercent(state.getHumidity())
                        ),
                        true
                );
            } else {
                player.displayClientMessage(
                        Component.translatable("for.habitat_screen.status.nostate"),
                        true
                );
            }
        }

        return InteractionResult.SUCCESS;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag) {

        super.appendHoverText(stack, level, tooltip, flag);

        if (level == null) {
            return;
        }

        boolean previewModeActive = isPreviewModeActive(stack);

        tooltip.add(Component.literal(
                Translator.translateToLocal(
                        previewModeActive
                                ? "for.habitat_screen.mode.active"
                                : "for.habitat_screen.mode.inactive"
                )
        ));

        boolean valid = isValid(stack, level);
        BlockPos pos = getPosition(stack);

        if (pos != null) {
            String state = valid
                    ? Translator.translateToLocalFormatted(
                            "for.habitat_screen.state.linked",
                            pos.getX(),
                            pos.getY(),
                            pos.getZ(),
                            level.dimension().location()
                    )
                    : Translator.translateToLocal("for.habitat_screen.state.fail");

            tooltip.add(Component.literal(state));
        }

        if (!valid || pos == null) {
            return;
        }

        IClimateHousing housing =
        		CoreBlockEntityUtil.getTile(level, pos, IClimateHousing.class);

        if (housing == null) {
            return;
        }

        IClimateState climateState = housing.getTransformer().getCurrent();

        tooltip.add(Component.literal(
                Translator.translateToLocalFormatted(
                        "for.habitat_screen.temperature",
                        ChatFormatting.GOLD + StringUtil.floatAsPercent(climateState.getTemperature())
                )
        ));

        tooltip.add(Component.literal(
                Translator.translateToLocalFormatted(
                        "for.habitat_screen.humidity",
                        ChatFormatting.BLUE + StringUtil.floatAsPercent(climateState.getHumidity())
                )
        ));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        Level level = Minecraft.getInstance().level;

        if (tintIndex == 2) {
            return isValid(stack, level) ? 0x14B276 : 0xBA1F17;
        }

        if (tintIndex == 1) {
            if (!isValid(stack, level)) {
                return 0xFFFFFF;
            }

            BlockPos pos = getPosition(stack);

            if (pos == null || level == null) {
                return 0xFFFFFF;
            }

            IClimateHousing housing =
            		CoreBlockEntityUtil.getTile(level, pos, IClimateHousing.class);

            if (housing == null) {
                return 0xFFFFFF;
            }

            IClimateTransformer transformer = housing.getTransformer();
            IClimateState state = transformer.getCurrent();

            return state.getTemperatureEnum().color;
        }

        return 0xFFFFFF;
    }
}