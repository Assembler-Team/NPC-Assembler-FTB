package net.to0pa.npc_assembler_ftb.client.ui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.to0pa.npc_assembler.client.api.EditorSkinScreen;
import net.to0pa.npc_assembler.client.impl.GuiUtil;
import net.to0pa.npc_assembler.impl.theme.Theme;
import net.to0pa.npc_assembler.client.impl.editor.EditorSkin;

import java.util.function.Consumer;

// A window drawn over the NPC editor; the screen behind stays visible under a shade, nested windows go 200 deeper.
public abstract class EditorPopupScreen<T> extends Screen implements EditorSkinScreen {
    public static final int PAD = 8;
    public static final int FIELD_H = 16;
    public static final int BUTTON_H = 18;
    public static final int LIST_BACKGROUND = 0x30000000;
    public static final int ROW_HOVER = 0x50FFFFFF;

    private final Screen parentScreen;
    private final Consumer<T> onPick;
    private final Runnable onRebuild;

    protected int left;
    protected int top;
    protected int scroll;
    private float uiScale = 1f;

    protected EditorPopupScreen(Screen parentScreen, Consumer<T> onPick, Runnable onRebuild, Component title) {
        super(title);
        this.parentScreen = parentScreen;
        this.onPick = onPick;
        this.onRebuild = onRebuild;
    }

    // Dimmed panel text, for secondary info in rows.
    public static int subtext(Theme theme) {
        return (theme.panelText & 0xFFFFFF) | 0x99000000;
    }

    protected float layer() {
        return parentScreen instanceof EditorPopupScreen<?> popup ? popup.layer() + 200f : 300f;
    }

    protected float uiScale() {
        return uiScale;
    }

    protected void fitToScreen(int panelW, int panelH) {
        uiScale = Math.min(1f, Math.min((width - 16f) / panelW, (height - 16f) / panelH));
    }

    protected int centeredLeft(int panelW) {
        return (int) ((width - panelW * uiScale) / 2);
    }

    protected int centeredTop(int panelH) {
        return Math.max(4, (int) ((height - panelH * uiScale) / 2));
    }

    protected double toPanelX(double mouseX) {
        return left + (mouseX - left) / uiScale;
    }

    protected double toPanelY(double mouseY) {
        return top + (mouseY - top) / uiScale;
    }

    @Override
    protected final void init() {
        if (minecraft != null) {
            parentScreen.init(minecraft, width, height);
        }
        build();
    }

    protected abstract void build();

    protected void pick(T value) {
        onPick.accept(value);
        if (minecraft != null) {
            minecraft.setScreen(parentScreen);
        }
        onRebuild.run();
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parentScreen);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return super.mouseDragged(toPanelX(mouseX), toPanelY(mouseY), button, dragX / uiScale, dragY / uiScale);
    }

    // the screen behind is drawn instead (1.20.1's Screen.render draws no background by itself)
    //? if >=1.20.2 {
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }
    //?}

    protected void beginWindow(GuiGraphics graphics, float partialTick, int left, int top, int panelW, int panelH) {
        this.left = left;
        this.top = top;
        parentScreen.render(graphics, -1000, -1000, partialTick);
        graphics.flush();
        Theme theme = Theme.get();
        graphics.pose().pushPose();
        graphics.pose().translate(0f, 0f, layer());
        graphics.fill(0, 0, width, height, theme.popupShade);
        graphics.flush();
        GuiUtil.setShadowFloorHere(graphics, 0.5f);
        graphics.pose().translate(0f, 0f, 1f);
        graphics.pose().translate(left, top, 0f);
        graphics.pose().scale(uiScale, uiScale, 1f);
        graphics.pose().translate(-left, -top, 0f);
        GuiUtil.slicedShadowed(graphics, EditorSkin.PANEL, left, top, panelW, panelH);
        graphics.drawString(font, title.copy().withStyle(ChatFormatting.BOLD), left + PAD, top + PAD, theme.panelText, false);
    }

    protected void endWindow(GuiGraphics graphics) {
        graphics.flush();
        graphics.pose().popPose();
    }

    protected int clampScroll(int shown, int rows) {
        scroll = Mth.clamp(scroll, 0, maxScroll(shown, rows));
        return scroll;
    }

    protected int maxScroll(int shown, int rows) {
        return Math.max(0, shown - rows);
    }

    protected void drawListBackground(GuiGraphics graphics, int listX, int listY, int listW, int listH) {
        graphics.fill(listX, listY, listX + listW, listY + listH, LIST_BACKGROUND);
    }

    protected void drawHoveredRow(GuiGraphics graphics, int listX, int rowY, int listW, int rowH) {
        graphics.fill(listX, rowY, listX + listW, rowY + rowH, ROW_HOVER);
    }

    protected void drawScrollbar(GuiGraphics graphics, int trackX, int listY, int trackH, int shown, int rows) {
        int max = maxScroll(shown, rows);
        if (max > 0) {
            graphics.fill(trackX, listY, trackX + 4, listY + trackH, 0x40000000);
            int barH = Math.max(10, trackH * rows / (rows + max));
            int barY = listY + (trackH - barH) * scroll / max;
            graphics.fill(trackX, barY, trackX + 4, barY + barH, (Theme.get().panelText & 0xFFFFFF) | 0xE0000000);
        }
    }

    protected boolean clickScrollbar(double mx, double my, int trackX, int listY, int trackH, int shown, int rows) {
        int max = maxScroll(shown, rows);
        if (max > 0 && mx >= trackX && mx < trackX + 4 && my >= listY && my < listY + trackH) {
            scroll = (int) Math.round((my - listY) / trackH * max);
            return true;
        }
        return false;
    }

    protected boolean scrollBy(double amount, int shown, int rows) {
        scroll = Mth.clamp(scroll - (int) Math.signum(amount) * 3, 0, maxScroll(shown, rows));
        return true;
    }
}
