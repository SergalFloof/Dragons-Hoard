# Third-Party License Files

This directory contains complete upstream license texts where the applicable source and license have been identified.

## Included

- `computercraft/CCPL-1.0.0.txt`: ComputerCraft Public License 1.0.0, copied from the upstream ComputerCraft repository.
- `forestry/LGPL-3.0-with-additional-permissions.txt`: Forestry's upstream license text from its `mc-1.12` branch.
- `binnie/LGPL-3.0-with-additional-permissions.txt`: Binnie's upstream `LICENSE.txt`.

## Still under review

- **Immibis Core, Immibis's Peripherals, and Dimensional Anchors:** Nala reports using the latest archives. The official index currently lists 1.7.10 versions Core 59.1.4, Peripherals 59.0.3, and Dimensional Anchors 59.0.3. Inspect each archive's own `LICENSE.TXT`, verify the exact archive versions, and follow the modified AGPLv3 terms and special decompilation clause where applicable. Link to the author's official download index rather than bundling the original JARs.
- **AE2 Stuff:** The source repository used for the port is `bdew-minecraft/ae2stuff`, which identifies itself as MIT licensed (copyright bdew, 2014–2020). The historical released mod is separately listed under MMPL; preserve the GitHub source's MIT notice for the code actually taken from that repository and record the exact commit.
- **BuildCraft:** Determine the upstream version and license for each migrated file. BuildCraft's licensing changed across releases; preserve file-level headers.
- **Other assets and dependencies:** Audit separately. A code license does not automatically establish the license for textures, sounds, documentation, or other assets.

The repository's existing `LICENSE-luaj` contains the LuaJ MIT notice. Keep it with releases.

**This collection is not yet complete and is not a declaration that every third-party component has been cleared for redistribution.** See [THIRD_PARTY_CREDITS.md](../THIRD_PARTY_CREDITS.md) for the attribution record and release checklist.
