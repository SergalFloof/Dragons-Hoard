package dragonshoard.arboretum.farming.compat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import dragonshoard.arboretum.api.circuits.ICircuit;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.api.farming.IFarmableInfo;
import dragonshoard.arboretum.api.farming.ISoil;
import net.minecraft.world.item.ItemStack;

public class FarmingInfoRecipeWrapper {

    private final ItemStack tube;
    private final IFarmProperties properties;
    private final ICircuit circuit;
    private final List<List<ItemStack>> soilGroups;
    private final List<List<ItemStack>> germlingGroups;
    private final List<List<ItemStack>> productGroups;

    public FarmingInfoRecipeWrapper(
            ItemStack tube,
            IFarmProperties properties,
            ICircuit circuit) {
        this.tube = tube;
        this.properties = properties;
        this.circuit = circuit;

        List<ItemStack> soils = new ArrayList<>();
        for (ISoil soil : properties.getSoils()) {
            soils.add(soil.getResource());
        }

        Collection<IFarmableInfo> farmableInfo = properties.getFarmableInfo();

        List<ItemStack> germlings = new ArrayList<>();
        for (IFarmableInfo info : farmableInfo) {
            germlings.addAll(info.getGermlings());
        }

        List<ItemStack> products = new ArrayList<>();
        for (IFarmableInfo info : farmableInfo) {
            products.addAll(info.getProducts());
        }

        soilGroups = splitIntoFourGroups(soils);
        germlingGroups = splitIntoFourGroups(germlings);
        productGroups = splitIntoFourGroups(products);
    }

    private static List<List<ItemStack>> splitIntoFourGroups(
            List<ItemStack> stacks) {
        List<List<ItemStack>> groups = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) {
            groups.add(new ArrayList<>());
        }

        for (int i = 0; i < stacks.size(); i++) {
            groups.get(i % 4).add(stacks.get(i));
        }

        return groups;
    }

    public ItemStack getTube() {
        return tube;
    }

    public ICircuit getCircuit() {
        return circuit;
    }

    public List<List<ItemStack>> getSoilGroups() {
        return soilGroups;
    }

    public List<List<ItemStack>> getGermlingGroups() {
        return germlingGroups;
    }

    public List<List<ItemStack>> getProductGroups() {
        return productGroups;
    }
}
