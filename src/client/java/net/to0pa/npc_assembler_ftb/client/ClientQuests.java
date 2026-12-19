package net.to0pa.npc_assembler_ftb.client;

import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.QuestObject;
import net.to0pa.npc_assembler_ftb.FtbQuestsHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;

// Client-side view of the quest book synced from the server; empty until the player is in a world with FTB Quests.
public final class ClientQuests {
    private ClientQuests() {
    }

    public static boolean loaded() {
        return ClientQuestFile.exists();
    }

    // Null when the quests are not loaded or the id is unknown.
    public static @Nullable QuestObject find(String text) {
        if (!loaded()) {
            return null;
        }
        OptionalLong id = FtbQuestsHelper.parseId(text);
        return id.isPresent() ? ClientQuestFile.INSTANCE.get(id.getAsLong()) : null;
    }

    // True when the id cannot be right: blank, not hex, or not in the loaded quest book.
    public static boolean isInvalid(String text) {
        if (text.isBlank()) {
            return true;
        }
        if (text.contains("${")) {
            return false; // filled in when the block runs
        }
        if (FtbQuestsHelper.parseId(text).isEmpty()) {
            return true;
        }
        return loaded() && find(text) == null;
    }

    // Every quest of the loaded quest book, in chapter order.
    public static List<Quest> all() {
        List<Quest> quests = new ArrayList<>();
        if (loaded()) {
            ClientQuestFile.INSTANCE.forAllQuests(quests::add);
        }
        return quests;
    }
}
