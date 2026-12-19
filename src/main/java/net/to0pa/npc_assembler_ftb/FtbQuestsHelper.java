package net.to0pa.npc_assembler_ftb;

import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.QuestObject;
import dev.ftb.mods.ftbquests.quest.QuestObjectBase;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.task.Task;
import dev.ftb.mods.ftbquests.util.ProgressChange;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalLong;

// Server-side calls into FTB Quests. Quest ids are the hex ids from "Copy ID" in the quest book; any quest object with progress works.
public final class FtbQuestsHelper {
    private FtbQuestsHelper() {}

    // The numeric id, or empty when the text is not a quest id.
    public static OptionalLong parseId(String text) {
        long id = QuestObjectBase.parseCodeString(text.trim());
        return id == 0L ? OptionalLong.empty() : OptionalLong.of(id);
    }

    // The quest object with this id in the server quest file, or null.
    public static @Nullable QuestObject find(String text) {
        OptionalLong id = parseId(text);
        if (id.isEmpty()) {
            return null;
        }
        //? if >=1.21 {
        return ServerQuestFile.getInstance().map(file -> file.get(id.getAsLong())).orElse(null);
        //?} else {
        /*ServerQuestFile file = ServerQuestFile.INSTANCE;
        return file != null ? file.get(id.getAsLong()) : null;
        *///?}
    }

    // The team data of the player's team in the quest object's file, or null when the team is unknown.
    private static @Nullable TeamData teamData(QuestObject object, ServerPlayer player) {
        //? if >=1.21 {
        return object.getQuestFile().getTeamData(player).orElse(null);
        //?} else {
        /*return object.getQuestFile().getOrCreateTeamData(player);
        *///?}
    }

    // False when the quest or the player's team is unknown.
    public static boolean isCompleted(ServerPlayer player, String questId) {
        QuestObject quest = find(questId);
        if (quest == null) {
            return false;
        }
        TeamData data = teamData(quest, player);
        return data != null && data.isCompleted(quest);
    }

    // Completes the quest object for the player's team. Quests and chapters go through their tasks so FTB Quests
    // runs its normal completion (toast, rewards, dependencies). False when the quest or team is unknown.
    public static boolean complete(ServerPlayer player, String questId, boolean notify) {
        QuestObject object = find(questId);
        if (object == null) {
            return false;
        }
        TeamData data = teamData(object, player);
        if (data == null) {
            return false;
        }
        //? if >=1.21 {
        ProgressChange change = new ProgressChange(object, player.getUUID()).setReset(false);
        //?} else {
        /*ProgressChange change = new ProgressChange(object.getQuestFile(), object, player.getUUID()).setReset(false);
        *///?}
        if (notify) {
            change.withNotifications();
        }
        if (object instanceof Quest quest) {
            completeQuest(quest, data, change);
        } else if (object instanceof Chapter chapter) {
            for (Quest quest : chapter.getQuests()) {
                completeQuest(quest, data, change);
            }
        } else {
            object.forceProgressRaw(data, change);
        }
        return true;
    }

    private static void completeQuest(Quest quest, TeamData data, ProgressChange change) {
        // forcing the quest itself skips the toast and completion events, so go through the tasks first
        for (Task task : quest.getTasks()) {
            if (!data.isCompleted(task)) {
                task.forceProgressRaw(data, change);
            }
        }
        if (!data.isCompleted(quest)) {
            // still not done (e.g. unmet dependencies): force it like /ftbquests change_progress
            quest.forceProgressRaw(data, change);
        }
    }
}
