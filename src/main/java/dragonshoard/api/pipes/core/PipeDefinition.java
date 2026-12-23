package dragonshoard.api.pipes.core;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModLoadingContext;

public final class PipeDefinition {

    public final ResourceLocation identifier;
    public final IPipeCreator logicConstructor;
    public final IPipeLoader logicLoader;
    public final PipeFlowType flowType;
    public final String[] textures;

    @Deprecated
    public final int itemTextureTop;

    @Deprecated
    public final int itemTextureCenter;

    @Deprecated
    public final int itemTextureBottom;

    public final PipeFaceTex itemModelTop;
    public final PipeFaceTex itemModelCenter;
    public final PipeFaceTex itemModelBottom;

    public final boolean canBeColoured;

    private EnumPipeColourType colourType;

    public PipeDefinition(PipeDefinitionBuilder builder) {
        this.identifier = builder.identifier;
        this.textures = new String[builder.textureSuffixes.length];

        for (int i = 0; i < textures.length; i++) {
            textures[i] = builder.texturePrefix + builder.textureSuffixes[i];
        }

        this.logicConstructor = builder.logicConstructor;
        this.logicLoader = builder.logicLoader;
        this.flowType = builder.flowType;

        this.itemTextureTop = builder.itemTextureTop;
        this.itemTextureCenter = builder.itemTextureCenter;
        this.itemTextureBottom = builder.itemTextureBottom;

        this.itemModelTop = builder.itemModelTop;
        this.itemModelCenter = builder.itemModelCenter;
        this.itemModelBottom = builder.itemModelBottom;

        this.canBeColoured = builder.canBeColoured;
        this.colourType = builder.colourType;
    }

    @Nonnull
    public EnumPipeColourType getColourType() {
        if (colourType != null) {
            return colourType;
        }

        if (flowType.fallbackColourType != null) {
            return flowType.fallbackColourType;
        }

        return EnumPipeColourType.TRANSLUCENT;
    }

    public void setColourType(@Nullable EnumPipeColourType colourType) {
        this.colourType = colourType;
    }

    public static class PipeDefinitionBuilder {

        public ResourceLocation identifier;

        public String texturePrefix;

        public String[] textureSuffixes = {""};

        public IPipeCreator logicConstructor;
        public IPipeLoader logicLoader;
        public PipeFlowType flowType;

        @Deprecated
        public int itemTextureTop = 0;

        @Deprecated
        public int itemTextureCenter = 0;

        @Deprecated
        public int itemTextureBottom = 0;

        public PipeFaceTex itemModelTop = PipeFaceTex.get(0);
        public PipeFaceTex itemModelCenter = PipeFaceTex.get(0);
        public PipeFaceTex itemModelBottom = PipeFaceTex.get(0);

        public boolean canBeColoured;
        public EnumPipeColourType colourType;

        public PipeDefinitionBuilder() {
        }

        public PipeDefinitionBuilder(
                ResourceLocation identifier,
                IPipeCreator logicConstructor,
                IPipeLoader logicLoader,
                PipeFlowType flowType
        ) {
            this.identifier = identifier;
            this.logicConstructor = logicConstructor;
            this.logicLoader = logicLoader;
            this.flowType = flowType;
        }

        public PipeDefinitionBuilder idTexPrefix(String both) {
            return id(both).texPrefix(both);
        }

        public PipeDefinitionBuilder idTex(String both) {
            return id(both).tex(both);
        }

        private static String getActiveModId() {
            String modId = ModLoadingContext.get().getActiveNamespace();

            if (modId == null || modId.isEmpty()) {
                throw new IllegalStateException(
                        "Cannot interact with PipeDefinition outside of an actively scoped mod!"
                );
            }

            return modId;
        }

        public PipeDefinitionBuilder id(String post) {
            this.identifier = new ResourceLocation(getActiveModId(), post);
            return this;
        }

        public PipeDefinitionBuilder tex(String prefix, String... suffixes) {
            return texPrefix(prefix).texSuffixes(suffixes);
        }

        public PipeDefinitionBuilder texPrefix(String prefix) {
            return texPrefixDirect(getActiveModId() + ":pipes/" + prefix);
        }

        public PipeDefinitionBuilder texPrefixDirect(String prefix) {
            this.texturePrefix = prefix;
            return this;
        }

        public PipeDefinitionBuilder texSuffixes(String... suffixes) {
            if (suffixes == null || suffixes.length == 0) {
                this.textureSuffixes = new String[]{""};
            } else {
                this.textureSuffixes = suffixes;
            }

            return this;
        }

        public PipeDefinitionBuilder itemTex(int all) {
            this.itemModelBottom = PipeFaceTex.get(all);
            this.itemModelCenter = itemModelBottom;
            this.itemModelTop = itemModelBottom;

            this.itemTextureTop = all;
            this.itemTextureCenter = all;
            this.itemTextureBottom = all;

            return this;
        }

        public PipeDefinitionBuilder itemTex(int top, int center, int bottom) {
            this.itemModelBottom = PipeFaceTex.get(bottom);
            this.itemModelCenter = PipeFaceTex.get(center);
            this.itemModelTop = PipeFaceTex.get(top);

            this.itemTextureTop = top;
            this.itemTextureCenter = center;
            this.itemTextureBottom = bottom;

            return this;
        }

        public PipeDefinitionBuilder logic(
                IPipeCreator creator,
                IPipeLoader loader
        ) {
            this.logicConstructor = creator;
            this.logicLoader = loader;
            return this;
        }

        public PipeDefinitionBuilder disableColouring() {
            this.canBeColoured = false;
            return this;
        }

        public PipeDefinitionBuilder enableColouring(
                EnumPipeColourType type
        ) {
            this.canBeColoured = true;
            this.colourType = type;
            return this;
        }

        public PipeDefinitionBuilder enableColouring() {
            return enableColouring(null);
        }

        public PipeDefinitionBuilder enableTranslucentColouring() {
            return enableColouring(EnumPipeColourType.TRANSLUCENT);
        }

        public PipeDefinitionBuilder enableBorderColouring() {
            return enableColouring(EnumPipeColourType.BORDER_OUTER);
        }

        public PipeDefinitionBuilder enableInnerBorderColouring() {
            return enableColouring(EnumPipeColourType.BORDER_INNER);
        }

        public PipeDefinitionBuilder enableCustomColouring() {
            return enableColouring(EnumPipeColourType.CUSTOM);
        }

        public PipeDefinitionBuilder flowItem() {
            return flow(PipeApi.flowItems);
        }

        public PipeDefinitionBuilder flowFluid() {
            return flow(PipeApi.flowFluids);
        }

        public PipeDefinitionBuilder flowPower() {
            return flow(PipeApi.flowPower);
        }

        public PipeDefinitionBuilder flow(PipeFlowType flow) {
            this.flowType = flow;
            return this;
        }

        public PipeDefinition define() {
            PipeDefinition definition = new PipeDefinition(this);
            PipeApi.pipeRegistry.registerPipe(definition);
            return definition;
        }
    }

    @FunctionalInterface
    public interface IPipeLoader {
        PipeBehaviour loadBehaviour(IPipe pipe, CompoundTag nbt);
    }

    @FunctionalInterface
    public interface IPipeCreator {
        PipeBehaviour createBehaviour(IPipe pipe);
    }
}