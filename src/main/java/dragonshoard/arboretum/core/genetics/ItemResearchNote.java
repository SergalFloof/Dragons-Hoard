
package dragonshoard.arboretum.core.genetics;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.genetics.mutations.EnumMutateChance;
import dragonshoard.arboretum.core.items.ItemForestry;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.core.utils.PlayerUtil;
import dragonshoard.core.util.CorePlayerUtil;
import dragonshoard.core.util.Translator;

public class ItemResearchNote extends ItemForestry {

    public enum EnumNoteType {
        NONE,
        MUTATION,
        SPECIES;

        public static final EnumNoteType[] VALUES = values();

        @Nullable
        private static IMutation getEncodedMutation(
                ISpeciesRoot root,
                CompoundTag compound
        ) {
            IAllele allele0 = AlleleManager.alleleRegistry.getAllele(
                    compound.getString("AL0")
            );
            IAllele allele1 = AlleleManager.alleleRegistry.getAllele(
                    compound.getString("AL1")
            );

            if (allele0 == null || allele1 == null) {
                return null;
            }

            IAllele result = null;

            if (compound.contains("RST")) {
                result = AlleleManager.alleleRegistry.getAllele(
                        compound.getString("RST")
                );
            }

            for (IMutation mutation : root.getCombinations(allele0)) {
                if (mutation.isPartner(allele1)) {
                    if (result == null
                            || mutation.getTemplate()[0].getUID()
                                    .equals(result.getUID())) {
                        return mutation;
                    }
                }
            }

            return null;
        }

        public List<String> getTooltip(CompoundTag compound) {
            List<String> tooltips = new ArrayList<>();

            if (this == NONE) {
                return tooltips;
            }

            if (this == MUTATION) {
                ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(
                        compound.getString("ROT")
                );

                if (root == null) {
                    return tooltips;
                }

                IMutation encoded = getEncodedMutation(root, compound);

                if (encoded == null) {
                    return tooltips;
                }

                String species1 = encoded.getAllele0().getAlleleName();
                String species2 = encoded.getAllele1().getAlleleName();

                String mutationChanceKey = EnumMutateChance
                        .rateChance(encoded.getBaseChance())
                        .toString()
                        .toLowerCase(Locale.ENGLISH);

                String mutationChance = Translator.translateToLocal(
                        "for.researchNote.chance." + mutationChanceKey
                );

                String speciesResult = encoded.getTemplate()[
                        root.getSpeciesChromosomeType().ordinal()
                ].getAlleleName();

                tooltips.add(Translator.translateToLocal(
                        "for.researchNote.discovery.0"
                ));

                tooltips.add(
                        Translator.translateToLocal(
                                "for.researchNote.discovery.1"
                        )
                        .replace("%SPEC1", species1)
                        .replace("%SPEC2", species2)
                );

                tooltips.add(Translator.translateToLocalFormatted(
                        "for.researchNote.discovery.2",
                        mutationChance
                ));

                tooltips.add(Translator.translateToLocalFormatted(
                        "for.researchNote.discovery.3",
                        speciesResult
                ));

                for (String line : encoded.getSpecialConditions()) {
                    tooltips.add(ChatFormatting.GOLD + line);
                }
            } else if (this == SPECIES) {
                IAllele allele = AlleleManager.alleleRegistry.getAllele(
                        compound.getString("AL0")
                );

                if (!(allele instanceof IAlleleSpecies species)) {
                    return tooltips;
                }

                ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(
                        compound.getString("ROT")
                );

                if (root == null) {
                    return tooltips;
                }

                tooltips.add("researchNote.discovered.0");

                tooltips.add(Translator.translateToLocalFormatted(
                        "for.researchNote.discovered.1",
                        species.getAlleleName(),
                        species.getBinomial()
                ));
            }

            return tooltips;
        }

        public boolean registerResults(
                Level world,
                Player player,
                CompoundTag compound
        ) {
            if (this != MUTATION) {
                return false;
            }

            ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(
                    compound.getString("ROT")
            );

            if (root == null) {
                return false;
            }

            IMutation encoded = getEncodedMutation(root, compound);

            if (encoded == null) {
                return false;
            }

            IBreedingTracker tracker = encoded.getRoot().getBreedingTracker(
                    world,
                    player.getGameProfile()
            );

            if (tracker.isResearched(encoded)) {
                player.sendSystemMessage(Component.translatable(
                        "for.chat.cannotmemorizeagain"
                ));
                return false;
            }

            IAlleleSpecies species0 = encoded.getAllele0();
            IAlleleSpecies species1 = encoded.getAllele1();

            IAlleleSpecies speciesResult = (IAlleleSpecies) encoded.getTemplate()[
                    root.getSpeciesChromosomeType().ordinal()
            ];

            tracker.registerSpecies(species0);
            tracker.registerSpecies(species1);
            tracker.registerSpecies(speciesResult);

            tracker.researchMutation(encoded);

            player.sendSystemMessage(Component.translatable(
                    "for.chat.memorizednote"
            ));

            Component text0 = Component.translatable(
                    species0.getUnlocalizedName()
            ).withStyle(ChatFormatting.GRAY);

            Component text1 = Component.translatable(
                    species1.getUnlocalizedName()
            ).withStyle(ChatFormatting.GRAY);

            Component textResult = Component.translatable(
                    speciesResult.getUnlocalizedName()
            ).withStyle(ChatFormatting.GREEN);

            player.sendSystemMessage(Component.translatable(
                    "for.chat.memorizednote2",
                    text0,
                    text1,
                    textResult
            ));

            return true;
        }

        public static ResearchNote createMutationNote(
                GameProfile researcher,
                IMutation mutation
        ) {
            CompoundTag compound = new CompoundTag();

            compound.putString("ROT", mutation.getRoot().getUID());
            compound.putString("AL0", mutation.getAllele0().getUID());
            compound.putString("AL1", mutation.getAllele1().getUID());
            compound.putString("RST", mutation.getTemplate()[0].getUID());

            return new ResearchNote(researcher, MUTATION, compound);
        }

        public static ItemStack createMutationNoteStack(
                ItemResearchNote item,
                GameProfile researcher,
                IMutation mutation
        ) {
            ResearchNote note = createMutationNote(researcher, mutation);
            CompoundTag compound = note.writeToNBT(new CompoundTag());

            ItemStack created = new ItemStack(item);
            created.setTag(compound);

            return created;
        }

        public static ResearchNote createSpeciesNote(
                GameProfile researcher,
                IAlleleSpecies species
        ) {
            CompoundTag compound = new CompoundTag();

            compound.putString("ROT", species.getRoot().getUID());
            compound.putString("AL0", species.getUID());

            return new ResearchNote(researcher, SPECIES, compound);
        }

        public static ItemStack createSpeciesNoteStack(
                ItemResearchNote item,
                GameProfile researcher,
                IAlleleSpecies species
        ) {
            ResearchNote note = createSpeciesNote(researcher, species);
            CompoundTag compound = note.writeToNBT(new CompoundTag());

            ItemStack created = new ItemStack(item);
            created.setTag(compound);

            return created;
        }
    }

    public static class ResearchNote {

        @Nullable
        private final GameProfile researcher;

        private final EnumNoteType type;
        private final CompoundTag inner;

        public ResearchNote(
                @Nullable GameProfile researcher,
                EnumNoteType type,
                CompoundTag inner
        ) {
            this.researcher = researcher;
            this.type = type;
            this.inner = inner.copy();
        }

        public ResearchNote(@Nullable CompoundTag compound) {
            if (compound != null) {
                if (compound.contains("res", Tag.TAG_COMPOUND)) {
                    this.researcher = CorePlayerUtil.readGameProfileFromNBT(
                            compound.getCompound("res")
                    );
                } else {
                    this.researcher = null;
                }

                int typeId = Byte.toUnsignedInt(compound.getByte("TYP"));

                this.type = typeId < EnumNoteType.VALUES.length
                        ? EnumNoteType.VALUES[typeId]
                        : EnumNoteType.NONE;

                this.inner = compound.getCompound("INN").copy();
            } else {
                this.type = EnumNoteType.NONE;
                this.researcher = null;
                this.inner = new CompoundTag();
            }
        }

        public CompoundTag writeToNBT(CompoundTag compound) {
            if (researcher != null) {
                CompoundTag researcherTag = new CompoundTag();
                CorePlayerUtil.writeGameProfile(researcherTag, researcher);
                compound.put("res", researcherTag);
            }

            compound.putByte("TYP", (byte) type.ordinal());
            compound.put("INN", inner.copy());

            return compound;
        }

        public void addTooltip(List<Component> tooltip) {
            List<String> tooltips = type.getTooltip(inner);

            if (tooltips.isEmpty()) {
                tooltip.add(Component.literal(
                        ChatFormatting.ITALIC.toString()
                                + ChatFormatting.RED
                                + Translator.translateToLocal(
                                        "for.researchNote.error.0"
                                )
                ));

                tooltip.add(Component.literal(
                        Translator.translateToLocal(
                                "for.researchNote.error.1"
                        )
                ));

                return;
            }

            for (String line : tooltips) {
                tooltip.add(Component.literal(line));
            }
        }

        public boolean registerResults(Level world, Player player) {
            return type.registerResults(world, player, inner);
        }
    }

    public ItemResearchNote() {
        super();
    }

    @Override
    public Component getName(ItemStack itemStack) {
        ResearchNote note = new ResearchNote(itemStack.getTag());

        String researcherName = note.researcher == null
                ? "Sengir"
                : note.researcher.getName();

        return Component.translatable(
                getDescriptionId(itemStack) + ".name",
                researcherName
        );
    }

    @Override
    public void appendHoverText(
            ItemStack itemStack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(itemStack, level, tooltip, flag);

        ResearchNote note = new ResearchNote(itemStack.getTag());
        note.addTooltip(tooltip);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level world,
            Player player,
            InteractionHand hand
    ) {
        ItemStack heldItem = player.getItemInHand(hand);

        if (world.isClientSide) {
            return InteractionResultHolder.pass(heldItem);
        }

        ResearchNote note = new ResearchNote(heldItem.getTag());

        if (note.registerResults(world, player)) {
            heldItem.shrink(1);
            NetworkUtil.inventoryChangeNotify(player);
        }

        return InteractionResultHolder.success(heldItem);
    }
}
