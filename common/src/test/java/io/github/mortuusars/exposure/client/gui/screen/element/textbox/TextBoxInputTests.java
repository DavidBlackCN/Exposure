package io.github.mortuusars.exposure.client.gui.screen.element.textbox;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class TextBoxInputTests {
    @Test
    void primaryClickFocusesOnlyTheClickedNoteAndRoutesCommittedText() {
        Note left = new Note(10, "");
        Note right = new Note(150, "");
        var spread = spread(left, right);

        // No previous render/hover update: the event coordinates determine which note wins.
        spread.mouseClicked(mouse(60, InputConstants.MOUSE_BUTTON_LEFT), false);
        assertSame(left, spread.getFocused());
        assertTrue(left.capturesInput());
        assertTrue(spread.preeditUpdated(PreeditEvent.fromSdlTextEditing("xiang", 5, 0)));
        assertEquals("", left.getText(), "Composition is not yet committed to the album");
        assertTrue(spread.preeditUpdated(null));
        assertTrue(spread.charTyped(new CharacterEvent('相')));
        assertTrue(spread.charTyped(new CharacterEvent(0x1F4F7)));
        assertEquals("相📷", left.getText());

        spread.mouseClicked(mouse(175, InputConstants.MOUSE_BUTTON_LEFT), false);
        assertSame(right, spread.getFocused());
        assertFalse(left.capturesInput());
        assertTrue(spread.charTyped(new CharacterEvent('R')));
        assertEquals("R", right.getText());
        assertEquals("相📷", left.getText());

        spread.setFocused(null);
        assertFalse(spread.charTyped(new CharacterEvent('X')));
        assertEquals(List.of(true, false), left.nativeFocus);
        assertEquals(List.of(true, false), right.nativeFocus);
    }

    @Test
    void onlyPrimaryDragSelectsTextForReplacement() {
        Note left = new Note(10, "ABCD");
        var spread = spread(left);
        spread.mouseClicked(mouse(11, InputConstants.MOUSE_BUTTON_RIGHT), false);
        assertNull(spread.getFocused());

        // Six units per glyph. Drag from the start of ABCD to just after B.
        spread.mouseClicked(mouse(11, InputConstants.MOUSE_BUTTON_LEFT), false);
        assertFalse(spread.mouseDragged(mouse(23, InputConstants.MOUSE_BUTTON_RIGHT), 12, 0));
        assertTrue(spread.mouseDragged(mouse(23, InputConstants.MOUSE_BUTTON_LEFT), 12, 0));
        spread.mouseReleased(mouse(23, InputConstants.MOUSE_BUTTON_LEFT));
        assertTrue(spread.charTyped(new CharacterEvent('新')));
        assertEquals("新CD", left.getText());
        assertTrue(spread.keyPressed(new KeyEvent(InputConstants.KEY_BACKSPACE, 0, 0, false)));
        assertEquals("CD", left.getText());
    }

    @Test
    void cursorAndBackspaceKeepSupplementaryCharactersIntact() {
        Note note = new Note(10, "A\uD83D\uDCF7B");
        note.setFocused(true);
        note.setCursorToEnd();
        assertTrue(note.keyPressed(new KeyEvent(InputConstants.KEY_LEFT, 0, 0, false)));
        assertTrue(note.keyPressed(new KeyEvent(InputConstants.KEY_BACKSPACE, 0, 0, true)));
        assertEquals("AB", note.getText());
        assertTrue(note.charTyped(new CharacterEvent('X')));
        assertEquals("AXB", note.getText());
    }

    @Test
    void rejectedInputPreservesPositionAndChangingPagesRefreshesTheEditor() {
        Note note = new Note(10, "AB");
        note.setFocused(true);
        note.setCursorToEnd();
        note.textValidator = text -> text.length() <= 2;
        assertTrue(note.charTyped(new CharacterEvent('X')));
        assertEquals("AB", note.getText());
        assertTrue(note.keyPressed(new KeyEvent(InputConstants.KEY_BACKSPACE, 0, 0, false)));
        assertEquals("A", note.getText());
        note.setText("C");
        assertTrue(note.charTyped(new CharacterEvent('D')));
        assertEquals("CD", note.getText());
    }

    private static AbstractContainerEventHandler spread(Note... notes) {
        return new AbstractContainerEventHandler() {
            @Override
            public List<? extends GuiEventListener> children() {
                return List.of(notes);
            }
        };
    }

    private static MouseButtonEvent mouse(int x, int button) {
        return new MouseButtonEvent(x, 12, new MouseButtonInfo(button, 0));
    }

    // Real textbox, cursor, validator and event routing; no font assets or native SDL window required.
    private static class Note extends TextBox {
        final List<Boolean> nativeFocus = new ArrayList<>();

        Note(int x, String value) {
            this(x, new AtomicReference<>(value));
        }

        private Note(int x, AtomicReference<String> value) {
            super(new MonospaceFont(), x, 10, 114, 27, value::get, value::set);
        }

        // There is no Minecraft instance tracking the last input device in a unit test.
        @Override
        public boolean isMouseOver(double x, double y) {
            return isActive() && areCoordinatesInRectangle(x, y);
        }

        @Override
        void notifyTextInputFocus(boolean focused) {
            nativeFocus.add(focused);
        }
    }

    private static class MonospaceFont extends Font {
        private final StringSplitter metrics = new StringSplitter((codepoint, style) -> 6);

        MonospaceFont() {
            super(null);
        }

        @Override
        public StringSplitter getSplitter() {
            return metrics;
        }

        @Override
        public int width(String text) {
            return (int) metrics.stringWidth(text);
        }

        @Override
        public int width(FormattedText text) {
            return (int) metrics.stringWidth(text);
        }

        @Override
        public int wordWrapHeight(FormattedText text, int width) {
            return lineHeight * metrics.splitLines(text, width, Style.EMPTY).size();
        }
    }
}
