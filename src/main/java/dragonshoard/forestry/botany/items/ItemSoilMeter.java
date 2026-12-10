package dragonshoard.forestry.botany.items;


import dragonshoard.forestry.api.botany.IBotanyColored;
import dragonshoard.forestry.api.botany.gardening.EnumAcidity;
import dragonshoard.forestry.api.botany.gardening.EnumMoisture;
import dragonshoard.forestry.api.botany.gardening.IBlockSoil;
import dragonshoard.forestry.api.botany.gardening.IGardeningManager;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.botany.EnumHelper;
import dragonshoard.forestry.botany.core.BotanyCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;

public class ItemSoilMeter extends Item implements IItemModelRegister {

    public ItemSoilMeter() {
        super(new Item.Properties().stacksTo(1));
    }

    public static String getPH(ItemStack stack, boolean withColor, boolean byNeutralNone) {
        EnumAcidity ph = EnumAcidity.values()[stack.getDamageValue() / 3];

        if (byNeutralNone && ph == EnumAcidity.NEUTRAL) {
            return "";
        }

        return ChatFormatting.GRAY + Translator.translateToLocal("botany.ph") + ": "
            + EnumHelper.getLocalisedName(ph, withColor);
    }

    public static String getMoisture(ItemStack stack, boolean withColor, boolean byNormalNone) {
        EnumMoisture moisture = EnumMoisture.values()[stack.getDamageValue() % 3];

        if (byNormalNone && moisture == EnumMoisture.NORMAL) {
            return "";
        }

        return ChatFormatting.GRAY + Translator.translateToLocal("botany.moisture") + ": "
            + EnumHelper.getLocalisedName(moisture, withColor);
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
    	manager.registerItemModel(
    	        item,
    	        0,
    	        Constants.BOTANY_MOD_ID,
    	        "soil_meter"
    	);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();

        Block block = level.getBlockState(pos).getBlock();
        IGardeningManager gardening = BotanyCore.getGardening();

        if (!gardening.isSoil(block)) {
            pos = pos.below();
            block = level.getBlockState(pos).getBlock();
        }

        if (!gardening.isSoil(block)) {
            pos = pos.below();
            block = level.getBlockState(pos).getBlock();
        }

        if (gardening.isSoil(block) && level.isClientSide) {
            IBlockSoil soil = (IBlockSoil) block;

            Component message = Component.empty()
                .append(Component.literal(Translator.translateToLocal("botany.soil.type") + ": "))
                .append(getColoredName(soil.getType(level, pos)))
                .append(Component.literal(", "))
                .append(Component.literal(Translator.translateToLocal("botany.moisture") + ": ")
                    .withStyle(ChatFormatting.WHITE))
                .append(getColoredName(soil.getMoisture(level, pos)))
                .append(Component.literal(", "))
                .append(Component.literal(Translator.translateToLocal("botany.ph") + ": ")
                    .withStyle(ChatFormatting.WHITE))
                .append(getColoredName(soil.getPH(level, pos)));

            context.getPlayer().displayClientMessage(message, false);
        }

        return InteractionResult.SUCCESS;
    }

    private static Component getColoredName(IBotanyColored value) {
        Component name = Component.literal(
            EnumHelper.getLocalisedName(value, false)
        );

        if (value.getColor() != null) {
            return name.copy().withStyle(value.getColor());
        }

        return name;
    }
}