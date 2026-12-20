
package dragonshoard.arboretum.core.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ParticleHelper {

    @OnlyIn(Dist.CLIENT)
    public static boolean addBlockHitEffects(
            ClientLevel level,
            BlockPos pos,
            Direction side,
            Callback callback
    ) {
        BlockState state = level.getBlockState(pos);

        if (state.getRenderShape() != RenderShape.INVISIBLE) {
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();

            float offset = 0.1F;
            AABB bounds = state.getShape(level, pos).bounds();

            double px = x + level.random.nextDouble()
                    * (bounds.maxX - bounds.minX - offset * 2.0F)
                    + offset + bounds.minX;

            double py = y + level.random.nextDouble()
                    * (bounds.maxY - bounds.minY - offset * 2.0F)
                    + offset + bounds.minY;

            double pz = z + level.random.nextDouble()
                    * (bounds.maxZ - bounds.minZ - offset * 2.0F)
                    + offset + bounds.minZ;

            switch (side) {
                case DOWN -> py = y + bounds.minY - offset;
                case UP -> py = y + bounds.maxY + offset;
                case NORTH -> pz = z + bounds.minZ - offset;
                case SOUTH -> pz = z + bounds.maxZ + offset;
                case WEST -> px = x + bounds.minX - offset;
                case EAST -> px = x + bounds.maxX + offset;
            }

            ForestryTerrainParticle particle = new ForestryTerrainParticle(
                    level,
                    px,
                    py,
                    pz,
                    0.0D,
                    0.0D,
                    0.0D,
                    state,
                    pos
            );

            callback.addHitEffects(particle, level, pos, state);

            particle.scale(0.6F);
            Minecraft.getInstance().particleEngine.add(particle);
        }

        return true;
    }

    /**
     * Spawns particles for when a block is destroyed.
     * The supplied position is not guaranteed to contain the block,
     * so the block identity is checked before spawning particles.
     *
     * @return True to prevent vanilla break particles from spawning.
     */
    @OnlyIn(Dist.CLIENT)
    public static boolean addDestroyEffects(
            ClientLevel level,
            Block block,
            BlockState state,
            BlockPos pos,
            Callback callback
    ) {
        if (block != state.getBlock()) {
            return false;
        }

        int iterations = 4;

        for (int i = 0; i < iterations; ++i) {
            for (int j = 0; j < iterations; ++j) {
                for (int k = 0; k < iterations; ++k) {
                    double px = pos.getX() + (i + 0.5D) / iterations;
                    double py = pos.getY() + (j + 0.5D) / iterations;
                    double pz = pos.getZ() + (k + 0.5D) / iterations;

                    ForestryTerrainParticle particle = new ForestryTerrainParticle(
                            level,
                            px,
                            py,
                            pz,
                            px - pos.getX() - 0.5D,
                            py - pos.getY() - 0.5D,
                            pz - pos.getZ() - 0.5D,
                            state,
                            pos
                    );

                    callback.addDestroyEffects(particle, level, pos, state);

                    Minecraft.getInstance().particleEngine.add(particle);
                }
            }
        }

        return true;
    }

    public interface Callback {

        @OnlyIn(Dist.CLIENT)
        void addHitEffects(
                ForestryTerrainParticle particle,
                ClientLevel level,
                BlockPos pos,
                BlockState state
        );

        @OnlyIn(Dist.CLIENT)
        void addDestroyEffects(
                ForestryTerrainParticle particle,
                ClientLevel level,
                BlockPos pos,
                BlockState state
        );
    }

    public static class DefaultCallback<B extends Block> implements Callback {

        protected final B block;

        public DefaultCallback(B block) {
            this.block = block;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void addHitEffects(
                ForestryTerrainParticle particle,
                ClientLevel level,
                BlockPos pos,
                BlockState state
        ) {
            setTexture(particle, level, pos, state);
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void addDestroyEffects(
                ForestryTerrainParticle particle,
                ClientLevel level,
                BlockPos pos,
                BlockState state
        ) {
            setTexture(particle, level, pos, state);
        }

        @OnlyIn(Dist.CLIENT)
        protected void setTexture(
                ForestryTerrainParticle particle,
                ClientLevel level,
                BlockPos pos,
                BlockState state
        ) {
            TextureAtlasSprite texture = Minecraft.getInstance()
                    .getBlockRenderer()
                    .getBlockModel(state)
                    .getParticleIcon();

            particle.setParticleSprite(texture);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class ForestryTerrainParticle extends TerrainParticle {

        public ForestryTerrainParticle(
                ClientLevel level,
                double x,
                double y,
                double z,
                double xd,
                double yd,
                double zd,
                BlockState state,
                BlockPos pos
        ) {
            super(level, x, y, z, xd, yd, zd, state, pos);
        }

        public void setParticleSprite(TextureAtlasSprite sprite) {
            setSprite(sprite);
        }
    }
}
