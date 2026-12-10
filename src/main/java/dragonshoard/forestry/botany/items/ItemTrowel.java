package dragonshoard.forestry.botany.items;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import dragonshoard.forestry.api.botany.gardening.EnumAcidity;
import dragonshoard.forestry.api.botany.gardening.EnumMoisture;
import dragonshoard.forestry.api.botany.gardening.EnumSoilType;
import dragonshoard.forestry.api.botany.gardening.IGardeningManager;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.botany.core.BotanyCore;
import dragonshoard.forestry.botany.modules.ModuleFlowers;
import dragonshoard.forestry.core.config.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class ItemTrowel extends Item implements IItemModelRegister {

    protected final Tier theToolMaterial;
    protected final String modelName;

    public ItemTrowel(Tier toolMaterial, String materialName) {
        super(new Item.Properties()
            .stacksTo(1)
            .durability(toolMaterial.getUses()));

        this.theToolMaterial = toolMaterial;
        this.modelName = "trowel_" + materialName;
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
    	manager.registerItemModel(
    	        item,
    	        0,
    	        Constants.BOTANY_MOD_ID,
    	        "tools/" + modelName
    	);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        BlockPos pos = context.getClickedPos();

        if (player != null && !player.mayUseItemAt(
            pos,
            context.getClickedFace(),
            stack
        )) {
            return InteractionResult.FAIL;
        }

        if (context.getClickedFace().getAxis().isVertical()
            && context.getClickedFace().getAxisDirection()
                == net.minecraft.core.Direction.AxisDirection.NEGATIVE) {
            return InteractionResult.PASS;
        }

        if (!level.getBlockState(pos.above()).isAir()
            && ModuleFlowers.flower != null
            && level.getBlockState(pos.above()).getBlock() != ModuleFlowers.flower) {
            return InteractionResult.PASS;
        }

        var block = level.getBlockState(pos).getBlock();

        if (block != Blocks.GRASS_BLOCK
            && block != Blocks.DIRT
            && block != Blocks.DIRT_PATH) {
            return InteractionResult.PASS;
        }

        level.playSound(
            player,
            pos,
            SoundEvents.SHOVEL_FLATTEN,
            SoundSource.BLOCKS,
            1.0F,
            1.0F
        );

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        IGardeningManager gardening = BotanyCore.getGardening();

        EnumMoisture moisture = gardening.getNaturalMoisture(level, pos);
        EnumAcidity acidity = gardening.getNaturalPH(level, pos);

        gardening.plantSoil(
            level,
            pos,
            EnumSoilType.SOIL,
            moisture,
            acidity
        );

        if (player != null) {
            stack.hurtAndBreak(
                1,
                player,
                p -> p.broadcastBreakEvent(context.getHand())
            );
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(
        EquipmentSlot equipmentSlot
    ) {
        if (equipmentSlot != EquipmentSlot.MAINHAND) {
            return super.getDefaultAttributeModifiers(equipmentSlot);
        }

        return ImmutableMultimap.<Attribute, AttributeModifier>builder()
            .put(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(
                    BASE_ATTACK_DAMAGE_UUID,
                    "Tool modifier",
                    theToolMaterial.getAttackDamageBonus() + 0.5,
                    AttributeModifier.Operation.ADDITION
                )
            )
            .put(
                Attributes.ATTACK_SPEED,
                new AttributeModifier(
                    BASE_ATTACK_SPEED_UUID,
                    "Tool modifier",
                    -1.5,
                    AttributeModifier.Operation.ADDITION
                )
            )
            .build();
    }

    public String getToolMaterialName() {
        return theToolMaterial.toString();
    }
}