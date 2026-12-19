package net.to0pa.npc_assembler_ftb.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.QuestObject;
import dev.ftb.mods.ftbquests.quest.QuestShape;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.task.Task;
import dev.ftb.mods.ftbquests.quest.theme.property.ThemeProperties;
import net.minecraft.client.gui.GuiGraphics;

// Draws a quest object's icon inside its quest shape, like a quest button in the quest book. Tasks use their quest's shape, chapters their default.
public final class QuestIcons {
    private QuestIcons() {
    }

    // The outline is colored by the player's progress.
    public static void drawInShape(GuiGraphics graphics, QuestObject object, int x, int y, int size) {
        TeamData data = ClientQuestFile.exists() ? ClientQuestFile.INSTANCE.selfTeamData : null;
        Color4I outline;
        if (data != null && data.isCompleted(object)) {
            outline = ThemeProperties.QUEST_COMPLETED_COLOR.get(object);
        } else if (data != null && data.isStarted(object)) {
            outline = ThemeProperties.QUEST_STARTED_COLOR.get(object);
        } else {
            outline = ThemeProperties.QUEST_NOT_STARTED_COLOR.get(object);
        }
        drawInShape(graphics, object, x, y, size, outline);
    }

    public static void drawInShape(GuiGraphics graphics, QuestObject object, int x, int y, int size, Color4I outline) {
        QuestShape shape = QuestShape.get(shapeOf(object));
        // lists may draw with blending off, which made the shape's see-through white layer cover everything
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        if (shape.shouldDraw()) {
            shape.getShape().withColor(Color4I.DARK_GRAY).draw(graphics, x, y, size, size);
            shape.getBackground().withColor(Color4I.WHITE.withAlpha(150)).draw(graphics, x, y, size, size);
            shape.getOutline().withColor(outline).draw(graphics, x, y, size, size);
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        double scale = object instanceof Quest q ? q.getIconScale() : 1.0;
        // even size so it sits exactly in the middle of the shape
        int iconSize = Math.max(2, (int) Math.round(size * 0.7 * scale / 2.0) * 2);
        int offset = (size - iconSize) / 2;
        object.getIcon().draw(graphics, x + offset, y + offset, iconSize, iconSize);
    }

    public static String shapeOf(QuestObject object) {
        if (object instanceof Quest quest) {
            return quest.getShape();
        }
        if (object instanceof Task task) {
            return task.getQuest().getShape();
        }
        if (object instanceof Chapter chapter) {
            return chapter.getDefaultQuestShape();
        }
        return "";
    }
}
