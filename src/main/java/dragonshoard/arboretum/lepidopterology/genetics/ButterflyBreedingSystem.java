
package dragonshoard.arboretum.lepidopterology.genetics;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.api.core.genetics.IFieldKitPlugin;
import dragonshoard.arboretum.api.core.gui.IPoint;
import dragonshoard.arboretum.api.core.gui.ITexture;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleInteger;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.ISpeciesType;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.arboretum.api.lepidopterology.EnumFlutterType;
import dragonshoard.arboretum.api.lepidopterology.ILepidopteristTracker;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.BreedingSystem;
import dragonshoard.arboretum.core.genetics.ForestryAllele;
import dragonshoard.arboretum.core.genetics.Tolerance;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.resource.textures.StandardTexture;
import dragonshoard.arboretum.core.render.ForestryResourceManager;
import dragonshoard.arboretum.core.texture.ForestryCoreTexture;
import dragonshoard.core.util.Translator;

public class ButterflyBreedingSystem extends BreedingSystem {

    public ButterflyBreedingSystem() {
        this.iconUndiscovered =
                ForestryResourceManager.getInstance().getItemSprite(
                        Constants.ASSETS,
                        "icon/undiscovered_moth"
                );

        this.iconDiscovered =
                ForestryResourceManager.getInstance().getItemSprite(
                        Constants.ASSETS,
                        "icon/discovered_moth"
                );
    }

    @Override
    public float getChance(
            IMutation mutation,
            Player player,
            IAlleleSpecies firstSpecies,
            IAlleleSpecies secondSpecies
    ) {
        // Preserve the previous lepidopterology breeding-system behavior.
        // Actual nursery mutation chances are calculated by ButterflyMutation.
        return 0.0F;
    }

    @Override
    public ISpeciesRoot getSpeciesRoot() {
        return ButterflyManager.butterflyRoot;
    }

    @Override
    public int getColour() {
        return 62194;
    }

    @Override
    public Class<? extends IBreedingTracker> getTrackerClass() {
        return ILepidopteristTracker.class;
    }

    @Override
    public String getAlleleName(
            IChromosomeType chromosome,
            IAllele allele
    ) {
        if (chromosome == EnumButterflyChromosome.METABOLISM) {
            int metabolism = ((IAlleleInteger) allele).getValue();

            if (metabolism >= 19) {
                return Translator.translateToLocal(
                        "for.butterflies.allele.metabolism.highest"
                );
            }
            if (metabolism >= 16) {
                return Translator.translateToLocal(
                        "for.butterflies.allele.metabolism.higher"
                );
            }
            if (metabolism >= 13) {
                return Translator.translateToLocal(
                        "for.butterflies.allele.metabolism.high"
                );
            }
            if (metabolism >= 10) {
                return Translator.translateToLocal(
                        "for.butterflies.allele.metabolism.normal"
                );
            }
            if (metabolism >= 7) {
                return Translator.translateToLocal(
                        "for.butterflies.allele.metabolism.slow"
                );
            }
            if (metabolism >= 4) {
                return Translator.translateToLocal(
                        "for.butterflies.allele.metabolism.slower"
                );
            }

            return Translator.translateToLocal(
                    "for.butterflies.allele.metabolism.slowest"
            );
        }

        if (chromosome == EnumButterflyChromosome.FERTILITY) {
            return ((IAlleleInteger) allele).getValue() + "x";
        }

        return super.getAlleleName(chromosome, allele);
    }

    @Override
    public boolean isDNAManipulable(ItemStack member) {
        ISpeciesType type = this.getSpeciesRoot().getType(member);
        return type != null && isDNAManipulable(type);
    }

    @Override
    public boolean isDNAManipulable(ISpeciesType type) {
        return type == EnumFlutterType.SERUM;
    }

    @Override
    public ISpeciesType[] getActiveTypes() {
        return new ISpeciesType[] {
                EnumFlutterType.BUTTERFLY,
                EnumFlutterType.CATERPILLAR,
                EnumFlutterType.SERUM
        };
    }

    @Override
    public void addExtraAlleles(
            IChromosomeType chromosome,
            TreeSet<IAllele> alleles
    ) {
        switch ((EnumButterflyChromosome) chromosome) {
            case FERTILITY:
            case METABOLISM:
                for (ForestryAllele.Int allele : ForestryAllele.Int.values()) {
                    alleles.add(allele.getAllele());
                }
                break;

            case LIFESPAN:
                for (ForestryAllele.Lifespan allele :
                        ForestryAllele.Lifespan.values()) {
                    alleles.add(allele.getAllele());
                }
                break;

            case TOLERANT_FLYER:
            case FIRE_RESIST:
            case NOCTURNAL:
                for (ForestryAllele.Bool allele :
                        ForestryAllele.Bool.values()) {
                    alleles.add(allele.getAllele());
                }
                break;

            case SIZE:
                for (ForestryAllele.Size allele :
                        ForestryAllele.Size.values()) {
                    alleles.add(allele.getAllele());
                }
                break;

            case SPEED:
                for (ForestryAllele.Speed allele :
                        ForestryAllele.Speed.values()) {
                    alleles.add(allele.getAllele());
                }
                break;

            case HUMIDITY_TOLERANCE:
            case TEMPERATURE_TOLERANCE:
                for (Tolerance tolerance : Tolerance.values()) {
                    alleles.add(tolerance.getAllele());
                }
                break;
        }
    }

    @Override
    public IFieldKitPlugin getFieldKitPlugin() {
        return new FieldKitPlugin();
    }

    private static class FieldKitPlugin implements IFieldKitPlugin {

        @Override
        public Map<IChromosomeType, IPoint> getChromosomePickerPositions() {
            Map<IChromosomeType, IPoint> positions = new HashMap<>();

            positions.put(EnumButterflyChromosome.SPECIES, new Point(40, 40));
            positions.put(EnumButterflyChromosome.SIZE, new Point(63, 32));
            positions.put(EnumButterflyChromosome.SPEED, new Point(32, 63));
            positions.put(EnumButterflyChromosome.LIFESPAN, new Point(11, 27));
            positions.put(EnumButterflyChromosome.METABOLISM, new Point(16, 12));
            positions.put(EnumButterflyChromosome.FERTILITY, new Point(17, 63));
            positions.put(EnumButterflyChromosome.TEMPERATURE_TOLERANCE, new Point(34, 12));
            positions.put(EnumButterflyChromosome.HUMIDITY_TOLERANCE, new Point(22, 46));
            positions.put(EnumButterflyChromosome.NOCTURNAL, new Point(53, 26));
            positions.put(EnumButterflyChromosome.TOLERANT_FLYER, new Point(71, 53));
            positions.put(EnumButterflyChromosome.FIRE_RESIST, new Point(78, 12));
            positions.put(EnumButterflyChromosome.FLOWER_PROVIDER, new Point(55, 55));
            positions.put(EnumButterflyChromosome.EFFECT, new Point(27, 31));
            positions.put(EnumButterflyChromosome.COCOON, new Point(87, 45));

            return positions;
        }

        @Override
        public ITexture getTypeTexture() {
            return new StandardTexture(
                    96,
                    96,
                    96,
                    96,
                    ForestryCoreTexture.GUI_BREEDING
            );
        }
    }
}
