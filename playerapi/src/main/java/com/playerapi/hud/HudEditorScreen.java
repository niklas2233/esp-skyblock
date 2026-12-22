package com.playerapi.hud;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends Screen {
   private static final int SCREEN_DIM = -1072689136;
   private static final int OUTLINE = 1728053247;
   private static final int OUTLINE_HOT = -8090;
   private static final int LABEL_BG = -1342177280;
   private static final int LABEL_FG = -2236963;
   private static final int HINT_FG = -4473925;
   private static final float SCROLL_STEP = 0.1F;
   private final String owner;
   private HudManager.Entry dragging;
   private double dragOffsetX;
   private double dragOffsetY;
   private double lastMouseX;
   private double lastMouseY;
   private final Map<String, float[]> snapshot = new HashMap<>();
   private boolean discarding;

   public HudEditorScreen(String owner) {
      super(Component.literal("HUD Editor"));
      this.owner = owner;
   }

   public boolean isPauseScreen() {
      return false;
   }

   protected void init() {
      this.snapshot.clear();

      for (HudManager.Entry e : HudManager.enabledEntries(this.owner)) {
         HudTransform t = e.transform();
         this.snapshot.put(e.element().id(), new float[]{t.getX(), t.getY(), t.getScale()});
      }

      int by = 6;
      int bh = 18;
      int bw = 92;
      this.addRenderableWidget(Button.builder(Component.literal("Save & Close"), b -> this.saveAndClose()).bounds(this.width - bw * 2 - 10, by, bw, bh).build());
      this.addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> this.cancel()).bounds(this.width - bw - 6, by, bw, bh).build());
   }

   public void extractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
      this.lastMouseX = mouseX;
      this.lastMouseY = mouseY;
      ctx.fill(0, 0, this.width, this.height, -1072689136);
      List<HudManager.Entry> entries = HudManager.enabledEntries(this.owner);
      HudManager.renderAll(this.owner, ctx, true);
      HudManager.Entry hot = this.dragging != null ? this.dragging : this.entryAt(mouseX, mouseY);

      for (HudManager.Entry e : entries) {
         HudTransform t = e.transform();
         int w = e.element().width();
         int h = e.element().height();
         int x0 = Math.round(t.screenX());
         int y0 = Math.round(t.screenY());
         int x1 = Math.round(t.screenX() + t.screenWidth(w));
         int y1 = Math.round(t.screenY() + t.screenHeight(h));
         boolean isHot = e == hot;
         drawBorder(ctx, x0, y0, x1, y1, isHot ? -8090 : 1728053247);
         if (isHot) {
            String label = e.element().displayName() + "  (" + Math.round(t.getScale() * 100.0F) + "%)";
            int lw = this.font.width(label);
            int ly = y0 - 9 - 2;
            if (ly < 1) {
               ly = y1 + 2;
            }

            ctx.fill(x0, ly - 1, x0 + lw + 4, ly + 9, -1342177280);
            ctx.text(this.font, label, x0 + 2, ly, -2236963, false);
         }
      }

      this.drawHints(ctx, this.font, entries.isEmpty());
      super.extractRenderState(ctx, mouseX, mouseY, delta);
   }

   private void drawHints(GuiGraphicsExtractor ctx, Font font, boolean empty) {
      String line = empty
         ? "No HUD elements are enabled — enable some in the mod's config, then reopen this editor."
         : "Drag to move  ·  Scroll to resize  ·  Backspace to reset  ·  Esc / Save saves  ·  Cancel discards";
      int lw = font.width(line);
      int x = (this.width - lw) / 2;
      int y = this.height - 9 - 6;
      ctx.fill(x - 4, y - 4, x + lw + 4, y + 9 + 2, -1342177280);
      ctx.text(font, line, x, y, -4473925, false);
   }

   private static void drawBorder(GuiGraphicsExtractor ctx, int x0, int y0, int x1, int y1, int color) {
      if (x1 > x0 && y1 > y0) {
         ctx.fill(x0, y0, x1, y0 + 1, color);
         ctx.fill(x0, y1 - 1, x1, y1, color);
         ctx.fill(x0, y0, x0 + 1, y1, color);
         ctx.fill(x1 - 1, y0, x1, y1, color);
      }
   }

   private HudManager.Entry entryAt(double mx, double my) {
      List<HudManager.Entry> entries = HudManager.enabledEntries(this.owner);

      for (int i = entries.size() - 1; i >= 0; i--) {
         HudManager.Entry e = entries.get(i);
         if (e.transform().contains(mx, my, e.element().width(), e.element().height())) {
            return e;
         }
      }

      return null;
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (super.mouseClicked(event, doubleClick)) {
         return true;
      }

      if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
         HudManager.Entry e = this.entryAt(event.x(), event.y());
         if (e != null) {
            this.dragging = e;
            this.dragOffsetX = event.x() - e.transform().screenX();
            this.dragOffsetY = event.y() - e.transform().screenY();
            return true;
         }
      }

      return false;
   }

   public boolean keyPressed(KeyEvent event) {
      if (event.key() == InputConstants.KEY_BACKSPACE) {
         HudManager.Entry e = this.dragging != null ? this.dragging : this.entryAt(this.lastMouseX, this.lastMouseY);
         if (e != null) {
            e.element().resetTransform(e.transform());
            return true;
         }
      }

      return super.keyPressed(event);
   }

   public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
      if (this.dragging != null) {
         float nx = (float)(event.x() - this.dragOffsetX);
         float ny = (float)(event.y() - this.dragOffsetY);
         HudTransform t = this.dragging.transform();
         int w = Math.round(t.screenWidth(this.dragging.element().width()));
         int h = Math.round(t.screenHeight(this.dragging.element().height()));
         nx = clamp(nx, -w + 8, this.width - 8);
         ny = clamp(ny, -h + 8, this.height - 8);
         t.moveTo(nx, ny);
         return true;
      } else {
         return super.mouseDragged(event, dragX, dragY);
      }
   }

   public boolean mouseReleased(MouseButtonEvent event) {
      if (this.dragging != null && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
         this.dragging = null;
         return true;
      } else {
         return super.mouseReleased(event);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      HudManager.Entry e = this.dragging != null ? this.dragging : this.entryAt(mouseX, mouseY);
      if (e != null && scrollY != 0.0) {
         e.transform().addScale((float)(scrollY * 0.1F));
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
      }
   }

   private void saveAndClose() {
      this.discarding = false;
      this.onClose();
   }

   private void cancel() {
      for (HudManager.Entry e : HudManager.enabledEntries(this.owner)) {
         float[] s = this.snapshot.get(e.element().id());
         if (s != null) {
            e.transform().moveTo(s[0], s[1]);
            e.transform().setScale(s[2]);
         }
      }

      this.discarding = true;
      this.onClose();
   }

   public void onClose() {
      if (!this.discarding) {
         HudManager.fireSave(this.owner);
      }

      super.onClose();
   }

   private static float clamp(float v, float lo, float hi) {
      return Math.max(lo, Math.min(hi, v));
   }
}
