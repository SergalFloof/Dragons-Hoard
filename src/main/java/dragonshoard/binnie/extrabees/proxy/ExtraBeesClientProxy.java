package dragonshoard.binnie.extrabees.proxy;

import java.util.Map;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.base.Preconditions;

import dragonshoard.binnie.extrabees.blocks.BlockExtraBeeHives;
import dragonshoard.binnie.extrabees.blocks.type.EnumHiveType;
import dragonshoard.binnie.extrabees.items.IItemModelProvider;
import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.models.BlankModel;
import dragonshoard.forestry.core.models.ModelManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public class ExtraBeesClientProxy extends ExtraBeesCommonProxy {

    private static final ModelManager modelManager =
            ModelManager.getInstance();

    public static ModelManager getModelManager() {
        return modelManager;
    }

    private static BakedModel bakeModelFor(Block block) {
        return new BakedModelForBlock(block);
    }

    @Override
    public Item registerItem(Item item) {
        getModelManager().registerItemClient(item);

        if (item instanceof IItemModelProvider provider) {
            provider.registerModel(item);
        }

        return super.registerItem(item);
    }

    @Override
    public Block registerBlock(Block block) {
        getModelManager().registerBlockClient(block);
        return super.registerBlock(block);
    }

    @Override
    public void registerModel(@Nonnull Item item, int meta) {
        Preconditions.checkNotNull(
                net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item)
        );

        getModelManager().registerItemModel(item, meta);
    }

    @SubscribeEvent
    public void onModelsBaked(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, BakedModel> registry = event.getModels();

        registerItemBlockLink(
                new ResourceLocation(Constants.EXTRA_BEES_MOD_ID, "ectoplasm"),
                ModuleCore.ectoplasm,
                registry
        );

        registerItemBlockLink(
                new ResourceLocation(Constants.EXTRA_BEES_MOD_ID, "hive"),
                ModuleCore.hive,
                registry
        );
    }

    private void registerItemBlockLink(
            ResourceLocation item,
            Block block,
            Map<ResourceLocation, BakedModel> registry
    ) {
        Preconditions.checkNotNull(block);

        registry.put(
                new ModelResourceLocation(item, "inventory"),
                bakeModelFor(block)
        );
    }

    private static class BakedModelForBlock extends BlankModel {

        private final Block block;

        private BakedModelForBlock(Block block) {
            this.block = block;
        }

        @Override
        protected ItemOverrides createOverrides() {
            return new BlockItemOverrides(block);
        }

        private static class BlockItemOverrides extends ItemOverrides {

            private final Block block;

            private BlockItemOverrides(Block block) {
                super();
                this.block = block;
            }

            @Override
            public BakedModel resolve(
                    BakedModel originalModel,
                    ItemStack stack,
                    @Nullable ClientLevel level,
                    @Nullable LivingEntity entity,
                    int seed
            ) {
                BlockState state = getBlockState(stack);

                Minecraft minecraft = Minecraft.getInstance();
                BlockRenderDispatcher renderer =
                        minecraft.getBlockRenderer();
                BlockModelShaper modelShaper =
                        renderer.getBlockModelShaper();

                return modelShaper.getBlockModel(state);
            }

            private BlockState getBlockState(ItemStack stack) {
                BlockState state = block.defaultBlockState();

                if (!(block instanceof BlockExtraBeeHives hiveBlock)) {
                    return state;
                }

                // Prefer the modern BlockStateTag stored on the item.
                CompoundTag stateTag = stack.getTagElement("BlockStateTag");

                if (stateTag != null && stateTag.contains("type")) {
                    String typeName = stateTag.getString("type");

                    for (EnumHiveType type : EnumHiveType.values()) {
                        if (type.getSerializedName().equals(typeName)) {
                            return hiveBlock.getStateForType(type);
                        }
                    }
                }

                // Retain compatibility with the old metadata-based hive items.
                EnumHiveType type = EnumHiveType.getHiveTypeForMeta(
                        stack.getDamageValue()
                );

                return hiveBlock.getStateForType(type);
            }
        }
    }
}