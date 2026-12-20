package dragonshoard.arboretum.design.blocks;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.design.IDesign;
import dragonshoard.arboretum.api.design.IDesignMaterial;
import dragonshoard.arboretum.api.design.IDesignSystem;
import dragonshoard.arboretum.api.design.ILayout;
import dragonshoard.arboretum.api.design.IToolHammer;
import dragonshoard.arboretum.design.DesignHelper;
import dragonshoard.arboretum.design.EnumDesign;

public class DesignBlock {

    private static final int[][] ROTATION_MATRIX = {
            {0, 1, 4, 5, 3, 2, 6},
            {0, 1, 5, 4, 2, 3, 6},
            {5, 4, 2, 3, 0, 1, 6},
            {4, 5, 2, 3, 1, 0, 6},
            {2, 3, 1, 0, 4, 5, 6},
            {3, 2, 0, 1, 4, 5, 6},
            {0, 1, 2, 3, 4, 5, 6}
    };

    private final IDesign design;
    private final IDesignMaterial primaryMaterial;
    private final IDesignMaterial secondaryMaterial;

    private int rotation;
    private Direction facing;
    private boolean panel;

    public DesignBlock(
            final IDesignSystem system,
            @Nullable final IDesignMaterial primaryWood,
            @Nullable final IDesignMaterial secondaryWood,
            @Nullable final IDesign design,
            final int rotation,
            @Nullable final Direction dir
    ) {
        this.panel = false;
        this.rotation = rotation;

        this.design = design == null ? EnumDesign.Blank : design;

        this.primaryMaterial = primaryWood == null
                ? system.getDefaultMaterial()
                : primaryWood;

        this.secondaryMaterial = secondaryWood == null
                ? system.getDefaultMaterial()
                : secondaryWood;

        if (this.rotation > 3 || this.rotation < 0) {
            this.rotation = 0;
        }

        this.facing = dir == null ? Direction.UP : dir;
    }

    @Override
    public String toString() {
        return super.toString()
                + " { design:" + this.design
                + " }, { primary:" + this.primaryMaterial
                + " }, { secondary:" + this.secondaryMaterial
                + " }, { rotation:" + this.rotation
                + " }, { facing:" + this.facing + " }";
    }

    public IDesign getDesign() {
        return this.design;
    }

    public IDesignMaterial getPrimaryMaterial() {
        return this.primaryMaterial;
    }

    public IDesignMaterial getSecondaryMaterial() {
        return this.secondaryMaterial;
    }

    public int getPrimaryColour() {
        return this.primaryMaterial.getColour();
    }

    public int getSecondaryColour() {
        return this.secondaryMaterial.getColour();
    }

    Direction getRotation(final Direction dir, final Direction.Axis axis) {
        if (axis == Direction.Axis.Y) {
            return switch (dir) {
                case EAST -> Direction.NORTH;
                case NORTH -> Direction.WEST;
                case SOUTH -> Direction.EAST;
                case WEST -> Direction.SOUTH;
                default -> dir;
            };
        } else if (axis == Direction.Axis.X) {
            return switch (dir) {
                case EAST -> Direction.UP;
                case UP -> Direction.WEST;
                case WEST -> Direction.DOWN;
                case DOWN -> Direction.EAST;
                default -> dir;
            };
        } else {
            return switch (dir) {
                case SOUTH -> Direction.UP;
                case UP -> Direction.NORTH;
                case NORTH -> Direction.DOWN;
                case DOWN -> Direction.SOUTH;
                default -> dir;
            };
        }
    }

    public Direction getRotation(
            final Direction facing,
            final Direction axis
    ) {
        return getNewFacing(
                ROTATION_MATRIX[axis.ordinal()][facing.ordinal()]
        );
    }

    public ILayout getLayout(Direction facing) {
        Direction adjustedFacing;

        facing = (adjustedFacing = getRotation(facing, Direction.DOWN));

        switch (this.getFacing()) {
            case DOWN -> {
                adjustedFacing = getRotation(adjustedFacing, Direction.EAST);
                adjustedFacing = getRotation(adjustedFacing, Direction.EAST);
            }
            case EAST -> {
                adjustedFacing = getRotation(adjustedFacing, Direction.EAST);
                adjustedFacing = getRotation(adjustedFacing, Direction.NORTH);
            }
            case NORTH -> {
                adjustedFacing = getRotation(adjustedFacing, Direction.EAST);
                adjustedFacing = getRotation(adjustedFacing, Direction.SOUTH);
                adjustedFacing = getRotation(adjustedFacing, Direction.SOUTH);
            }
            case SOUTH -> {
                adjustedFacing = getRotation(adjustedFacing, Direction.EAST);
            }
            case WEST -> {
                adjustedFacing = getRotation(adjustedFacing, Direction.EAST);
                adjustedFacing = getRotation(adjustedFacing, Direction.SOUTH);
            }
            default -> {
            }
        }

        for (int i = 0; i < this.rotation; ++i) {
            adjustedFacing = getRotation(adjustedFacing, Direction.DOWN);
        }

        ILayout layout;

        switch (adjustedFacing) {
            case EAST -> layout = this.design.getEastPattern();
            case NORTH -> layout = this.design.getNorthPattern();
            case SOUTH -> layout = this.design.getSouthPattern();
            case WEST -> layout = this.design.getWestPattern();
            case DOWN -> layout = this.design.getBottomPattern();
            default -> layout = this.design.getTopPattern();
        }

        switch (this.getFacing()) {
            case UP -> {
                switch (facing) {
                    case UP -> {
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateRight();
                        }
                    }
                    case DOWN -> {
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateLeft();
                        }
                    }
                    default -> {
                    }
                }
            }
            case DOWN -> {
                switch (facing) {
                    case UP -> {
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateLeft();
                        }
                    }
                    case DOWN -> {
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateRight();
                        }
                    }
                    case NORTH, WEST, SOUTH, EAST ->
                            layout = layout.rotateRight().rotateRight();
                    default -> {
                    }
                }
            }
            case EAST -> {
                switch (facing) {
                    case UP, DOWN, SOUTH ->
                            layout = layout.rotateRight();
                    case NORTH ->
                            layout = layout.rotateLeft().flipHorizontal();
                    case WEST -> {
                        layout = layout.rotateLeft().rotateLeft();
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateLeft();
                        }
                    }
                    case EAST -> {
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateRight();
                        }
                    }
                }
            }
            case WEST -> {
                switch (facing) {
                    case NORTH ->
                            layout = layout.rotateRight();
                    case UP, SOUTH ->
                            layout = layout.rotateLeft();
                    case DOWN ->
                            layout = layout.rotateRight().flipVertical();
                    case EAST -> {
                        layout = layout.rotateLeft().rotateLeft();
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateLeft();
                        }
                    }
                    case WEST -> {
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateRight();
                        }
                    }
                }
            }
            case NORTH -> {
                switch (facing) {
                    case DOWN ->
                            layout = layout.flipHorizontal();
                    case WEST ->
                            layout = layout.rotateLeft();
                    case EAST ->
                            layout = layout.rotateRight();
                    case NORTH -> {
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateRight();
                        }
                    }
                    case SOUTH -> {
                        layout = layout.rotateLeft().rotateLeft();
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateLeft();
                        }
                    }
                }
            }
            case SOUTH -> {
                switch (facing) {
                    case UP ->
                            layout = layout.rotateRight().rotateRight();
                    case DOWN ->
                            layout = layout.flipVertical();
                    case WEST ->
                            layout = layout.rotateRight();
                    case EAST ->
                            layout = layout.rotateLeft();
                    case NORTH -> {
                        layout = layout.rotateLeft().rotateLeft();
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateLeft();
                        }
                    }
                    case SOUTH -> {
                        for (int j = 0; j < this.rotation; ++j) {
                            layout = layout.rotateRight();
                        }
                    }
                }
            }
        }

        return layout;
    }

    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getPrimarySprite(
            IDesignSystem system,
            Direction facing
    ) {
        ILayout layout = this.getLayout(facing);
        return layout.getPrimarySprite(system);
    }

    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getSecondarySprite(
            IDesignSystem system,
            Direction facing
    ) {
        ILayout layout = this.getLayout(facing);
        return layout.getSecondarySprite(system);
    }

    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getSprite(
            IDesignSystem system,
            boolean secondary,
            Direction facing
    ) {
        return secondary
                ? this.getSecondarySprite(system, facing)
                : this.getPrimarySprite(system, facing);
    }

    public Direction getFacing() {
        return this.facing;
    }

    public void setFacing(final Direction facing) {
        this.facing = facing;
    }

    public int getRotation() {
        return this.rotation;
    }

    public void rotate(
            Direction facing,
            final ItemStack hammer,
            final Player player,
            final Level level,
            BlockPos pos
    ) {
        final IToolHammer hammerI = (IToolHammer) hammer.getItem();

        if (player.isShiftKeyDown()) {
            if (this.panel) {
                Direction newFacing = this.getFacing();

                do {
                    newFacing = getNewFacing(newFacing.ordinal() + 1);
                } while (newFacing != this.getFacing()
                        && !DesignHelper.isValidPanelPlacement(level, pos, newFacing));

                if (newFacing != this.getFacing()) {
                    hammerI.onHammerUsed(hammer, player);
                }

                this.setFacing(newFacing);
            } else {
                if (facing != this.getFacing()) {
                    hammerI.onHammerUsed(hammer, player);
                }

                this.setFacing(facing);
            }
        } else {
            ++this.rotation;
            hammerI.onHammerUsed(hammer, player);
        }

        if (this.rotation > 3) {
            this.rotation = 0;
        }

        if (this.rotation < 0) {
            this.rotation = 3;
        }
    }

    private Direction getNewFacing(int index) {
        Direction[] directions = Direction.values();

        if (index >= 0 && index < directions.length) {
            return directions[index];
        }

        return Direction.DOWN;
    }

    public int getBlockMetadata(final IDesignSystem system) {
        return DesignHelper.getBlockMetadata(system, this);
    }

    public int getItemMetadata(final IDesignSystem system) {
        return DesignHelper.getItemMetadata(system, this);
    }

    public void setPanel() {
        this.panel = true;
    }

    public String getString() {
        String type;

        if (this.primaryMaterial != this.secondaryMaterial) {
            type = this.primaryMaterial.getDesignMaterialName()
                    + " and "
                    + this.secondaryMaterial.getDesignMaterialName();
        } else {
            type = this.primaryMaterial.getDesignMaterialName();
        }

        return super.toString()
                + ' '
                + '{'
                + type
                + ' '
                + this.design.getName()
                + ' '
                + (this.panel ? "Panel" : "Tile")
                + ", Facing:"
                + this.facing
                + ", Rotation:"
                + this.rotation
                + '}';
    }
}