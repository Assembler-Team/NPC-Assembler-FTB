package net.to0pa.npc_assembler_ftb;

import net.minecraft.core.Registry;
import net.to0pa.npc_assembler.api.NpcAssemblerRegistries;
import net.to0pa.npc_assembler.api.block.BlockCategory;
import net.to0pa.npc_assembler.api.block.BlockKind;
import net.to0pa.npc_assembler_ftb.program.CompleteQuest;
import net.to0pa.npc_assembler_ftb.program.IfQuestCompleted;
import net.to0pa.npc_assembler_ftb.program.QuestCompletedValue;

public final class FtbBlocks {
    // its palette icon is textures/gui/editor/ui/category_ftb.png
    public static final BlockCategory FTB = Registry.register(
            NpcAssemblerRegistries.BLOCK_CATEGORIES, NPCAssemblerFtb.id("ftb"), new BlockCategory(5));

    public static final BlockKind IF_QUEST_COMPLETED = Registry.register(
            NpcAssemblerRegistries.BLOCK_KINDS, NPCAssemblerFtb.id("if_quest_completed"),
            BlockKind.builder(IfQuestCompleted::read, IfQuestCompleted::createDefault).category(FTB).build());

    public static final BlockKind COMPLETE_QUEST = Registry.register(
            NpcAssemblerRegistries.BLOCK_KINDS, NPCAssemblerFtb.id("complete_quest"),
            BlockKind.builder(CompleteQuest::read, CompleteQuest::createDefault).category(FTB).build());

    public static final BlockKind QUEST_COMPLETED_VALUE = Registry.register(
            NpcAssemblerRegistries.BLOCK_KINDS, NPCAssemblerFtb.id("quest_completed_value"),
            BlockKind.builder(QuestCompletedValue::read, QuestCompletedValue::createDefault).category(FTB).build());

    private FtbBlocks() {}

    public static void init() {}
}
