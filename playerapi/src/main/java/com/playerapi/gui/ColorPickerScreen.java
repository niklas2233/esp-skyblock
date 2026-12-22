package com.playerapi.gui;

import java.util.Locale;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ColorPickerScreen extends Screen {
   private static final int DIM = -1341124592;
   private static final int SQ = 120;
   private static final int BAR_W = 14;
   private static final int GAP = 12;
   private final Screen parent;
   private final IntConsumer onPick;
   private float hue;
   private float sat;
   private float val;
   private int sx;
   private int sy;
   private int bx;
   private EditBox hexBox;
   private boolean syncingHex;
   private int drag = 0;

   public ColorPickerScreen(Screen parent, int initialRgb, IntConsumer onPick) {
      super(Component.literal("Pick a Colour"));
      this.parent = parent;
      this.onPick = onPick;
      float[] hsv = rgbToHsv(initialRgb & 16777215);
      this.hue = hsv[0];
      this.sat = hsv[1];
      this.val = hsv[2];
   }

   public boolean isPauseScreen() {
      return false;
   }

   protected void init() {
      int totalW = 146;
      this.sx = (this.width - totalW) / 2;
      this.sy = this.height / 2 - 60 - 6;
      this.bx = this.sx + 120 + 12;
      this.hexBox = new EditBox(this.font, this.sx, this.sy + 120 + 8, 120, 16, Component.literal("hex"));
      this.hexBox.setMaxLength(7);
      this.hexBox.setValue("#" + this.hex());
      this.hexBox.setResponder(this::onHexTyped);
      this.addRenderableWidget(this.hexBox);
      this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.close()).bounds(this.sx, this.sy + 120 + 30, 146, 18).build());
   }

   private void close() {
      if (this.minecraft != null) {
         this.minecraft.gui.setScreen(this.parent);
      }
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (super.mouseClicked(event, doubleClick)) {
         return true;
      } else {
         double mx = event.x();
         double my = event.y();
         if (inRect(mx, my, this.sx, this.sy, 120, 120)) {
            this.drag = 1;
            this.updateSquare(mx, my);
            return true;
         } else if (inRect(mx, my, this.bx, this.sy, 14, 120)) {
            this.drag = 2;
            this.updateHue(my);
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
      if (this.drag == 1) {
         this.updateSquare(event.x(), event.y());
         return true;
      } else if (this.drag == 2) {
         this.updateHue(event.y());
         return true;
      } else {
         return super.mouseDragged(event, dragX, dragY);
      }
   }

   public boolean mouseReleased(MouseButtonEvent event) {
      this.drag = 0;
      return super.mouseReleased(event);
   }

   private void updateSquare(double mx, double my) {
      this.sat = clamp01((float)(mx - this.sx) / 120.0F);
      this.val = 1.0F - clamp01((float)(my - this.sy) / 120.0F);
      this.pushColor();
   }

   private void updateHue(double my) {
      this.hue = clamp01((float)(my - this.sy) / 120.0F);
      this.pushColor();
   }

   private void onHexTyped(String s) {
      if (!this.syncingHex) {
         String hex = s.startsWith("#") ? s.substring(1) : s;
         if (hex.length() == 6) {
            try {
               float[] hsv = rgbToHsv(Integer.parseInt(hex, 16) & 16777215);
               this.hue = hsv[0];
               this.sat = hsv[1];
               this.val = hsv[2];
               if (this.onPick != null) {
                  this.onPick.accept(this.rgb());
               }
            } catch (NumberFormatException var4) {
            }
         }
      }
   }

   private void pushColor() {
      if (this.onPick != null) {
         this.onPick.accept(this.rgb());
      }

      this.syncingHex = true;
      this.hexBox.setValue("#" + this.hex());
      this.syncingHex = false;
   }

   public void extractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
      ctx.fill(0, 0, this.width, this.height, -1341124592);
      String title = this.getTitle().getString();
      ctx.text(this.font, title, this.sx, this.sy - 14, -1, false);

      for (int i = 0; i < 120; i++) {
         float s = i / 119.0F;
         int top = 0xFF000000 | hsvToRgb(this.hue, s, 1.0F);
         ctx.fillGradient(this.sx + i, this.sy, this.sx + i + 1, this.sy + 120, top, -16777216);
      }

      drawBorder(ctx, this.sx - 1, this.sy - 1, this.sx + 120 + 1, this.sy + 120 + 1, -16777216);
      int mkx = this.sx + Math.round(this.sat * 119.0F);
      int mky = this.sy + Math.round((1.0F - this.val) * 119.0F);
      int ring = this.val > 0.5F ? -16777216 : -1;
      drawBorder(ctx, mkx - 3, mky - 3, mkx + 4, mky + 4, ring);

      for (int i = 0; i < 120; i++) {
         float h = i / 119.0F;
         ctx.fill(this.bx, this.sy + i, this.bx + 14, this.sy + i + 1, 0xFF000000 | hsvToRgb(h, 1.0F, 1.0F));
      }

      drawBorder(ctx, this.bx - 1, this.sy - 1, this.bx + 14 + 1, this.sy + 120 + 1, -16777216);
      int hy = this.sy + Math.round(this.hue * 119.0F);
      drawBorder(ctx, this.bx - 2, hy - 1, this.bx + 14 + 2, hy + 2, -1);
      int pv = this.sx + 120 + 12;
      ctx.fill(pv, this.sy + 120 + 8, pv + 14, this.sy + 120 + 24, 0xFF000000 | this.rgb());
      super.extractRenderState(ctx, mouseX, mouseY, delta);
   }

   private static void drawBorder(GuiGraphicsExtractor ctx, int x0, int y0, int x1, int y1, int c) {
      ctx.fill(x0, y0, x1, y0 + 1, c);
      ctx.fill(x0, y1 - 1, x1, y1, c);
      ctx.fill(x0, y0, x0 + 1, y1, c);
      ctx.fill(x1 - 1, y0, x1, y1, c);
   }

   private int rgb() {
      return hsvToRgb(this.hue, this.sat, this.val);
   }

   private String hex() {
      return String.format(Locale.ROOT, "%06X", this.rgb());
   }

   private static int hsvToRgb(float h, float s, float v) {
      float r = 0.0F;
      float g = 0.0F;
      float b = 0.0F;
      float i = (float)Math.floor(h * 6.0F);
      float f = h * 6.0F - i;
      float p = v * (1.0F - s);
      float q = v * (1.0F - f * s);
      float t = v * (1.0F - (1.0F - f) * s);
      switch ((int)i % 6) {
         case 0:
            r = v;
            g = t;
            b = p;
            break;
         case 1:
            r = q;
            g = v;
            b = p;
            break;
         case 2:
            r = p;
            g = v;
            b = t;
            break;
         case 3:
            r = p;
            g = q;
            b = v;
            break;
         case 4:
            r = t;
            g = p;
            b = v;
            break;
         case 5:
            r = v;
            g = p;
            b = q;
      }

      return Math.round(r * 255.0F) << 16 | Math.round(g * 255.0F) << 8 | Math.round(b * 255.0F);
   }

   private static float[] rgbToHsv(int rgb) {
      float r = (rgb >> 16 & 0xFF) / 255.0F;
      float g = (rgb >> 8 & 0xFF) / 255.0F;
      float b = (rgb & 0xFF) / 255.0F;
      float max = Math.max(r, Math.max(g, b));
      float min = Math.min(r, Math.min(g, b));
      float d = max - min;
      float h = 0.0F;
      if (d != 0.0F) {
         if (max == r) {
            h = (g - b) / d % 6.0F;
         } else if (max == g) {
            h = (b - r) / d + 2.0F;
         } else {
            h = (r - g) / d + 4.0F;
         }

         h /= 6.0F;
         if (h < 0.0F) {
            h++;
         }
      }

      float s = max == 0.0F ? 0.0F : d / max;
      return new float[]{h, s, max};
   }

   private static float clamp01(float v) {
      return Math.max(0.0F, Math.min(1.0F, v));
   }

   private static boolean inRect(double mx, double my, int x, int y, int w, int h) {
      return mx >= x && mx < x + w && my >= y && my < y + h;
   }
}
