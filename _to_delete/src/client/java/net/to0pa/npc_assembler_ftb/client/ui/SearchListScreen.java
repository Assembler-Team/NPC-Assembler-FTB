package net.to0pa.npc_assembler_ftb.client.ui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.to0pa.npc_assembler.impl.theme.Theme;
import net.to0pa.npc_assembler.client.impl.editor.EditorSkin;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

// A searchable list in an editor window; clicking a row picks its value.
public abstract class SearchListScreen<E> extends EditorPopupScreen<String> {
    public static final int SCROLL_W = 6;

    private final int rowH;
    private final int listW;
    private final int maxRows;

    private List<E> all = List.of();
    private List<E> shown = List.of();
    private EditBox search;
    private int panelW;
    private int panelH;
    private int listX;
    private int listY;
    private int rows;

    protected SearchListScreen(Screen parent, Consumer<String> onPick, Runnable onRebuild, Component title,
                               int rowH, int listW, int maxRows) {
        super(parent, onPick, onRebuild, title);
        this.rowH = rowH;
        this.listW = listW;
        this.maxRows = maxRows;
    }

    protected abstract List<E> entries();

    protected abstract String searchText(E entry);

    protected abstract String value(E entry);

    protected abstract void drawRow(GuiGraphics graphics, E entry, int x, int y, int rowWidth, float partialTick);

    // Shown when the list is empty.
    protected Component emptyText() {
        return Component.translatable("npc_assembler_ftb.editor.picker.nothing");
    }

    @Override
    protected void build() {
        if (all.isEmpty()) {
            all = entries();
        }
        panelW = PAD * 2 + listW + SCROLL_W;
        int fixed = PAD + 12 + FIELD_H + 6 + 6 + BUTTON_H + PAD;
        rows = Mth.clamp((height - 20 - fixed) / rowH, 4, maxRows);
        panelH = fixed + rows * rowH;
        fitToScreen(panelW, panelH);
        left = centeredLeft(panelW);
        top = centeredTop(panelH);
        int searchY = top + PAD + 12;
        listX = left + PAD;
        listY = searchY + FIELD_H + 6;

        String query = search != null ? search.getValue() : "";
        Component hint = Component.translatable("npc_assembler_ftb.editor.picker.search");
        EditorSkin.Field field = new EditorSkin.Field(font, left + PAD, searchY, panelW - PAD * 2, FIELD_H, hint);
        field.setMaxLength(80);
        field.setValue(query);
        field.setHint(hint.copy().withStyle(ChatFormatting.GRAY));
        field.setResponder(value -> refresh());
        search = field;
        addRenderableWidget(field);
        setInitialFocus(field);
        addRenderableWidget(new EditorSkin.SkinnedButton("button", left + panelW - PAD - 56, listY + rows * rowH + 6, 56, BUTTON_H,
                Component.translatable("gui.cancel"), button -> onClose()));
        refresh();
    }

    private void refresh() {
        String[] words = (search != null ? search.getValue() : "").toLowerCase(Locale.ROOT).trim().split("\\s+");
        shown = filter(all, words);
        clampScroll(shown.size(), rows);
    }

    // By default the entries whose searchText holds every word.
    protected List<E> filter(List<E> entries, String[] words) {
        return entries.stream().filter(entry -> matches(searchText(entry), words)).toList();
    }

    protected static boolean matches(String text, String[] words) {
        for (String word : words) {
            if (!word.isEmpty() && !text.contains(word)) {
                return false;
            }
        }
        return true;
    }

    private int rowAt(double mx, double my) {
        if (mx < listX || mx >= listX + listW || my < listY || my >= listY + rows * rowH) {
            return -1;
        }
        int index = (int) ((my - listY) / rowH) + scroll;
        return index < shown.size() ? index : -1;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Theme theme = Theme.get();
        double mx = toPanelX(mouseX);
        double my = toPanelY(mouseY);
        beginWindow(graphics, partialTick, left, top, panelW, panelH);
        Component count = Component.literal(Integer.toString(shown.size()));
        graphics.drawString(font, count, left + panelW - PAD - font.width(count), top + PAD, theme.panelText, false);

        drawListBackground(graphics, listX, listY, listW, rows * rowH);
        int hovered = rowAt(mx, my);
        for (int row = 0; row < rows; row++) {
            int index = row + scroll;
            if (index >= shown.size()) {
                break;
            }
            int rowY = listY + row * rowH;
            if (index == hovered) {
                drawHoveredRow(graphics, listX, rowY, listW, rowH);
            }
            drawRow(graphics, shown.get(index), listX, rowY, listW, partialTick);
        }
        if (shown.isEmpty()) {
            graphics.drawWordWrap(font, emptyText(), listX + 4, listY + 4, listW - 8, theme.panelText);
        }
        drawScrollbar(graphics, listX + listW + 2, listY, rows * rowH, shown.size(), rows);
        super.render(graphics, (int) mx, (int) my, partialTick);
        endWindow(graphics);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double mx = toPanelX(mouseX);
        double my = toPanelY(mouseY);
        int index = rowAt(mx, my);
        if (index >= 0) {
            pick(value(shown.get(index)));
            return true;
        }
        if (clickScrollbar(mx, my, listX + listW + 2, listY, rows * rowH, shown.size(), rows)) {
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    //? if >=1.20.2 {
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return scrollBy(scrollY, shown.size(), rows);
    }
    //?} else {
    /*@Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return scrollBy(delta, shown.size(), rows);
    }
    *///?}
}
