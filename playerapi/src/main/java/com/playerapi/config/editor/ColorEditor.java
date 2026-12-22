package com.playerapi.config.editor;

import com.mojang.blaze3d.platform.InputConstants;
import com.playerapi.config.theme.ConfigTheme;
import com.playerapi.config.theme.ThemeRenderer;
import com.playerapi.gui.ColorPickerScreen;
import java.lang.reflect.Field;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public final class ColorEditor implements Editor {
   private static final int SWATCH = 14;
   private static final int W = 90;
   private static final int H = 14;
   private final Object owner;
   private final Field field;
   private boolean focused;
   private String buffer = "";

   public ColorEditor(Object owner, Field field) {
      this.owner = owner;
      this.field = field;
   }

   private int get() {
      try {
         return this.field.getInt(this.owner);
      } catch (ReflectiveOperationException e) {
         return -1;
      }
   }

   private void setRgb(int rgb) {
      int alpha = this.get() & 0xFF000000;
      if (alpha == 0) {
         alpha = -16777216;
      }

      try {
         this.field.setInt(this.owner, alpha | rgb & 16777215);
      } catch (ReflectiveOperationException var4) {
      }
   }

   @Override
   public int width() {
      return 108;
   }

   @Override
   public void render(GuiGraphicsExtractor ctx, Font font, int x, int y, int w, int h, double mouseX, double mouseY) {
      ConfigTheme t = ConfigTheme.active();
      int by = y + (h - 14) / 2;
      int rgb = this.get() & 16777215;
      int sy = y + (h - 14) / 2;
      ctx.fill(x, sy, x + 14, sy + 14, 0xFF000000 | rgb);
      int bx = x + 14 + 4;
      ThemeRenderer.surface(ctx, t.inputBox, this.focused ? t.boxFocus : t.boxBg, bx, by, 90, 14);
      if (this.focused) {
         drawBorder(ctx, bx - 1, by - 1, bx + 90 + 1, by + 14 + 1, t.border);
      }

      String shown = "#" + (this.focused ? this.buffer : String.format(Locale.ROOT, "%06X", rgb));
      int tx = bx + 4;
      ThemeRenderer.text(ctx, font, shown, tx, by + (14 - 9) / 2 + 1, t.widgetFg);
      if (this.focused) {
         int cx = tx + ThemeRenderer.width(font, shown);
         ctx.fill(cx, by + 2, cx + 1, by + 14 - 2, t.widgetFg);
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
      } else {
         int by = y + (h - 14) / 2;
         int sy = y + (h - 14) / 2;
         int bx = x + 14 + 4;
         if (mx >= x && mx <= x + 14 && my >= sy && my <= sy + 14) {
            Screen parent = Minecraft.getInstance().gui.screen();
            Minecraft.getInstance().gui.setScreen(new ColorPickerScreen(parent, this.get(), rgb -> this.setRgb(rgb)));
            return true;
         } else if (mx >= bx && mx <= bx + 90 && my >= by && my <= by + 14) {
            this.buffer = String.format(Locale.ROOT, "%06X", this.get() & 16777215);
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public boolean grabsInput() {
      return true;
   }

   @Override
   public void setFocused(boolean focused) {
      this.focused = focused;
      if (focused) {
         this.buffer = String.format(Locale.ROOT, "%06X", this.get() & 16777215);
      }
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.focused) {
         return false;
      }

      if (keyCode == InputConstants.KEY_BACKSPACE) {
         if (!this.buffer.isEmpty()) {
            this.buffer = this.buffer.substring(0, this.buffer.length() - 1);
         }

         this.commit();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean charTyped(char c) {
      if (!this.focused) {
         return false;
      } else if (isHex(c) && this.buffer.length() < 6) {
         this.buffer = this.buffer + Character.toUpperCase(c);
         this.commit();
         return true;
      } else {
         return false;
      }
   }

   private void commit() {
      if (this.buffer.length() == 6) {
         try {
            this.setRgb(Integer.parseInt(this.buffer, 16));
         } catch (NumberFormatException var2) {
         }
      }
   }

   private static boolean isHex(char c) {
      return c >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c >= 'A' && c <= 'F';
   }
}
