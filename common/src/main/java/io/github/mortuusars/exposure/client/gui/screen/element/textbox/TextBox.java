package io.github.mortuusars.exposure.client.gui.screen.element.textbox;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.mortuusars.exposure.util.Pos2i;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.IMEPreeditOverlay;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.components.Whence;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class TextBox extends AbstractWidget {
    public final Font font;
    public Supplier<String> textGetter;
    public Consumer<String> textSetter;
    public Predicate<String> textValidator = text -> text != null
            && getFont().wordWrapHeight(Component.literal(text), width) + (text.endsWith("\n") ? getFont().lineHeight : 0) <= height;

    public HorizontalAlignment horizontalAlignment = HorizontalAlignment.LEFT;
    public int fontColor = 0xFF000000;
    public int fontUnfocusedColor = 0xFF000000;
    public int selectionColor = 0xFF0000FF;
    public int selectionUnfocusedColor = 0x880000FF;

    private final MultilineTextField editor;
    protected DisplayCache displayCache = new DisplayCache();
    protected int frameTick;
    protected long lastClickTime;
    protected int lastIndex = -1;
    private @Nullable IMEPreeditOverlay preeditOverlay;

    public TextBox(@NotNull Font font, int x, int y, int width, int height,
                   Supplier<String> textGetter, Consumer<String> textSetter) {
        super(x, y, width, height, Component.empty());
        this.font = font;
        this.textGetter = textGetter;
        this.textSetter = textSetter;
        editor = new MultilineTextField(font, width);
        editor.setValue(getText());
    }

    private void moveCursor(int index, boolean selecting) {
        editor.setSelecting(selecting);
        editor.seekCursor(Whence.ABSOLUTE, index);
    }

    private int selectionAnchor() {
        var selection = editor.getSelected();
        return selection.beginIndex() == editor.cursor() ? selection.endIndex() : selection.beginIndex();
    }

    private void syncEditor() {
        String text = getText();
        if (!editor.value().equals(text)) {
            editor.setValue(text);
            clearDisplayCache();
        }
    }

    private void commitEdit(int cursor, int anchor) {
        if (!editor.value().equals(getText())) {
            if (validateText(editor.value())) {
                setText(editor.value());
            } else {
                editor.setValue(getText());
                moveCursor(anchor, false);
                moveCursor(cursor, true);
            }
        }
        clearDisplayCache();
    }

    public void tick() {
        ++frameTick;
    }

    public Font getFont() {
        return font;
    }

    public @NotNull String getText() {
        return textGetter.get();
    }

    public TextBox setText(@NotNull String text) {
        textSetter.accept(text);
        clearDisplayCache();
        return this;
    }

    protected boolean validateText(String text) {
        return textValidator.test(text);
    }

    public void setHeight(int height) {
        this.height = height;
        clearDisplayCache();
    }

    public int getCurrentFontColor() {
        return isFocused() ? fontColor : fontUnfocusedColor;
    }

    public TextBox setFontColor(int fontColor, int fontUnfocusedColor) {
        this.fontColor = fontColor;
        this.fontUnfocusedColor = fontUnfocusedColor;
        clearDisplayCache();
        return this;
    }

    public TextBox setFontColor(int fontColor) {
        this.fontColor = fontColor;
        this.fontUnfocusedColor = fontColor;
        clearDisplayCache();
        return this;
    }

    public TextBox setSelectionColor(int selectionColor, int selectionUnfocusedColor) {
        this.selectionColor = selectionColor;
        this.selectionUnfocusedColor = selectionUnfocusedColor;
        clearDisplayCache();
        return this;
    }

    public void setCursorToEnd() {
        syncEditor();
        moveCursor(getText().length(), false);
        clearDisplayCache();
    }

    public void refresh() {
        clearDisplayCache();
    }

    protected DisplayCache getDisplayCache() {
        syncEditor();
        if (displayCache.needsRebuilding)
            displayCache.rebuild(font, getText(), editor.cursor(), selectionAnchor(),
                    getX(), getY(), getWidth(), getHeight(), horizontalAlignment);
        return displayCache;
    }

    protected void clearDisplayCache() {
        displayCache.needsRebuilding = true;
    }

    protected Pos2i convertLocalToScreen(Pos2i pos) {
        return new Pos2i(getX() + pos.x, getY() + pos.y);
    }

    protected Pos2i convertScreenToLocal(Pos2i screenPos) {
        return new Pos2i(screenPos.x - getX(), screenPos.y - getY());
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics) {
        DisplayCache displayCache = this.getDisplayCache();
        for (DisplayCache.LineInfo lineInfo : displayCache.lines) {
            guiGraphics.text(this.font, lineInfo.asComponent, getX() + lineInfo.x, getY() + lineInfo.y, getCurrentFontColor(), false);
        }
        this.renderHighlight(guiGraphics, displayCache.selectionAreas);
        if (capturesInput()) {
            this.renderCursor(guiGraphics, displayCache.cursorPos, displayCache.cursorAtEnd);
            Pos2i caret = convertLocalToScreen(displayCache.cursorPos);
            if (preeditOverlay != null) {
                preeditOverlay.updateInputPosition(caret.x, caret.y);
                guiGraphics.setPreeditOverlay(preeditOverlay);
            } else {
                Minecraft.getInstance().textInputManager().setTextInputArea(caret.x, caret.y,
                        caret.x + 1, caret.y + font.lineHeight);
            }
        }
    }

    protected void renderHighlight(GuiGraphicsExtractor guiGraphics, Rect2i[] highlightAreas) {
        for (Rect2i selection : highlightAreas) {
            int x = getX() + selection.getX();
            int y = getY() + selection.getY();
            int x1 = x + selection.getWidth();
            int y1 = y + selection.getHeight();
            guiGraphics.fill(x, y - 1, x1, y1, isFocused() ? selectionColor : selectionUnfocusedColor);
        }
    }

    protected void renderCursor(GuiGraphicsExtractor guiGraphics, Pos2i cursorPos, boolean isEndOfText) {
        if (this.frameTick / 6 % 2 == 0) {
            cursorPos = convertLocalToScreen(cursorPos);
            if (isEndOfText)
                guiGraphics.text(this.font, "_", cursorPos.x, cursorPos.y, getCurrentFontColor(), false);
            else {
                guiGraphics.pose().pushMatrix();
                guiGraphics.pose().translate(0, 0);
                guiGraphics.fill(cursorPos.x, cursorPos.y - 1, cursorPos.x + 1, cursorPos.y + this.font.lineHeight, getCurrentFontColor());
                guiGraphics.pose().popMatrix();
            }
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        narrationElementOutput.add(NarratedElementType.TITLE, createNarrationMessage());
    }

    @Override
    public @NotNull Component getMessage() {
        return Component.literal(getText());
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        notifyTextInputFocus(focused);
    }

    void notifyTextInputFocus(boolean focused) {
        Minecraft.getInstance().onTextInputFocusChange(this, focused);
    }

    @Override
    public boolean capturesInput() {
        return isFocused() && isActive();
    }

    @Override
    public boolean preeditUpdated(@Nullable PreeditEvent event) {
        // Composition is transient; only committed charTyped events change the album.
        preeditOverlay = event != null && capturesInput() ? new IMEPreeditOverlay(event, font, font.lineHeight + 1) : null;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!capturesInput())
            return false;
        boolean handled = handleKeyPressed(event);
        if (handled)
            clearDisplayCache();
        return handled;
    }

    protected boolean handleKeyPressed(KeyEvent event) {
        syncEditor();
        int keyCode = event.key();
        if (keyCode == InputConstants.KEY_UP) {
            changeLine(-1);
            return true;
        } else if (keyCode == InputConstants.KEY_DOWN) {
            changeLine(1);
            return true;
        } else if (keyCode == InputConstants.KEY_HOME) {
            keyHome();
            return true;
        } else if (keyCode == InputConstants.KEY_END) {
            keyEnd();
            return true;
        }

        int cursor = editor.cursor();
        int anchor = selectionAnchor();
        if (!event.hasControlDown() && (keyCode == InputConstants.KEY_LEFT || keyCode == InputConstants.KEY_RIGHT)) {
            int direction = keyCode == InputConstants.KEY_LEFT ? -1 : 1;
            moveCursor(Util.offsetByCodepoints(editor.value(), cursor, direction), event.hasShiftDown());
        } else if (!event.hasControlDown() && (keyCode == InputConstants.KEY_BACKSPACE || keyCode == InputConstants.KEY_DELETE)) {
            int direction = keyCode == InputConstants.KEY_BACKSPACE ? -1 : 1;
            int next = Util.offsetByCodepoints(editor.value(), cursor, direction);
            editor.deleteText(next - cursor);
        } else if (!editor.keyPressed(event)) {
            return false;
        }
        commitEdit(cursor, anchor);
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (!capturesInput() || !event.isAllowedChatCharacter()) return false;

        syncEditor();
        int cursor = editor.cursor();
        int anchor = selectionAnchor();
        editor.insertText(event.codepointAsString());
        commitEdit(cursor, anchor);
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!isValidClickButton(event.buttonInfo()) || !isMouseOver(event.x(), event.y()))
            return false;

        // Like a vanilla text field, placing the caret doesn't play a button sound.
        onClick(event, doubleClick);
        return true;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        long currentTime = Util.getMillis();
        int index = indexAt(event);
        if (index >= 0) {
            if (index == lastIndex && currentTime - lastClickTime < 250L) {
                if (!editor.hasSelection()) {
                    selectWord(index);
                } else {
                    moveCursor(0, false);
                    moveCursor(getText().length(), true);
                }
            } else {
                moveCursor(index, event.hasShiftDown());
            }
            clearDisplayCache();
        }
        lastIndex = index;
        lastClickTime = currentTime;
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        moveCursor(indexAt(event), true);
        clearDisplayCache();
    }

    private int indexAt(MouseButtonEvent event) {
        return getDisplayCache().getIndexAtPosition(font, convertScreenToLocal(new Pos2i((int) event.x(), (int) event.y())));
    }

    protected void selectWord(int index) {
        String string = this.getText();
        moveCursor(StringSplitter.getWordPosition(string, -1, index, false), false);
        moveCursor(StringSplitter.getWordPosition(string, 1, index, false), true);
    }

    protected void changeLine(int yChange) {
        int cursorPos = this.editor.cursor();
        int line = this.getDisplayCache().changeLine(cursorPos, yChange);
        this.moveCursor(line, Minecraft.getInstance().hasShiftDown());
    }

    protected void keyHome() {
        if (Minecraft.getInstance().hasControlDown()) {
            this.moveCursor(0, Minecraft.getInstance().hasShiftDown());
        } else {
            int cursorIndex = this.editor.cursor();
            int lineStartIndex = this.getDisplayCache().findLineStart(cursorIndex);
            this.moveCursor(lineStartIndex, Minecraft.getInstance().hasShiftDown());
        }
    }

    protected void keyEnd() {
        if (Minecraft.getInstance().hasControlDown()) {
            this.moveCursor(getText().length(), Minecraft.getInstance().hasShiftDown());
        } else {
            DisplayCache displayCache = this.getDisplayCache();
            int cursorIndex = this.editor.cursor();
            int lineEndIndex = displayCache.findLineEnd(cursorIndex);
            this.moveCursor(lineEndIndex, Minecraft.getInstance().hasShiftDown());
        }
    }
}
