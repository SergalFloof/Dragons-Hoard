package dragonshoard.forestry.botany.ceramic.brick;


import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.StringRepresentable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import dragonshoard.forestry.core.config.Constants;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.botany.items.CeramicItems;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;

import java.util.List;

@Mod.EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public enum CeramicBrickType implements StringRepresentable {

    TILE("tile") {
        @Override
        public ItemStack getRecipe(List<ItemStack> stacks) {
            if (stacks.size() != 4) {
                return ItemStack.EMPTY;
            }

            int mortars = 0;
            int blockColor = -1;

            for (ItemStack stack : stacks) {
                if (isMortar(stack)) {
                    mortars++;
                } else {
                    if (!stack.is(BlockRegistration.BOTANY_CERAMIC.get().asItem())) {
                        return ItemStack.EMPTY;
                    }

                    int color = stack.getDamageValue();

                    if (blockColor == -1) {
                        blockColor = color;
                    } else if (blockColor != color) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (mortars != 1 || blockColor < 0) {
                return ItemStack.EMPTY;
            }

            EnumFlowerColor color = EnumFlowerColor.get(blockColor);
            return new CeramicBrickPair(color, color, CeramicBrickType.TILE).getStack(3);
        }
    },

    BRICK("brick") {
        @Override
        public ItemStack getRecipe(List<ItemStack> stacks) {
            return getBrickRecipe(this, stacks);
        }
    },

    STRIPE_BRICK("brickstripe") {
        @Override
        public ItemStack getRecipe(List<ItemStack> stacks) {
            return getBrickRecipe(this, stacks);
        }
    },

    LARGE_BRICK("bricklarge") {
        @Override
        public ItemStack getRecipe(List<ItemStack> stacks) {
            if (stacks.size() == 1) {
                CeramicBrickPair pair = new CeramicBrickPair(stacks.get(0));

                if (pair.getType() == CeramicBrickType.VERTICAL_LARGE_BRICK) {
                    pair.setType(this);
                    return pair.getStack(1);
                }

                return ItemStack.EMPTY;
            }

            if (stacks.size() != 3) {
                return ItemStack.EMPTY;
            }

            int[] colors = {-1, -1};

            for (ItemStack stack : stacks) {
                if (!stack.is(BlockRegistration.BOTANY_CERAMIC_BRICK.get().asItem())) {
                    return ItemStack.EMPTY;
                }

                CeramicBrickPair pair = new CeramicBrickPair(stack);

                if (pair.getType() != CeramicBrickType.TILE) {
                    return ItemStack.EMPTY;
                }

                int color = pair.getColorFirst().ordinal();

                if (colors[0] == -1) {
                    colors[0] = color;
                } else if (colors[0] != color) {
                    if (colors[1] == -1) {
                        colors[1] = color;
                    } else if (colors[1] != color) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (colors[1] == -1) {
                colors[1] = colors[0];
            }

            return new CeramicBrickPair(
                    EnumFlowerColor.get(colors[0]),
                    EnumFlowerColor.get(colors[1]),
                    CeramicBrickType.LARGE_BRICK
            ).getStack(3);
        }
    },

    SPLIT("split") {
        @Override
        public ItemStack getRecipe(List<ItemStack> stacks) {
            if (stacks.size() != 4) {
                return ItemStack.EMPTY;
            }

            int[] colors = {-1, -1};

            for (int index = 0; index < stacks.size(); index++) {
                ItemStack stack = stacks.get(index);
                int colorIndex = (index != 0 && index != 3) ? 1 : 0;

                if (!stack.is(BlockRegistration.BOTANY_CERAMIC_BRICK.get().asItem())) {
                    return ItemStack.EMPTY;
                }

                CeramicBrickPair pair = new CeramicBrickPair(stack);

                if (pair.getType() != CeramicBrickType.TILE) {
                    return ItemStack.EMPTY;
                }

                int color = pair.getColorFirst().ordinal();

                if (colors[colorIndex] == -1) {
                    colors[colorIndex] = color;
                } else if (colors[colorIndex] != color) {
                    return ItemStack.EMPTY;
                }
            }

            return new CeramicBrickPair(
                    EnumFlowerColor.get(colors[0]),
                    EnumFlowerColor.get(colors[1]),
                    CeramicBrickType.SPLIT
            ).getStack(4);
        }
    },

    CHEQUERED("cheque") {
        @Override
        public ItemStack getRecipe(List<ItemStack> stacks) {
            if (stacks.size() != 4) {
                return ItemStack.EMPTY;
            }

            int[] colors = {-1, -1};

            for (ItemStack stack : stacks) {
                if (!stack.is(BlockRegistration.BOTANY_CERAMIC_BRICK.get().asItem())) {
                    return ItemStack.EMPTY;
                }

                CeramicBrickPair pair = new CeramicBrickPair(stack);

                if (pair.getType() != CeramicBrickType.SPLIT) {
                    return ItemStack.EMPTY;
                }

                int firstColor = pair.getColorFirst().ordinal();
                int secondColor = pair.getColorSecond().ordinal();

                if (colors[0] == -1) {
                    colors[0] = firstColor;
                    colors[1] = secondColor;
                } else if (colors[0] != firstColor || colors[1] != secondColor) {
                    return ItemStack.EMPTY;
                }
            }

            return new CeramicBrickPair(
                    EnumFlowerColor.get(colors[0]),
                    EnumFlowerColor.get(colors[1]),
                    CeramicBrickType.CHEQUERED
            ).getStack(4);
        }
    },

    MIXED("mixed") {
        @Override
        public ItemStack getRecipe(List<ItemStack> stacks) {
            if (stacks.size() != 4) {
                return ItemStack.EMPTY;
            }

            int[] colors = {-1, -1};

            for (ItemStack stack : stacks) {
                if (!stack.is(BlockRegistration.BOTANY_CERAMIC_BRICK.get().asItem())) {
                    return ItemStack.EMPTY;
                }

                CeramicBrickPair pair = new CeramicBrickPair(stack);

                if (pair.isTwoColors()) {
                    return ItemStack.EMPTY;
                }

                int color = pair.getColorFirst().ordinal();

                if (pair.getType() == CeramicBrickType.SPLIT) {
                    if (colors[1] != -1) {
                        return ItemStack.EMPTY;
                    }

                    colors[1] = color;
                } else {
                    if (pair.getType() != CeramicBrickType.CHEQUERED) {
                        return ItemStack.EMPTY;
                    }

                    if (colors[0] == -1) {
                        colors[0] = color;
                    } else if (colors[0] != color) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (colors[0] == -1 || colors[1] == -1) {
                return ItemStack.EMPTY;
            }

            return new CeramicBrickPair(
                    EnumFlowerColor.get(colors[0]),
                    EnumFlowerColor.get(colors[1]),
                    CeramicBrickType.MIXED
            ).getStack(4);
        }
    },

    VERTICAL_BRICK("verticalbrick") {
        @Override
        public ItemStack getRecipe(List<ItemStack> stacks) {
            return getVerticalBrickRecipe(stacks);
        }
    },

    VERTICAL_STRIPE_BRICK("verticalbrickstripe") {
        @Override
        public ItemStack getRecipe(List<ItemStack> stacks) {
            return getVerticalBrickRecipe(stacks);
        }
    },

    VERTICAL_LARGE_BRICK("verticalbricklarge") {
        @Override
        public ItemStack getRecipe(List<ItemStack> stacks) {
            return getVerticalBrickRecipe(stacks);
        }
    };

    public static final CeramicBrickType[] VALUES = values();

    @SubscribeEvent
    public static void onTextureStitchPre(TextureStitchEvent.Pre event) {
        if (!TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) {
            return;
        }

        for (CeramicBrickType type : VALUES) {
            for (int pass = 0; pass < 3; pass++) {
                event.addSprite(new ResourceLocation(
                        Constants.ASSETS,
                        "block/ceramic." + type.id + "." + pass
                ));
            }
        }
    }

    @SubscribeEvent
    public static void onTextureStitchPost(TextureStitchEvent.Post event) {
        if (!TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) {
            return;
        }

        for (CeramicBrickType type : VALUES) {
            TextureAtlasSprite[] registered = new TextureAtlasSprite[3];

            for (int pass = 0; pass < registered.length; pass++) {
                ResourceLocation location = new ResourceLocation(
                        Constants.ASSETS,
                        "block/ceramic." + type.id + "." + pass
                );
                registered[pass] = event.getAtlas().getSprite(location);
            }

            type.setSprites(registered);
        }
    }

    private final String id;

    @OnlyIn(Dist.CLIENT)
    @Nullable
    private TextureAtlasSprite[] sprites;

    CeramicBrickType(String id) {
        this.id = id;
    }

    public static CeramicBrickType get(int id) {
        return VALUES[Math.floorMod(id, VALUES.length)];
    }

    public boolean canDouble() {
        return this != TILE;
    }

    public abstract ItemStack getRecipe(List<ItemStack> stacks);

    protected ItemStack getVerticalBrickRecipe(List<ItemStack> stacks) {
        if (stacks.size() != 1) {
            return ItemStack.EMPTY;
        }

        CeramicBrickPair pair = new CeramicBrickPair(stacks.get(0));

        if (pair.getType() == CeramicBrickType.LARGE_BRICK) {
            pair.setType(CeramicBrickType.VERTICAL_LARGE_BRICK);
            return pair.getStack(1);
        }

        if (pair.getType() == CeramicBrickType.BRICK) {
            pair.setType(CeramicBrickType.VERTICAL_BRICK);
            return pair.getStack(1);
        }

        if (pair.getType() == CeramicBrickType.STRIPE_BRICK) {
            pair.setType(CeramicBrickType.VERTICAL_STRIPE_BRICK);
            return pair.getStack(1);
        }

        return ItemStack.EMPTY;
    }

    protected ItemStack getBrickRecipe(CeramicBrickType ceramicType, List<ItemStack> stacks) {
        if (stacks.size() == 1) {
            CeramicBrickPair pair = new CeramicBrickPair(stacks.get(0));

            CeramicBrickType verticalType =
                    ceramicType == CeramicBrickType.STRIPE_BRICK
                            ? CeramicBrickType.VERTICAL_STRIPE_BRICK
                            : CeramicBrickType.VERTICAL_BRICK;

            if (pair.getType() == verticalType) {
                pair.setType(ceramicType);
                return pair.getStack(1);
            }

            return ItemStack.EMPTY;
        }

        if (stacks.size() != 4) {
            return ItemStack.EMPTY;
        }

        int[] colors = {-1, -1};

        for (int index = 0; index < stacks.size(); index++) {
            ItemStack stack = stacks.get(index);

            if (!stack.is(BlockRegistration.BOTANY_CERAMIC_BRICK.get().asItem())) {
                return ItemStack.EMPTY;
            }

            CeramicBrickPair pair = new CeramicBrickPair(stack);

            if (pair.getType() != CeramicBrickType.LARGE_BRICK) {
                return ItemStack.EMPTY;
            }

            int firstColor = pair.getColorFirst().ordinal();
            int secondColor = pair.getColorSecond().ordinal();
            int alternate = (index != 0 && index != 3) ? 1 : 0;

            if (ceramicType == CeramicBrickType.STRIPE_BRICK) {
                alternate = 0;
            }

            if (colors[alternate] == -1) {
                colors[alternate] = firstColor;
                colors[1 - alternate] = secondColor;
            } else if (colors[alternate] != firstColor
                    || colors[1 - alternate] != secondColor) {
                return ItemStack.EMPTY;
            }
        }

        if (colors[0] == -1 || colors[1] == -1) {
            return ItemStack.EMPTY;
        }

        return new CeramicBrickPair(
                EnumFlowerColor.get(colors[0]),
                EnumFlowerColor.get(colors[1]),
                ceramicType
        ).getStack(4);
    }

    protected boolean isMortar(ItemStack stack) {
        return stack.is(ItemRegistration.BOTANY_CERAMIC_MISC.get())
                && stack.getDamageValue() == CeramicItems.MORTAR.ordinal();
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public String getId() {
        return id;
    }

    @Nullable
    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite[] getSprites() {
        return sprites;
    }

    @OnlyIn(Dist.CLIENT)
    public void setSprites(TextureAtlasSprite[] sprites) {
        this.sprites = sprites;
    }
}