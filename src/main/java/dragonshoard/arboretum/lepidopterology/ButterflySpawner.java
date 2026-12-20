
package dragonshoard.arboretum.lepidopterology;

import java.util.List;
import java.util.Random;

import dragonshoard.arboretum.api.arboriculture.ILeafTickHandler;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.lepidopterology.entities.EntityButterfly;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class ButterflySpawner implements ILeafTickHandler {

    @Override
    public boolean onRandomLeafTick(
            ITree tree,
            Level level,
            Random rand,
            BlockPos pos,
            boolean isDestroyed
    ) {
        if (!level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)) {
            return false;
        }

        if (rand.nextFloat() >=
                tree.getGenome().getSappiness() * tree.getGenome().getYield()) {
            return false;
        }

        List<IButterfly> templates =
                ButterflyManager.butterflyRoot.getIndividualTemplates();

        if (templates.isEmpty()) {
            return false;
        }

        IButterfly spawn = templates.get(rand.nextInt(templates.size()));

        String speciesUid = spawn.getGenome().getPrimary().getUID();

        float rarity = ModuleLepidopterology.spawnRaritys.getOrDefault(
                speciesUid,
                spawn.getGenome().getPrimary().getRarity()
        );

        if (rand.nextFloat() >= rarity * 0.5F) {
            return false;
        }

        AABB worldBounds = new AABB(
                level.getWorldBorder().getMinX(),
                level.getMinBuildHeight(),
                level.getWorldBorder().getMinZ(),
                level.getWorldBorder().getMaxX(),
                level.getMaxBuildHeight(),
                level.getWorldBorder().getMaxZ()
        );

        if (level.getEntitiesOfClass(EntityButterfly.class, worldBounds).size()
                > ModuleLepidopterology.spawnConstraint) {
            return false;
        }

        if (!spawn.canSpawn(
                level,
                pos.getX(),
                pos.getY(),
                pos.getZ()
        )) {
            return false;
        }

        if (level.isEmptyBlock(pos.north())) {
            ButterflyUtils.attemptButterflySpawn(level, spawn, pos.north());
        } else if (level.isEmptyBlock(pos.south())) {
            ButterflyUtils.attemptButterflySpawn(level, spawn, pos.south());
        } else if (level.isEmptyBlock(pos.west())) {
            ButterflyUtils.attemptButterflySpawn(level, spawn, pos.west());
        } else if (level.isEmptyBlock(pos.east())) {
            ButterflyUtils.attemptButterflySpawn(level, spawn, pos.east());
        }

        return false;
    }
}
