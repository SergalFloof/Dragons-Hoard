
package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.ITooltip;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.resource.textures.StandardTexture;
import dragonshoard.forestry.core.gui.resource.textures.Texture;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.texture.ForestryCoreTexture;

import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlAnalystChromosome extends Control implements ITooltip {

    private static final Texture HOMOZYGOUS =
            new StandardTexture(0, 0, 16, 22, ForestryCoreTexture.GUI_ANALYST);

    private static final Texture HETEROZYGOUS =
            new StandardTexture(16, 0, 16, 22, ForestryCoreTexture.GUI_ANALYST);

    private final IAllele allele0;
    private final IAllele allele1;
    private final IChromosomeType chromosomeType;
    private final ISpeciesRoot root;

    public ControlAnalystChromosome(
            IWidget parent,
            int x,
            int y,
            ISpeciesRoot root,
            IChromosomeType type,
            IAllele allele0,
            IAllele allele1
    ) {
        super(parent, x, y, 16, 22);

        addAttribute(Attribute.MOUSE_OVER);

        this.root = root;
        this.chromosomeType = type;
        this.allele0 = allele0;
        this.allele1 = allele1;
    }

    public boolean isHomozygous() {
        return allele0.getUID().equals(allele1.getUID());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        super.onRenderBackground(guiWidth, guiHeight);

        CraftGUI.RENDER.texture(
                isHomozygous() ? HOMOZYGOUS : HETEROZYGOUS,
                Point.ZERO
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(Tooltip tooltip, TooltipFlag tooltipFlag) {
        IBreedingSystem system =
                ForestryManagerBase.getManager(ManagerGenetics.class)
                        .getSystem(root);

        tooltip.add(system.getChromosomeName(chromosomeType));

        if (isHomozygous()) {
            tooltip.add(system.getAlleleName(chromosomeType, allele0));
        } else {
            tooltip.add(
                    "Active: "
                            + system.getAlleleName(chromosomeType, allele0)
            );
            tooltip.add(
                    "Inactive: "
                            + system.getAlleleName(chromosomeType, allele1)
            );
        }
    }
}
