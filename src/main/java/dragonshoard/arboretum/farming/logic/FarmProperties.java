
package dragonshoard.arboretum.farming.logic;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.farming.IFarmLogic;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.farming.IFarmableInfo;
import dragonshoard.arboretum.api.farming.ISoil;
import dragonshoard.arboretum.farming.FarmRegistry;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class FarmProperties implements IFarmProperties {

    private final Set<ISoil> soils = new HashSet<>();
    private final Set<String> farmablesIdentifiers;

    private final IFarmLogic manualLogic;
    private final IFarmLogic managedLogic;
    private final IFarmableInfo defaultInfo;

    @Nullable
    private Collection<IFarmable> farmables;

    @Nullable
    private Collection<IFarmableInfo> farmableInfo;

    public FarmProperties(
            BiFunction<IFarmProperties, Boolean, IFarmLogic> logicFactory,
            Set<String> farmablesIdentifiers,
            String identifier) {

        this.manualLogic = logicFactory.apply(this, true);
        this.managedLogic = logicFactory.apply(this, false);
        this.farmablesIdentifiers = farmablesIdentifiers;
        this.defaultInfo = FarmRegistry.getInstance().getFarmableInfo(identifier);
    }

    @Override
    public void registerFarmables(String identifier) {
        farmablesIdentifiers.add(identifier);

        // Refresh cached farmable collections after registration.
        farmables = null;
        farmableInfo = null;
    }

    @Override
    public Collection<IFarmable> getFarmables() {
        if (farmables == null) {
            farmables = farmablesIdentifiers.stream()
                    .map(FarmRegistry.getInstance()::getFarmables)
                    .flatMap(Collection::stream)
                    .collect(Collectors.toSet());
        }

        return farmables;
    }

    @Override
    public Collection<IFarmableInfo> getFarmableInfo() {
        if (farmableInfo == null) {
            farmableInfo = farmablesIdentifiers.stream()
                    .map(FarmRegistry.getInstance()::getFarmableInfo)
                    .collect(Collectors.toSet());
        }

        return farmableInfo;
    }

    @Override
    public IFarmLogic getLogic(boolean manual) {
        return manual ? manualLogic : managedLogic;
    }

    @Override
    public void registerSoil(
            ItemStack resource,
            BlockState soilState,
            boolean hasMetaData) {

        soils.add(new Soil(resource, soilState, hasMetaData));
    }

    @Override
    public void addGermlings(ItemStack... germlings) {
        defaultInfo.addGermlings(germlings);
    }

    @Override
    public void addGermlings(Collection<ItemStack> germlings) {
        defaultInfo.addGermlings(germlings);
    }

    @Override
    public void addProducts(ItemStack... products) {
        defaultInfo.addProducts(products);
    }

    @Override
    public void addProducts(Collection<ItemStack> products) {
        defaultInfo.addProducts(products);
    }

    @Override
    public boolean isAcceptedSoil(BlockState ground) {
        for (ISoil soil : soils) {
            BlockState soilState = soil.getSoilState();

            if (soilState.getBlock() != ground.getBlock()) {
                continue;
            }

            if (!soil.hasMetaData() || ground.equals(soilState)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isAcceptedResource(ItemStack itemStack) {
        for (ISoil soil : soils) {
            ItemStack resource = soil.getResource();

            if (ItemStack.isSameItem(resource, itemStack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Collection<ISoil> getSoils() {
        return soils;
    }
}
