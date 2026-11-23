
package dragonshoard.binnie.extratrees.blocks.wood;

import dragonshoard.binnie.extratrees.wood.EnumETLog;
import dragonshoard.forestry.api.arboriculture.IWoodItemMeshDefinition;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.IStateMapperRegister;
import dragonshoard.forestry.api.core.Tabs;
import dragonshoard.forestry.arboriculture.IWoodTyped;
import dragonshoard.forestry.core.blocks.IColoredBlock;
import dragonshoard.forestry.core.config.Constants;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;

public class BlockETDoor extends DoorBlock
        implements IWoodTyped, IItemModelRegister, IStateMapperRegister, IColoredBlock {

    private final EnumETLog woodType;

    public BlockETDoor(EnumETLog woodType) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(woodType.getHardness())
                .sound(net.minecraft.world.level.block.SoundType.WOOD)
                .noOcclusion(),
                BlockSetType.OAK);

        this.woodType = woodType;

        setCreativeTab(Tabs.tabArboriculture);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        // Door block and item models are supplied by the resource assets.
        // The item model should use the Extra Trees door inventory model.
    }

    @OnlyIn(Dist.CLIENT)
    public static class WoodMeshDefinition implements IWoodItemMeshDefinition {

        @Override
        public ModelResourceLocation getModelLocation(ItemStack stack) {
            return new ModelResourceLocation(
                    new ResourceLocation(Constants.EXTRA_TREES_MOD_ID, "door"),
                    "inventory"
            );
        }

        @Override
        public ResourceLocation getDefaultModelLocation(ItemStack stack) {
            return new ResourceLocation(
                    Constants.EXTRA_TREES_MOD_ID,
                    "item/door"
            );
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerStateMapper() {
        // The legacy WoodTypeStateMapper and state mapper registration
        // are no longer used by the modern block model system.
    }

    @Override
    public WoodBlockKind getBlockKind() {
        return WoodBlockKind.DOOR;
    }

    @Override
    public boolean isFireproof() {
        return false;
    }

    @Override
    public EnumETLog getWoodType(int meta) {
        return woodType;
    }

    @Override
    public Collection<EnumETLog> getWoodTypes() {
        return Collections.singleton(woodType);
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level,
                               BlockPos pos, net.minecraft.core.Direction direction) {
        return 20;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level,
                                  BlockPos pos, net.minecraft.core.Direction direction) {
        return 5;
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level,
                             BlockPos pos) {
        return 0;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int colorMultiplier(BlockState state, @Nullable BlockGetter level,
                               @Nullable BlockPos pos, int tintIndex) {
        return woodType.getPlank().getColour();
    }

    public ItemStack getWoodItemStack() {
        return TreeManager.woodAccess.getStack(
                woodType,
                getBlockKind(),
                false
        );
    }
}
