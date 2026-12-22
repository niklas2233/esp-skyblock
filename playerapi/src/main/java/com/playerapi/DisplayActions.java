package com.playerapi;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class DisplayActions {
   private DisplayActions() {
   }

   public static void showTitle(String title, String subtitle) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.gui != null) {
         mc.gui.hud.setTitle(title.isBlank() ? Component.empty() : Component.literal(title));
         mc.gui.hud.setSubtitle(subtitle.isBlank() ? Component.empty() : Component.literal(subtitle));
         mc.gui.hud.resetTitleTimes();
      }
   }

   public static void showTitle(String title, String subtitle, int fadeInTicks, int stayTicks, int fadeOutTicks) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.gui != null) {
         mc.gui.hud.setTimes(fadeInTicks, stayTicks, fadeOutTicks);
         mc.gui.hud.setTitle(title.isBlank() ? Component.empty() : Component.literal(title));
         mc.gui.hud.setSubtitle(subtitle.isBlank() ? Component.empty() : Component.literal(subtitle));
      }
   }

   public static void showActionBar(String message) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.gui != null) {
         mc.gui.hud.setOverlayMessage(Component.literal(message), false);
      }
   }
}
