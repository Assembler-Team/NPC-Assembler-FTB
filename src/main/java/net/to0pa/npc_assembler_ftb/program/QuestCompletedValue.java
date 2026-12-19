package net.to0pa.npc_assembler_ftb.program;

import net.to0pa.npc_assembler.api.block.BlockCompiler;
import net.to0pa.npc_assembler.api.block.BlockKind;
import net.to0pa.npc_assembler.api.block.ExternalSetting;
import net.to0pa.npc_assembler.api.block.ProgramValue;
import net.to0pa.npc_assembler.api.value.ValueType;
import net.to0pa.npc_assembler.impl.backport.valueio.ValueInput;
import net.to0pa.npc_assembler.impl.backport.valueio.ValueOutput;
import net.to0pa.npc_assembler.impl.block.InlineValue;
import net.to0pa.npc_assembler_ftb.FtbBlocks;
import net.to0pa.npc_assembler_ftb.FtbFunctions;
import org.jetbrains.annotations.Nullable;

import java.util.List;

// Logic value block "Has completed quest [quest]": true when the player's team has completed the quest, for the If
// block and any other Logic hole. The quest id can be external (a Text hole); while it is not, the block is a plain
// value block that shows the quest's name.
public final class QuestCompletedValue extends InlineValue<Boolean> {
    public static final ExternalSetting<String> QUEST_SETTING =
            new ExternalSetting<>("quest", "npc_assembler_ftb.editor.quest.line", ValueType.TEXT);
    private static final List<ExternalSetting<?>> SETTINGS = List.of(QUEST_SETTING);

    public String quest;

    public QuestCompletedValue(String id, String quest) {
        super(id);
        this.quest = quest;
    }

    public static QuestCompletedValue createDefault() {
        return new QuestCompletedValue(null, "");
    }

    @Override
    public ValueType<Boolean> valueType() {
        return ValueType.BOOLEAN;
    }

    @Override
    public BlockKind kind() {
        return FtbBlocks.QUEST_COMPLETED_VALUE;
    }

    @Override
    public List<ExternalSetting<?>> externalSettings() {
        return SETTINGS;
    }

    // the hole only while the quest is external; else a plain value block with its summary
    @Override
    public List<ExternalSetting<?>> holes() {
        return isExternal(QUEST_SETTING.key()) ? SETTINGS : List.of();
    }

    @Override
    public String prefixKey() {
        return "npc_assembler_ftb.editor.quest_completed.inline";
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
    public ProgramValue compileValue(BlockCompiler compiler) {
        return compiler.call(FtbFunctions.QUEST_COMPLETED, compiler.setting(QUEST_SETTING, quest));
    }

    @Override
    protected void write(ValueOutput output) {
        output.putString("quest", quest);
    }

    public static QuestCompletedValue read(String id, ValueInput input) {
        return new QuestCompletedValue(id, input.getStringOr("quest", ""));
    }

    @Override
    public QuestCompletedValue copy() {
        return copyExternals(new QuestCompletedValue(id, quest));
    }
}
