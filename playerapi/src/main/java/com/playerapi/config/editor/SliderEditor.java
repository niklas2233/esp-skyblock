package com.playerapi.config.editor;

import com.mojang.blaze3d.platform.InputConstants;
import com.playerapi.config.theme.ConfigTheme;
import com.playerapi.config.theme.ThemeRenderer;
import java.lang.reflect.Field;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class SliderEditor implements Editor {
   private static final int W = 90;
   private static final int H = 12;
   private final Object owner;
   private final Field field;
   private final double min;
   private final double max;
   private final double step;
   private final boolean whole;

   public SliderEditor(Object owner, Field field, double min, double max, double step) {
      this.owner = owner;
      this.field = field;
      this.min = min;
      this.max = max;
      this.step = step <= 0.0 ? 1.0 : step;
      Class<?> t = field.getType();
      this.whole = t == int.class || t == Integer.class || t == long.class || t == Long.class;
   }

   private double get() {
      try {
         return this.field.get(this.owner) instanceof Number n ? n.doubleValue() : this.min;
      } catch (ReflectiveOperationException e) {
         return this.min;
      }
   }

   private void set(double v) {
      v = this.snap(this.clamp(v));

      try {
         Class<?> t = this.field.getType();
         if (t == int.class || t == Integer.class) {
            this.field.setInt(this.owner, (int)Math.round(v));
         } else if (t == long.class || t == Long.class) {
            this.field.setLong(this.owner, Math.round(v));
         } else if (t != float.class && t != Float.class) {
            this.field.setDouble(this.owner, v);
         } else {
            this.field.setFloat(this.owner, (float)v);
         }
      } catch (ReflectiveOperationException var4) {
      }
   }

   private double clamp(double v) {
      return Math.max(this.min, Math.min(this.max, v));
   }

   private double snap(double v) {
      double snapped = this.min + Math.round((v - this.min) / this.step) * this.step;
      return Math.max(this.min, Math.min(this.max, snapped));
   }

   @Override
   public int width() {
      return 90;
   }

   @Override
   public void render(GuiGraphicsExtractor ctx, Font font, int x, int y, int w, int h, double mouseX, double mouseY) {
      ConfigTheme t = ConfigTheme.active();
      double val = this.get();
      double frac = this.max > this.min ? (this.clamp(val) - this.min) / (this.max - this.min) : 0.0;
      int by = y + (h - 12) / 2;
      int trackY = by + 6 - 1;
      ctx.fill(x, trackY, x + 90, trackY + 2, t.sliderTrack);
      int fillW = (int)Math.round(frac * 90.0);
      ctx.fill(x, trackY, x + fillW, trackY + 2, t.sliderFill);
      int knobX = x + Math.max(0, Math.min(86, fillW - 2));
      ctx.fill(knobX, by, knobX + 4, by + 12, t.sliderKnob);
      String s = this.whole ? String.valueOf(Math.round(val)) : trim(val);
      ThemeRenderer.text(ctx, font, s, x - ThemeRenderer.width(font, s) - 6, y + (h - 9) / 2, t.widgetFg);
   }

   private static String trim(double v) {
      return v == Math.floor(v) ? String.valueOf((long)v) : String.format(Locale.ROOT, "%.2f", v);
   }

   @Override
   public boolean mouseClicked(double mx, double my, int x, int y, int w, int h, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
         return false;
      } else {
         int by = y + (h - 12) / 2;
         if (mx >= x - 4 && mx <= x + 90 + 4 && my >= by - 3 && my <= by + 12 + 3) {
            this.setFromMouse(mx, x);
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public boolean mouseDragged(double mx, double my, int x, int y, int w, int h) {
      this.setFromMouse(mx, x);
      return true;
   }

   private void setFromMouse(double mx, int x) {
      double frac = (mx - x) / 90.0;
      this.set(this.min + frac * (this.max - this.min));
   }
}
