package com.playerapi.config.editor;

import com.mojang.blaze3d.platform.InputConstants;
import com.playerapi.config.theme.ConfigTheme;
import com.playerapi.config.theme.ThemeRenderer;
import java.lang.reflect.Field;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class KeybindEditor implements Editor {
   private static final int W = 84;
   private static final int H = 14;
   private final Object owner;
   private final Field field;
   private boolean listening;

   public KeybindEditor(Object owner, Field field) {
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

   private void set(int key) {
      try {
         this.field.setInt(this.owner, key);
      } catch (ReflectiveOperationException var3) {
      }
   }

   @Override
   public int width() {
      return 84;
   }

   @Override
   public void render(GuiGraphicsExtractor ctx, Font font, int x, int y, int w, int h, double mouseX, double mouseY) {
      ConfigTheme t = ConfigTheme.active();
      int by = y + (h - 14) / 2;
      ctx.fill(x, by, x + 84, by + 14, this.listening ? t.catSelected : t.enumBox);
      String label = this.listening ? "> press <" : keyName(this.get());
      ThemeRenderer.text(ctx, font, label, x + (84 - ThemeRenderer.width(font, label)) / 2, by + (14 - 9) / 2 + 1, t.widgetFg);
   }

   private static String keyName(int key) {
      if (key == -1) {
         return "NONE";
      }

      return InputConstants.Type.KEYBOARD.getOrCreate(key).getDisplayName().getString().toUpperCase(Locale.ROOT);
   }

   @Override
   public boolean mouseClicked(double mx, double my, int x, int y, int w, int h, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
         return false;
      } else {
         int by = y + (h - 14) / 2;
         if (mx >= x && mx <= x + 84 && my >= by && my <= by + 14) {
            this.listening = true;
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
      if (!focused) {
         this.listening = false;
      }
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.listening) {
         return false;
      }

      this.set(keyCode == InputConstants.KEY_ESCAPE ? -1 : keyCode);
      this.listening = false;
      return true;
   }
}
