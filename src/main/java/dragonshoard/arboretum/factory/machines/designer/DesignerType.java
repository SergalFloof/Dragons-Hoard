
package dragonshoard.arboretum.factory.machines.designer;

import dragonshoard.arboretum.api.design.IDesign;
import dragonshoard.arboretum.api.design.IDesignMaterial;
import dragonshoard.arboretum.api.design.IDesignSystem;
import dragonshoard.arboretum.api.design.IDesignerType;
import dragonshoard.arboretum.design.DesignHelper;
import dragonshoard.arboretum.design.EnumDesign;
import dragonshoard.arboretum.design.blocks.BlockDesign;
import dragonshoard.arboretum.design.carpentry.DesignSystem;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.ItemStack;

public enum DesignerType implements IDesignerType {

    Woodworker("woodworker"),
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
                        "dragonshoard.arboretum.machine.designer.material.glass"
                );


            case Woodworker:
                return Translator.translateToLocal(
                        "dragonshoard.arboretum.machine.designer.material.wood"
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
