package net.to0pa.npc_assembler_ftb.program;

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

import java.util.List;

// Completes the quest for the player's team, then continues. The quest id (Text) and the toast toggle (Logic) can be
// external.
public final class CompleteQuest extends Program {
    public static final ExternalSetting<String> QUEST_SETTING =
            new ExternalSetting<>("quest", "npc_assembler_ftb.editor.quest.line", ValueType.TEXT);
    public static final ExternalSetting<Boolean> NOTIFY_SETTING =
            new ExternalSetting<>("notify", "npc_assembler_ftb.editor.complete_quest.notify_line", ValueType.BOOLEAN);
    private static final List<ExternalSetting<?>> SETTINGS = List.of(QUEST_SETTING, NOTIFY_SETTING);

    public String quest;
    public boolean notify;

    public CompleteQuest(String id, String quest, boolean notify) {
        super(id);
        this.quest = quest;
        this.notify = notify;
    }

    public static CompleteQuest createDefault() {
        return new CompleteQuest(null, "", true);
    }

    @Override
    public BlockKind kind() {
        return FtbBlocks.COMPLETE_QUEST;
    }

    @Override
    public List<ExternalSetting<?>> externalSettings() {
        return SETTINGS;
    }

    @Override
    public @Nullable Object ownValue(ExternalSetting<?> setting) {
        if (setting == QUEST_SETTING) {
            return quest;
        }
        return setting == NOTIFY_SETTING ? notify : null;
    }

    @Override
    public void setOwnValue(ExternalSetting<?> setting, Object value) {
        if (setting == QUEST_SETTING && value instanceof String text) {
            quest = text.trim();
        } else if (setting == NOTIFY_SETTING && value instanceof Boolean flag) {
            notify = flag;
        }
    }

    @Override
    public void compile(BlockCompiler compiler) {
        compiler.call(FtbFunctions.COMPLETE_QUEST, compiler.setting(QUEST_SETTING, quest), compiler.setting(NOTIFY_SETTING, notify));
    }

    @Override
    protected void write(ValueOutput output) {
        output.putString("quest", quest);
        if (!notify) {
            output.putBoolean("notify", false);
        }
    }

    public static CompleteQuest read(String id, ValueInput input) {
        return new CompleteQuest(id, input.getStringOr("quest", ""), input.getBooleanOr("notify", true));
    }

    @Override
    public CompleteQuest copy() {
        return copyExternals(new CompleteQuest(id, quest, notify));
    }
}
