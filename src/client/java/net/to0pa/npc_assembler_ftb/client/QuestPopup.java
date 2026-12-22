package net.to0pa.npc_assembler_ftb.client;

import com.macuguita.assembler_core.client.api.render.ImGuiCanvas;
import com.macuguita.imgui.ImDrawList;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.quest.QuestObject;
import dev.ftb.mods.ftbquests.quest.theme.property.ThemeProperties;
import net.minecraft.resources.ResourceLocation;
import net.to0pa.npc_assembler.api.value.ItemSpec;
import net.to0pa.npc_assembler.client.PlatformClient;
import net.to0pa.npc_assembler.client.impl.dialog.ItemPopup;
import net.to0pa.npc_assembler.impl.network.PacketRegistry;
import net.to0pa.npc_assembler.impl.network.clientbound.ClientboundItemPopup;
import net.to0pa.npc_assembler.impl.theme.Theme;
import net.to0pa.npc_assembler_ftb.NPCAssemblerFtb;
import net.to0pa.npc_assembler_ftb.network.ClientboundQuestPopup;

// The quest version of NPC Assembler's item popup: ItemPopupMixin swaps its texture and draws the quest's shape and
// icon where the item is.
public final class QuestPopup {
    private static final ResourceLocation COMPLETED_TEXTURE = NPCAssemblerFtb.id("textures/gui/dialog/popup_quest_completed.png");
    private static final ResourceLocation NOT_COMPLETED_TEXTURE = NPCAssemblerFtb.id("textures/gui/dialog/popup_quest_not_completed.png");
    // the quest shape: 2 px bigger than the 16 px item on each side but one, like the old popup (item slot 18x18 at 5,5,
    // shape 20x20 at 6,4)
    private static final int SHAPE_OFFSET_X = 0;
    private static final int SHAPE_OFFSET_Y = -2;
    private static final int SHAPE_SIZE = 20;
    private static final ItemSpec NO_ITEM = new ItemSpec("minecraft:air", 1, null);

    private static boolean active;
    private static boolean completed;
    private static long quest;

    private QuestPopup() {
    }

    // Called once from the client entry points.
    public static void register() {
        PacketRegistry.setClientboundHandler(ClientboundQuestPopup.TYPE, QuestPopup::show);
        PlatformClient.INSTANCE.registerClientboundHandler(ClientboundQuestPopup.TYPE, QuestPopup::show);
    }

    public static void show(ClientboundQuestPopup packet) {
        // ItemPopup.show forgets the previous quest (ItemPopupMixin), so set ours after it
        ItemPopup.show(packet.completed() ? ClientboundItemPopup.Kind.HAS_ITEMS : ClientboundItemPopup.Kind.MISSING, NO_ITEM);
        completed = packet.completed();
        quest = packet.quest();
        active = true;
    }

    public static void forget() {
        active = false;
    }

    public static boolean active() {
        return active;
    }

    public static ResourceLocation texture() {
        return completed ? COMPLETED_TEXTURE : NOT_COMPLETED_TEXTURE;
    }

    // Draws the quest's shape and icon on the popup whose top left corner is at x, y (screen coordinates; unit = one
    // GUI pixel).
    public static void draw(ImDrawList drawList, Theme theme, float x, float y, float unit) {
        if (!ClientQuestFile.exists()) {
            return;
        }
        QuestObject object = ClientQuestFile.INSTANCE.get(quest);
        if (object == null) {
            return;
        }
        Color4I outline = completed ? ThemeProperties.QUEST_COMPLETED_COLOR.get(object)
                : ThemeProperties.QUEST_NOT_STARTED_COLOR.get(object);
        float shapeX = x + (theme.dialogPopupItemX + SHAPE_OFFSET_X) * unit;
        float shapeY = y + (theme.dialogPopupItemY + SHAPE_OFFSET_Y) * unit;
        ImGuiCanvas.draw(drawList, shapeX, shapeY, SHAPE_SIZE * unit, SHAPE_SIZE * unit,
                (graphics, width, height) -> QuestIcons.drawInShape(graphics, object, 0, 0, SHAPE_SIZE, outline));
    }
}
