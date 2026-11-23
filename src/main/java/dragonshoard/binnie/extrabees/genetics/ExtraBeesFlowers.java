
package dragonshoard.binnie.extrabees.genetics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.apiculture.FlowerManager;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAlleleFlowers;
import dragonshoard.forestry.api.genetics.ICheckPollinatable;
import dragonshoard.forestry.api.genetics.IFlowerProvider;
import dragonshoard.forestry.api.genetics.IFlowerRegistry;
import dragonshoard.forestry.api.genetics.IFruitBearer;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public enum ExtraBeesFlowers implements IFlowerProvider, IAlleleFlowers {

    WATER,
    SUGAR,
    ROCK,
    BOOK,
    DEAD,
    REDSTONE,
    WOOD,
    LEAVES,
    SAPLING,
    FRUIT,
    MYSTICAL;

    private final boolean dominant;

    ExtraBeesFlowers() {
        this.dominant = true;
    }

    public static void doInit() {
        for (ExtraBeesFlowers flower : values()) {
            flower.register();
        }
    }

    @Override
    public String getUID() {
        return "extrabees.flower."
                + this.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean isDominant() {
        return this.dominant;
    }

    @Override
    public IFlowerProvider getProvider() {
        return this;
    }

    @Override
    public String getDescription() {
        return Translator.translateToLocal(
                "extrabees.flowers."
                        + this.name().toLowerCase(Locale.ROOT)
                        + ".name"
        );
    }

    public void register() {
        IFlowerRegistry flowerRegistry = FlowerManager.flowerRegistry;

        for (Block block : getAcceptableBlocks()) {
            flowerRegistry.registerAcceptableFlower(block, getUID());
        }

        switch (this) {
            case ROCK:
                flowerRegistry.registerAcceptableFlowerRule(
                        (state, level, pos, flowerType) ->
                                state.is(BlockTags.BASE_STONE_OVERWORLD),
                        getUID()
                );
                break;

            case LEAVES:
                flowerRegistry.registerAcceptableFlowerRule(
                        (state, level, pos, flowerType) ->
                                state.is(BlockTags.LEAVES),
                        getUID()
                );
                break;

            case WOOD:
                flowerRegistry.registerAcceptableFlowerRule(
                        (state, level, pos, flowerType) ->
                                state.is(BlockTags.LOGS),
                        getUID()
                );
                break;

            default:
                break;
        }

        AlleleManager.alleleRegistry.registerAllele(
                this,
                EnumBeeChromosome.FLOWER_PROVIDER
        );
    }

    public List<Block> getAcceptableBlocks() {
        switch (this) {
            case WATER:
                return Collections.singletonList(Blocks.LILY_PAD);

            case SUGAR:
                return Collections.singletonList(Blocks.SUGAR_CANE);

            case ROCK:
                return List.of(
                        Blocks.COBBLESTONE,
                        Blocks.STONE
                );

            case BOOK:
                return Collections.singletonList(Blocks.BOOKSHELF);

            case REDSTONE:
                return List.of(
                        Blocks.REDSTONE_TORCH,
                        Blocks.REDSTONE_BLOCK,
                        Blocks.REDSTONE_ORE,
                        Blocks.DEEPSLATE_REDSTONE_ORE
                );

            case DEAD:
                return Collections.singletonList(Blocks.DEAD_BUSH);

            case FRUIT:
                // Previously referenced Items.APPLE.
                return Collections.emptyList();

            case SAPLING: {
                List<Block> saplingBlocks = new ArrayList<>();

                for (var holder : BuiltInRegistries.BLOCK.getTagOrEmpty(BlockTags.SAPLINGS)) {
                    saplingBlocks.add(holder.value());
                }

                return saplingBlocks;
            }

            case MYSTICAL:
                // Botania support has been removed.
                return Collections.emptyList();

            default:
                return Collections.emptyList();
        }
    }

    public boolean isAcceptedFlower(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();

        switch (this) {
            case WATER:
                return block == Blocks.LILY_PAD;

            case ROCK:
                return state.is(BlockTags.BASE_STONE_OVERWORLD);

            case SUGAR:
                return block == Blocks.SUGAR_CANE;

            case BOOK:
                return block == Blocks.BOOKSHELF;

            case REDSTONE:
                return block == Blocks.REDSTONE_TORCH
                        || block == Blocks.REDSTONE_BLOCK
                        || block == Blocks.REDSTONE_ORE
                        || block == Blocks.DEEPSLATE_REDSTONE_ORE;

            case DEAD:
                return block == Blocks.DEAD_BUSH;

            case WOOD:
                return state.is(BlockTags.LOGS);

            case FRUIT:
                return level.getBlockEntity(pos) instanceof IFruitBearer;

            case LEAVES:
                return state.is(BlockTags.LEAVES);

            case SAPLING:
                return state.is(BlockTags.SAPLINGS);

            case MYSTICAL:
                // No external flower provider is used.
                return false;

            default:
                return false;
        }
    }

    @Override
    public String getName() {
        return getDescription();
    }

    @Override
    public String getUnlocalizedName() {
        return getUID();
    }

    @Override
    public String getFlowerType() {
        return getUID();
    }

    @Override
    public boolean isAcceptedPollinatable(
            Level level,
            ICheckPollinatable pollinatable
    ) {
        return !"Nether".equalsIgnoreCase(pollinatable.getPlantType());
    }

    @Override
    public NonNullList<ItemStack> affectProducts(
            Level level,
            IIndividual individual,
            BlockPos pos,
            NonNullList<ItemStack> products
    ) {
        // No special product generation is needed without Botania.
        return products;
    }
}
