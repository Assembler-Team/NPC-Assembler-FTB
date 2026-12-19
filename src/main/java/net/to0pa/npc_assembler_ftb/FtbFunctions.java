package net.to0pa.npc_assembler_ftb;

import dev.ftb.mods.ftbquests.quest.QuestObject;
import net.to0pa.npc_assembler.api.function.FunctionResult;
import net.to0pa.npc_assembler.api.function.ProgramFunction;
import net.to0pa.npc_assembler.api.runtime.BlockContext;
import net.to0pa.npc_assembler.api.value.ValueType;
import net.to0pa.npc_assembler_ftb.network.ClientboundQuestPopup;

// The server code behind the blocks of this addon. Compiled programs call them by id, so the ids and the parameters
// stay as they are once programs use them. Quest ids may use ${player} like dialog text.
public final class FtbFunctions {
    // If quest completed: the output to go on with (0 completed, 1 not completed), and the quest popup above the dialog.
    // Argument: the quest id.
    public static ProgramFunction QUEST_OUTPUT;
    // Complete quest. Arguments: the quest id, whether to show the completion toast.
    public static ProgramFunction COMPLETE_QUEST;
    // Quest completed value: true when the player's team has completed the quest, with the same popup. Argument: the quest id.
    public static ProgramFunction QUEST_COMPLETED;

    private FtbFunctions() {}

    public static void register() {
        QUEST_OUTPUT = ProgramFunction.builder(NPCAssemblerFtb.id("quest_output"))
                .description("The output of the If quest completed block: 0 completed, 1 not completed")
                .param(ValueType.TEXT)
                .register((context, arguments) ->
                        FunctionResult.value(checkQuest(context, context.fill(arguments.text(0))) ? 0.0 : 1.0));

        COMPLETE_QUEST = ProgramFunction.builder(NPCAssemblerFtb.id("complete_quest"))
                .description("Completes a quest for the player's team")
                .param(ValueType.TEXT)
                .param(ValueType.BOOLEAN)
                .register((context, arguments) -> {
                    complete(context, context.fill(arguments.text(0)), arguments.flag(1));
                    return FunctionResult.none();
                });

        QUEST_COMPLETED = ProgramFunction.builder(NPCAssemblerFtb.id("quest_completed"))
                .description("True when the player's team has completed a quest")
                .param(ValueType.TEXT)
                .register((context, arguments) ->
                        FunctionResult.value(checkQuest(context, context.fill(arguments.text(0)))));
    }

    // Whether the player's team has completed the quest; shows the quest popup above the dialog like the item request
    // popup (check mark or cross, with the quest's shape and icon). Used by the If quest completed block and value.
    private static boolean checkQuest(BlockContext context, String questId) {
        QuestObject object = FtbQuestsHelper.find(questId);
        if (object == null) {
            NPCAssemblerFtb.LOGGER.warn("If quest completed block of NPC program {}: no quest with id '{}'",
                    context.program().info.name, questId);
        }
        boolean completed = FtbQuestsHelper.isCompleted(context.player(), questId);
        if (object != null) {
            ClientboundQuestPopup.send(context.player(), completed, object.id);
        }
        return completed;
    }

    private static void complete(BlockContext context, String questId, boolean notify) {
        if (!FtbQuestsHelper.complete(context.player(), questId, notify)) {
            NPCAssemblerFtb.LOGGER.warn("Complete quest block of NPC program {}: could not complete quest '{}' for {} (unknown quest or team)",
                    context.program().info.name, questId, context.player().getGameProfile().getName());
        }
    }
}
