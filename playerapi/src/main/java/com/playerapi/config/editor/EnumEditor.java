package com.playerapi.config.editor;

import com.mojang.blaze3d.platform.InputConstants;
import com.playerapi.config.theme.ConfigTheme;
import com.playerapi.config.theme.ThemeRenderer;
import java.lang.reflect.Field;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class EnumEditor implements Editor {
   private static final int W = 104;
   private static final int ARROW = 12;
   private static final int H = 14;
   private final Object owner;
   private final Field field;
   private final Object[] values;

   public EnumEditor(Object owner, Field field) {
      this.owner = owner;
      this.field = field;
      this.values = field.getType().getEnumConstants();
   }

   private int index() {
      try {
         Object cur = this.field.get(this.owner);

         for (int i = 0; i < this.values.length; i++) {
            if (this.values[i] == cur) {
               return i;
            }
         }
      } catch (ReflectiveOperationException var3) {
      }

      return 0;
   }

   private void step(int delta) {
      if (this.values != null && this.values.length != 0) {
         int n = ((this.index() + delta) % this.values.length + this.values.length) % this.values.length;

         try {
            this.field.set(this.owner, this.values[n]);
         } catch (ReflectiveOperationException var4) {
         }
      }
   }

   @Override
   public int width() {
      return 104;
   }

   @Override
   public void render(GuiGraphicsExtractor ctx, Font font, int x, int y, int w, int h, double mouseX, double mouseY) {
      ConfigTheme t = ConfigTheme.active();
      int by = y + (h - 14) / 2;
      int rx = x + 104 - 12;
      ctx.fill(x, by, x + 12, by + 14, t.enumArrow);
      ThemeRenderer.text(ctx, font, "<", x + (12 - ThemeRenderer.width(font, "<")) / 2, by + (14 - 9) / 2 + 1, t.widgetFg);
      ctx.fill(rx, by, rx + 12, by + 14, t.enumArrow);
      ThemeRenderer.text(ctx, font, ">", rx + (12 - ThemeRenderer.width(font, ">")) / 2, by + (14 - 9) / 2 + 1, t.widgetFg);
      ctx.fill(x + 12, by, rx, by + 14, t.enumBox);
      String s = this.values != null && this.values.length != 0 ? String.valueOf(this.values[this.index()]) : "-";
      int mid = x + 52;
      ThemeRenderer.text(ctx, font, s, mid - ThemeRenderer.width(font, s) / 2, by + (14 - 9) / 2 + 1, t.widgetFg);
   }

   @Override
   public boolean mouseClicked(double mx, double my, int x, int y, int w, int h, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
         return false;
      }

      int by = y + (h - 14) / 2;
      if (!(my < by) && !(my > by + 14) && !(mx < x) && !(mx > x + 104)) {
         if (mx <= x + 12) {
            this.step(-1);
         } else {
            this.step(1);
         }

         return true;
      } else {
         return false;
      }
   }
}
