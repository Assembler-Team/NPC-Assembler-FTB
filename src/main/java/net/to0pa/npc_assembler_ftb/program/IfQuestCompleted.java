package net.to0pa.npc_assembler_ftb.program;

import net.minecraft.network.chat.Component;
import net.to0pa.npc_assembler.api.block.BlockCompiler;
import net.to0pa.npc_assembler.api.block.BlockKind;
import net.to0pa.npc_assembler.api.block.ExternalSetting;
import net.to0pa.npc_assembler.api.block.Program;
import net.to0pa.npc_assembler.api.value.ValueType;
import net.to0pa.npc_assembler.impl.backport.valueio.ValueInput;
import net.to0pa.npc_assembler.impl.backport.valueio.ValueOutput;
import net.to0pa.npc_assembler_ftb.FtbBlocks;
import net.to0pa.npc_assembler_ftb.FtbFunctions;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

// Continues in "Completed" when the player's team has completed the quest, else in "Not completed". The quest id can
// be external (a Text hole).
public final class IfQuestCompleted extends Program {
    public static final ExternalSetting<String> QUEST_SETTING =
            new ExternalSetting<>("quest", "npc_assembler_ftb.editor.quest.line", ValueType.TEXT);
    private static final List<ExternalSetting<?>> SETTINGS = List.of(QUEST_SETTING);

    private static final String[] KEYS = {"if", "else"};
    private static final String[] LABELS = {"quest_completed", "quest_not_completed"};

    public String quest;
    public final List<List<Program>> branches = new ArrayList<>(List.of(new ArrayList<>(), new ArrayList<>()));

    public IfQuestCompleted(String id, String quest) {
        super(id);
        this.quest = quest;
    }

    public static IfQuestCompleted createDefault() {
        return new IfQuestCompleted(null, "");
    }

    @Override
    public BlockKind kind() {
        return FtbBlocks.IF_QUEST_COMPLETED;
    }

    @Override
    public int branchCount() {
        return 2;
    }

    @Override
    public List<Program> branch(int index) {
        return branches.get(index);
    }

    @Override
    public String branchKey(int index) {
        return KEYS[index];
    }

    @Override
    public Component branchLabel(int index) {
        return Component.translatable("npc_assembler_ftb.editor.branch." + LABELS[index]);
    }

    @Override
    public List<ExternalSetting<?>> externalSettings() {
        return SETTINGS;
    }

    @Override
    public @Nullable Object ownValue(ExternalSetting<?> setting) {
        return setting == QUEST_SETTING ? quest : null;
    }

    @Override
    public void setOwnValue(ExternalSetting<?> setting, Object value) {
        if (setting == QUEST_SETTING && value instanceof String text) {
            quest = text.trim();
        }
    }

    @Override
    public void compile(BlockCompiler compiler) {
        compiler.runOutput(compiler.call(FtbFunctions.QUEST_OUTPUT, compiler.setting(QUEST_SETTING, quest)));
    }

    @Override
    protected void write(ValueOutput output) {
        output.putString("quest", quest);
        writeBranches(output);
    }

    public static IfQuestCompleted read(String id, ValueInput input) {
        IfQuestCompleted block = new IfQuestCompleted(id, input.getStringOr("quest", ""));
        block.readBranches(input);
        return block;
    }

    @Override
    public IfQuestCompleted copy() {
        IfQuestCompleted copy = new IfQuestCompleted(id, quest);
        for (int i = 0; i < branches.size(); i++) {
            copy.branches.get(i).addAll(copyList(branches.get(i)));
        }
        return copyExternals(copy);
    }
}
