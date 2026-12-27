# Third-Party Credits and Licenses

This document records third-party projects whose code, assets, designs, APIs, or other material have been incorporated into or used as the basis for Dragons-Hoard. It is a working attribution and license audit, not a claim that every entry has been fully cleared for redistribution.

**Please read:** The repository's root `LICENSE` is the MIT license for Dragons-Hoard-authored material only. It does not replace, override, or relicense third-party material. Each component remains subject to its own applicable license and notices.

## Incorporated or ported projects

### ComputerCraft

- **Original project:** ComputerCraft
- **Original creator:** Daniel "dan200" Ratcliffe; the project also credits contributors including Aaron "Cloudy" Mills and program contributors named in ComputerCraft's own credits.
- **Source:** https://github.com/dan200/ComputerCraft
- **License:** ComputerCraft Public License (CCPL) 1.0.0. The complete upstream text is included at [licenses/computercraft/CCPL-1.0.0.txt](licenses/computercraft/CCPL-1.0.0.txt).
- **Material used:** ComputerCraft-derived computer functionality, APIs, and ROM/help resources are present in the Dragons-Hoard source tree. The exact file-by-file provenance still needs to be recorded.
- **Important conditions:** The CCPL permits use of its code and assets in other Minecraft mods only on a non-commercial basis, requires the resulting source to be made available at no cost, and requires covered copied/modified material to remain under the CCPL. Review the complete license before distribution.
- **Credits:** ComputerCraft was originally created by Daniel Ratcliffe. Retain the original project's notices and the credits included with the relevant ROM resources.

### Immibis projects: Core, Peripherals, and Dimensional Anchors

- **Original creator:** immibis.
- **Official project/download index:** https://www.immibis.com/minecraft/series1/i-understand-the-license-has-probably-changed/
- **Official licensing information:** https://www.immibis.com/minecraft/licensing
- **Projects used:** Immibis Core, Immibis's Peripherals, and Dimensional Anchors.
- **Version identification:** Nala reports using the latest available versions of all three projects from the author's official download index. The index currently lists Minecraft 1.7.10 releases as Immibis Core **59.1.4**, Immibis's Peripherals **59.0.3**, and Dimensional Anchors **59.0.3**. These are recorded as the likely version identifiers pending confirmation against the exact archives used in the port.
- **Source availability:** The source for the older releases used in this migration was not available as a normal source repository; the code was recovered by decompiling the original mod archives. Link users to the author's official download index for the original mods rather than bundling or rehosting those JARs.
- **License status:** The author changed the licensing of the Series 1 mods in April 2025. The current licensing page applies the author's modified AGPLv3 terms to all versions of Immibis's Peripherals, Dimensional Anchors other than the special PR1/PR2/PR3 releases, and Immibis Core versions newer than 49.0.7. Each archive should contain its own `LICENSE.TXT`, which must be checked and preserved. The Core version range 48.0.1 through 51.0.1 also contains ComputerCraft interface files whose licensing status the author identifies as unclear; verify the exact Core archive and exclude or separately resolve any such files if present.
- **Important decompilation condition:** The author's modified AGPL text includes a special permission for works that were never published in source form. It permits decompilation, but if the resulting decompiled work is conveyed in source or object form, that special clause must be removed and distribution must comply with the remainder of the license. This needs a careful review before release; do not assume that linking the original downloads alone satisfies the license.
- **Pending:** Confirm the exact three archive versions and inspect each archive's own `LICENSE.TXT`; map the derived code to the original mod; preserve all required notices; and determine the compliant source-distribution terms for our decompiled and modified ports.

### Forestry

- **Original project:** Forestry
- **Original author:** SirSengir, with contributors including CovertJaguar, Player, MysteriousAges, Binnie, RichardG, cpw, and others acknowledged by the project.
- **Source:** https://github.com/ForestryMC/ForestryMC
- **License:** The upstream `mc-1.12` branch supplies an LGPL-3.0 license text with additional permissions. The exact file is included at [licenses/forestry/LGPL-3.0-with-additional-permissions.txt](licenses/forestry/LGPL-3.0-with-additional-permissions.txt).
- **Material used:** Forestry-derived code and resources are present in the Arboretum/Forestry portions of Dragons-Hoard. Exact source revision and file mapping remain to be completed.
- **Pending:** Include the exact license text and preserve the applicable copyright headers/notices for the source revision used.

### Binnie's Mods

- **Original project:** Binnie's Mods, including its Forestry addons such as Extra Bees, Extra Trees, and Genetics.
- **Original creator/project:** Binnie and the Binnie's Mods contributors.
- **Source:** https://github.com/ForestryMC/Binnie
- **License:** The source repository's `LICENSE.txt` is LGPL-3.0 with additional permissions. Its complete text is included at [licenses/binnie/LGPL-3.0-with-additional-permissions.txt](licenses/binnie/LGPL-3.0-with-additional-permissions.txt).
- **Material used:** Binnie-derived systems and resources are present in the Arboretum/Genetics portions of Dragons-Hoard.
- **Pending:** Record the source revision and file mapping, and include the complete original `LICENSE.txt` and required notices.

### AE2 Stuff

- **Original project:** AE2 Stuff (not Applied Energistics 2)
- **Original creator:** bdew.
- **Source used for the port:** https://github.com/bdew-minecraft/ae2stuff
- **Original creator:** bdew.
- **License for the GitHub source used:** The repository identifies itself as MIT licensed and its `LICENSE.txt` carries the notice `Copyright (c) bdew, 2014 - 2020`. The MIT notice must be reproduced with the derived code and substantial portions.
- **Historical distribution distinction:** The old AE2 Stuff project page and CurseForge listing identify the released mod under MMPL-1.0/1.0.1. That is a separate provenance record for the historical downloadable mod. Since the Dragons-Hoard port was taken from bdew's GitHub repository, we should attribute the GitHub source and follow the license in that repository for the source files actually used. Keep the historical MMPL note so it is not confused with the GitHub source license.
- **Material used:** AE2 Stuff-derived additions are maintained in the AE2 Stuff portion of Dragons-Hoard. This is AE2 Stuff, not Applied Energistics 2 itself.
- **Pending:** Confirm the exact Git commit/revision used for the port, retain its MIT copyright and permission notice, and map imported files to the upstream source.

### BuildCraft-derived code

- **Original project:** BuildCraft
- **Original authors/contributors:** The original BuildCraft team and contributors, including SpaceToad and the contributors identified in the relevant upstream source headers.
- **Original project:** https://github.com/BuildCraft/BuildCraft
- **BuildCraft Community Edition:** https://github.com/BCCE-team/BuildCraft
- **License status:** BuildCraft versions have used different licenses. The 1.12.2-and-newer line is identified as MPL-2.0, while older versions used the Minecraft Mod Public License. Some source files in Dragons-Hoard explicitly carry MPL-2.0 headers. We must preserve those headers and trace each migrated file to its actual upstream version; do not apply one BuildCraft license to every file without checking.
- **Material used:** Selected BuildCraft-derived APIs and features, including transport/pipes and machinery, have been ported or adapted.
- **Pending:** Complete a file-level provenance audit distinguishing original BuildCraft 7.1/8.x material from any BuildCraft Community Edition material, then include every applicable license text and notices.

## Bundled libraries and dependencies

### LuaJ

- **Project:** LuaJ
- **Copyright notice in the repository:** Copyright (c) 2007 LuaJ.
- **License:** MIT.
- **Source/project information:** https://www.luaj.org/
- **Material used:** LuaJ is included in the finished mod through Gradle Jar-in-Jar packaging.
- **Notice:** The repository already contains `LICENSE-luaj`. Keep it with releases and ensure it remains included in the distribution.

### Separate runtime or development dependencies

These are not the same thing as ported source code. They still need to be checked against the final packaging configuration to determine whether they are bundled, required at runtime, or only used for development:

- Applied Energistics 2 (AE2): https://github.com/AppliedEnergistics/Applied-Energistics-2
- GuideME: https://github.com/AppliedEnergistics/GuideME
- Just Enough Items (JEI): https://github.com/mezz/JustEnoughItems
- Minecraft Forge: https://github.com/MinecraftForge/MinecraftForge

In particular, **AE2 is a separate dependency; the ported add-on being credited above is AE2 Stuff.**

## Release checklist

- [ ] Trace each third-party-derived Java file to its original project, version, and source file.
- [ ] Trace textures, models, sounds, language files, recipes, documentation, Lua programs, and other assets separately; asset licenses may differ from code licenses.
- [ ] Verify the license that applied to the exact upstream version used, including any later relicensing notices.
- [ ] Include complete license texts and required copyright/attribution notices in `licenses/`.
- [ ] Keep original copyright/license headers in source files where required.
- [ ] Make required corresponding source available, including modifications, where the applicable license requires it.
- [ ] Link to the official Immibis download index instead of redistributing the original Immibis JARs.
- [ ] Check whether every bundled library and dependency has its own notice.
- [ ] Review the root `LICENSE` and Forge `mods.toml` license metadata so neither suggests third-party material is relicensed under MIT.
- [ ] Recheck the final release JAR to ensure all required notices and license files are actually included.

