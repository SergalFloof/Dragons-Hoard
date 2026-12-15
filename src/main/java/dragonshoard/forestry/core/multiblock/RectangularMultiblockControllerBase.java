
package dragonshoard.forestry.core.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.api.multiblock.IMultiblockComponent;
import dragonshoard.forestry.core.utils.Translator;

public abstract class RectangularMultiblockControllerBase extends MultiblockControllerForestry {

    private final IMultiblockSizeLimits sizeLimits;

    protected RectangularMultiblockControllerBase(
            Level world,
            IMultiblockSizeLimits sizeLimits) {
        super(world);
        this.sizeLimits = sizeLimits;
    }

    @Override
    protected void isMachineWhole() throws MultiblockValidationException {
        int minX = sizeLimits.getMinimumXSize();
        int minY = sizeLimits.getMinimumYSize();
        int minZ = sizeLimits.getMinimumZSize();

        if (connectedParts.size() < sizeLimits.getMinimumNumberOfBlocksForAssembledMachine()) {
            throw new MultiblockValidationException(
                    Translator.translateToLocalFormatted(
                            "for.multiblock.error.small",
                            minX,
                            minY,
                            minZ
                    )
            );
        }

        BlockPos maximumCoord = getMaximumCoord();
        BlockPos minimumCoord = getMinimumCoord();

        // Quickly check for exceeded dimensions.
        int deltaX = maximumCoord.getX() - minimumCoord.getX() + 1;
        int deltaY = maximumCoord.getY() - minimumCoord.getY() + 1;
        int deltaZ = maximumCoord.getZ() - minimumCoord.getZ() + 1;

        int maxX = sizeLimits.getMaximumXSize();
        int maxY = sizeLimits.getMaximumYSize();
        int maxZ = sizeLimits.getMaximumZSize();

        if (maxX > 0 && deltaX > maxX) {
            throw new MultiblockValidationException(
                    Translator.translateToLocalFormatted(
                            "for.multiblock.error.large.x",
                            maxX
                    )
            );
        }

        if (maxY > 0 && deltaY > maxY) {
            throw new MultiblockValidationException(
                    Translator.translateToLocalFormatted(
                            "for.multiblock.error.large.y",
                            maxY
                    )
            );
        }

        if (maxZ > 0 && deltaZ > maxZ) {
            throw new MultiblockValidationException(
                    Translator.translateToLocalFormatted(
                            "for.multiblock.error.large.z",
                            maxZ
                    )
            );
        }

        if (deltaX < minX) {
            throw new MultiblockValidationException(
                    Translator.translateToLocalFormatted(
                            "for.multiblock.error.small.x",
                            minX
                    )
            );
        }

        if (deltaY < minY) {
            throw new MultiblockValidationException(
                    Translator.translateToLocalFormatted(
                            "for.multiblock.error.small.y",
                            minY
                    )
            );
        }

        if (deltaZ < minZ) {
            throw new MultiblockValidationException(
                    Translator.translateToLocalFormatted(
                            "for.multiblock.error.small.z",
                            minZ
                    )
            );
        }

        // Validate every block within the machine's bounding volume.
        BlockEntity blockEntity;
        IMultiblockComponent part;

        Class<? extends RectangularMultiblockControllerBase> myClass = getClass();

        for (int x = minimumCoord.getX(); x <= maximumCoord.getX(); x++) {
            for (int y = minimumCoord.getY(); y <= maximumCoord.getY(); y++) {
                for (int z = minimumCoord.getZ(); z <= maximumCoord.getZ(); z++) {
                    BlockPos pos = new BlockPos(x, y, z);

                    blockEntity = CoreBlockEntityUtil.getTile(world, pos);

                    if (blockEntity instanceof IMultiblockComponent component) {
                        part = component;

                        // Ensure this part is allowed within this controller's multiblock.
                        if (!myClass.equals(
                                part.getMultiblockLogic().getController().getClass())) {
                            throw new MultiblockValidationException(
                                    Translator.translateToLocalFormatted(
                                            "for.multiblock.error.invalid.part",
                                            Translator.translateToLocal(getUnlocalizedType())
                                    )
                            );
                        }
                    } else {
                        // Non-multiblock blocks are permitted inside machine interiors.
                        part = null;
                    }

                    // Validate the block against the part-level and material-level validators.
                    int extremes = 0;

                    if (x == minimumCoord.getX()) {
                        extremes++;
                    }
                    if (y == minimumCoord.getY()) {
                        extremes++;
                    }
                    if (z == minimumCoord.getZ()) {
                        extremes++;
                    }
                    if (x == maximumCoord.getX()) {
                        extremes++;
                    }
                    if (y == maximumCoord.getY()) {
                        extremes++;
                    }
                    if (z == maximumCoord.getZ()) {
                        extremes++;
                    }

                    if (extremes >= 1) {
                        // Exterior block.
                        int exteriorLevel = y - minimumCoord.getY();

                        if (part != null) {
                            isGoodForExteriorLevel(part, exteriorLevel);
                        } else {
                            isBlockGoodForExteriorLevel(exteriorLevel, world, pos);
                        }
                    } else {
                        // Interior block.
                        if (part != null) {
                            isGoodForInterior(part);
                        } else {
                            isBlockGoodForInterior(world, pos);
                        }
                    }
                }
            }
        }
    }

    protected IMultiblockSizeLimits getSizeLimits() {
        return sizeLimits;
    }

    protected abstract void isGoodForExteriorLevel(
            IMultiblockComponent part,
            int level) throws MultiblockValidationException;

    protected abstract void isGoodForInterior(
            IMultiblockComponent part) throws MultiblockValidationException;
}
