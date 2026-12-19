package net.to0pa.npc_assembler_ftb.client;

import dev.ftb.mods.ftbquests.quest.QuestObject;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.to0pa.npc_assembler.api.block.ExternalSetting;
import net.to0pa.npc_assembler.api.block.NpcProgram;
import net.to0pa.npc_assembler.api.block.Program;
import net.to0pa.npc_assembler.client.api.BlockEditor;
import net.to0pa.npc_assembler.client.api.BlockEditors;
import net.to0pa.npc_assembler.client.api.BlockPanel;
import net.to0pa.npc_assembler.client.impl.editor.EditorScreen;
import net.to0pa.npc_assembler_ftb.FtbBlocks;
import net.to0pa.npc_assembler_ftb.client.ui.QuestPickerScreen;
import net.to0pa.npc_assembler_ftb.program.CompleteQuest;
import net.to0pa.npc_assembler_ftb.program.IfQuestCompleted;
import net.to0pa.npc_assembler_ftb.program.QuestCompletedValue;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class FtbBlockEditors {
    private static final float GAP = 4;
    private static final int MAX_ID_LENGTH = 64;
    private static final int SUMMARY_LENGTH = 24;

    private FtbBlockEditors() {
    }

    public static void register() {
        BlockEditors.register(FtbBlocks.IF_QUEST_COMPLETED, new BlockEditor<IfQuestCompleted>() {
            @Override
            public String summary(IfQuestCompleted block, NpcProgram program) {
                return questSummary(block.quest);
            }

            @Override
            public boolean warning(IfQuestCompleted block, NpcProgram program) {
                return !block.isExternal(IfQuestCompleted.QUEST_SETTING.key()) && ClientQuests.isInvalid(block.quest);
            }

            @Override
            public void buildPanel(BlockPanel panel, IfQuestCompleted block) {
                questFields(panel, block, IfQuestCompleted.QUEST_SETTING, () -> block.quest, value -> block.quest = value);
            }
        });

        BlockEditors.register(FtbBlocks.COMPLETE_QUEST, new BlockEditor<CompleteQuest>() {
            @Override
            public String summary(CompleteQuest block, NpcProgram program) {
                return questSummary(block.quest);
            }

            @Override
            public boolean warning(CompleteQuest block, NpcProgram program) {
                return !block.isExternal(CompleteQuest.QUEST_SETTING.key()) && ClientQuests.isInvalid(block.quest);
            }

            @Override
            public void buildPanel(BlockPanel panel, CompleteQuest block) {
                questFields(panel, block, CompleteQuest.QUEST_SETTING, () -> block.quest, value -> block.quest = value);
                panel.space(GAP);
                panel.external(CompleteQuest.NOTIFY_SETTING.key());
                panel.toggle("npc_assembler_ftb.editor.complete_quest.notify", block.notify, value -> {
                    panel.beforeChange();
                    block.notify = value;
                    panel.changed();
                });
                panel.space(GAP);
                panel.label(Component.translatable("npc_assembler_ftb.editor.complete_quest.help"));
            }
        });

        BlockEditors.register(FtbBlocks.QUEST_COMPLETED_VALUE, new BlockEditor<QuestCompletedValue>() {
            @Override
            public String summary(QuestCompletedValue block, NpcProgram program) {
                // no quest yet (as in the palette): the block's name
                if (block.quest.isBlank()) {
                    return Component.translatable("npc_assembler_ftb.npc_block.quest_completed_value").getString();
                }
                return Component.translatable("npc_assembler_ftb.editor.quest_completed.summary", questSummary(block.quest)).getString();
            }

            @Override
            public boolean warning(QuestCompletedValue block, NpcProgram program) {
                return !block.isExternal(QuestCompletedValue.QUEST_SETTING.key()) && ClientQuests.isInvalid(block.quest);
            }

            @Override
            public void buildPanel(BlockPanel panel, QuestCompletedValue block) {
                questFields(panel, block, QuestCompletedValue.QUEST_SETTING, () -> block.quest, value -> block.quest = value);
                panel.space(GAP);
                panel.label(Component.translatable("npc_assembler_ftb.editor.quest_completed.help"));
            }
        });
    }

    // The quest's title when the quest book knows it, else the typed id.
    private static String questSummary(String quest) {
        if (quest.isBlank()) {
            return Component.translatable("npc_assembler_ftb.editor.quest.no_quest").getString();
        }
        QuestObject found = ClientQuests.find(quest);
        String text = found == null ? quest : found.getTitle().getString();
        return text.length() > SUMMARY_LENGTH ? text.substring(0, SUMMARY_LENGTH) + "..." : text;
    }

    // The external coin and quest id field, the quest it points to, and a button that opens the quest list. While the
    // id is external, its hole on the block gives the quest instead.
    private static void questFields(BlockPanel panel, Program block, ExternalSetting<String> setting,
                                    Supplier<String> get, Consumer<String> set) {
        boolean external = block.isExternal(setting.key());
        panel.external(setting.key());
        panel.textField("npc_assembler_ftb.editor.quest.id", get.get(), MAX_ID_LENGTH, value -> set.accept(value.trim()));
        if (external) {
            panel.label(Component.translatable("npc_assembler_ftb.editor.quest.external"));
            return;
        }
        String quest = get.get();
        QuestObject found = ClientQuests.find(quest);
        if (quest.isBlank()) {
            panel.warning(Component.translatable("npc_assembler_ftb.editor.quest.no_quest"));
        } else if (found != null) {
            panel.label(found.getTitle());
        } else if (ClientQuests.isInvalid(quest)) {
            panel.warning(Component.translatable("npc_assembler_ftb.editor.quest.unknown"));
        }
        panel.button(Component.translatable("npc_assembler_ftb.editor.quest.pick"), () -> {
            if (!(Minecraft.getInstance().screen instanceof EditorScreen editor)) {
                return;
            }
            // opened after the editor's frame, never in the middle of it
            Minecraft.getInstance().tell(() -> Minecraft.getInstance().setScreen(new QuestPickerScreen(editor, id -> {
                panel.beforeChange();
                set.accept(id);
                panel.changed();
                panel.rebuild();
            })));
        });
        panel.space(GAP);
        panel.label(Component.translatable("npc_assembler_ftb.editor.quest.id_help"));
    }
}
