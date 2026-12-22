package net.to0pa.npc_assembler_ftb.client.ui;

import com.macuguita.assembler_core.client.api.ImGuiScaling;
import com.macuguita.assembler_core.client.api.ImGuiScreen;
import com.macuguita.assembler_core.client.api.anim.SmoothScroll;
import com.macuguita.assembler_core.client.api.render.ImGuiCanvas;
import com.macuguita.assembler_core.client.api.render.ImGuiText;
import com.macuguita.assembler_core.client.api.theme.ImGuiTheme;
import com.macuguita.assembler_core.client.api.widget.ImGuiButton;
import com.macuguita.assembler_core.client.api.widget.ImGuiPanel;
import com.macuguita.assembler_core.client.api.widget.ImGuiWidgets;
import com.macuguita.imgui.ImDrawList;
import com.macuguita.imgui.ImGui;
import com.macuguita.imgui.ImGuiListClipper;
import com.macuguita.imgui.callback.ImListClipperCallback;
import com.macuguita.imgui.flag.ImGuiCol;
import com.macuguita.imgui.flag.ImGuiCond;
import com.macuguita.imgui.flag.ImGuiStyleVar;
import com.macuguita.imgui.flag.ImGuiWindowFlags;
import com.macuguita.imgui.type.ImString;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.QuestObject;
import dev.ftb.mods.ftbquests.quest.task.Task;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.to0pa.npc_assembler.client.impl.editor.EditorScreen;
import net.to0pa.npc_assembler.client.impl.editor.NpcImGui;
import net.to0pa.npc_assembler.client.impl.editor.TextFields;
import net.to0pa.npc_assembler.impl.theme.Theme;
import net.to0pa.npc_assembler_ftb.client.ClientQuests;
import net.to0pa.npc_assembler_ftb.client.QuestIcons;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

// Lists the loaded quest book as a tree (chapters, quests, tasks) in quest shapes, with search; picking a row gives
// its hex id. Drawn over the NPC editor like NPC Assembler's own pickers.
public final class QuestPickerScreen extends ImGuiScreen {
    private static final float LIST_W = 300.0F;
    private static final float ROW_H = 20.0F;
    private static final float INDENT = 20.0F;
    private static final int SHAPE = 18;
    private static final float BUTTON_H = 18.0F;

    // One row: a chapter (depth 0), a quest (1) or a task (2); parent is the row above it.
    public record Node(QuestObject object, int depth, @Nullable Node parent) {
    }

    private final EditorScreen parent;
    private final Consumer<String> onPick;
    private final List<Node> all = new ArrayList<>();
    private List<Node> shown = List.of();
    private final ImString search = new ImString(64);
    private final SmoothScroll scroll = SmoothScroll.create();
    private @Nullable Runnable pendingClose;

    public QuestPickerScreen(EditorScreen parent, Consumer<String> onPick) {
        super(Component.translatable("npc_assembler_ftb.editor.quest.pick_title"));
        this.parent = parent;
        this.onPick = onPick;
    }

    @Override
    protected void init() {
        if (all.isEmpty()) {
            all.addAll(entries());
        }
        refresh();
    }

    @Override
    public ImGuiTheme theme() {
        return NpcImGui.THEME;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static List<Node> entries() {
        List<Node> nodes = new ArrayList<>();
        if (!ClientQuests.loaded()) {
            return nodes;
        }
        for (Chapter chapter : ClientQuestFile.INSTANCE.getAllChapters()) {
            Node chapterNode = new Node(chapter, 0, null);
            nodes.add(chapterNode);
            for (Quest quest : chapter.getQuests()) {
                Node questNode = new Node(quest, 1, chapterNode);
                nodes.add(questNode);
                for (Task task : quest.getTasks()) {
                    nodes.add(new Node(task, 2, questNode));
                }
            }
        }
        return nodes;
    }

    private static String searchText(Node entry) {
        return (entry.object().getTitle().getString() + " " + entry.object().getCodeString()).toLowerCase(Locale.ROOT);
    }

    private static boolean matches(String text, String[] words) {
        for (String word : words) {
            if (!word.isEmpty() && !text.contains(word)) {
                return false;
            }
        }
        return true;
    }

    // A row stays visible when it, a row above it, or a row below it matches, so the tree stays connected.
    private void refresh() {
        String[] words = search.get().toLowerCase(Locale.ROOT).trim().split("\\s+");
        List<Node> result = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            Node node = all.get(i);
            if (selfOrAboveMatches(node, words) || belowMatches(i, words)) {
                result.add(node);
            }
        }
        shown = result;
    }

    private static boolean selfOrAboveMatches(Node node, String[] words) {
        for (Node n = node; n != null; n = n.parent()) {
            if (matches(searchText(n), words)) {
                return true;
            }
        }
        return false;
    }

    // rows right after index that are deeper belong to it
    private boolean belowMatches(int index, String[] words) {
        int depth = all.get(index).depth();
        for (int i = index + 1; i < all.size() && all.get(i).depth() > depth; i++) {
            if (matches(searchText(all.get(i)), words)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void renderImGui() {
        NpcImGui.renderBackdrop(parent);

        float unit = ImGuiScaling.guiPixel();
        float displayW = ImGui.getIO().getDisplaySizeX();
        float displayH = ImGui.getIO().getDisplaySizeY();
        float listW = LIST_W * unit;
        float rowH = ROW_H * unit;
        int visibleRows = Mth.clamp((int) ((displayH / unit - 90.0F) / ROW_H), 4, 14);
        float listH = visibleRows * rowH;

        NpcImGui.pushPickerStyle(unit);
        ImGui.setNextWindowPos(displayW / 2.0F, displayH / 2.0F, ImGuiCond.Always, 0.5F, 0.5F);
        if (ImGuiPanel.LIGHT.begin("##quest_picker", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoMove)) {
            int panelText = Theme.get().panelText & 0xFFFFFF;
            ImGuiText.of(title.copy().withStyle(ChatFormatting.BOLD)).withColor(panelText).submit();

            ImGui.setNextItemWidth(listW);
            if (TextFields.field("quest_search", Component.translatable("npc_assembler_ftb.editor.picker.search").getString(), search)) {
                refresh();
                scroll.reset();
            }

            NpcImGui.gap(unit, 2.0F);

            ImGui.pushStyleColor(ImGuiCol.ChildBg, NpcImGui.colorU32(0x30000000));
            if (ImGui.beginChild("##quest_list", listW, listH, false, ImGuiWindowFlags.NoScrollWithMouse)) {
                scroll.apply();
                ImGui.pushStyleVar(ImGuiStyleVar.ItemSpacing, 0.0F, 0.0F);
                if (shown.isEmpty()) {
                    ImGuiText.of(Component.translatable(ClientQuests.loaded()
                                    ? "npc_assembler_ftb.editor.picker.nothing" : "npc_assembler_ftb.editor.quest.not_loaded"))
                            .withColor(panelText)
                            .submit();
                } else {
                    float availW = ImGui.getContentRegionAvailX();
                    ImDrawList drawList = ImGui.getWindowDrawList();
                    ImGuiListClipper.forEach(shown.size(), Math.round(rowH), new ImListClipperCallback() {
                        @Override
                        public void accept(int index) {
                            drawRow(drawList, shown.get(index), index, availW, rowH, unit, panelText);
                        }
                    });
                }
                ImGui.popStyleVar();
            }
            ImGui.endChild();
            ImGui.popStyleColor();

            NpcImGui.gap(unit, 2.0F);
            float cancelW = 56.0F * unit;
            ImGui.setCursorPosX(ImGui.getCursorPosX() + Math.max(0.0F, listW - cancelW));
            if (ImGuiButton.of(Component.translatable("gui.cancel")).withSize(cancelW, BUTTON_H * unit).submit()) {
                pendingClose = this::onClose;
            }
        }
        ImGuiPanel.LIGHT.end();
        NpcImGui.popPickerStyle();

        if (pendingClose != null) {
            Runnable action = pendingClose;
            pendingClose = null;
            action.run();
        }
    }

    private void drawRow(ImDrawList drawList, Node entry, int index, float availW, float rowH, float unit, int panelText) {
        QuestObject object = entry.object();
        float rx = ImGui.getCursorScreenPosX();
        float ry = ImGui.getCursorScreenPosY();
        ImGui.pushID(index);
        // a narrow window must never give ImGui a width of 0 or less
        boolean clicked = ImGui.invisibleButton("##quest", Math.max(availW, unit), rowH);
        boolean hovered = ImGui.isItemHovered();
        if (hovered) {
            drawList.addRectFilled(rx, ry, rx + availW, ry + rowH, NpcImGui.colorU32(0x50FFFFFF));
        }

        float indent = entry.depth() * INDENT * unit;
        float shapeX = rx + indent + unit;
        ImGuiCanvas.draw(drawList, shapeX, ry + unit, SHAPE * unit, SHAPE * unit,
                (graphics, width, height) -> QuestIcons.drawInShape(graphics, object, 0, 0, SHAPE));

        String id = object.getCodeString();
        ImGuiText idText = ImGuiText.of(Component.literal(id)).withColor(panelText).withAlpha(0.6F);
        float textX = shapeX + (SHAPE + 5) * unit;
        float textW = Math.max(unit, rx + availW - 4.0F * unit - idText.width() - 6.0F * unit - textX);
        Component title = object.getTitle();
        if (object instanceof Chapter) {
            title = title.copy().withStyle(ChatFormatting.BOLD);
        }
        float textY = ry + (ROW_H - 8.0F) / 2.0F * unit;
        ImGuiText.of(title).withColor(panelText).scrolling(textW).draw(drawList, textX, textY);
        idText.draw(drawList, rx + availW - 4.0F * unit - idText.width(), textY);
        if (hovered) {
            ImGuiWidgets.tooltip(object.getTitle());
        }
        if (clicked) {
            pendingClose = () -> {
                onClose();
                onPick.accept(id);
            };
        }
        ImGui.popID();
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
