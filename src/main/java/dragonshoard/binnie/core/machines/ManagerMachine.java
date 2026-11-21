package dragonshoard.binnie.core.machines;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.machines.TileEntityMachine;
import dragonshoard.forestry.core.machines.TileEntityTESRMachine;
import dragonshoard.forestry.core.machines.inventory.ValidatorSprite;
import dragonshoard.forestry.core.machines.render.RenderTESRMachine;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.core.proxy.IProxy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ManagerMachine extends ForestryManagerBase {

    private static ValidatorSprite spriteBee;
    private static ValidatorSprite spriteFrame;
    private static ValidatorSprite spriteCircuit;
    private static ValidatorSprite spriteBlock;

    private final Map<Class<?>, Class<?>[]> componentInterfaceMap;
    private final Map<String, MachineGroup> machineGroups;

    private int nextNetworkID;

    public ManagerMachine() {
        this.componentInterfaceMap = new HashMap<>();
        this.machineGroups = new HashMap<>();
        this.nextNetworkID = 0;
    }

    public static ValidatorSprite getSpriteBee() {
        return spriteBee;
    }

    public static ValidatorSprite getSpriteFrame() {
        return spriteFrame;
    }

    public static ValidatorSprite getSpriteCircuit() {
        return spriteCircuit;
    }

    public static ValidatorSprite getSpriteBlock() {
        return spriteBlock;
    }

    public void registerMachineGroup(final MachineGroup group) {
        this.machineGroups.put(group.getUID(), group);
    }

    @Nullable
    public MachineGroup getGroup(final String name) {
        return this.machineGroups.get(name);
    }

    @Nullable
    public MachinePackage getPackage(final String group, final String name) {
        final MachineGroup machineGroup = this.getGroup(group);
        return machineGroup == null ? null : machineGroup.getPackage(name);
    }

    private void registerComponentClass(
            final Class<? extends MachineComponent> component
    ) {
        if (this.componentInterfaceMap.containsKey(component)) {
            return;
        }

        final Set<Class<?>> interfaces = new HashSet<>();

        for (Class<?> currentClass = component;
             currentClass != null;
             currentClass = currentClass.getSuperclass()) {
            Collections.addAll(interfaces, currentClass.getInterfaces());
        }

        interfaces.remove(INbtWritable.class);
        interfaces.remove(INbtReadable.class);

        this.componentInterfaceMap.put(
                component,
                interfaces.toArray(new Class<?>[0])
        );

        this.nextNetworkID++;
    }

    @Override
    public void preInit() {
        spriteBee = new ValidatorSprite(
                BinnieCore.getInstance(),
                "validator/bee.0",
                "validator/bee.1"
        );

        spriteFrame = new ValidatorSprite(
                BinnieCore.getInstance(),
                "validator/frame.0",
                "validator/frame.1"
        );

        spriteCircuit = new ValidatorSprite(
                BinnieCore.getInstance(),
                "validator/circuit.0",
                "validator/circuit.1"
        );

        spriteBlock = new ValidatorSprite(
                BinnieCore.getInstance(),
                "validator/block.0",
                "validator/block.1"
        );
    }

    @Override
    public void postInit() {
        BinnieCore.getBinnieProxy().registerTileEntity(
                TileEntityMachine.class,
                new ResourceLocation("binniecore", "tile.machine")
        );

        BinnieCore.getBinnieProxy().registerTileEntity(
                TileEntityTESRMachine.class,
                new ResourceLocation("binniecore", "tile.machine.tesr"),
                new IProxy.ClientSupplier<BlockEntityRenderer<TileEntityTESRMachine>>() {
                    @OnlyIn(Dist.CLIENT)
                    @Override
                    public BlockEntityRenderer<TileEntityTESRMachine> get() {
                        return new RenderTESRMachine(
                                net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context
                                        .class.cast(null)
                        );
                    }
                }
        );
    }

    @Nullable
    public Class<?>[] getComponentInterfaces(
            final Class<? extends MachineComponent> clss
    ) {
        if (!this.componentInterfaceMap.containsKey(clss)) {
            this.registerComponentClass(clss);
        }

        return this.componentInterfaceMap.get(clss);
    }
}