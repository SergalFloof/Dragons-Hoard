package dragonshoard.forestry.arboriculture;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.EnumForestryWoodType;
import dragonshoard.forestry.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.forestry.api.arboriculture.IWoodItemMeshDefinition;
import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;

public class WoodHelper {

    public static String getDisplayName(IWoodTyped wood, IWoodType woodType) {
        WoodBlockKind blockKind = wood.getBlockKind();

        String displayName;

        if (woodType instanceof EnumForestryWoodType) {
            String customUnlocalizedName =
                    "tile.for." + blockKind + "." + woodType + ".name";

            if (Translator.canTranslateToLocal(customUnlocalizedName)) {
                displayName = Translator.translateToLocal(customUnlocalizedName);
            } else {
                String woodGrammar =
                        Translator.translateToLocal("for." + blockKind + ".grammar");
                String woodTypeName =
                        Translator.translateToLocal("for.trees.woodType." + woodType);

                displayName = woodGrammar.replace("%TYPE", woodTypeName);
            }
        } else if (woodType instanceof EnumVanillaWoodType) {
            displayName = TreeManager.woodAccess
                    .getStack(woodType, blockKind, false)
                    .getHoverName()
                    .getString();
        } else {
            throw new IllegalArgumentException("Unknown wood type: " + woodType);
        }

        if (wood.isFireproof()) {
            displayName = Translator.translateToLocalFormatted(
                    "tile.for.fireproof",
                    displayName
            );
        }

        return displayName;
    }

    public static ResourceLocation getDefaultResourceLocations(IWoodTyped typed) {
        return new ResourceLocation(
                Constants.ASSETS,
                typed.getBlockKind().toString()
        );
    }

    public static ResourceLocation[] getResourceLocations(IWoodTyped typed) {
        List<ResourceLocation> resourceLocations = new ArrayList<>();
        WoodBlockKind blockKind = typed.getBlockKind();

        for (IWoodType woodType : typed.getWoodTypes()) {
            if (woodType instanceof EnumVanillaWoodType) {
                resourceLocations.add(new ResourceLocation(
                        "minecraft",
                        woodType + "_" + blockKind
                ));
            } else {
                resourceLocations.add(new ResourceLocation(
                        Constants.ASSETS,
                        blockKind + "/" + woodType
                ));
            }
        }

        return resourceLocations.toArray(ResourceLocation[]::new);
    }

    @OnlyIn(Dist.CLIENT)
    public static class WoodMeshDefinition implements IWoodItemMeshDefinition {

        public final IWoodTyped wood;

        public WoodMeshDefinition(IWoodTyped wood) {
            this.wood = wood;
        }

        @Override
        public ModelResourceLocation getDefaultModelLocation(ItemStack stack) {
            int meta = stack.getDamageValue();
            IWoodType woodType = wood.getWoodType(meta);
            WoodBlockKind blockKind = wood.getBlockKind();

            if (woodType instanceof EnumVanillaWoodType) {
                return new ModelResourceLocation(
                        new ResourceLocation(
                                "minecraft",
                                woodType + "_" + blockKind
                        ),
                        "inventory"
                );
            }

            String modID = Constants.ASSETS;
            Block block = Block.byItem(stack.getItem());

            if (block != net.minecraft.world.level.block.Blocks.AIR) {
                ResourceLocation blockLocation =
                        BuiltInRegistries.BLOCK.getKey(block);

                if (blockLocation != null) {
                    modID = blockLocation.getNamespace();
                }
            }

            return new ModelResourceLocation(
                    new ResourceLocation(
                            modID,
                            blockKind + "/" + woodType
                    ),
                    "inventory"
            );
        }
    }
}