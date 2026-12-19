# NPC Assembler: FTB

NPC Assembler addon for FTB Quests (Minecraft 1.21.1, Fabric + NeoForge).

Blocks (palette tab "FTB Quests"):
- **If quest completed**: continues in *Completed* when the player's team has completed the quest, else in *Not completed*.
- **Complete quest**: completes the quest for the player's team (like `/ftbquests change_progress <player> complete <id>`), then continues.

Quest ids are the hex ids from "Copy ID" in the quest book; the block settings also have a quest list to pick from.

Dev setup: needs NPC Assembler `0.0.1+1.21.1` from `libs/npc-assembler-maven` (filled by the `publishNpcAssemblerLocal` task, which builds ../npc-builder-source/npc-builder into libs/npc-assembler-maven) or the macuguita snapshot maven.
