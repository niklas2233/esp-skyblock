package com.playerapi.config.editor;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class MapToggleEditor implements Editor {
   private final Map<String, Boolean> map;
   private final String key;

   public MapToggleEditor(Map<String, Boolean> map, String key) {
      this.map = map;
      this.key = key;
   }

   private boolean get() {
      return Boolean.TRUE.equals(this.map.get(this.key));
   }

   @Override
   public int width() {
      return 46;
   }

   @Override
   public void render(GuiGraphicsExtractor ctx, Font font, int x, int y, int w, int h, double mouseX, double mouseY) {
      BooleanEditor.drawToggle(ctx, font, x, y, h, this.get());
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int x, int y, int w, int h, int button) {
      if (button == InputConstants.MOUSE_BUTTON_LEFT && BooleanEditor.hitToggle(mouseX, mouseY, x, y, h)) {
         this.map.put(this.key, !this.get());
         return true;
      } else {
         return false;
      }
   }
}
