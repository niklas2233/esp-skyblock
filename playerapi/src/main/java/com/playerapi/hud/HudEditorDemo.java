package com.playerapi.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class HudEditorDemo {
   private static final String OWNER = "playerapi";
   private static boolean registered = false;

   private HudEditorDemo() {
   }

   public static void open() {
      if (!registered) {
         HudManager.register(
            "playerapi",
            new HudEditorDemo.PanelElement(
               "demo_stats", "Demo Stats", -12259772, new String[][]{{"Score", "312"}, {"Secrets", "7 / 10"}, {"Crypts", "5"}}, 6.0F, 6.0F
            ),
            new HudTransform(6.0F, 6.0F)
         );
         HudManager.register(
            "playerapi",
            new HudEditorDemo.PanelElement("demo_timer", "Demo Timer", -12281345, new String[][]{{"Time", "12:04"}, {"Pace", "300 @ 6:30"}}, 6.0F, 90.0F),
            new HudTransform(6.0F, 90.0F)
         );
         HudManager.onSave("playerapi", () -> System.out.println("[PlayerAPI] HUD editor demo closed — (a real mod would persist transforms here)."));
         registered = true;
      }

      HudManager.openEditor("playerapi");
   }

   private record PanelElement(String id, String title, int color, String[][] rows, float defX, float defY) implements HudElement {
      private static final int W = 150;
      private static final int HEADER = 13;
      private static final int LINE = 11;
      private static final int PAD = 5;

      @Override
      public String displayName() {
         return this.title;
      }

      @Override
      public int width() {
         return 150;
      }

      @Override
      public int height() {
         return 19 + this.rows.length * 11 + 5;
      }

      @Override
      public void resetTransform(HudTransform t) {
         t.moveTo(this.defX, this.defY);
         t.setScale(1.0F);
      }

      @Override
      public void render(GuiGraphicsExtractor ctx, boolean preview) {
         Font f = Minecraft.getInstance().font;
         int h = this.height();
         ctx.fill(0, 0, 150, h, -1073741824);
         ctx.fill(0, 0, 3, h, this.color);
         ctx.fill(3, 0, 150, 13, 419430399);
         ctx.fill(3, 13, 150, 14, 822083583);
         ctx.text(f, this.title, 7, 3, -5592406, false);
         int y = 19;

         for (String[] kv : this.rows) {
            ctx.text(f, kv[0], 7, y, -10066330, false);
            ctx.text(f, kv[1], 60, y, -3355444, false);
            y += 11;
         }
      }
   }
}
