
package dragonshoard.binnie.core;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.config.TemporaryModDisable;
import dragonshoard.forestry.registration.MachineRegistrationDebug;

import net.minecraftforge.fml.common.Mod;

@Mod(Constants.CORE_MOD_ID)
public final class BinnieCore {

    public BinnieCore() {
        if (TemporaryModDisable.BINNIE_CORE) {
            MachineRegistrationDebug.log(
                    "TEMPORARY DISABLE: BinnieCore constructor setup skipped."
            );
        }
    }
}
