package com.playerapi.config.editor;

import com.mojang.blaze3d.platform.InputConstants;
import com.playerapi.config.theme.ConfigTheme;
import com.playerapi.config.theme.ThemeRenderer;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class TextEditor implements Editor {
   private static final int W = 124;
   private static final int H = 14;
   private static final int INSET = 4;
   private final Object owner;
   private final Field field;
   private boolean focused;
   private int caret;
   private int anchor;
   private int view;

   public TextEditor(Object owner, Field field) {
      this.owner = owner;
      this.field = field;
   }

   private String get() {
      try {
         Object v = this.field.get(this.owner);
         return v == null ? "" : v.toString();
      } catch (ReflectiveOperationException e) {
         return "";
      }
   }

   private void set(String s) {
      try {
         this.field.set(this.owner, s);
      } catch (ReflectiveOperationException var3) {
      }
   }

   @Override
   public int width() {
      return 124;
   }

   @Override
   public void render(GuiGraphicsExtractor ctx, Font font, int x, int y, int w, int h, double mouseX, double mouseY) {
      ConfigTheme t = ConfigTheme.active();
      String text = this.get();
      this.clampCaret(text);
      int by = y + (h - 14) / 2;
      ThemeRenderer.surface(ctx, t.inputBox, this.focused ? t.boxFocus : t.boxBg, x, by, 124, 14);
      if (this.focused) {
         drawBorder(ctx, x - 1, by - 1, x + 124 + 1, by + 14 + 1, t.border);
      }

      int maxW = 116;
      int tx = x + 4;
      int ty = by + (14 - 9) / 2 + 1;
      if (this.view > this.caret) {
         this.view = this.caret;
      }

      while (ThemeRenderer.width(font, text.substring(this.view, this.caret)) > maxW) {
         this.view++;
      }

      int end = this.view;

      while (end < text.length() && ThemeRenderer.width(font, text.substring(this.view, end + 1)) <= maxW) {
         end++;
      }

      String shown = text.substring(this.view, end);
      if (this.focused && this.anchor != this.caret) {
         int selL = Math.max(this.view, Math.min(this.anchor, this.caret));
         int selR = Math.min(end, Math.max(this.anchor, this.caret));
         if (selR > selL) {
            int hx0 = tx + ThemeRenderer.width(font, text.substring(this.view, selL));
            int hx1 = tx + ThemeRenderer.width(font, text.substring(this.view, selR));
            ctx.fill(hx0, by + 2, hx1, by + 14 - 2, t.border);
         }
      }

      ThemeRenderer.text(ctx, font, shown, tx, ty, t.labelFg);
      if (this.focused) {
         int cx = tx + ThemeRenderer.width(font, text.substring(this.view, this.caret));
         ctx.fill(cx, by + 2, cx + 1, by + 14 - 2, t.labelFg);
      }
   }

   private static void drawBorder(GuiGraphicsExtractor ctx, int x0, int y0, int x1, int y1, int c) {
      ctx.fill(x0, y0, x1, y0 + 1, c);
      ctx.fill(x0, y1 - 1, x1, y1, c);
      ctx.fill(x0, y0, x0 + 1, y1, c);
      ctx.fill(x1 - 1, y0, x1, y1, c);
   }

   @Override
   public boolean mouseClicked(double mx, double my, int x, int y, int w, int h, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
         return false;
      }

      int by = y + (h - 14) / 2;
      if (mx >= x && mx <= x + 124 && my >= by && my <= by + 14) {
         int idx = this.indexAt(mx, x);
         this.caret = idx;
         if (!shiftDown()) {
            this.anchor = idx;
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseDragged(double mx, double my, int x, int y, int w, int h) {
      this.caret = this.indexAt(mx, x);
      return true;
   }

   private int indexAt(double mx, int x) {
      Font font = Minecraft.getInstance().font;
      String text = this.get();
      int tx = x + 4;

      for (int i = this.view; i < text.length(); i++) {
         int wHere = ThemeRenderer.width(font, text.substring(this.view, i));
         int wNext = ThemeRenderer.width(font, text.substring(this.view, i + 1));
         if (mx < tx + (wHere + wNext) / 2.0) {
            return i;
         }
      }

      return text.length();
   }

   @Override
   public boolean grabsInput() {
      return true;
   }

   @Override
   public void setFocused(boolean focused) {
      this.focused = focused;
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.focused) {
         return false;
      }

      String s = this.get();
      this.clampCaret(s);
      boolean shift = shiftDown();
      boolean ctrl = ctrlDown();
      if (ctrl) {
         // Shortcuts follow the keyboard layout (keycode); navigation below uses physical keys.
         switch (scanCode) {
            case InputConstants.KEYCODE_A:
               this.anchor = 0;
               this.caret = s.length();
               return true;
            case InputConstants.KEYCODE_C:
               this.copy(s);
               return true;
            case InputConstants.KEYCODE_V:
               this.paste();
               return true;
            case InputConstants.KEYCODE_X:
               this.copy(s);
               this.deleteSelection(this.get());
               return true;
         }
      }

      switch (keyCode) {
         case InputConstants.KEY_RETURN:
         case InputConstants.KEY_NUMPADENTER:
            return true;
         case InputConstants.KEY_BACKSPACE:
            if (this.anchor != this.caret) {
               this.deleteSelection(s);
            } else if (this.caret > 0) {
               int from = ctrl ? prevWord(s, this.caret) : this.caret - 1;
               this.set(s.substring(0, from) + s.substring(this.caret));
               this.caret = this.anchor = from;
            }

            return true;
         case InputConstants.KEY_DELETE:
            if (this.anchor != this.caret) {
               this.deleteSelection(s);
            } else if (this.caret < s.length()) {
               int to = ctrl ? nextWord(s, this.caret) : this.caret + 1;
               this.set(s.substring(0, this.caret) + s.substring(to));
               this.anchor = this.caret;
            }

            return true;
         case InputConstants.KEY_RIGHT:
            this.moveTo(ctrl ? nextWord(s, this.caret) : Math.min(s.length(), this.caret + 1), shift);
            return true;
         case InputConstants.KEY_LEFT:
            this.moveTo(ctrl ? prevWord(s, this.caret) : Math.max(0, this.caret - 1), shift);
            return true;
         case InputConstants.KEY_HOME:
            this.moveTo(0, shift);
            return true;
         case InputConstants.KEY_END:
            this.moveTo(s.length(), shift);
            return true;
      }

      return false;
   }

   @Override
   public boolean charTyped(char c) {
      if (!this.focused) {
         return false;
      } else if (c >= ' ' && c != 127) {
         this.insert(String.valueOf(c));
         return true;
      } else {
         return false;
      }
   }

   private void moveTo(int pos, boolean extendSelection) {
      this.caret = pos;
      if (!extendSelection) {
         this.anchor = pos;
      }
   }

   private void insert(String in) {
      String s = this.get();
      int l = Math.min(this.anchor, this.caret);
      int r = Math.max(this.anchor, this.caret);
      this.set(s.substring(0, l) + in + s.substring(r));
      this.caret = this.anchor = l + in.length();
   }

   private void deleteSelection(String s) {
      int l = Math.min(this.anchor, this.caret);
      int r = Math.max(this.anchor, this.caret);
      if (l != r) {
         this.set(s.substring(0, l) + s.substring(r));
         this.caret = this.anchor = l;
      }
   }

   private void copy(String s) {
      if (this.anchor != this.caret) {
         int l = Math.min(this.anchor, this.caret);
         int r = Math.max(this.anchor, this.caret);
         Minecraft.getInstance().keyboardHandler.setClipboard(s.substring(l, r));
      }
   }

   private void paste() {
      String clip = Minecraft.getInstance().keyboardHandler.getClipboard();
      if (clip != null && !clip.isEmpty()) {
         this.insert(clip.replaceAll("[\\r\\n]", " "));
      }
   }

   private void clampCaret(String s) {
      this.caret = Math.max(0, Math.min(this.caret, s.length()));
      this.anchor = Math.max(0, Math.min(this.anchor, s.length()));
      if (this.view > s.length()) {
         this.view = 0;
      }
   }

   private static boolean shiftDown() {
      return InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
   }

   private static boolean ctrlDown() {
      return InputConstants.isKeyDown(InputConstants.KEY_LCONTROL) || InputConstants.isKeyDown(InputConstants.KEY_RCONTROL);
   }

   private static int prevWord(String s, int i) {
      int p = i;

      while (p > 0 && s.charAt(p - 1) == ' ') {
         p--;
      }

      while (p > 0 && s.charAt(p - 1) != ' ') {
         p--;
      }

      return p;
   }

   private static int nextWord(String s, int i) {
      int p = i;

      while (p < s.length() && s.charAt(p) != ' ') {
         p++;
      }

      while (p < s.length() && s.charAt(p) == ' ') {
         p++;
      }

      return p;
   }
}
