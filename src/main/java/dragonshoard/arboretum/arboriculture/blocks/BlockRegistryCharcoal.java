
package dragonshoard.arboretum.arboriculture.blocks;

import dragonshoard.arboretum.registration.BlockRegistration;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockRegistryCharcoal {

    public final BlockCharcoal charcoal;
    public final BlockWoodPile woodPile;
    public final BlockDecorativeWoodPile woodPileDecorative;
    public final BlockAsh[] ash = new BlockAsh[4];
    public final BlockLoam loam;

    public BlockRegistryCharcoal() {
        charcoal = BlockRegistration.CHARCOAL.get();
        woodPile = BlockRegistration.WOOD_PILE.get();
        woodPileDecorative = BlockRegistration.WOOD_PILE_DECORATIVE.get();
        loam = BlockRegistration.LOAM.get();

        for (int i = 0; i < ash.length; i++) {
        	ash[i] = BlockRegistration.ASH.get(i).get();
        }
    }

    public BlockState getAshState(int amount) {
        amount = Math.min(amount, 63);

        int index = amount / 16;
        int remainder = amount % 16;

        return ash[index].defaultBlockState()
                .setValue(BlockAsh.AMOUNT, remainder);
    }
}
