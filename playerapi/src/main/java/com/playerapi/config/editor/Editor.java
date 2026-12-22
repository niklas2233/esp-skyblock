package com.playerapi.config.editor;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface Editor {
   int width();

   void render(GuiGraphicsExtractor var1, Font var2, int var3, int var4, int var5, int var6, double var7, double var9);

   default boolean mouseClicked(double mouseX, double mouseY, int x, int y, int w, int h, int button) {
      return false;
   }

   default boolean mouseDragged(double mouseX, double mouseY, int x, int y, int w, int h) {
      return false;
   }

   default void mouseReleased() {
   }

   default boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return false;
   }

   default boolean charTyped(char c) {
      return false;
   }

   default boolean grabsInput() {
      return false;
   }

   default void setFocused(boolean focused) {
   }
}
