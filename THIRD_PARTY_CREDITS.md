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

### Immibis's Peripherals

- **Original project:** Immibis's Peripherals (ComputerCraft peripheral addon)
- **Original creator:** immibis.
- **Official project/download index:** https://www.immibis.com/minecraft/
- **Official licensing information:** https://www.immibis.com/minecraft/licensing
- **Original project reference:** https://ccf.squiddev.cc/topic/3728-mc-1710-cc-165-immibiss-peripherals.html
- **Material used:** Dragons-Hoard contains peripherals identified in the source as Immibis-derived, including RFID and magnetic-card functionality. The exact original mod version and corresponding source files still need to be matched.
- **License status:** Do not assume one license applies to every Immibis file. The author changed the licensing of the Series 1 mods in April 2025. The official licensing page states that terms vary by mod and, in some cases, by file; each downloaded archive should be checked for its own `LICENSE.TXT`.
- **Distribution approach:** Dragons-Hoard should link users to the author's official download index for the original Immibis mod(s). Do not bundle or rehost the original Immibis mod JARs as part of Dragons-Hoard. The fact that portions were recovered by decompiling an older JAR does not remove the need to comply with the license applicable to those portions.
- **Pending:** Identify the exact Immibis Peripherals and Immibis Core versions used, inspect the matching archives' license files, and map every derived file to its source.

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
- **Source:** https://github.com/bdew-minecraft/ae2stuff
- **Project page:** https://old-minecraft.bdew.net/ae2-stuff/
- **License status:** The GitHub source repository contains an MIT license file, while the historical CurseForge project license page identifies the Minecraft Mod Public License (MMPL) 1.0.1. These records conflict. We must identify the exact source revision and files used in the Dragons-Hoard port before selecting and reproducing the applicable license.
- **Material used:** The AE2 Stuff-derived additions are maintained in the AE2 Stuff portion of Dragons-Hoard. This entry is specifically for AE2 Stuff and must not be confused with the separate Applied Energistics 2 dependency.
- **Pending:** Verify source provenance and resolve the license discrepancy. Do not treat the MIT file or MMPL listing as conclusive until the exact upstream version is identified.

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

