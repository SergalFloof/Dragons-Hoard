
package dragonshoard.arboretum.sorting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.ILocatable;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IFilterData;
import dragonshoard.arboretum.api.genetics.IFilterLogic;
import dragonshoard.arboretum.api.genetics.IFilterRuleType;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.ISpeciesType;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.sorting.network.packets.PacketFilterChangeGenome;
import dragonshoard.arboretum.sorting.network.packets.PacketFilterChangeRule;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public class FilterLogic implements IFilterLogic {

    private final ILocatable locatable;
    private final INetworkHandler networkHandler;

    private final IFilterRuleType[] filterRules = new IFilterRuleType[6];
    private final AlleleFilter[][] genomeFilter = new AlleleFilter[6][3];

    public FilterLogic(ILocatable locatable, INetworkHandler networkHandler) {
        this.locatable = locatable;
        this.networkHandler = networkHandler;

        for (int i = 0; i < filterRules.length; i++) {
            filterRules[i] = AlleleManager.filterRegistry.getDefaultRule();
        }
    }

    @Override
    public INetworkHandler getNetworkHandler() {
        return networkHandler;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag data) {
        for (int i = 0; i < filterRules.length; i++) {
            data.putString("TypeFilter" + i, filterRules[i].getUID());
        }

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 3; j++) {
                AlleleFilter filter = genomeFilter[i][j];

                if (filter == null) {
                    continue;
                }

                if (filter.activeAllele != null) {
                    data.putString(
                            "GenomeFilterS" + i + "-" + j + "-" + 0,
                            filter.activeAllele.getUID()
                    );
                }

                if (filter.inactiveAllele != null) {
                    data.putString(
                            "GenomeFilterS" + i + "-" + j + "-" + 1,
                            filter.inactiveAllele.getUID()
                    );
                }
            }
        }

        return data;
    }

    @Override
    public void readFromNBT(CompoundTag data) {
        for (int i = 0; i < filterRules.length; i++) {
            filterRules[i] = AlleleManager.filterRegistry.getRuleOrDefault(
                    data.getString("TypeFilter" + i)
            );
        }

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 3; j++) {
                AlleleFilter filter = new AlleleFilter();

                String activeKey = "GenomeFilterS" + i + "-" + j + "-" + 0;
                String inactiveKey = "GenomeFilterS" + i + "-" + j + "-" + 1;

                if (data.contains(activeKey)) {
                    filter.activeAllele = AlleleManager.alleleRegistry.getAllele(
                            data.getString(activeKey)
                    );
                }

                if (data.contains(inactiveKey)) {
                    filter.inactiveAllele = AlleleManager.alleleRegistry.getAllele(
                            data.getString(inactiveKey)
                    );
                }

                genomeFilter[i][j] = filter;
            }
        }
    }

    @Override
    public void writeGuiData(FriendlyByteBuf data) {
        for (IFilterRuleType filterRule : filterRules) {
            data.writeShort(AlleleManager.filterRegistry.getId(filterRule));
        }

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 3; j++) {
                AlleleFilter filter = genomeFilter[i][j];

                if (filter == null) {
                    data.writeBoolean(false);
                    data.writeBoolean(false);
                    continue;
                }

                if (filter.activeAllele != null) {
                    data.writeBoolean(true);
                    data.writeUtf(filter.activeAllele.getUID());
                } else {
                    data.writeBoolean(false);
                }

                if (filter.inactiveAllele != null) {
                    data.writeBoolean(true);
                    data.writeUtf(filter.inactiveAllele.getUID());
                } else {
                    data.writeBoolean(false);
                }
            }
        }
    }

    @Override
    public void readGuiData(FriendlyByteBuf data) {
        for (int i = 0; i < filterRules.length; i++) {
            filterRules[i] = AlleleManager.filterRegistry.getRule(data.readShort());
        }

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 3; j++) {
                AlleleFilter filter = new AlleleFilter();

                if (data.readBoolean()) {
                    filter.activeAllele = AlleleManager.alleleRegistry.getAllele(
                            data.readUtf(1024)
                    );
                }

                if (data.readBoolean()) {
                    filter.inactiveAllele = AlleleManager.alleleRegistry.getAllele(
                            data.readUtf(1024)
                    );
                }

                genomeFilter[i][j] = filter;
            }
        }
    }

    @Override
    public Collection<Direction> getValidDirections(
            ItemStack itemStack,
            Direction from) {

        ISpeciesRoot root =
                AlleleManager.alleleRegistry.getSpeciesRoot(itemStack);

        IIndividual individual = null;
        ISpeciesType type = null;

        if (root != null) {
            individual = root.getMember(itemStack);
            type = root.getType(itemStack);
        }

        IFilterData filterData = new FilterData(root, individual, type);
        List<Direction> validDirections = new ArrayList<>();

        for (Direction facing : Direction.values()) {
            if (facing == from) {
                continue;
            }

            if (isValid(facing, itemStack, filterData)) {
                validDirections.add(facing);
            }
        }

        return validDirections;
    }

    @Override
    public boolean isValid(ItemStack itemStack, Direction facing) {
        ISpeciesRoot root =
                AlleleManager.alleleRegistry.getSpeciesRoot(itemStack);

        IIndividual individual = null;
        ISpeciesType type = null;

        if (root != null) {
            individual = root.getMember(itemStack);
            type = root.getType(itemStack);
        }

        return isValid(
                facing,
                itemStack,
                new FilterData(root, individual, type)
        );
    }

    @Override
    public boolean isValid(
            Direction facing,
            ItemStack itemStack,
            IFilterData filterData) {

        IFilterRuleType rule = getRule(facing);

        if (rule == DefaultFilterRuleType.CLOSED) {
            return false;
        }

        if (rule == DefaultFilterRuleType.ITEM && !filterData.isPresent()) {
            return true;
        }

        String requiredRoot = rule.getRootUID();

        if (requiredRoot != null
                && (!filterData.isPresent()
                || !filterData.getRoot().getUID().equals(requiredRoot))) {
            return false;
        }

        if (rule == DefaultFilterRuleType.ANYTHING
                || rule.isValid(itemStack, filterData)) {

            if (filterData.isPresent()) {
                IIndividual individual = filterData.getIndividual();
                IGenome genome = individual.getGenome();

                IAllele active = genome.getPrimary();
                IAllele inactive = genome.getSecondary();

                return isValidAllelePair(
                        facing,
                        active.getUID(),
                        inactive.getUID()
                );
            }

            return true;
        }

        return false;
    }

    @Override
    public boolean isValidAllelePair(
            Direction orientation,
            String activeUID,
            String inactiveUID) {

        AlleleFilter[] directionFilters =
                genomeFilter[orientation.ordinal()];

        if (directionFilters == null) {
            return true;
        }

        boolean foundFilter = false;

        for (int i = 0; i < 3; i++) {
            AlleleFilter filter = directionFilters[i];

            if (filter != null && !filter.isEmpty()) {
                foundFilter = true;

                if (filter.isValid(activeUID, inactiveUID)) {
                    return true;
                }
            }
        }

        return !foundFilter;
    }

    @Override
    public IFilterRuleType getRule(Direction facing) {
        return filterRules[facing.ordinal()];
    }

    @Override
    public boolean setRule(Direction facing, IFilterRuleType rule) {
        if (filterRules[facing.ordinal()] != rule) {
            filterRules[facing.ordinal()] = rule;
            return true;
        }

        return false;
    }

    @Nullable
    public AlleleFilter getGenomeFilter(Direction facing, int index) {
        return genomeFilter[facing.ordinal()][index];
    }

    @Override
    @Nullable
    public IAllele getGenomeFilter(
            Direction facing,
            int index,
            boolean active) {

        AlleleFilter filter = getGenomeFilter(facing, index);

        if (filter == null) {
            return null;
        }

        return active ? filter.activeAllele : filter.inactiveAllele;
    }

    @Override
    public boolean setGenomeFilter(
            Direction facing,
            int index,
            boolean active,
            @Nullable IAllele allele) {

        AlleleFilter filter = genomeFilter[facing.ordinal()][index];

        if (filter == null) {
            filter = genomeFilter[facing.ordinal()][index] = new AlleleFilter();
        }

        boolean changed;

        if (active) {
            changed = filter.activeAllele != allele;
            filter.activeAllele = allele;
        } else {
            changed = filter.inactiveAllele != allele;
            filter.inactiveAllele = allele;
        }

        return changed;
    }

    @Override
    public void sendToServer(
            Direction facing,
            int index,
            boolean active,
            @Nullable IAllele allele) {

        NetworkUtil.sendToServer(
                new PacketFilterChangeGenome(
                        locatable.getCoordinates(),
                        facing,
                        (short) index,
                        active,
                        allele
                )
        );
    }

    @Override
    public void sendToServer(Direction facing, IFilterRuleType rule) {
        NetworkUtil.sendToServer(
                new PacketFilterChangeRule(
                        locatable.getCoordinates(),
                        facing,
                        rule
                )
        );
    }
}
