package dragonshoard.misc.chunkloader;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.level.ChunkPos;

public enum Shape {

    SQUARE("gui.dimanchor.shape.square") {
        @Override
        public String getAreaString(int radius) {
            return (radius * 2 + 1) + "x" + (radius * 2 + 1);
        }

        @Override
        public int getNumChunks(int radius) {
            int diameter = radius * 2 + 1;
            return diameter * diameter;
        }

        @Override
        public List<ChunkPos> getLoadedChunks(int cx, int cz, int radius) {
            List<ChunkPos> chunks = new ArrayList<>();

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    chunks.add(new ChunkPos(cx + dx, cz + dz));
                }
            }

            return chunks;
        }
    },

    LINE_X("gui.dimanchor.shape.lineX") {
        @Override
        public String getAreaString(int radius) {
            return (radius * 2 + 1) + "x1";
        }

        @Override
        public int getNumChunks(int radius) {
            return radius * 2 + 1;
        }

        @Override
        public List<ChunkPos> getLoadedChunks(int cx, int cz, int radius) {
            List<ChunkPos> chunks = new ArrayList<>();

            for (int dx = -radius; dx <= radius; dx++) {
                chunks.add(new ChunkPos(cx + dx, cz));
            }

            return chunks;
        }
    },

    LINE_Z("gui.dimanchor.shape.lineZ") {
        @Override
        public String getAreaString(int radius) {
            return "1x" + (radius * 2 + 1);
        }

        @Override
        public int getNumChunks(int radius) {
            return radius * 2 + 1;
        }

        @Override
        public List<ChunkPos> getLoadedChunks(int cx, int cz, int radius) {
            List<ChunkPos> chunks = new ArrayList<>();

            for (int dz = -radius; dz <= radius; dz++) {
                chunks.add(new ChunkPos(cx, cz + dz));
            }

            return chunks;
        }
    };

    public abstract String getAreaString(int radius);

    public abstract int getNumChunks(int radius);

    public abstract List<ChunkPos> getLoadedChunks(
            int cx,
            int cz,
            int radius
    );

    private final String translationKey;

    Shape(String translationKey) {
        this.translationKey = translationKey;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public static final Shape[] VALUES = values();
}