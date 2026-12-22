package com.playerapi.config.editor;

import com.mojang.blaze3d.platform.InputConstants;
import com.playerapi.config.theme.ConfigTheme;
import com.playerapi.config.theme.ThemeRenderer;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class ButtonEditor implements Editor {
   private static final int H = 16;
   private final Object owner;
   private final Field field;
   private final Runnable action;
   private final String text;
   private final int w;

   public ButtonEditor(Object owner, Field field, String text) {
      this.owner = owner;
      this.field = field;
      this.action = null;
      this.text = text;
      this.w = Math.max(44, Minecraft.getInstance().font.width(text) + 14);
   }

   public ButtonEditor(Runnable action, String text) {
      this.owner = null;
      this.field = null;
      this.action = action;
      this.text = text;
      this.w = Math.max(44, Minecraft.getInstance().font.width(text) + 14);
   }

   @Override
   public int width() {
      return this.w;
   }

   @Override
   public void render(GuiGraphicsExtractor ctx, Font font, int x, int y, int wd, int h, double mouseX, double mouseY) {
      ConfigTheme t = ConfigTheme.active();
      int by = y + (h - 16) / 2;
      boolean hot = mouseX >= x && mouseX <= x + wd && mouseY >= by && mouseY <= by + 16;
      ThemeRenderer.surface(ctx, hot ? t.buttonHoverTex : t.buttonTex, hot ? t.buttonHover : t.buttonBg, x, by, wd, 16);
      ThemeRenderer.text(ctx, font, this.text, x + (wd - ThemeRenderer.width(font, this.text)) / 2, by + (16 - 9) / 2 + 1, t.buttonFg);
   }

   @Override
   public boolean mouseClicked(double mx, double my, int x, int y, int wd, int h, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
         return false;
      }

      int by = y + (h - 16) / 2;
      if (mx >= x && mx <= x + wd && my >= by && my <= by + 16) {
         if (this.action != null) {
            this.action.run();
         } else {
            try {
               if (this.field.get(this.owner) instanceof Runnable run) {
                  run.run();
               }
            } catch (ReflectiveOperationException var13) {
            }
         }

         return true;
      } else {
         return false;
      }
   }
}
