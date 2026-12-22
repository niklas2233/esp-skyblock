package com.playerapi.config.editor;

import com.mojang.blaze3d.platform.InputConstants;
import com.playerapi.config.theme.ConfigTheme;
import com.playerapi.config.theme.Surface;
import com.playerapi.config.theme.ThemeRenderer;
import java.lang.reflect.Field;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class BooleanEditor implements Editor {
   static final int W = 46;
   static final int H = 16;
   private static final int KNOB = 12;
   private final Object owner;
   private final Field field;

   public BooleanEditor(Object owner, Field field) {
      this.owner = owner;
      this.field = field;
   }

   private boolean get() {
      try {
         return this.field.getBoolean(this.owner);
      } catch (ReflectiveOperationException e) {
         return false;
      }
   }

   private void set(boolean v) {
      try {
         this.field.setBoolean(this.owner, v);
      } catch (ReflectiveOperationException var3) {
      }
   }

   @Override
   public int width() {
      return 46;
   }

   @Override
   public void render(GuiGraphicsExtractor ctx, Font font, int x, int y, int w, int h, double mouseX, double mouseY) {
      drawToggle(ctx, font, x, y, h, this.get());
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int x, int y, int w, int h, int button) {
      if (button == InputConstants.MOUSE_BUTTON_LEFT && hitToggle(mouseX, mouseY, x, y, h)) {
         this.set(!this.get());
         return true;
      } else {
         return false;
      }
   }

   static void drawToggle(GuiGraphicsExtractor ctx, Font font, int x, int y, int h, boolean on) {
      ConfigTheme t = ConfigTheme.active();
      int by = y + (h - 16) / 2;
      ThemeRenderer.surface(ctx, on ? t.toggleOnTex : t.toggleOffTex, on ? t.toggleOn : t.toggleOff, x, by, 46, 16);
      Surface knobTex = on
         ? (t.toggleKnobOnTex != null ? t.toggleKnobOnTex : t.toggleKnobTex)
         : (t.toggleKnobOffTex != null ? t.toggleKnobOffTex : t.toggleKnobTex);
      int inset = 2;
      int knobX = on ? x + 46 - 12 - inset : x + inset;
      ThemeRenderer.surface(ctx, knobTex, t.toggleKnob, knobX, by + inset, 12, 12);
      String s = on ? "ON" : "OFF";
      int tx = on ? x + 5 : x + 12 + inset + 3;
      ThemeRenderer.text(ctx, font, s, tx, by + (16 - 9) / 2 + 1, t.widgetFg);
   }

   static boolean hitToggle(double mx, double my, int x, int y, int h) {
      int by = y + (h - 16) / 2;
      return mx >= x && mx <= x + 46 && my >= by && my <= by + 16;
   }
}
