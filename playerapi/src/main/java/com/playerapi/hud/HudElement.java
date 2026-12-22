package com.playerapi.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface HudElement {
   String id();

   default String displayName() {
      return this.id();
   }

   default boolean isEnabled() {
      return true;
   }

   int width();

   int height();

   void render(GuiGraphicsExtractor var1, boolean var2);

   default void resetTransform(HudTransform transform) {
   }
}
