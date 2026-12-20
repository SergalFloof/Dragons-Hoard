
package dragonshoard.arboretum.decor.multifence;

import java.util.Objects;

import dragonshoard.arboretum.api.core.IModelBaker;
import dragonshoard.arboretum.core.blocks.TileEntityMetadata;
import dragonshoard.arboretum.core.models.ModelBlockCached;
import dragonshoard.arboretum.core.models.ModelManager;
import dragonshoard.arboretum.core.models.baker.AABBModelBaker;
import dragonshoard.arboretum.decor.multifence.BlockMultiFence;
import dragonshoard.arboretum.decor.multifence.FenceDescription;
import dragonshoard.arboretum.decor.multifence.FenceType;
import dragonshoard.arboretum.decor.multifence.MultiFenceManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class ModelMultiFence
        extends ModelBlockCached<BlockMultiFence, ModelMultiFence.Key> {

    public static final float POST_WIDGTH = 0.25F;
    public static final float POST_HEIGHT = 1.0F;
    public static final float SCALE = 0.0625F;

    public ModelMultiFence() {
        super(BlockMultiFence.class);
    }

    @Override
    protected Key getInventoryKey(final ItemStack stack) {
        return new Key(
                TileEntityMetadata.getItemDamage(stack),
                false,
                false,
                false,
                false
        );
    }

    @Override
    protected Key getWorldKey(
            final BlockState state,
            final ModelData extraData
    ) {
        final Integer metadata =
                extraData.get(TileEntityMetadata.DESIGN_METADATA);

        final int meta = metadata != null ? metadata : 0;

        return new Key(
                meta,
                state.getValue(FenceBlock.WEST),
                state.getValue(FenceBlock.EAST),
                state.getValue(FenceBlock.NORTH),
                state.getValue(FenceBlock.SOUTH)
        );
    }

    @Override
    protected void bakeBlock(
            final BlockMultiFence block,
            final ModelData extraData,
            final Key key,
            final IModelBaker baker,
            final boolean inventory
    ) {
        final AABBModelBaker modelBaker = (AABBModelBaker) baker;

        if (inventory) {
            modelBaker.setModelState(ModelManager.getDefaultFenceState());
            bakeItemModel(block, modelBaker, key);
        } else {
            bakeBlockModel(block, modelBaker, key);
        }
    }

    private void bakeItemModel(
            final BlockMultiFence block,
            final AABBModelBaker modelBaker,
            final Key key
    ) {
        final int meta = key.meta;
        final FenceType type = key.type;

        for (int i = 0; i < 5; ++i) {
            final float thickness = 0.125F;
            boolean secondary = false;

            final boolean bottomBar = !type.isSolid();

            float topBarMaxY = 1.0F - SCALE;
            float topBarMinY = 1.0F - SCALE * 3.0F;
            float bottomBarMaxY = 0.5F - SCALE;
            float bottomBarMinY = 0.5F - SCALE * 3.0F;

            if (type.getSize() == 2) {
                bottomBarMinY -= 4.0F * SCALE;
                bottomBarMaxY -= 4.0F * SCALE;
                topBarMinY -= 4.0F * SCALE;
                topBarMaxY -= 4.0F * SCALE;
            }

            if (type.getSize() == 1) {
                bottomBarMinY -= 4.0F * SCALE;
                bottomBarMaxY -= 4.0F * SCALE;
            }

            if (type.isSolid()) {
                topBarMinY = bottomBarMinY;
            }

            float minX = 0.5F - SCALE;
            float maxX = 0.5F + SCALE;
            float minZ = -SCALE * 2.0F;
            float maxZ = 1.0F + SCALE * 2.0F;

            if (i == 0) {
                modelBaker.setModelBounds(new AABB(
                        0.5F - thickness,
                        0.0F,
                        0.0F,
                        0.5F + thickness,
                        1.0F,
                        thickness * 2.0F
                ));
            } else if (i == 1) {
                modelBaker.setModelBounds(new AABB(
                        0.5F - thickness,
                        0.0F,
                        1.0F - thickness * 2.0F,
                        0.5F + thickness,
                        1.0F,
                        1.0F
                ));
            } else if (i == 2) {
                modelBaker.setModelBounds(new AABB(
                        minX,
                        topBarMinY,
                        minZ,
                        maxX,
                        topBarMaxY,
                        maxZ
                ));
                secondary = true;
            } else if (i == 3) {
                if (!bottomBar) {
                    continue;
                }

                modelBaker.setModelBounds(new AABB(
                        minX,
                        bottomBarMinY,
                        minZ,
                        maxX,
                        bottomBarMaxY,
                        maxZ
                ));
                secondary = true;
            } else if (i == 4) {
                if (type.isEmbossed()) {
                    minX -= SCALE * 0.9F;
                    maxX += SCALE * 0.9F;
                    minZ -= SCALE;
                    maxZ += SCALE;

                    float minY = 0.0F;
                    float maxY = 1.0F;

                    if (type.getSize() != 1 && !type.isSolid()) {
                        minY = bottomBarMinY + 3.0F * SCALE;
                        maxY = topBarMaxY - 3.0F * SCALE;
                    } else if (type.getSize() == 1 && type.isSolid()) {
                        minY = bottomBarMinY + 3.0F * SCALE;
                        maxY = topBarMaxY - 3.0F * SCALE;
                    } else {
                        minY = 0.5F - 3.0F * SCALE;
                        maxY = 0.5F + 3.0F * SCALE;
                    }

                    if (type.isSolid() && type.getSize() == 0) {
                        minY -= SCALE;
                        maxY -= SCALE;
                    }

                    if (type.isSolid() && type.getSize() == 2) {
                        minY += SCALE;
                        maxY += SCALE;
                    }

                    modelBaker.setModelBounds(new AABB(
                            minX,
                            minY,
                            minZ,
                            maxX,
                            maxY,
                            maxZ
                    ));
                } else {
                    if (type.getSize() != 1 || type.isSolid()) {
                        continue;
                    }

                    modelBaker.setModelBounds(new AABB(
                            minX,
                            0.5F - SCALE,
                            minZ,
                            maxX,
                            0.5F + SCALE,
                            maxZ
                    ));

                    secondary = true;
                }
            }

            modelBaker.addBlockModel(
                    null,
                    getWoodSprite(block, meta, secondary),
                    0
            );
        }
    }

    private void bakeBlockModel(
            final BlockMultiFence block,
            final AABBModelBaker modelBaker,
            final Key key
    ) {
        float minPostPos = 0.5F - POST_WIDGTH / 2.0F;
        float maxPostPos = 0.5F + POST_WIDGTH / 2.0F;

        final int meta = key.meta;
        final FenceType fenceType = key.type;

        final TextureAtlasSprite primarySprite =
        		getWoodSprite(block, meta, false);

        final TextureAtlasSprite secondarySprite =
        		getWoodSprite(block, meta, true);

        modelBaker.setModelBounds(new AABB(
                minPostPos,
                0.0,
                minPostPos,
                maxPostPos,
                POST_HEIGHT,
                maxPostPos
        ));

        modelBaker.addBlockModel(null, primarySprite, 0);

        final boolean connectNegX = key.west;
        final boolean connectPosX = key.east;
        final boolean connectNegZ = key.north;
        final boolean connectPosZ = key.south;

        boolean connectAnyX = connectNegX || connectPosX;
        boolean connectAnyZ = connectNegZ || connectPosZ;

        if (!connectAnyX && !connectAnyZ) {
            connectAnyX = true;
        }

        minPostPos = 7.0F * SCALE;
        maxPostPos = 9.0F * SCALE;

        float barMinY = 12.0F * SCALE;
        float barMaxY = 15.0F * SCALE;

        final float minX = connectNegX ? 0.0F : minPostPos;
        final float maxX = connectPosX ? 1.0F : maxPostPos;
        final float minZ = connectNegZ ? 0.0F : minPostPos;
        final float maxZ = connectPosZ ? 1.0F : maxPostPos;

        boolean renderBottom = true;

        if (fenceType.getSize() == 2) {
            barMaxY -= 5.0F * SCALE;
            barMinY -= 5.0F * SCALE;
        }

        if (fenceType.isSolid()) {
            renderBottom = false;

            if (fenceType.getSize() == 0) {
                barMinY = 6.0F * SCALE;
            } else {
                barMinY = SCALE;
            }
        }

        final float totalMaxY = barMaxY;

        if (connectAnyX) {
            modelBaker.setModelBounds(new AABB(
                    minX,
                    barMinY,
                    minPostPos,
                    maxX,
                    barMaxY,
                    maxPostPos
            ));
            modelBaker.addBlockModel(null, secondarySprite, 0);
        }

        if (connectAnyZ) {
            modelBaker.setModelBounds(new AABB(
                    minPostPos,
                    barMinY,
                    minZ,
                    maxPostPos,
                    barMaxY,
                    maxZ
            ));
            modelBaker.addBlockModel(null, secondarySprite, 0);
        }

        if (renderBottom) {
            barMinY -= 6.0F * SCALE;
            barMaxY -= 6.0F * SCALE;

            if (fenceType.getSize() == 1) {
                barMinY += SCALE;
            }

            if (connectAnyX) {
                modelBaker.setModelBounds(new AABB(
                        minX,
                        barMinY,
                        minPostPos,
                        maxX,
                        barMaxY,
                        maxPostPos
                ));
                modelBaker.addBlockModel(null, secondarySprite, 0);
            }

            if (connectAnyZ) {
                modelBaker.setModelBounds(new AABB(
                        minPostPos,
                        barMinY,
                        minZ,
                        maxPostPos,
                        barMaxY,
                        maxZ
                ));
                modelBaker.addBlockModel(null, secondarySprite, 0);
            }

            if (fenceType.getSize() == 1) {
                barMinY -= 6.0F * SCALE;
                barMaxY -= 6.0F * SCALE;
                barMaxY += SCALE;

                if (connectAnyX) {
                    modelBaker.setModelBounds(new AABB(
                            minX,
                            barMinY,
                            minPostPos,
                            maxX,
                            barMaxY,
                            maxPostPos
                    ));
                    modelBaker.addBlockModel(null, secondarySprite, 0);
                }

                if (connectAnyZ) {
                    modelBaker.setModelBounds(new AABB(
                            minPostPos,
                            barMinY,
                            minZ,
                            maxPostPos,
                            barMaxY,
                            maxZ
                    ));
                    modelBaker.addBlockModel(null, secondarySprite, 0);
                }
            }
        }

        final float totalMinY = barMinY;

        if (fenceType.isEmbossed()) {
            minPostPos -= SCALE - 0.25F * SCALE;
            maxPostPos += SCALE - 0.25F * SCALE;

            float minY = totalMinY + 2.0F * SCALE;
            float maxY = totalMaxY - 2.0F * SCALE;

            if (fenceType.getSize() == 1 && !fenceType.isSolid()) {
                minY = 6.0F * SCALE;
                maxY = 10.0F * SCALE;
            } else if (fenceType.getSize() == 0 && fenceType.isSolid()) {
                minY -= 4.0F * SCALE;
                maxY -= 4.0F * SCALE;
            } else if (fenceType.getSize() == 2 && fenceType.isSolid()) {
                minY += 4.0F * SCALE;
                maxY += 4.0F * SCALE;
            }

            if (connectAnyX) {
                modelBaker.setModelBounds(new AABB(
                        minX,
                        minY,
                        minPostPos,
                        maxX,
                        maxY,
                        maxPostPos
                ));
                modelBaker.addBlockModel(null, primarySprite, 0);
            }

            if (connectAnyZ) {
                modelBaker.setModelBounds(new AABB(
                        minPostPos,
                        minY,
                        minZ,
                        maxPostPos,
                        maxY,
                        maxZ
                ));
                modelBaker.addBlockModel(null, primarySprite, 0);
            }
        }

        modelBaker.setParticleSprite(primarySprite);
    }

    public static class Key {
        private final boolean west;
        private final boolean east;
        private final boolean north;
        private final boolean south;

        private final int meta;
        private final FenceType type;

        public Key(
                final int meta,
                final boolean west,
                final boolean east,
                final boolean north,
                final boolean south
        ) {
            this.meta = meta;

            FenceDescription description =
                    MultiFenceManager.getDescription(meta);

            this.type = description == null
                    ? new FenceType(0)
                    : description.getFenceType();

            this.west = west;
            this.east = east;
            this.south = south;
            this.north = north;
        }

        @Override
        public int hashCode() {
            return Objects.hash(
                    meta,
                    west,
                    east,
                    north,
                    south
            );
        }

        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }

            if (!(obj instanceof Key key)) {
                return false;
            }

            return key.meta == this.meta
                    && key.west == this.west
                    && key.east == this.east
                    && key.north == this.north
                    && key.south == this.south;
        }
    }
    
    @Override
    protected IModelBaker createModelBaker() {
        return new AABBModelBaker();
    }
    
    private static TextureAtlasSprite getWoodSprite(
            BlockMultiFence block,
            int metadata,
            boolean secondary
    ) {
        FenceDescription description =
                MultiFenceManager.getDescription(metadata);

        if (description == null) {
            return Minecraft.getInstance()
                    .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(MissingTextureAtlasSprite.getLocation());
        }

        var material = secondary
                ? description.getSecondaryMaterial()
                : description.getPrimaryMaterial();

        ResourceLocation texture = ResourceLocation.tryParse(
                material.getWoodType().getPlankTexture()
        );

        if (texture == null) {
            return Minecraft.getInstance()
                    .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(MissingTextureAtlasSprite.getLocation());
        }

        return Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(texture);
    }
}
