
package dragonshoard.forestry.factory.machines.designer;

import dragonshoard.forestry.api.design.IDesign;
import dragonshoard.forestry.api.design.IDesignMaterial;
import dragonshoard.forestry.api.design.IDesignSystem;
import dragonshoard.forestry.api.design.IDesignerType;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.design.EnumDesign;
import dragonshoard.forestry.design.DesignHelper;
import dragonshoard.forestry.design.blocks.BlockDesign;
import dragonshoard.forestry.design.carpentry.DesignSystem;
import dragonshoard.forestry.registration.BlockRegistration;
import net.minecraft.world.item.ItemStack;

public enum DesignerType implements IDesignerType {

    Woodworker("woodworker"),
    Panelworker("panelworker"),
    GlassWorker("glassworker");

    private final String name;

    DesignerType(final String name) {
        this.name = name;
    }

    @Override
    public IDesignSystem getSystem() {
        switch (this) {
            case GlassWorker:
                return DesignSystem.Glass;

            default:
                return DesignSystem.Wood;
        }
    }

    @Override
    public ItemStack getBlock(
            final IDesignMaterial type1,
            IDesignMaterial type2,
            final IDesign design
    ) {
        int stackSize = 2;

        if (design == EnumDesign.Blank) {
            type2 = type1;
            stackSize = 1;
        }

        final ItemStack stack = DesignHelper.getItemStack(
                this.getBlock(),
                type1,
                type2,
                design
        );

        stack.setCount(stackSize);
        return stack;
    }

    private BlockDesign getBlock() {
        switch (this) {
            case GlassWorker:
                return BlockRegistration.STAINED_GLASS.get();

            case Panelworker:
                return BlockRegistration.CARPENTRY_PANEL.get();

            default:
                return BlockRegistration.CARPENTRY.get();
        }
    }

    @Override
    public ItemStack getDisplayStack(final IDesign design) {
        return this.getBlock(
                this.getSystem().getDefaultMaterial(),
                this.getSystem().getDefaultMaterial2(),
                design
        );
    }

    @Override
    public String getMaterialTooltip() {
        switch (this) {
            case GlassWorker:
                return Translator.translateToLocal(
                        "dragonshoard.forestry.machine.designer.material.glass"
                );

            case Panelworker:
                return Translator.translateToLocal(
                        "dragonshoard.forestry.machine.designer.material.panel"
                );

            case Woodworker:
                return Translator.translateToLocal(
                        "dragonshoard.forestry.machine.designer.material.wood"
                );

            default:
                return "";
        }
    }

    @Override
    public String getName() {
        return this.name;
    }
}
